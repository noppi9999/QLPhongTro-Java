package com.qlphongtro;

import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import com.qlphongtro.ui.DangNhapFrame;
import javax.swing.SwingUtilities;

/**
 * Điểm khởi động của chương trình: nạp màu giao diện, bật FlatLaf rồi mở màn hình đăng nhập.
 * @author TV1
 */
public class Main {
    public static void main(String[] args) {
        // Nạp bảng màu trong resources/com/qlphongtro/theme/FlatLightLaf.properties (PHẢI đặt trước setup)
        FlatLaf.registerCustomDefaultsSource("com.qlphongtro.theme");
        FlatLightLaf.setup();
        SwingUtilities.invokeLater(() -> new DangNhapFrame().setVisible(true));
    }
}
