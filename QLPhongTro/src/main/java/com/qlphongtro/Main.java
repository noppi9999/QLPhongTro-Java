package com.qlphongtro;

import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import com.qlphongtro.ui.DangNhapFrame;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        FlatLaf.registerCustomDefaultsSource("com.qlphongtro.theme");
        FlatLightLaf.setup();
        SwingUtilities.invokeLater(() -> new DangNhapFrame().setVisible(true));
    }
}
