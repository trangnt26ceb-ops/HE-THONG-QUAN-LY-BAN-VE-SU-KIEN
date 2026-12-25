package view;

import dao.EventDAO;
import dao.OrderDAO;
import dao.TicketDAO;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Man hinh tong quan (Dashboard) danh cho Admin.
 */
public class DashboardPanel extends JPanel {

    private EventDAO eventDAO;
    private OrderDAO orderDAO;
    private TicketDAO ticketDAO;

    private JLabel lblTotalEventsValue;
    private JLabel lblTotalSoldValue;
    private JLabel lblTotalRevenueValue;
    private JLabel lblTotalCheckInValue;
    private JLabel lblSummaryNote;

    public DashboardPanel() {
        this.eventDAO = new EventDAO();
        this.orderDAO = new OrderDAO();
        this.ticketDAO = new TicketDAO();
        initUI();
        loadData();
    }

    private void initUI() {
        setLayout(new BorderLayout(0, 20));
        setBackground(new Color(241, 245, 249));
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        // ---- PHAN 1: THANH TIEU DE & NUT LAM MOI ----
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JLabel lblTitle = new JLabel("Số liệu tổng quan toàn hệ thống");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setForeground(new Color(30, 41, 59));

        JButton btnRefresh = new JButton("Làm mới dữ liệu");
        btnRefresh.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnRefresh.setBackground(new Color(37, 99, 235));
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.setFocusPainted(false);
        btnRefresh.setBorderPainted(false);
        btnRefresh.setOpaque(true);
        btnRefresh.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRefresh.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadData();
            }
        });

        topBar.add(lblTitle, BorderLayout.WEST);
        topBar.add(btnRefresh, BorderLayout.EAST);

        // ---- PHAN 2: 4 THE THONG KE (2 hang x 2 cot) ----
        JPanel cardsGrid = new JPanel(new GridLayout(2, 2, 20, 20));
        cardsGrid.setOpaque(false);

        lblTotalEventsValue = new JLabel("0");
        lblTotalSoldValue = new JLabel("0");
        lblTotalRevenueValue = new JLabel("0 VND");
        lblTotalCheckInValue = new JLabel("0");

        cardsGrid.add(createStatCard("TỔNG SỐ SỰ KIỆN", lblTotalEventsValue, new Color(37, 99, 235)));
        cardsGrid.add(createStatCard("TỔNG SỐ VÉ ĐÃ BÁN", lblTotalSoldValue, new Color(16, 185, 129)));
        cardsGrid.add(createStatCard("TỔNG DOANH THU", lblTotalRevenueValue, new Color(245, 158, 11)));
        cardsGrid.add(createStatCard("VÉ ĐÃ CHECK-IN", lblTotalCheckInValue, new Color(139, 92, 246)));

        // ---- PHAN 3: GHI CHU TOM TAT ----
        JPanel notePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 12));
        notePanel.setBackground(Color.WHITE);
        notePanel.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));

        lblSummaryNote = new JLabel("Đang tải dữ liệu thống kê...");
        lblSummaryNote.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSummaryNote.setForeground(new Color(71, 85, 105));
        notePanel.add(lblSummaryNote);

        // Gom cac phan vao Panel chinh
        JPanel centerContainer = new JPanel(new BorderLayout(0, 20));
        centerContainer.setOpaque(false);
        centerContainer.add(cardsGrid, BorderLayout.NORTH);
        centerContainer.add(notePanel, BorderLayout.CENTER);

        add(topBar, BorderLayout.NORTH);
        add(centerContainer, BorderLayout.CENTER);
    }

    /**
     * Ham dung chung de tao 1 the thong ke gon gang, dong nhat.
     */
    private JPanel createStatCard(String title, JLabel valueLabel, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 6, 0, 0, accentColor),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(226, 232, 240)),
                        BorderFactory.createEmptyBorder(22, 24, 22, 24)
                )
        ));

        JLabel lblTitle = new JLabel(title, SwingConstants.LEFT);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTitle.setForeground(new Color(100, 116, 139));

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 30));
        valueLabel.setForeground(new Color(30, 41, 59));

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    /**
     * Truy van so lieu moi nhat tu SQL Server thong qua cac lop DAO.
     */
    public void loadData() {
        int totalEvents = eventDAO.countAll();
        int totalSold = orderDAO.getTotalSoldTickets();
        int totalRemaining = orderDAO.getTotalRemainingTickets();
        double totalRevenue = orderDAO.getTotalRevenue();
        int totalCheckedIn = ticketDAO.countCheckedIn();

        lblTotalEventsValue.setText(String.valueOf(totalEvents));
        lblTotalSoldValue.setText(String.valueOf(totalSold));
        lblTotalRevenueValue.setText(String.format("%,.0f VND", totalRevenue));
        lblTotalCheckInValue.setText(String.valueOf(totalCheckedIn));

        double checkInRate = 0;
        if (totalSold > 0) {
            checkInRate = (totalCheckedIn * 100.0) / totalSold;
        }

        lblSummaryNote.setText(String.format(
                "Tình trạng kho vé: còn lại %d vé chưa bán  |  Tỷ lệ check-in hiện tại: %.1f%% (%d/%d vé đã bán).",
                totalRemaining, checkInRate, totalCheckedIn, totalSold
        ));
    }
}