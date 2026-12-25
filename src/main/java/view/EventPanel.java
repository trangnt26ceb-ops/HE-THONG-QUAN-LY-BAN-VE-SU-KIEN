package view;

import dao.EventDAO;
import model.Event;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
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
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;

/**
 * Man hinh Quan ly Su kien danh cho Admin.
 */
public class EventPanel extends JPanel {

    private EventDAO eventDAO;
    private ArrayList<Event> currentList;
    private int selectedEventId = -1;

    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // Thanh tim kiem
    private JTextField txtSearch;

    // Bang du lieu
    private JTable table;
    private DefaultTableModel tableModel;

    // Form nhap thong tin su kien
    private JTextField txtName;
    private JTextField txtLocation;
    private JTextField txtDescription;
    private JTextField txtStartTime;
    private JTextField txtEndTime;

    public EventPanel() {
        this.eventDAO = new EventDAO();
        this.currentList = new ArrayList<>();
        initUI();
        loadTable(eventDAO.getAll());
    }

    private void initUI() {
        setLayout(new BorderLayout(0, 15));
        setBackground(new Color(241, 245, 249));
        setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        // ---- 1. THANH TIM KIEM (NORTH) ----
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));

        JLabel lblSearch = new JLabel("Tìm kiếm (tên / địa điểm):");
        lblSearch.setFont(new Font("Segoe UI", Font.BOLD, 13));

        txtSearch = new JTextField(24);
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtSearch.setPreferredSize(new Dimension(240, 32));

        JButton btnSearch = createButton("Tìm kiếm", new Color(37, 99, 235));
        JButton btnResetSearch = createButton("Tất cả", new Color(100, 116, 139));

        topBar.add(lblSearch);
        topBar.add(txtSearch);
        topBar.add(btnSearch);
        topBar.add(btnResetSearch);

        // ---- 2. BANG DANH SACH SU KIEN (CENTER) ----
        String[] columns = {"ID", "Tên sự kiện", "Địa điểm", "Bắt đầu", "Kết thúc", "Trạng thái"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Khong cho sua truc tiep tren bang
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(28);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Dieu chinh do rong cot cho gon gang
        table.getColumnModel().getColumn(0).setPreferredWidth(45);
        table.getColumnModel().getColumn(1).setPreferredWidth(230);
        table.getColumnModel().getColumn(2).setPreferredWidth(200);
        table.getColumnModel().getColumn(3).setPreferredWidth(125);
        table.getColumnModel().getColumn(4).setPreferredWidth(125);
        table.getColumnModel().getColumn(5).setPreferredWidth(95);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));

        // ---- 3. FORM NHAP LIEU & CAC NUT CHUC NANG (SOUTH) ----
        JPanel formContainer = new JPanel(new BorderLayout(0, 12));
        formContainer.setBackground(Color.WHITE);
        formContainer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                BorderFactory.createEmptyBorder(14, 18, 14, 18)
        ));

        JPanel fieldsPanel = new JPanel(new GridLayout(3, 4, 12, 10));
        fieldsPanel.setOpaque(false);

        txtName = createInputField();
        txtLocation = createInputField();
        txtDescription = createInputField();
        txtStartTime = createInputField();
        txtEndTime = createInputField();

        fieldsPanel.add(createLabel("Tên sự kiện (*):"));
        fieldsPanel.add(txtName);
        fieldsPanel.add(createLabel("Địa điểm (*):"));
        fieldsPanel.add(txtLocation);

        fieldsPanel.add(createLabel("Bắt đầu (dd/MM/yyyy HH:mm):"));
        fieldsPanel.add(txtStartTime);
        fieldsPanel.add(createLabel("Kết thúc (dd/MM/yyyy HH:mm):"));
        fieldsPanel.add(txtEndTime);

        fieldsPanel.add(createLabel("Mô tả:"));
        fieldsPanel.add(txtDescription);
        fieldsPanel.add(new JLabel(""));
        fieldsPanel.add(new JLabel(""));

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonsPanel.setOpaque(false);

        JButton btnAdd = createButton("Thêm sự kiện", new Color(16, 185, 129));
        JButton btnUpdate = createButton("Cập nhật", new Color(245, 158, 11));
        JButton btnDelete = createButton("Xóa sự kiện", new Color(220, 38, 38));
        JButton btnClear = createButton("Làm mới form", new Color(100, 116, 139));

        buttonsPanel.add(btnAdd);
        buttonsPanel.add(btnUpdate);
        buttonsPanel.add(btnDelete);
        buttonsPanel.add(btnClear);

        formContainer.add(fieldsPanel, BorderLayout.CENTER);
        formContainer.add(buttonsPanel, BorderLayout.SOUTH);

        add(topBar, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(formContainer, BorderLayout.SOUTH);

        // ---- SU KIEN (ACTION LISTENERS) ----
        btnSearch.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String keyword = txtSearch.getText().trim();
                loadTable(eventDAO.search(keyword));
            }
        });

        btnResetSearch.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                txtSearch.setText("");
                loadTable(eventDAO.getAll());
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

        btnDelete.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleDelete();
            }
        });

        btnClear.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearForm();
            }
        });

        // Khi nguoi dung click vao 1 dong tren bang -> do du lieu xuong form
        table.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    int row = table.getSelectedRow();
                    if (row >= 0 && row < currentList.size()) {
                        Event ev = currentList.get(row);
                        selectedEventId = ev.getEventId();
                        txtName.setText(ev.getEventName());
                        txtLocation.setText(ev.getLocation());
                        txtDescription.setText(ev.getDescription() != null ? ev.getDescription() : "");
                        txtStartTime.setText(ev.getStartTime().format(formatter));
                        txtEndTime.setText(ev.getEndTime().format(formatter));
                    }
                }
            }
        });
    }

    /**
     * Nap danh sach su kien len JTable.
     */
    public void loadTable(ArrayList<Event> list) {
        this.currentList = list;
        tableModel.setRowCount(0);
        for (int i = 0; i < list.size(); i++) {
            Event ev = list.get(i);
            Object[] row = new Object[6];
            row[0] = ev.getEventId();
            row[1] = ev.getEventName();
            row[2] = ev.getLocation();
            row[3] = ev.getStartTime().format(formatter);
            row[4] = ev.getEndTime().format(formatter);
            row[5] = ev.getStatus();
            tableModel.addRow(row);
        }
    }

    /**
     * Doc va kiem tra du lieu tu form, tra ve doi tuong Event neu hop le, nguoc lai tra ve null.
     */
    private Event readEventFromForm() {
        String name = txtName.getText().trim();
        String location = txtLocation.getText().trim();
        String description = txtDescription.getText().trim();
        String startText = txtStartTime.getText().trim();
        String endText = txtEndTime.getText().trim();

        if (name.isEmpty() || location.isEmpty() || startText.isEmpty() || endText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ các trường bắt buộc!", "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        LocalDateTime startTime;
        LocalDateTime endTime;
        try {
            startTime = LocalDateTime.parse(startText, formatter);
            endTime = LocalDateTime.parse(endText, formatter);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this,
                    "Sai định dạng ngày giờ! Vui lòng nhập theo mẫu: dd/MM/yyyy HH:mm\nVí dụ: 25/05/2027 19:00",
                    "Lỗi định dạng", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        if (!endTime.isAfter(startTime)) {
            JOptionPane.showMessageDialog(this, "Thời gian kết thúc phải sau thời gian bắt đầu!", "Lỗi thời gian", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        return new Event(selectedEventId, name, description, location, startTime, endTime);
    }

    private void handleAdd() {
        Event ev = readEventFromForm();
        if (ev == null) {
            return;
        }
        if (eventDAO.insert(ev)) {
            JOptionPane.showMessageDialog(this, "Thêm sự kiện thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            loadTable(eventDAO.getAll());
        } else {
            JOptionPane.showMessageDialog(this, "Không thể thêm sự kiện!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleUpdate() {
        if (selectedEventId == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một sự kiện trên bảng để cập nhật!", "Chưa chọn", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Event ev = readEventFromForm();
        if (ev == null) {
            return;
        }
        if (eventDAO.update(ev)) {
            JOptionPane.showMessageDialog(this, "Cập nhật sự kiện thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            loadTable(eventDAO.getAll());
        } else {
            JOptionPane.showMessageDialog(this, "Không thể cập nhật sự kiện!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleDelete() {
        if (selectedEventId == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một sự kiện trên bảng để xóa!", "Chưa chọn", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (eventDAO.hasOrders(selectedEventId)) {
            JOptionPane.showMessageDialog(this,
                    "Sự kiện này đã có đơn hàng bán ra, không thể xóa để bảo toàn lịch sử doanh thu!",
                    "Không thể xóa", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc chắn muốn xóa sự kiện này (và toàn bộ hạng vé của nó)?",
                "Xác nhận xóa", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            if (eventDAO.delete(selectedEventId)) {
                JOptionPane.showMessageDialog(this, "Đã xóa sự kiện!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                loadTable(eventDAO.getAll());
            } else {
                JOptionPane.showMessageDialog(this, "Xóa sự kiện thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void clearForm() {
        selectedEventId = -1;
        txtName.setText("");
        txtLocation.setText("");
        txtDescription.setText("");
        txtStartTime.setText("");
        txtEndTime.setText("");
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