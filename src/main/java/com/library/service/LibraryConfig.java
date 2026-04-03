package com.library.service;

import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import jakarta.jms.JMSDestinationDefinition;

// Ép GlassFish tự động tạo Hàng đợi (Queue) khi deploy ứng dụng
@JMSDestinationDefinition(
    name = "java:app/jms/OverdueQueue",
    interfaceName = "jakarta.jms.Queue",
    destinationName = "OverdueQueue"
)
@Singleton
@Startup
public class LibraryConfig {
    private final int MAX_BORROW_DAYS = 14;
    private final double FINE_RATE_PER_DAY = 5000.0;

    public int getMaxBorrowDays() { return MAX_BORROW_DAYS; }
    public double getFineRatePerDay() { return FINE_RATE_PER_DAY; }
}