package view;

import dao.UserDAO;
import model.User;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Cua so chinh cua ung dung sau khi dang nhap.
 * Su dung BorderLayout (Header, Sidebar, Content) va CardLayout de chuyen man hinh.
 */
public class MainFrame extends JFrame {

    // Ten cac "the" (card) trong CardLayout
    public static final String CARD_DASHBOARD = "DASHBOARD";
    public static final String CARD_EVENTS = "EVENTS";
    public static final String CARD_TICKET_TYPES = "TICKET_TYPES";
    public static final String CARD_USERS = "USERS";
    public static final String CARD_SELL_TICKET = "SELL_TICKET";
    public static final String CARD_CHECK_IN = "CHECK_IN";
    public static final String CARD_REPORT = "REPORT";

    private User currentUser;
    private UserDAO userDAO;

    private CardLayout cardLayout;
    private JPanel contentPanel;
    private JLabel lblPageTitle;

    // Tham chieu den Dashboard de tu dong lam moi so lieu khi bam vao tab
    private DashboardPanel dashboardPanel;
    private TicketTypePanel ticketTypePanel;
    private SellTicketPanel sellTicketPanel;
    private ReportPanel reportPanel;

    // Mau sac dung chung
    private final Color SIDEBAR_BG = new Color(30, 41, 59);
    private final Color SIDEBAR_BTN = new Color(51, 65, 85);
    private final Color PRIMARY_BLUE = new Color(37, 99, 235);
    private final Color HEADER_BG = Color.WHITE;

    public MainFrame(User user) {
        this.currentUser = user;
        this.userDAO = new UserDAO();
        initUI();
    }

    private void initUI() {
        setTitle("Hệ thống Quản lý Bán vé Sự kiện - " + currentUser.getFullName());
        setSize(1200, 720);
        setMinimumSize(new Dimension(1000, 620));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // ---- 1. KHU VUC NOI DUNG TRUNG TAM (CardLayout) ----
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(new Color(241, 245, 249));

        // Tao cac man hinh dua tren quyen Admin / Staff
        // Tao cac man hinh dua tren quyen Admin / Staff
        // Tao cac man hinh dua tren quyen Admin / Staff
        if (currentUser.isAdmin()) {
            dashboardPanel = new DashboardPanel();
            ticketTypePanel = new TicketTypePanel();
            reportPanel = new ReportPanel();

            contentPanel.add(dashboardPanel, CARD_DASHBOARD);
            contentPanel.add(new EventPanel(), CARD_EVENTS);
            contentPanel.add(ticketTypePanel, CARD_TICKET_TYPES);
            contentPanel.add(new UserPanel(currentUser), CARD_USERS);
            contentPanel.add(reportPanel, CARD_REPORT);
        }

        // Ca Admin va Staff deu duoc truy cap Ban ve & Check-in
        sellTicketPanel = new SellTicketPanel(currentUser);
        contentPanel.add(sellTicketPanel, CARD_SELL_TICKET);
        contentPanel.add(new CheckInPanel(), CARD_CHECK_IN);

        // ---- 2. SIDEBAR BEN TRAI ----
        JPanel sidebarPanel = buildSidebar();

        // ---- 3. HEADER PHIA TREN ----
        JPanel headerPanel = buildHeader();

        // Gop Header va Content vao ben phai
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.add(headerPanel, BorderLayout.NORTH);
        rightPanel.add(contentPanel, BorderLayout.CENTER);

        add(sidebarPanel, BorderLayout.WEST);
        add(rightPanel, BorderLayout.CENTER);

        // Man hinh mac dinh khi moi dang nhap
        if (currentUser.isAdmin()) {
            showCard(CARD_DASHBOARD, "Tổng quan hệ thống (Dashboard)");
        } else {
            showCard(CARD_SELL_TICKET, "Bán vé tại quầy");
        }
    }

