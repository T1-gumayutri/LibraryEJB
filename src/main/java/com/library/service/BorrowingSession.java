package com.library.service;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateful;
import java.util.ArrayList;
import java.util.List;

@Stateful
public class BorrowingSession {
    private Long currentReaderId;
    private List<Long> cartBookIds = new ArrayList<>();

    @EJB
    private BorrowingService borrowingService;

    public void setReader(Long readerId) {
        this.currentReaderId = readerId;
    }

    public void addBookToCart(Long bookId) {
        cartBookIds.add(bookId);
    }

    public void checkout() {
        if (currentReaderId == null || cartBookIds.isEmpty()) return;
        for (Long bookId : cartBookIds) {
            borrowingService.borrowBook(currentReaderId, bookId);
        }
        cartBookIds.clear();
    }
}