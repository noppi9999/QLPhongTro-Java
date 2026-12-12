package com.qlphongtro.ui;

import java.awt.BorderLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Quản lý tài khoản
 * Panel rỗng do TV1 tạo sẵn. TV1 mở file này, thiết kế giao diện và viết code vào đây.
 * Bố cục chuẩn: xem PhongTroPanel.
 * @author TV1
 */
public class TaiKhoanPanel extends JPanel {

    public TaiKhoanPanel() {
        setLayout(new BorderLayout());
        add(new JLabel("Trang Quản lý tài khoản - TV1 phụ trách (chưa làm)", SwingConstants.CENTER), BorderLayout.CENTER);
    }
}