    /**
     * Xay dung thanh dieu huong ben trai (Sidebar), tu dong doi nut theo vai tro.
     */
    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(235, 0));
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 12, 20, 12));

        // Ten phan mem
        JLabel lblBrand = new JLabel("EVENT TICKETING");
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblBrand.setForeground(Color.WHITE);
        lblBrand.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblRoleBadge = new JLabel("Vai trò: " + currentUser.getRole());
        lblRoleBadge.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblRoleBadge.setForeground(new Color(148, 163, 184));
        lblRoleBadge.setAlignmentX(Component.CENTER_ALIGNMENT);

        sidebar.add(lblBrand);
        sidebar.add(Box.createRigidArea(new Dimension(0, 4)));
        sidebar.add(lblRoleBadge);
        sidebar.add(Box.createRigidArea(new Dimension(0, 25)));

        // Cac nut danh rieng cho ADMIN
        if (currentUser.isAdmin()) {
            addMenuButton(sidebar, "Dashboard", CARD_DASHBOARD, "Tổng quan hệ thống (Dashboard)");
            addMenuButton(sidebar, "Quản lý sự kiện", CARD_EVENTS, "Quản lý sự kiện");
            addMenuButton(sidebar, "Quản lý hạng vé", CARD_TICKET_TYPES, "Quản lý hạng vé");
            addMenuButton(sidebar, "Quản lý nhân viên", CARD_USERS, "Quản lý tài khoản nhân viên");
        }

        // Cac nut chung cho ca ADMIN va STAFF
        addMenuButton(sidebar, "Bán vé tại quầy", CARD_SELL_TICKET, "Bán vé tại quầy");
        addMenuButton(sidebar, "Check-in vé", CARD_CHECK_IN, "Check-in vé tại cổng");

        // Bao cao chi danh cho ADMIN
        if (currentUser.isAdmin()) {
            addMenuButton(sidebar, "Báo cáo doanh thu", CARD_REPORT, "Thống kê & Báo cáo doanh thu");
        }

        // Day khoang trong xuong duoi cung
        sidebar.add(Box.createVerticalGlue());

        JLabel lblFooter = new JLabel("JDK 17 • Java Swing • SQL");
        lblFooter.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblFooter.setForeground(new Color(100, 116, 139));
        lblFooter.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(lblFooter);

        return sidebar;
    }

    /**
     * Tao mot nut menu dong bo va gan su kien chuyen man hinh.
     */
    private void addMenuButton(JPanel sidebar, String text, final String cardName, final String pageTitle) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(SIDEBAR_BTN);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);

        btn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showCard(cardName, pageTitle);
            }
        });

        sidebar.add(btn);
        sidebar.add(Box.createRigidArea(new Dimension(0, 8)));
    }

    /**
     * Xay dung thanh tieu de phia tren (Header).
     */
    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setPreferredSize(new Dimension(0, 58));
        header.setBackground(HEADER_BG);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(226, 232, 240)),
                BorderFactory.createEmptyBorder(0, 20, 0, 20)
        ));

        lblPageTitle = new JLabel("Tổng quan hệ thống");
        lblPageTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblPageTitle.setForeground(new Color(30, 41, 59));

        // Cum thong tin nguoi dung + nut Doi mat khau + nut Dang xuat ben phai
        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 13));
        rightActions.setOpaque(false);

        JLabel lblUserInfo = new JLabel("Xin chào, " + currentUser.getFullName() + "  |");
        lblUserInfo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblUserInfo.setForeground(new Color(71, 85, 105));

        JButton btnChangePass = new JButton("Đổi mật khẩu");
        btnChangePass.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnChangePass.setFocusPainted(false);
        btnChangePass.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnChangePass.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleChangePassword();
            }
        });

        JButton btnLogout = new JButton("Đăng xuất");
        btnLogout.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnLogout.setBackground(new Color(220, 38, 38));
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setFocusPainted(false);
        btnLogout.setBorderPainted(false);
        btnLogout.setOpaque(true);
        btnLogout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogout.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleLogout();
            }
        });

        rightActions.add(lblUserInfo);
        rightActions.add(btnChangePass);
        rightActions.add(btnLogout);

        header.add(lblPageTitle, BorderLayout.WEST);
        header.add(rightActions, BorderLayout.EAST);

        return header;
    }

    /**
     * Chuyen doi man hinh trong CardLayout va cap nhat tieu de Header.
     */
    private void showCard(String cardName, String pageTitle) {
        lblPageTitle.setText(pageTitle);
        cardLayout.show(contentPanel, cardName);

        if (CARD_DASHBOARD.equals(cardName) && dashboardPanel != null) {
            dashboardPanel.loadData();
        } else if (CARD_TICKET_TYPES.equals(cardName) && ticketTypePanel != null) {
            ticketTypePanel.loadEvents();
        } else if (CARD_SELL_TICKET.equals(cardName) && sellTicketPanel != null) {
            sellTicketPanel.loadUpcomingEvents();
        } else if (CARD_REPORT.equals(cardName) && reportPanel != null) {
            reportPanel.loadData();
        }
    }

    /**
     * Xu ly doi mat khau cho tai khoan dang dang nhap.
     */
    private void handleChangePassword() {
        JPasswordField pfOld = new JPasswordField();
        JPasswordField pfNew = new JPasswordField();
        JPasswordField pfConfirm = new JPasswordField();

        JPanel panel = new JPanel(new GridLayout(3, 2, 8, 8));
        panel.add(new JLabel("Mật khẩu hiện tại:"));
        panel.add(pfOld);
        panel.add(new JLabel("Mật khẩu mới:"));
        panel.add(pfNew);
        panel.add(new JLabel("Nhập lại mật khẩu mới:"));
        panel.add(pfConfirm);

        int result = JOptionPane.showConfirmDialog(
                this, panel, "Đổi mật khẩu", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {
            String oldPass = new String(pfOld.getPassword());
            String newPass = new String(pfNew.getPassword());
            String confirmPass = new String(pfConfirm.getPassword());

            if (oldPass.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin!", "Lỗi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!newPass.equals(confirmPass)) {
                JOptionPane.showMessageDialog(this, "Mật khẩu mới không khớp!", "Lỗi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (newPass.length() < 4) {
                JOptionPane.showMessageDialog(this, "Mật khẩu mới phải từ 4 ký tự trở lên!", "Lỗi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            // Kiem tra mat khau cu co dung khong
            if (userDAO.login(currentUser.getUsername(), oldPass) == null) {
                JOptionPane.showMessageDialog(this, "Mật khẩu hiện tại không đúng!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (userDAO.changePassword(currentUser.getUserId(), newPass)) {
                JOptionPane.showMessageDialog(this, "Đổi mật khẩu thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Không thể đổi mật khẩu!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Xu ly dang xuat va quay ve man hinh LoginFrame.
     */
    private void handleLogout() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc chắn muốn đăng xuất?",
                "Xác nhận đăng xuất",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
            dispose();
        }
    }
}