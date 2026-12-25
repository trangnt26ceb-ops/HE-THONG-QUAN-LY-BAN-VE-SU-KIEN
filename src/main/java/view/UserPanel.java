package view;

import dao.UserDAO;
import model.User;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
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
 * Man hinh Quan ly Tai khoan Nhan vien (Admin).
 */
public class UserPanel extends JPanel {

    private User currentUser;
    private UserDAO userDAO;
    private ArrayList<User> currentList;
    private int selectedUserId = -1;
    private boolean selectedUserActive = true;

    private JTextField txtSearch;
    private JTable table;
    private DefaultTableModel tableModel;

    private JTextField txtFullName;
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JComboBox<String> cboRole;

    public UserPanel(User currentUser) {
        this.currentUser = currentUser;
        this.userDAO = new UserDAO();
        this.currentList = new ArrayList<>();
        initUI();
        loadTable(userDAO.getAll());
    }

    private void initUI() {
        setLayout(new BorderLayout(0, 15));
        setBackground(new Color(241, 245, 249));
        setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        // ---- 1. THANH TIM KIEM (NORTH) ----
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));

        JLabel lblSearch = new JLabel("Tìm kiếm (họ tên / username):");
        lblSearch.setFont(new Font("Segoe UI", Font.BOLD, 13));

        txtSearch = new JTextField(22);
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtSearch.setPreferredSize(new Dimension(220, 32));

        JButton btnSearch = createButton("Tìm kiếm", new Color(37, 99, 235));
        JButton btnResetSearch = createButton("Tất cả", new Color(100, 116, 139));

        topBar.add(lblSearch);
        topBar.add(txtSearch);
        topBar.add(btnSearch);
        topBar.add(btnResetSearch);

        // ---- 2. BANG DANH SACH TAI KHOAN (CENTER) ----
        String[] columns = {"ID", "Họ và tên", "Tên đăng nhập", "Vai trò", "Trạng thái"};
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
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));

        // ---- 3. FORM NHAP LIEU & NUT BAM (SOUTH) ----
        JPanel formContainer = new JPanel(new BorderLayout(0, 12));
        formContainer.setBackground(Color.WHITE);
        formContainer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                BorderFactory.createEmptyBorder(14, 18, 14, 18)
        ));

        JPanel fieldsPanel = new JPanel(new GridLayout(2, 4, 12, 10));
        fieldsPanel.setOpaque(false);

        txtFullName = createInputField();
        txtUsername = createInputField();
        txtPassword = new JPasswordField();
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtPassword.setPreferredSize(new Dimension(0, 32));
        txtPassword.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225)),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));

        cboRole = new JComboBox<>(new String[]{"STAFF", "ADMIN"});
        cboRole.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        fieldsPanel.add(createLabel("Họ và tên (*):"));
        fieldsPanel.add(txtFullName);
        fieldsPanel.add(createLabel("Tên đăng nhập (*):"));
        fieldsPanel.add(txtUsername);

        fieldsPanel.add(createLabel("Mật khẩu (khi thêm mới):"));
        fieldsPanel.add(txtPassword);
        fieldsPanel.add(createLabel("Vai trò:"));
        fieldsPanel.add(cboRole);

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonsPanel.setOpaque(false);

        JButton btnAdd = createButton("Thêm nhân viên", new Color(16, 185, 129));
        JButton btnUpdate = createButton("Cập nhật", new Color(245, 158, 11));
        JButton btnToggleLock = createButton("Khóa / Mở khóa", new Color(220, 38, 38));
        JButton btnClear = createButton("Làm mới form", new Color(100, 116, 139));

        buttonsPanel.add(btnAdd);
        buttonsPanel.add(btnUpdate);
        buttonsPanel.add(btnToggleLock);
        buttonsPanel.add(btnClear);

        formContainer.add(fieldsPanel, BorderLayout.CENTER);
        formContainer.add(buttonsPanel, BorderLayout.SOUTH);

        add(topBar, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(formContainer, BorderLayout.SOUTH);

        // ---- SU KIEN ----
        btnSearch.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadTable(userDAO.search(txtSearch.getText().trim()));
            }
        });

        btnResetSearch.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                txtSearch.setText("");
                loadTable(userDAO.getAll());
            }
        });

        btnAdd.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleAdd();
            }
        });

        btnUpdate.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleUpdate();
            }
        });

        btnToggleLock.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleToggleLock();
            }
        });

        btnClear.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearForm();
            }
        });

        table.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    int row = table.getSelectedRow();
                    if (row >= 0 && row < currentList.size()) {
                        User u = currentList.get(row);
                        selectedUserId = u.getUserId();
                        selectedUserActive = u.isActive();
                        txtFullName.setText(u.getFullName());
                        txtUsername.setText(u.getUsername());
                        txtUsername.setEnabled(false); // Khong cho doi username khi sua
                        txtPassword.setText("");
                        cboRole.setSelectedItem(u.getRole());
                    }
                }
            }
        });
    }

    public void loadTable(ArrayList<User> list) {
        this.currentList = list;
        tableModel.setRowCount(0);
        for (int i = 0; i < list.size(); i++) {
            User u = list.get(i);
            Object[] row = new Object[5];
            row[0] = u.getUserId();
            row[1] = u.getFullName();
            row[2] = u.getUsername();
            row[3] = u.getRole();
            row[4] = u.isActive() ? "Đang hoạt động" : "Đã khóa";
            tableModel.addRow(row);
        }
    }

    private void handleAdd() {
        String fullName = txtFullName.getText().trim();
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        String role = (String) cboRole.getSelectedItem();

        if (fullName.isEmpty() || username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập họ tên, tên đăng nhập và mật khẩu!", "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (password.length() < 4) {
            JOptionPane.showMessageDialog(this, "Mật khẩu phải từ 4 ký tự trở lên!", "Lỗi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (userDAO.isUsernameExists(username)) {
            JOptionPane.showMessageDialog(this, "Tên đăng nhập đã tồn tại, vui lòng chọn tên khác!", "Trùng username", JOptionPane.WARNING_MESSAGE);
            return;
        }

        User newUser = new User(0, fullName, username, "", role, true);
        if (userDAO.insert(newUser, password)) {
            JOptionPane.showMessageDialog(this, "Thêm tài khoản thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            loadTable(userDAO.getAll());
        } else {
            JOptionPane.showMessageDialog(this, "Không thể thêm tài khoản!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleUpdate() {
        if (selectedUserId == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một tài khoản trên bảng để cập nhật!", "Chưa chọn", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String fullName = txtFullName.getText().trim();
        String role = (String) cboRole.getSelectedItem();

        if (fullName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Họ và tên không được để trống!", "Lỗi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        User updated = new User(selectedUserId, fullName, txtUsername.getText().trim(), "", role, selectedUserActive);
        if (userDAO.update(updated)) {
            JOptionPane.showMessageDialog(this, "Cập nhật tài khoản thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            loadTable(userDAO.getAll());
        } else {
            JOptionPane.showMessageDialog(this, "Không thể cập nhật tài khoản!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleToggleLock() {
        if (selectedUserId == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một tài khoản trên bảng!", "Chưa chọn", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (currentUser != null && selectedUserId == currentUser.getUserId()) {
            JOptionPane.showMessageDialog(this, "Bạn không thể tự khóa chính tài khoản đang đăng nhập!", "Không hợp lệ", JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean newStatus = !selectedUserActive;
        String actionText = newStatus ? "mở khóa" : "khóa";
        int confirm = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc chắn muốn " + actionText + " tài khoản này?",
                "Xác nhận", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            if (userDAO.setActiveStatus(selectedUserId, newStatus)) {
                JOptionPane.showMessageDialog(this, "Đã " + actionText + " tài khoản!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                loadTable(userDAO.getAll());
            } else {
                JOptionPane.showMessageDialog(this, "Thao tác thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void clearForm() {
        selectedUserId = -1;
        selectedUserActive = true;
        txtFullName.setText("");
        txtUsername.setText("");
        txtUsername.setEnabled(true);
        txtPassword.setText("");
        cboRole.setSelectedIndex(0);
        table.clearSelection();
    }

    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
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
        btn.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        return btn;
    }
}