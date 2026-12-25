package model;

/**
 * Lop dai dien cho mot hang ve cua su kien (VIP, STANDARD, EARLY BIRD...).
 * Tuong ung voi bang dbo.ticket_types trong SQL Server.
 */
public class TicketType {
    private int ticketTypeId;
    private int eventId;
    private String ticketName;
    private double price;
    private int totalQuantity;
    private int soldQuantity;
    private int maxPerOrder;

    public TicketType() {
    }

    public TicketType(int ticketTypeId, int eventId, String ticketName, double price,
                      int totalQuantity, int soldQuantity, int maxPerOrder) {
        this.ticketTypeId = ticketTypeId;
        this.eventId = eventId;
        this.ticketName = ticketName;
        this.price = price;
        this.totalQuantity = totalQuantity;
        this.soldQuantity = soldQuantity;
        this.maxPerOrder = maxPerOrder;
    }

    // --- GETTER & SETTER ---
    public int getTicketTypeId() {
        return ticketTypeId;
    }

    public void setTicketTypeId(int ticketTypeId) {
        this.ticketTypeId = ticketTypeId;
    }

    public int getEventId() {
        return eventId;
    }

    public void setEventId(int eventId) {
        this.eventId = eventId;
    }

    public String getTicketName() {
        return ticketName;
    }

    public void setTicketName(String ticketName) {
        this.ticketName = ticketName;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getTotalQuantity() {
        return totalQuantity;
    }

    public void setTotalQuantity(int totalQuantity) {
        this.totalQuantity = totalQuantity;
    }

    public int getSoldQuantity() {
        return soldQuantity;
    }

    public void setSoldQuantity(int soldQuantity) {
        this.soldQuantity = soldQuantity;
    }

    public int getMaxPerOrder() {
        return maxPerOrder;
    }

    public void setMaxPerOrder(int maxPerOrder) {
        this.maxPerOrder = maxPerOrder;
    }

    /**
     * Tinh so luong ve con lai co the ban.
     */
    public int getRemainingQuantity() {
        return totalQuantity - soldQuantity;
    }

    @Override
    public String toString() {
        return ticketName + " - " + String.format("%,.0f", price) + " VND (Con: " + getRemainingQuantity() + ")";
    }
}