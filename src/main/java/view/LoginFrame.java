package view;

import dao.UserDAO;
import model.User;

import javax.swing.Box;
import javax.swing.BoxLayout;
import java.awt.Component;
import java.awt.Dimension;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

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
        mainPanel.setBackground(new Color(241, 245, 249));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 35, 25, 35));

        // ---- PHAN TIEU DE (NORTH) ----
        JPanel headerPanel = new JPanel(new GridLayout(2, 1, 0, 5));
        headerPanel.setOpaque(false);

        JLabel lblLogo = new JLabel("EVENT TICKETING", SwingConstants.CENTER);
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblLogo.setForeground(new Color(30, 41, 59));

        JLabel lblSubtitle = new JLabel("Đăng nhập để tiếp tục làm việc", SwingConstants.CENTER);
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSubtitle.setForeground(new Color(100, 116, 139));

        headerPanel.add(lblLogo);
        headerPanel.add(lblSubtitle);

        // ---- PHAN FORM NHAP LIEU (CENTER) ----
        JPanel formPanel = new JPanel(new GridLayout(4, 1, 0, 8));
        formPanel.setOpaque(false);

        JLabel lblUsername = new JLabel("Tên đăng nhập:");
        lblUsername.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblUsername.setForeground(new Color(51, 65, 85));

        txtUsername = new JTextField();
        txtUsername.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtUsername.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225)),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));

        JLabel lblPassword = new JLabel("Mật khẩu:");
        lblPassword.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblPassword.setForeground(new Color(51, 65, 85));

        txtPassword = new JPasswordField();
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtPassword.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225)),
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
        lblError.setForeground(new Color(220, 38, 38));

        btnLogin = new JButton("ĐĂNG NHẬP");
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLogin.setBackground(new Color(37, 99, 235));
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

        MainFrame mainFrame = new MainFrame(user);
        mainFrame.setVisible(true);
        dispose(); // Dong cua so LoginFrame
    }
}