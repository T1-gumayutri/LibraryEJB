package com.library.rest;

import com.library.entity.Book;
import com.library.entity.BorrowRecord;
import com.library.entity.Reader;
import com.library.service.BorrowingService;
import jakarta.ejb.EJB;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/library")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class LibraryResource {

    @EJB
    private BorrowingService borrowingService;

    @POST
    @Path("/borrow")
    public Response borrowBook(@QueryParam("readerId") Long readerId, @QueryParam("bookId") Long bookId) {
        try {
            return Response.ok(borrowingService.borrowBook(readerId, bookId)).build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST).entity("Lỗi: " + e.getMessage()).build();
        }
    }

    @PUT
    @Path("/return/{recordId}")
    public Response returnBook(@PathParam("recordId") Long recordId) {
        try {
            return Response.ok(borrowingService.returnBook(recordId)).build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST).entity("Lỗi: " + e.getMessage()).build();
        }
    }

    @PUT
    @Path("/renew/{recordId}")
    public Response renewBook(@PathParam("recordId") Long recordId) {
        try {
            return Response.ok(borrowingService.renewBook(recordId)).build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST).entity("Lỗi: " + e.getMessage()).build();
        }
    }

    @GET
    @Path("/history/{readerId}")
    public Response getHistory(@PathParam("readerId") Long readerId) {
        return Response.ok(borrowingService.getHistoryByReader(readerId)).build();
    }

    // --- API TEST BẮN TIN NHẮN JMS ---
    @GET
    @Path("/test-jms")
    public Response testJMS() {
        String msg = "Cảnh báo: Độc giả Nguyễn Văn A (ID: 1) đã trễ hạn trả sách 3 ngày. Phạt: 15.000đ!";
        borrowingService.sendOverdueAlert(msg);
        return Response.ok("Đã ra lệnh gửi thông báo JMS! Hãy mở Output của NetBeans (Tab GlassFish) để xem MDB hoạt động.").build();
    }
    @POST
    @Path("/reader")
    public Response addReader(Reader reader) {
        try {
            return Response.ok(borrowingService.addReader(reader)).build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST).entity("Lỗi: " + e.getMessage()).build();
        }
    }

    @POST
    @Path("/book")
    public Response addBook(Book book) {
        try {
            return Response.ok(borrowingService.addBook(book)).build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST).entity("Lỗi: " + e.getMessage()).build();
        }
    }
    // ==========================================
    // API QUẢN LÝ SÁCH
    // ==========================================
    @GET
    @Path("/books")
    public Response getBooks(@QueryParam("keyword") String keyword) {
        if (keyword != null && !keyword.trim().isEmpty()) {
            return Response.ok(borrowingService.searchBooks(keyword)).build();
        }
        return Response.ok(borrowingService.getAllBooks()).build();
    }

    @PUT
    @Path("/book/{id}")
    public Response updateBook(@PathParam("id") Long id, Book book) {
        try {
            return Response.ok(borrowingService.updateBook(id, book)).build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST).entity("Lỗi: " + e.getMessage()).build();
        }
    }

    @DELETE
    @Path("/book/{id}")
    public Response deleteBook(@PathParam("id") Long id) {
        try {
            borrowingService.deleteBook(id);
            return Response.ok("Đã xóa sách thành công!").build();
        } catch (Exception e) {
            return Response.status(Response.Status.CONFLICT).entity(e.getMessage()).build(); // Sửa dòng này
        }
    }

    // ==========================================
    // API QUẢN LÝ ĐỘC GIẢ
    // ==========================================
    @GET
    @Path("/readers")
    public Response getAllReaders() {
        return Response.ok(borrowingService.getAllReaders()).build();
    }

    @PUT
    @Path("/reader/{id}")
    public Response updateReader(@PathParam("id") Long id, Reader reader) {
        try {
            return Response.ok(borrowingService.updateReader(id, reader)).build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST).entity("Lỗi: " + e.getMessage()).build();
        }
    }

    @DELETE
    @Path("/reader/{id}")
    public Response deleteReader(@PathParam("id") Long id) {
        try {
            borrowingService.deleteReader(id);
            return Response.ok("Đã xóa độc giả thành công!").build();
        } catch (Exception e) {
            return Response.status(Response.Status.CONFLICT).entity(e.getMessage()).build(); // Sửa dòng này
        }
    }

    // ==========================================
    // API THỐNG KÊ (THỦ THƯ)
    // ==========================================
    @GET
    @Path("/borrow-records/active")
    public Response getActiveRecords() {
        return Response.ok(borrowingService.getActiveRecords()).build();
    }

    @GET
    @Path("/borrow-records/overdue")
    public Response getOverdueRecords() {
        return Response.ok(borrowingService.getOverdueRecords()).build();
    }
}