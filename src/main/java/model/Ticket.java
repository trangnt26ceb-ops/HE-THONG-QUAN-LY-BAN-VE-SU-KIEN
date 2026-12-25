package model;

import java.time.LocalDateTime;

/**
 * Lop dai dien cho mot chiec ve rieng biet co ma TK-XXXXXX.
 * Tuong ung voi bang dbo.tickets trong SQL Server.
 */
public class Ticket {
    private int ticketId;
    private int orderId;
    private String ticketCode;
    private boolean checkedIn;
    private LocalDateTime checkInTime;

    public Ticket() {
    }

    public Ticket(int ticketId, int orderId, String ticketCode, boolean checkedIn, LocalDateTime checkInTime) {
        this.ticketId = ticketId;
        this.orderId = orderId;
        this.ticketCode = ticketCode;
        this.checkedIn = checkedIn;
        this.checkInTime = checkInTime;
    }

    // --- GETTER & SETTER ---
    public int getTicketId() {
        return ticketId;
    }

    public void setTicketId(int ticketId) {
        this.ticketId = ticketId;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public String getTicketCode() {
        return ticketCode;
    }

    public void setTicketCode(String ticketCode) {
        this.ticketCode = ticketCode;
    }

    public boolean isCheckedIn() {
        return checkedIn;
    }

    public void setCheckedIn(boolean checkedIn) {
        this.checkedIn = checkedIn;
    }

    public LocalDateTime getCheckInTime() {
        return checkInTime;
    }

    public void setCheckInTime(LocalDateTime checkInTime) {
        this.checkInTime = checkInTime;
    }
}