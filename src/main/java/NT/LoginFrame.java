package NT;

import dao.UserDAO;
import model.User;
import NT.MainFrame_NT;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import util.Theme;

/**
 * Man hinh Dang nhap he thong.
 */
public class LoginFrame extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JLabel lblError;

    private UserDAO userDAO;

    public LoginFrame() {
        this.userDAO = new UserDAO();
        initUI();
    }

    /**
     * Khoi tao cac thanh phan giao dien.
     */
    private void initUI() {
        setTitle("Đăng nhập - Hệ thống Quản lý Bán vé Sự kiện");
        setSize(460, 420);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Can giua man hinh
        setResizable(false);

        // Panel nen chinh
        JPanel mainPanel = new JPanel(new BorderLayout(0, 15));
        mainPanel.setBackground(Theme.BG_MAIN);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 35, 25, 35));

        // ---- PHAN TIEU DE (NORTH) ----
        JPanel headerPanel = new JPanel(new GridLayout(2, 1, 0, 5));
        headerPanel.setOpaque(false);

        JLabel lblLogo = new JLabel("EVENT TICKETING", SwingConstants.CENTER);
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblLogo.setForeground(Theme.SIDEBAR_BG);

        JLabel lblSubtitle = new JLabel("Đăng nhập để tiếp tục làm việc", SwingConstants.CENTER);
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSubtitle.setForeground(Theme.NEUTRAL);

        headerPanel.add(lblLogo);
        headerPanel.add(lblSubtitle);

        // ---- PHAN FORM NHAP LIEU (CENTER) ----
        JPanel formPanel = new JPanel(new GridLayout(4, 1, 0, 8));
        formPanel.setOpaque(false);

        JLabel lblUsername = new JLabel("Tên đăng nhập:");
        lblUsername.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblUsername.setForeground(Theme.SIDEBAR_BTN);

        txtUsername = new JTextField();
        txtUsername.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtUsername.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));

        JLabel lblPassword = new JLabel("Mật khẩu:");
        lblPassword.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblPassword.setForeground(Theme.SIDEBAR_BTN);

        txtPassword = new JPasswordField();
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtPassword.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));

        formPanel.add(lblUsername);
        formPanel.add(txtUsername);
        formPanel.add(lblPassword);
        formPanel.add(txtPassword);

        // ---- PHAN NUT BAM & THONG BAO LOI (SOUTH) ----
        JPanel bottomPanel = new JPanel(new BorderLayout(0, 8));
        bottomPanel.setOpaque(false);

        lblError = new JLabel(" ", SwingConstants.CENTER);
        lblError.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblError.setForeground(Theme.DANGER);

        btnLogin = new JButton("ĐĂNG NHẬP");
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLogin.setBackground(Theme.PRIMARY);
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false);
        btnLogin.setBorderPainted(false);
        btnLogin.setOpaque(true);
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogin.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        bottomPanel.add(lblError, BorderLayout.NORTH);
        bottomPanel.add(btnLogin, BorderLayout.CENTER);

        // Gan cac phan vao mainPanel
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);

        // Xu ly khi bam nut Dang nhap
        btnLogin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleLogin();
            }
        });

        // Cho phep nhan phim Enter khi dang o o Mat khau de dang nhap nhanh
        txtPassword.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleLogin();
            }
        });

        // Cho phep nhan Enter o o Username cung tu dong dang nhap
        txtUsername.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                txtPassword.requestFocus();
            }
        });
    }

    /**
     * Kiem tra du lieu nhap va goi UserDAO de xac thuc.
     */
    private void handleLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        // Kiem tra rong
        if (username.isEmpty() || password.isEmpty()) {
            lblError.setText("Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu!");
            return;
        }

        // Goi DAO kiem tra trong SQL Server
        User user = userDAO.login(username, password);

        if (user == null) {
            lblError.setText("Sai tên đăng nhập, mật khẩu hoặc tài khoản đã bị khóa!");
            txtPassword.setText("");
            txtPassword.requestFocus();
            return;
        }

        // Dang nhap thanh cong -> Mo MainFrame va dong man hinh Login
        JOptionPane.showMessageDialog(
                this,
                "Xin chào " + user.getFullName() + " (" + user.getRole() + ")!",
                "Đăng nhập thành công",
                JOptionPane.INFORMATION_MESSAGE
        );

        MainFrame_NT mainFrame = new MainFrame_NT(user);
        mainFrame.setVisible(true);
        dispose(); // Dong cua so LoginFrame
    }
}