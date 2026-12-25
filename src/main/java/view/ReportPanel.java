package view;

import dao.EventDAO;
import dao.OrderDAO;
import dao.TicketDAO;
import model.Event;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

/**
 * Man hinh Thong ke va Bao cao Doanh thu (Admin).
 */
public class ReportPanel extends JPanel {

    private EventDAO eventDAO;
    private OrderDAO orderDAO;
    private TicketDAO ticketDAO;

    private JComboBox<Object> cboFilterEvent;
    private JTable table;
    private DefaultTableModel tableModel;

    private JLabel lblTotalRevenue;
    private JLabel lblTotalSold;
    private JLabel lblTotalRemaining;
    private JLabel lblCheckInRate;

    public ReportPanel() {
        this.eventDAO = new EventDAO();
        this.orderDAO = new OrderDAO();
        this.ticketDAO = new TicketDAO();
        initUI();
        loadData();
    }

    private void initUI() {
        setLayout(new BorderLayout(0, 15));
        setBackground(new Color(241, 245, 249));
        setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        // ---- 1. THANH LOC & NUT LAM MOI (NORTH) ----
        JPanel topSection = new JPanel(new BorderLayout(0, 12));
        topSection.setOpaque(false);

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        filterBar.setBackground(Color.WHITE);
        filterBar.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));

        JLabel lblFilter = new JLabel("Lọc theo sự kiện:");
        lblFilter.setFont(new Font("Segoe UI", Font.BOLD, 13));

        cboFilterEvent = new JComboBox<>();
        cboFilterEvent.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cboFilterEvent.setPreferredSize(new Dimension(340, 32));

        JButton btnFilter = createButton("Xem báo cáo", new Color(37, 99, 235));
        JButton btnRefresh = createButton("Làm mới", new Color(100, 116, 139));

        filterBar.add(lblFilter);
        filterBar.add(cboFilterEvent);
        filterBar.add(btnFilter);
        filterBar.add(btnRefresh);

        // 4 chi so tong quan
        JPanel summaryGrid = new JPanel(new GridLayout(1, 4, 14, 0));
        summaryGrid.setOpaque(false);

        lblTotalRevenue = new JLabel("0 VND");
        lblTotalSold = new JLabel("0");
        lblTotalRemaining = new JLabel("0");
        lblCheckInRate = new JLabel("0.0%");

        summaryGrid.add(createMiniCard("TỔNG DOANH THU", lblTotalRevenue, new Color(245, 158, 11)));
        summaryGrid.add(createMiniCard("VÉ ĐÃ BÁN", lblTotalSold, new Color(16, 185, 129)));
        summaryGrid.add(createMiniCard("VÉ CÒN LẠI", lblTotalRemaining, new Color(37, 99, 235)));
        summaryGrid.add(createMiniCard("TỶ LỆ CHECK-IN", lblCheckInRate, new Color(139, 92, 246)));

        topSection.add(filterBar, BorderLayout.NORTH);
        topSection.add(summaryGrid, BorderLayout.CENTER);

        // ---- 2. BANG CHI TIET DOANH THU (CENTER) ----
        String[] columns = {"Sự kiện", "Hạng vé", "Tổng phát hành", "Đã bán", "Còn lại", "Doanh thu (VND)"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(28);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));

        add(topSection, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        // ---- SU KIEN ----
        btnFilter.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadReportTable();
            }
        });

        btnRefresh.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadData();
            }
        });
    }

    public void loadData() {
        cboFilterEvent.removeAllItems();
        cboFilterEvent.addItem("-- Tất cả sự kiện --");
        ArrayList<Event> events = eventDAO.getAll();
        for (int i = 0; i < events.size(); i++) {
            cboFilterEvent.addItem(events.get(i));
        }

        int totalSold = orderDAO.getTotalSoldTickets();
        int totalRemaining = orderDAO.getTotalRemainingTickets();
        double totalRevenue = orderDAO.getTotalRevenue();
        int checkedIn = ticketDAO.countCheckedIn();

        double rate = (totalSold > 0) ? (checkedIn * 100.0) / totalSold : 0.0;

        lblTotalRevenue.setText(String.format("%,.0f VND", totalRevenue));
        lblTotalSold.setText(String.valueOf(totalSold));
        lblTotalRemaining.setText(String.valueOf(totalRemaining));
        lblCheckInRate.setText(String.format("%.1f%% (%d/%d)", rate, checkedIn, totalSold));

        loadReportTable();
    }

    private void loadReportTable() {
        tableModel.setRowCount(0);
        int selectedEventId = -1;
        Object selected = cboFilterEvent.getSelectedItem();
        if (selected instanceof Event) {
            selectedEventId = ((Event) selected).getEventId();
        }

        ArrayList<Object[]> rows = orderDAO.getRevenueReport(selectedEventId);
        for (int i = 0; i < rows.size(); i++) {
            Object[] r = rows.get(i);
            Object[] displayRow = new Object[6];
            displayRow[0] = r[0];
            displayRow[1] = r[1];
            displayRow[2] = r[2];
            displayRow[3] = r[3];
            displayRow[4] = r[4];
            displayRow[5] = String.format("%,.0f", (Double) r[5]);
            tableModel.addRow(displayRow);
        }
    }

    private JPanel createMiniCard(String title, JLabel valueLabel, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 5, 0, 0, accentColor),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(226, 232, 240)),
                        BorderFactory.createEmptyBorder(12, 14, 12, 14)
                )
        ));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblTitle.setForeground(new Color(100, 116, 139));

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        valueLabel.setForeground(new Color(30, 41, 59));

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(7, 14, 7, 14));
        return btn;
    }
}