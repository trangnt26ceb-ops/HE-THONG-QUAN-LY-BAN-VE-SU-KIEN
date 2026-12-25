package view;

import dao.EventDAO;
import dao.OrderDAO;
import dao.TicketTypeDAO;
import model.Event;
import model.Order;
import model.TicketType;
import model.User;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

/**
 * Man hinh Ban ve tai quay (danh cho ca Admin va Staff).
 */
public class SellTicketPanel extends JPanel {

    private User currentUser;
    private EventDAO eventDAO;
    private TicketTypeDAO ticketTypeDAO;
    private OrderDAO orderDAO;

    private JComboBox<Event> cboEvent;
    private JComboBox<TicketType> cboTicketType;

    private JLabel lblUnitPrice;
    private JLabel lblRemaining;
    private JLabel lblMaxPerOrder;
    private JLabel lblTotalAmount;

    private JTextField txtCustomerName;
    private JTextField txtCustomerPhone;
    private JTextField txtCustomerEmail;
    private JTextField txtQuantity;

    private JTextArea txtReceipt;

    public SellTicketPanel(User currentUser) {
        this.currentUser = currentUser;
        this.eventDAO = new EventDAO();
        this.ticketTypeDAO = new TicketTypeDAO();
        this.orderDAO = new OrderDAO();
        initUI();
        loadUpcomingEvents();
    }

