import NT.LoginFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Lop khoi chay ung dung Quan ly Ban ve Su kien.
 */
public class Main {
    public static void main(String[] args) {
        // Su dung giao dien mac dinh cua he dieu hanh Windows cho dep va quen thuoc
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.out.println("Khong the ap dung giao dien Windows: " + e.getMessage());
        }

        // Khoi tao va hien thi man hinh Dang nhap
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                LoginFrame loginFrame = new LoginFrame();
                loginFrame.setVisible(true);
            }
        });
    }
}