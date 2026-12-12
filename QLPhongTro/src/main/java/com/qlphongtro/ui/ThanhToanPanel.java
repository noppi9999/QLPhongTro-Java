package com.qlphongtro.ui;

import java.awt.BorderLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Thanh toán
 * Panel rỗng do TV1 tạo sẵn. TV4 mở file này, thiết kế giao diện và viết code vào đây.
 * Bố cục chuẩn: xem PhongTroPanel.
 * @author TV4
 */
public class ThanhToanPanel extends JPanel {

    public ThanhToanPanel() {
        setLayout(new BorderLayout());
        add(new JLabel("Trang Thanh toán - TV4 phụ trách (chưa làm)", SwingConstants.CENTER), BorderLayout.CENTER);
    }
}
