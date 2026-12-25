package view;

import dao.EventDAO;
import dao.TicketTypeDAO;
import model.Event;
import model.TicketType;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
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
import java.util.ArrayList;

/**
 * Man hinh Quan ly Hang ve theo tung Su kien (Admin).
 */
public class TicketTypePanel extends JPanel {

    private EventDAO eventDAO;
    private TicketTypeDAO ticketTypeDAO;
    private ArrayList<TicketType> currentList;
    private int selectedTicketTypeId = -1;
    private int selectedSoldQuantity = 0;

    private JComboBox<Event> cboEvent;
    private JTable table;
    private DefaultTableModel tableModel;

    private JTextField txtTicketName;
    private JTextField txtPrice;
    private JTextField txtTotalQuantity;
    private JTextField txtMaxPerOrder;

    public TicketTypePanel() {
        this.eventDAO = new EventDAO();
        this.ticketTypeDAO = new TicketTypeDAO();
        this.currentList = new ArrayList<>();
        initUI();
        loadEvents();
    }

    private void initUI() {
        setLayout(new BorderLayout(0, 15));
        setBackground(new Color(241, 245, 249));
        setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        // ---- 1. CHON SU KIEN (NORTH) ----
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));

        JLabel lblEvent = new JLabel("Chọn sự kiện:");
        lblEvent.setFont(new Font("Segoe UI", Font.BOLD, 13));

        cboEvent = new JComboBox<>();
        cboEvent.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cboEvent.setPreferredSize(new Dimension(380, 34));

        JButton btnReload = createButton("Tải lại danh sách", new Color(100, 116, 139));

        topBar.add(lblEvent);
        topBar.add(cboEvent);
        topBar.add(btnReload);

        // ---- 2. BANG DANH SACH HANG VE (CENTER) ----
        String[] columns = {"ID", "Tên hạng vé", "Giá vé (VND)", "Tổng phát hành", "Đã bán", "Còn lại", "Tối đa/đơn"};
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

        txtTicketName = createInputField();
        txtPrice = createInputField();
        txtTotalQuantity = createInputField();
        txtMaxPerOrder = createInputField();

        fieldsPanel.add(createLabel("Tên hạng vé (VD: VIP):"));
        fieldsPanel.add(txtTicketName);
        fieldsPanel.add(createLabel("Giá vé (VND):"));
        fieldsPanel.add(txtPrice);

        fieldsPanel.add(createLabel("Tổng số lượng phát hành:"));
        fieldsPanel.add(txtTotalQuantity);
        fieldsPanel.add(createLabel("Giới hạn mua tối đa/đơn:"));
        fieldsPanel.add(txtMaxPerOrder);

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonsPanel.setOpaque(false);

        JButton btnAdd = createButton("Thêm hạng vé", new Color(16, 185, 129));
        JButton btnUpdate = createButton("Cập nhật", new Color(245, 158, 11));
        JButton btnDelete = createButton("Xóa hạng vé", new Color(220, 38, 38));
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

        // ---- SU KIEN ----
        cboEvent.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearForm();
                loadTicketTypes();
            }
        });

        btnReload.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadEvents();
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

        table.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    int row = table.getSelectedRow();
                    if (row >= 0 && row < currentList.size()) {
                        TicketType tt = currentList.get(row);
                        selectedTicketTypeId = tt.getTicketTypeId();
                        selectedSoldQuantity = tt.getSoldQuantity();
                        txtTicketName.setText(tt.getTicketName());
                        txtPrice.setText(String.format("%.0f", tt.getPrice()));
                        txtTotalQuantity.setText(String.valueOf(tt.getTotalQuantity()));
                        txtMaxPerOrder.setText(String.valueOf(tt.getMaxPerOrder()));
                    }
                }
            }
        });
    }

    /**
     * Tai lai danh sach su kien vao JComboBox.
     */
    public void loadEvents() {
        cboEvent.removeAllItems();
        ArrayList<Event> events = eventDAO.getAll();
        for (int i = 0; i < events.size(); i++) {
            cboEvent.addItem(events.get(i));
        }
        loadTicketTypes();
    }

    /**
     * Tai danh sach hang ve cua su kien dang duoc chon.
     */
    private void loadTicketTypes() {
        tableModel.setRowCount(0);
        currentList.clear();

        Event selectedEvent = (Event) cboEvent.getSelectedItem();
        if (selectedEvent == null) {
            return;
        }

        currentList = ticketTypeDAO.getByEventId(selectedEvent.getEventId());
        for (int i = 0; i < currentList.size(); i++) {
            TicketType tt = currentList.get(i);
            Object[] row = new Object[7];
            row[0] = tt.getTicketTypeId();
            row[1] = tt.getTicketName();
            row[2] = String.format("%,.0f", tt.getPrice());
            row[3] = tt.getTotalQuantity();
            row[4] = tt.getSoldQuantity();
            row[5] = tt.getRemainingQuantity();
            row[6] = tt.getMaxPerOrder();
            tableModel.addRow(row);
        }
    }

    private TicketType readForm(Event selectedEvent) {
        String name = txtTicketName.getText().trim();
        String priceText = txtPrice.getText().trim();
        String totalText = txtTotalQuantity.getText().trim();
        String maxText = txtMaxPerOrder.getText().trim();

        if (name.isEmpty() || priceText.isEmpty() || totalText.isEmpty() || maxText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin hạng vé!", "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        double price;
        int totalQty;
        int maxPerOrder;
        try {
            price = Double.parseDouble(priceText);
            totalQty = Integer.parseInt(totalText);
            maxPerOrder = Integer.parseInt(maxText);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Giá vé và số lượng phải là số hợp lệ!", "Lỗi định dạng", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        if (price < 0) {
            JOptionPane.showMessageDialog(this, "Giá vé không được âm!", "Lỗi", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        if (totalQty <= 0 || maxPerOrder <= 0) {
            JOptionPane.showMessageDialog(this, "Số lượng phát hành và giới hạn mua phải lớn hơn 0!", "Lỗi", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        return new TicketType(selectedTicketTypeId, selectedEvent.getEventId(), name, price,
                totalQty, selectedSoldQuantity, maxPerOrder);
    }

    private void handleAdd() {
        Event selectedEvent = (Event) cboEvent.getSelectedItem();
        if (selectedEvent == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một sự kiện trước!", "Chưa chọn", JOptionPane.WARNING_MESSAGE);
            return;
        }
        TicketType tt = readForm(selectedEvent);
        if (tt == null) {
            return;
        }
        if (ticketTypeDAO.insert(tt)) {
            JOptionPane.showMessageDialog(this, "Thêm hạng vé thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            loadTicketTypes();
        } else {
            JOptionPane.showMessageDialog(this, "Không thể thêm hạng vé!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleUpdate() {
        if (selectedTicketTypeId == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một hạng vé trên bảng để sửa!", "Chưa chọn", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Event selectedEvent = (Event) cboEvent.getSelectedItem();
        if (selectedEvent == null) {
            return;
        }
        TicketType tt = readForm(selectedEvent);
        if (tt == null) {
            return;
        }
        if (tt.getTotalQuantity() < selectedSoldQuantity) {
            JOptionPane.showMessageDialog(this,
                    "Tổng số lượng phát hành không được nhỏ hơn số vé đã bán (" + selectedSoldQuantity + ")!",
                    "Lỗi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (ticketTypeDAO.update(tt)) {
            JOptionPane.showMessageDialog(this, "Cập nhật hạng vé thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
            loadTicketTypes();
        } else {
            JOptionPane.showMessageDialog(this, "Cập nhật hạng vé thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleDelete() {
        if (selectedTicketTypeId == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một hạng vé trên bảng để xóa!", "Chưa chọn", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (ticketTypeDAO.hasOrders(selectedTicketTypeId)) {
            JOptionPane.showMessageDialog(this,
                    "Hạng vé này đã phát sinh đơn hàng, không thể xóa!",
                    "Không thể xóa", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc chắn muốn xóa hạng vé này?",
                "Xác nhận xóa", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (ticketTypeDAO.delete(selectedTicketTypeId)) {
                JOptionPane.showMessageDialog(this, "Đã xóa hạng vé!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                loadTicketTypes();
            } else {
                JOptionPane.showMessageDialog(this, "Xóa hạng vé thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void clearForm() {
        selectedTicketTypeId = -1;
        selectedSoldQuantity = 0;
        txtTicketName.setText("");
        txtPrice.setText("");
        txtTotalQuantity.setText("");
        txtMaxPerOrder.setText("");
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