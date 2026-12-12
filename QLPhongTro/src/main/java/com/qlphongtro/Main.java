package com.qlphongtro;

import com.formdev.flatlaf.FlatLightLaf;
import com.qlphongtro.ui.DangNhapFrame;
import javax.swing.SwingUtilities;

/**
 * Điểm khởi động của chương trình: bật giao diện FlatLaf rồi mở màn hình đăng nhập.
 * @author TV1
 */
public class Main {
    public static void main(String[] args) {
        FlatLightLaf.setup();
        SwingUtilities.invokeLater(() -> new DangNhapFrame().setVisible(true));
    }
}
