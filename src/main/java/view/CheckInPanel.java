package view;

import dao.TicketDAO;
import dao.TicketDAO.TicketDetail;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.format.DateTimeFormatter;

/**
 * Man hinh Check-in ve tai cong su kien (Admin va Staff).
 */
public class CheckInPanel extends JPanel {

    private TicketDAO ticketDAO;
    private TicketDetail currentTicket;

    private JTextField txtTicketCode;
    private JLabel lblStatusBanner;
    private JLabel lblCustomer;
    private JLabel lblPhone;
    private JLabel lblEvent;
    private JLabel lblTicketType;
    private JLabel lblEventStatus;
    private JLabel lblCheckInTime;
    private JButton btnConfirmCheckIn;

    private final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    public CheckInPanel() {
        this.ticketDAO = new TicketDAO();
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(0, 18));
        setBackground(new Color(241, 245, 249));
        setBorder(BorderFactory.createEmptyBorder(25, 40, 25, 40));

        // ---- 1. THANH NHAP MA VE (NORTH) ----
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 12));
        searchPanel.setBackground(Color.WHITE);
        searchPanel.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));

        JLabel lblPrompt = new JLabel("Nhập mã vé (VD: TK-B20002):");
        lblPrompt.setFont(new Font("Segoe UI", Font.BOLD, 14));

        txtTicketCode = new JTextField(18);
        txtTicketCode.setFont(new Font("Segoe UI", Font.BOLD, 16));
        txtTicketCode.setPreferredSize(new Dimension(220, 40));
        txtTicketCode.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225)),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)
        ));

        JButton btnCheck = createButton("Kiểm tra vé", new Color(37, 99, 235));
        JButton btnClear = createButton("Xóa", new Color(100, 116, 139));

        searchPanel.add(lblPrompt);
        searchPanel.add(txtTicketCode);
        searchPanel.add(btnCheck);
        searchPanel.add(btnClear);

        // ---- 2. KHUNG KET QUA KIEM TRA (CENTER) ----
        JPanel resultCard = new JPanel(new BorderLayout(0, 18));
        resultCard.setBackground(Color.WHITE);
        resultCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                BorderFactory.createEmptyBorder(24, 30, 24, 30)
        ));

        lblStatusBanner = new JLabel("Vui lòng nhập mã vé và bấm \"Kiểm tra vé\"", SwingConstants.CENTER);
        lblStatusBanner.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblStatusBanner.setOpaque(true);
        lblStatusBanner.setBackground(new Color(241, 245, 249));
        lblStatusBanner.setForeground(new Color(71, 85, 105));
        lblStatusBanner.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JPanel infoGrid = new JPanel(new GridLayout(6, 2, 12, 14));
        infoGrid.setOpaque(false);

        lblCustomer = createValueLabel();
        lblPhone = createValueLabel();
        lblEvent = createValueLabel();
        lblTicketType = createValueLabel();
        lblEventStatus = createValueLabel();
        lblCheckInTime = createValueLabel();

        infoGrid.add(createKeyLabel("Tên khách hàng:"));
        infoGrid.add(lblCustomer);
        infoGrid.add(createKeyLabel("Số điện thoại:"));
        infoGrid.add(lblPhone);
        infoGrid.add(createKeyLabel("Sự kiện:"));
        infoGrid.add(lblEvent);
        infoGrid.add(createKeyLabel("Hạng vé:"));
        infoGrid.add(lblTicketType);
        infoGrid.add(createKeyLabel("Trạng thái sự kiện:"));
        infoGrid.add(lblEventStatus);
        infoGrid.add(createKeyLabel("Thời gian check-in:"));
        infoGrid.add(lblCheckInTime);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        actionPanel.setOpaque(false);

        btnConfirmCheckIn = createButton("XÁC NHẬN CHECK-IN", new Color(16, 185, 129));
        btnConfirmCheckIn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnConfirmCheckIn.setBorder(BorderFactory.createEmptyBorder(12, 32, 12, 32));
        btnConfirmCheckIn.setEnabled(false);

        actionPanel.add(btnConfirmCheckIn);

        resultCard.add(lblStatusBanner, BorderLayout.NORTH);
        resultCard.add(infoGrid, BorderLayout.CENTER);
        resultCard.add(actionPanel, BorderLayout.SOUTH);

        add(searchPanel, BorderLayout.NORTH);
        add(resultCard, BorderLayout.CENTER);

        // ---- SU KIEN ----
        btnCheck.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleCheckTicket();
            }
        });

        txtTicketCode.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleCheckTicket();
            }
        });

        btnClear.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                resetView();
            }
        });

        btnConfirmCheckIn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleConfirmCheckIn();
            }
        });
    }

    private void handleCheckTicket() {
        String code = txtTicketCode.getText().trim().toUpperCase();
        if (code.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập mã vé!", "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
            return;
        }

        TicketDetail detail = ticketDAO.findByCode(code);
        this.currentTicket = detail;

        // TRUONG HOP 3: Ve khong ton tai
        if (detail == null) {
            clearLabels();
            lblStatusBanner.setText("MÃ VÉ KHÔNG HỢP LỆ / KHÔNG TỒN TẠI!");
            lblStatusBanner.setBackground(new Color(254, 226, 226));
            lblStatusBanner.setForeground(new Color(185, 28, 28));
            btnConfirmCheckIn.setEnabled(false);
            return;
        }

        // Hien thi thong tin ve tim thay
        lblCustomer.setText(detail.customerName);
        lblPhone.setText(detail.customerPhone);
        lblEvent.setText(detail.eventName);
        lblTicketType.setText(detail.ticketName);

        String eventStatus = detail.getEventStatus();
        lblEventStatus.setText(eventStatus);

        // TRUONG HOP 2: Ve da duoc su dung
        if (detail.checkedIn) {
            lblCheckInTime.setText(detail.checkInTime != null ? detail.checkInTime.format(dtf) : "Đã check-in");
            lblStatusBanner.setText("CẢNH BÁO: VÉ NÀY ĐÃ ĐƯỢC SỬ DỤNG TRƯỚC ĐÓ!");
            lblStatusBanner.setBackground(new Color(254, 243, 199));
            lblStatusBanner.setForeground(new Color(180, 83, 9));
            btnConfirmCheckIn.setEnabled(false);
            return;
        }

        lblCheckInTime.setText("Chưa check-in");

        // Kiem tra su kien co dang dien ra (ONGOING) khong
        if (!"ONGOING".equals(eventStatus)) {
            lblStatusBanner.setText("CHƯA THỂ CHECK-IN: SỰ KIỆN ĐANG Ở TRẠNG THÁI " + eventStatus);
            lblStatusBanner.setBackground(new Color(254, 243, 199));
            lblStatusBanner.setForeground(new Color(180, 83, 9));
            btnConfirmCheckIn.setEnabled(false);
            return;
        }

        // TRUONG HOP 1: Ve hop le va su kien dang dien ra
        lblStatusBanner.setText("VÉ HỢP LỆ - SẴN SÀNG CHECK-IN!");
        lblStatusBanner.setBackground(new Color(209, 250, 229));
        lblStatusBanner.setForeground(new Color(4, 120, 87));
        btnConfirmCheckIn.setEnabled(true);
    }

    private void handleConfirmCheckIn() {
        if (currentTicket == null) {
            return;
        }
        if (ticketDAO.checkIn(currentTicket.ticketId)) {
            JOptionPane.showMessageDialog(this,
                    "Check-in thành công cho khách hàng: " + currentTicket.customerName,
                    "Thành công", JOptionPane.INFORMATION_MESSAGE);
            handleCheckTicket(); // Tai lai trang thai moi nhat (da check-in)
        } else {
            JOptionPane.showMessageDialog(this,
                    "Không thể check-in (có thể vé đã được sử dụng)!",
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void resetView() {
        txtTicketCode.setText("");
        currentTicket = null;
        clearLabels();
        lblStatusBanner.setText("Vui lòng nhập mã vé và bấm \"Kiểm tra vé\"");
        lblStatusBanner.setBackground(new Color(241, 245, 249));
        lblStatusBanner.setForeground(new Color(71, 85, 105));
        btnConfirmCheckIn.setEnabled(false);
        txtTicketCode.requestFocus();
    }

    private void clearLabels() {
        lblCustomer.setText("-");
        lblPhone.setText("-");
        lblEvent.setText("-");
        lblTicketType.setText("-");
        lblEventStatus.setText("-");
        lblCheckInTime.setText("-");
    }

    private JLabel createKeyLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lbl.setForeground(new Color(71, 85, 105));
        return lbl;
    }

    private JLabel createValueLabel() {
        JLabel lbl = new JLabel("-");
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lbl.setForeground(new Color(30, 41, 59));
        return lbl;
    }

    private JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        return btn;
    }
}