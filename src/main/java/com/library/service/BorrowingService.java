package com.library.service;

import com.library.entity.Book;
import com.library.entity.BorrowRecord;
import com.library.entity.Reader;
import jakarta.annotation.Resource;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Stateless
@TransactionAttribute(TransactionAttributeType.REQUIRED)
public class BorrowingService {

    @PersistenceContext(unitName = "LibraryPU")
    private EntityManager em;

    @EJB
    private LibraryConfig config;

    // ----- CẤU HÌNH GỬI JMS -----
    @Resource(lookup = "java:comp/DefaultJMSConnectionFactory")
    private jakarta.jms.ConnectionFactory connectionFactory;

    @Resource(lookup = "java:app/jms/OverdueQueue")
    private jakarta.jms.Queue overdueQueue;

    public void sendOverdueAlert(String thongBao) {
        try (jakarta.jms.JMSContext context = connectionFactory.createContext()) {
            context.createProducer().send(overdueQueue, thongBao);
            System.out.println("🚀 [SENDER] Đã bắn thông báo vào Queue thành công!");
        } catch (Exception e) {
            System.err.println("❌ [SENDER] Lỗi khi gửi JMS: " + e.getMessage());
        }
    }
    // -----------------------------

    public BorrowRecord borrowBook(Long readerId, Long bookId) {
        Book book = em.find(Book.class, bookId);
        Reader reader = em.find(Reader.class, readerId);

        if (book == null || reader == null) throw new IllegalArgumentException("Không tìm thấy sách hoặc độc giả!");
        if (book.getAvailableQty() <= 0) throw new IllegalStateException("Sách đã hết!");

        book.setAvailableQty(book.getAvailableQty() - 1);
        em.merge(book);

        BorrowRecord record = new BorrowRecord();
        record.setBook(book);
        record.setReader(reader);
        record.setBorrowDate(LocalDate.now());
        record.setDueDate(LocalDate.now().plusDays(config.getMaxBorrowDays()));
        record.setStatus("BORROWED");
        record.setFine(0);

        em.persist(record);
        return record;
    }

    public BorrowRecord returnBook(Long recordId) {
        BorrowRecord record = em.find(BorrowRecord.class, recordId);
        if (record == null || "RETURNED".equals(record.getStatus())) {
            throw new IllegalArgumentException("Phiếu mượn không hợp lệ hoặc đã trả!");
        }

        record.setReturnDate(LocalDate.now());
        
        long overdueDays = ChronoUnit.DAYS.between(record.getDueDate(), record.getReturnDate());
        if (overdueDays > 0) {
            record.setFine(overdueDays * config.getFineRatePerDay());
        }

        record.setStatus("RETURNED");
        Book book = record.getBook();
        book.setAvailableQty(book.getAvailableQty() + 1);
        em.merge(book);
        
        return em.merge(record);
    }

    public BorrowRecord renewBook(Long recordId) {
        BorrowRecord record = em.find(BorrowRecord.class, recordId);
        if (record == null) throw new IllegalArgumentException("Không tìm thấy phiếu mượn!");
        if (record.isRenewed()) throw new IllegalStateException("Sách chỉ được gia hạn 1 lần!");
        if ("RETURNED".equals(record.getStatus())) throw new IllegalStateException("Sách đã được trả!");
        
        record.setDueDate(record.getDueDate().plusDays(config.getMaxBorrowDays()));
        record.setRenewed(true);
        record.setStatus("RENEWED");
        return em.merge(record);
    }

    public List<BorrowRecord> getHistoryByReader(Long readerId) {
        return em.createQuery("SELECT r FROM BorrowRecord r WHERE r.reader.readerId = :rId", BorrowRecord.class)
                 .setParameter("rId", readerId)
                 .getResultList();
    }
    public Reader addReader(Reader reader) {
        em.persist(reader);
        return reader;
    }

    public Book addBook(Book book) {
        em.persist(book);
        return book;
    }
    // ==========================================
    // QUẢN LÝ SÁCH (BOOK CRUD)
    // ==========================================
    public List<Book> getAllBooks() {
        return em.createQuery("SELECT b FROM Book b", Book.class).getResultList();
    }

