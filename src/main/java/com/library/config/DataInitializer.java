package com.library.config;

import com.library.entity.Book;
import com.library.entity.Reader;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.Singleton;
//import jakarta.ejb.Startup;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Singleton
//@Startup
public class DataInitializer {

    @PersistenceContext(unitName = "LibraryPU")
    private EntityManager em;

    @PostConstruct
    public void initData() {
        try {
            long bookCount = (long) em.createQuery("SELECT COUNT(b) FROM Book b").getSingleResult();
            if (bookCount == 0) {
                System.out.println("====== KHỞI TẠO MOCK DATA ======");
                
                Book book1 = new Book(); book1.setTitle("Java EE Cơ Bản"); book1.setAuthor("Tác giả A"); book1.setQuantity(5); book1.setAvailableQty(5);
                Book book2 = new Book(); book2.setTitle("Spring Boot"); book2.setAuthor("Tác giả B"); book2.setQuantity(3); book2.setAvailableQty(3);
                em.persist(book1); em.persist(book2);

                Reader reader1 = new Reader(); reader1.setName("Nguyễn Văn A"); reader1.setEmail("a@gmail.com"); reader1.setPhone("090");
                em.persist(reader1);

                System.out.println("====== HOÀN TẤT MOCK DATA ======");
            }
        } catch (Exception e) {
            System.out.println("Lỗi khi tạo Mock Data: " + e.getMessage());
        }
    }
}