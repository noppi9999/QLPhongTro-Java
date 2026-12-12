package com.qlphongtro.ui;

import java.awt.BorderLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Trang chủ (Dashboard)
 * Panel rỗng do TV1 tạo sẵn. TV1 mở file này, thiết kế giao diện và viết code vào đây.
 * Bố cục chuẩn: xem PhongTroPanel.
 * @author TV1
 */
public class DashboardPanel extends JPanel {

    public DashboardPanel() {
        setLayout(new BorderLayout());
        add(new JLabel("Trang Trang chủ (Dashboard) - TV1 phụ trách (chưa làm)", SwingConstants.CENTER), BorderLayout.CENTER);
    }
}