    public List<Book> searchBooks(String keyword) {
        String kw = "%" + keyword.toLowerCase() + "%";
        return em.createQuery("SELECT b FROM Book b WHERE LOWER(b.title) LIKE :kw OR LOWER(b.author) LIKE :kw", Book.class)
                 .setParameter("kw", kw).getResultList();
    }

    public Book updateBook(Long id, Book data) {
        Book book = em.find(Book.class, id);
        if (book == null) throw new IllegalArgumentException("Không tìm thấy sách!");
        book.setTitle(data.getTitle());
        book.setAuthor(data.getAuthor());
        book.setAvailableQty(data.getAvailableQty());
        return em.merge(book);
    }
    // --- NÂNG CẤP HÀM XÓA SÁCH ---
    public void deleteBook(Long id) {
        Book book = em.find(Book.class, id);
        if (book != null) {
            // 1. Kiểm tra xem sách có ai đang mượn chưa trả không
            Long activeCount = em.createQuery("SELECT COUNT(r) FROM BorrowRecord r WHERE r.book.bookId = :bId AND r.status IN ('BORROWED', 'RENEWED')", Long.class)
                                 .setParameter("bId", id).getSingleResult();
            if (activeCount > 0) {
                throw new IllegalStateException("Sách này đang có người mượn chưa trả, không thể xóa!");
            }

            // 2. Xóa các lịch sử mượn cũ để không bị lỗi khóa ngoại
            em.createQuery("DELETE FROM BorrowRecord r WHERE r.book.bookId = :bId")
              .setParameter("bId", id).executeUpdate();

            // 3. Xóa sách an toàn
            em.remove(book);
        }
    }

    // --- NÂNG CẤP HÀM XÓA ĐỘC GIẢ ---
    public void deleteReader(Long id) {
        Reader reader = em.find(Reader.class, id);
        if (reader != null) {
            // 1. Kiểm tra xem độc giả có đang nợ sách không
            Long activeCount = em.createQuery("SELECT COUNT(r) FROM BorrowRecord r WHERE r.reader.readerId = :rId AND r.status IN ('BORROWED', 'RENEWED')", Long.class)
                                 .setParameter("rId", id).getSingleResult();
            if (activeCount > 0) {
                throw new IllegalStateException("Độc giả này đang nợ sách chưa trả, không thể xóa!");
            }

            // 2. Xóa lịch sử mượn cũ của độc giả
            em.createQuery("DELETE FROM BorrowRecord r WHERE r.reader.readerId = :rId")
              .setParameter("rId", id).executeUpdate();

            // 3. Xóa độc giả an toàn
            em.remove(reader);
        }
    }
    

    // ==========================================
    // QUẢN LÝ ĐỘC GIẢ (READER CRUD)
    // ==========================================
    public List<Reader> getAllReaders() {
        return em.createQuery("SELECT r FROM Reader r", Reader.class).getResultList();
    }

    public Reader updateReader(Long id, Reader data) {
        Reader reader = em.find(Reader.class, id);
        if (reader == null) throw new IllegalArgumentException("Không tìm thấy độc giả!");
        reader.setName(data.getName());
        reader.setEmail(data.getEmail());
        reader.setPhone(data.getPhone());
        return em.merge(reader);
    }

    

    // ==========================================
    // THỐNG KÊ PHIẾU MƯỢN (CHO THỦ THƯ)
    // ==========================================
    public List<BorrowRecord> getActiveRecords() {
        return em.createQuery("SELECT r FROM BorrowRecord r WHERE r.status IN ('BORROWED', 'RENEWED')", BorrowRecord.class)
                 .getResultList();
    }

    public List<BorrowRecord> getOverdueRecords() {
        return em.createQuery("SELECT r FROM BorrowRecord r WHERE r.status IN ('BORROWED', 'RENEWED') AND r.dueDate < :today", BorrowRecord.class)
                 .setParameter("today", LocalDate.now())
                 .getResultList();
    }
}