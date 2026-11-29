package com.precisionautocare.record.dto;

import java.math.BigDecimal;

public class InvoiceRequest {

    private Long userId;
    private Long bookingId;
    private Long vehicleId;
    private BigDecimal amount;

    public InvoiceRequest() {
    }

    public InvoiceRequest(
            Long bookingId,
            Long vehicleId,
            BigDecimal amount) {
        this(null, bookingId, vehicleId, amount);
    }

    public InvoiceRequest(
            Long userId,
            Long bookingId,
            Long vehicleId,
            BigDecimal amount) {

        this.userId = userId;
        this.bookingId = bookingId;
        this.vehicleId = vehicleId;
        this.amount = amount;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }

    public Long getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(Long vehicleId) {
        this.vehicleId = vehicleId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}