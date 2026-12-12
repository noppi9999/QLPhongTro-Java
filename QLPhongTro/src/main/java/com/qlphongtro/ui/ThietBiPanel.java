package com.qlphongtro.ui;

import java.awt.BorderLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Quản lý thiết bị
 * Panel rỗng do TV1 tạo sẵn. TV2 mở file này, thiết kế giao diện và viết code vào đây.
 * Bố cục chuẩn: xem PhongTroPanel.
 * @author TV2
 */
public class ThietBiPanel extends JPanel {

    public ThietBiPanel() {
        setLayout(new BorderLayout());
        add(new JLabel("Trang Quản lý thiết bị - TV2 phụ trách (chưa làm)", SwingConstants.CENTER), BorderLayout.CENTER);
    }
}