    private void initUI() {
        setLayout(new GridLayout(1, 2, 18, 0));
        setBackground(new Color(241, 245, 249));
        setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        // ---- COT TRAI: FORM BAN VE ----
        JPanel leftPanel = new JPanel(new BorderLayout(0, 12));
        leftPanel.setBackground(Color.WHITE);
        leftPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)
        ));

        JLabel lblFormTitle = new JLabel("Thông tin bán vé (Chỉ sự kiện UPCOMING)");
        lblFormTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblFormTitle.setForeground(new Color(30, 41, 59));

        JPanel formGrid = new JPanel(new GridLayout(10, 2, 10, 10));
        formGrid.setOpaque(false);

        cboEvent = new JComboBox<>();
        cboEvent.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        cboTicketType = new JComboBox<>();
        cboTicketType.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        lblUnitPrice = new JLabel("0 VND");
        lblUnitPrice.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblUnitPrice.setForeground(new Color(37, 99, 235));

        lblRemaining = new JLabel("0");
        lblRemaining.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblRemaining.setForeground(new Color(16, 185, 129));

        lblMaxPerOrder = new JLabel("0");
        lblMaxPerOrder.setFont(new Font("Segoe UI", Font.BOLD, 13));

        txtCustomerName = createInputField();
        txtCustomerPhone = createInputField();
        txtCustomerEmail = createInputField();
        txtQuantity = createInputField();
        txtQuantity.setText("1");

        lblTotalAmount = new JLabel("0 VND");
        lblTotalAmount.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTotalAmount.setForeground(new Color(220, 38, 38));

        formGrid.add(createLabel("Chọn sự kiện (*):"));
        formGrid.add(cboEvent);
        formGrid.add(createLabel("Chọn hạng vé (*):"));
        formGrid.add(cboTicketType);
        formGrid.add(createLabel("Đơn giá:"));
        formGrid.add(lblUnitPrice);
        formGrid.add(createLabel("Số vé còn lại:"));
        formGrid.add(lblRemaining);
        formGrid.add(createLabel("Giới hạn mua tối đa/đơn:"));
        formGrid.add(lblMaxPerOrder);
        formGrid.add(createLabel("Tên khách hàng (*):"));
        formGrid.add(txtCustomerName);
        formGrid.add(createLabel("Số điện thoại (*):"));
        formGrid.add(txtCustomerPhone);
        formGrid.add(createLabel("Email khách hàng:"));
        formGrid.add(txtCustomerEmail);
        formGrid.add(createLabel("Số lượng mua (*):"));
        formGrid.add(txtQuantity);
        formGrid.add(createLabel("TỔNG TIỀN THANH TOÁN:"));
        formGrid.add(lblTotalAmount);

        JPanel buttonBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonBar.setOpaque(false);

        JButton btnRefresh = createButton("Tải lại sự kiện", new Color(100, 116, 139));
        JButton btnSell = createButton("Xác nhận thanh toán & Xuất vé", new Color(16, 185, 129));

        buttonBar.add(btnRefresh);
        buttonBar.add(btnSell);

        leftPanel.add(lblFormTitle, BorderLayout.NORTH);
        leftPanel.add(formGrid, BorderLayout.CENTER);
        leftPanel.add(buttonBar, BorderLayout.SOUTH);

        // ---- COT PHAI: HOA DON & DANH SACH MA VE VUA PHAT HANH ----
        JPanel rightPanel = new JPanel(new BorderLayout(0, 12));
        rightPanel.setBackground(Color.WHITE);
        rightPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)
        ));

        JLabel lblReceiptTitle = new JLabel("Hóa đơn & Mã vé phát hành");
        lblReceiptTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblReceiptTitle.setForeground(new Color(30, 41, 59));

        txtReceipt = new JTextArea();
        txtReceipt.setEditable(false);
        txtReceipt.setFont(new Font("Monospaced", Font.PLAIN, 13));
        txtReceipt.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        txtReceipt.setText("Chưa có giao dịch nào.\nChọn sự kiện, hạng vé và nhấn\n\"Xác nhận thanh toán & Xuất vé\".");

        JScrollPane scrollReceipt = new JScrollPane(txtReceipt);
        scrollReceipt.setBorder(BorderFactory.createLineBorder(new Color(203, 213, 225)));

        rightPanel.add(lblReceiptTitle, BorderLayout.NORTH);
        rightPanel.add(scrollReceipt, BorderLayout.CENTER);

        add(leftPanel);
        add(rightPanel);

        // ---- SU KIEN ----
        cboEvent.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadTicketTypesForSelectedEvent();
            }
        });

        cboTicketType.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateTicketInfoLabels();
            }
        });

        // Tu dong cap nhat tong tien khi nguoi dung go so luong
        txtQuantity.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                updateTotalAmount();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updateTotalAmount();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                updateTotalAmount();
            }
        });

        btnRefresh.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadUpcomingEvents();
            }
        });

        btnSell.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleSellTickets();
            }
        });
    }

    /**
     * Chi nap cac su kien co trang thai UPCOMING.
     */
    public void loadUpcomingEvents() {
        cboEvent.removeAllItems();
        ArrayList<Event> events = eventDAO.getUpcomingEvents();
        for (int i = 0; i < events.size(); i++) {
            cboEvent.addItem(events.get(i));
        }
        loadTicketTypesForSelectedEvent();
    }

    private void loadTicketTypesForSelectedEvent() {
        cboTicketType.removeAllItems();
        Event selectedEvent = (Event) cboEvent.getSelectedItem();
        if (selectedEvent != null) {
            ArrayList<TicketType> list = ticketTypeDAO.getByEventId(selectedEvent.getEventId());
            for (int i = 0; i < list.size(); i++) {
                cboTicketType.addItem(list.get(i));
            }
        }
        updateTicketInfoLabels();
    }

    private void updateTicketInfoLabels() {
        TicketType tt = (TicketType) cboTicketType.getSelectedItem();
        if (tt == null) {
            lblUnitPrice.setText("0 VND");
            lblRemaining.setText("0");
            lblMaxPerOrder.setText("0");
            lblTotalAmount.setText("0 VND");
            return;
        }
        lblUnitPrice.setText(String.format("%,.0f VND", tt.getPrice()));
        lblRemaining.setText(String.valueOf(tt.getRemainingQuantity()));
        lblMaxPerOrder.setText(String.valueOf(tt.getMaxPerOrder()));
        updateTotalAmount();
    }

    private void updateTotalAmount() {
        TicketType tt = (TicketType) cboTicketType.getSelectedItem();
        if (tt == null) {
            lblTotalAmount.setText("0 VND");
            return;
        }
        try {
            int qty = Integer.parseInt(txtQuantity.getText().trim());
            if (qty > 0) {
                lblTotalAmount.setText(String.format("%,.0f VND", tt.getPrice() * qty));
            } else {
                lblTotalAmount.setText("0 VND");
            }
        } catch (NumberFormatException ex) {
            lblTotalAmount.setText("0 VND");
        }
    }

    /**
     * Kiem tra nghiep vu va goi OrderDAO.sellTickets() (su dung JDBC Transaction).
     */
    private void handleSellTickets() {
        Event selectedEvent = (Event) cboEvent.getSelectedItem();
        TicketType selectedType = (TicketType) cboTicketType.getSelectedItem();

        if (selectedEvent == null || selectedType == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn sự kiện và hạng vé!", "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!"UPCOMING".equals(selectedEvent.getStatus())) {
            JOptionPane.showMessageDialog(this, "Chỉ được bán vé cho sự kiện đang ở trạng thái UPCOMING!", "Không hợp lệ", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String custName = txtCustomerName.getText().trim();
        String custPhone = txtCustomerPhone.getText().trim();
        String custEmail = txtCustomerEmail.getText().trim();
        String qtyText = txtQuantity.getText().trim();

        if (custName.isEmpty() || custPhone.isEmpty() || qtyText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập tên khách hàng, số điện thoại và số lượng!", "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int quantity;
        try {
            quantity = Integer.parseInt(qtyText);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Số lượng vé phải là số nguyên!", "Lỗi định dạng", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (quantity <= 0) {
            JOptionPane.showMessageDialog(this, "Số lượng vé phải lớn hơn 0!", "Lỗi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (quantity > selectedType.getMaxPerOrder()) {
            JOptionPane.showMessageDialog(this,
                    "Mỗi giao dịch chỉ được mua tối đa " + selectedType.getMaxPerOrder() + " vé!",
                    "Vượt giới hạn mua", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (quantity > selectedType.getRemainingQuantity()) {
            JOptionPane.showMessageDialog(this,
                    "Số lượng vé còn lại không đủ (chỉ còn " + selectedType.getRemainingQuantity() + " vé)!",
                    "Hết vé", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double totalAmount = selectedType.getPrice() * quantity;
        int confirm = JOptionPane.showConfirmDialog(this,
                String.format("Xác nhận thu tiền mặt %,.0f VND cho %d vé [%s]?",
                        totalAmount, quantity, selectedType.getTicketName()),
                "Xác nhận thanh toán", JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        Order order = new Order(0, currentUser.getUserId(), selectedType.getTicketTypeId(),
                custName, custPhone, custEmail, quantity, totalAmount, LocalDateTime.now(), "PAID");

        ArrayList<String> ticketCodes = orderDAO.sellTickets(order);

        if (ticketCodes.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Giao dịch thất bại (hệ thống đã tự động hủy/rollback để bảo toàn dữ liệu)!",
                    "Lỗi giao dịch", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Hien thi hoa don va danh sach ma ve vua tao
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("        HÓA ĐƠN BÁN VÉ TẠI QUẦY         \n");
        sb.append("========================================\n");
        sb.append("Mã đơn hàng : #").append(order.getOrderId()).append("\n");
        sb.append("Thời gian   : ").append(LocalDateTime.now().format(dtf)).append("\n");
        sb.append("Nhân viên   : ").append(currentUser.getFullName()).append("\n");
        sb.append("----------------------------------------\n");
        sb.append("Sự kiện     : ").append(selectedEvent.getEventName()).append("\n");
        sb.append("Hạng vé     : ").append(selectedType.getTicketName()).append("\n");
        sb.append("Khách hàng  : ").append(custName).append("\n");
        sb.append("SĐT         : ").append(custPhone).append("\n");
        if (!custEmail.isEmpty()) {
            sb.append("Email       : ").append(custEmail).append("\n");
        }
        sb.append("Số lượng    : ").append(quantity).append("\n");
        sb.append("Đơn giá     : ").append(String.format("%,.0f VND", selectedType.getPrice())).append("\n");
        sb.append("TỔNG TIỀN   : ").append(String.format("%,.0f VND", order.getTotalAmount())).append("\n");
        sb.append("Trạng thái  : ĐÃ THANH TOÁN (TIỀN MẶT)\n");
        sb.append("----------------------------------------\n");
        sb.append("DANH SÁCH MÃ VÉ ĐÃ PHÁT HÀNH:\n");
        for (int i = 0; i < ticketCodes.size(); i++) {
            sb.append("  ").append(i + 1).append(". ").append(ticketCodes.get(i)).append("\n");
        }
        sb.append("========================================\n");

        txtReceipt.setText(sb.toString());

        JOptionPane.showMessageDialog(this,
                "Bán vé thành công! Đã phát hành " + ticketCodes.size() + " mã vé.",
                "Thành công", JOptionPane.INFORMATION_MESSAGE);

        // Reset form khach hang va tai lai so ve con lai
        txtCustomerName.setText("");
        txtCustomerPhone.setText("");
        txtCustomerEmail.setText("");
        txtQuantity.setText("1");
        loadTicketTypesForSelectedEvent();
    }

    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(new Color(51, 65, 85));
        return lbl;
    }

    private JTextField createInputField() {
        JTextField tf = new JTextField();
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setPreferredSize(new Dimension(0, 32));
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225)),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        return tf;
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
        btn.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        return btn;
    }
}