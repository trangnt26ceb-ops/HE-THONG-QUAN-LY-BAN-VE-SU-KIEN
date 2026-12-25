package model;

import java.time.LocalDateTime;

/**
 * Lop dai dien cho mot don hang ban ve tai quay.
 * Tuong ung voi bang dbo.orders trong SQL Server.
 */
public class Order {
    private int orderId;
    private int userId;
    private int ticketTypeId;
    private String customerName;
    private String customerPhone;
    private String customerEmail;
    private int quantity;
    private double totalAmount;
    private LocalDateTime orderTime;
    private String paymentStatus; // "PAID" hoac "CANCELLED"

    public Order() {
    }

    public Order(int orderId, int userId, int ticketTypeId, String customerName, String customerPhone,
                 String customerEmail, int quantity, double totalAmount, LocalDateTime orderTime,
                 String paymentStatus) {
        this.orderId = orderId;
        this.userId = userId;
        this.ticketTypeId = ticketTypeId;
        this.customerName = customerName;
        this.customerPhone = customerPhone;
        this.customerEmail = customerEmail;
        this.quantity = quantity;
        this.totalAmount = totalAmount;
        this.orderTime = orderTime;
        this.paymentStatus = paymentStatus;
    }

    // --- GETTER & SETTER ---
    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getTicketTypeId() {
        return ticketTypeId;
    }

    public void setTicketTypeId(int ticketTypeId) {
        this.ticketTypeId = ticketTypeId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerPhone() {
        return customerPhone;
    }

    public void setCustomerPhone(String customerPhone) {
        this.customerPhone = customerPhone;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public LocalDateTime getOrderTime() {
        return orderTime;
    }

    public void setOrderTime(LocalDateTime orderTime) {
        this.orderTime = orderTime;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }
}