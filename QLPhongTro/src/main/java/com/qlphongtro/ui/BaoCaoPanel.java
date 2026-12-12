package com.qlphongtro.ui;

import java.awt.BorderLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Báo cáo thống kê
 * Panel rỗng do TV1 tạo sẵn. TV3 mở file này, thiết kế giao diện và viết code vào đây.
 * Bố cục chuẩn: xem PhongTroPanel.
 * @author TV3
 */
public class BaoCaoPanel extends JPanel {

    public BaoCaoPanel() {
        setLayout(new BorderLayout());
        add(new JLabel("Trang Báo cáo thống kê - TV3 phụ trách (chưa làm)", SwingConstants.CENTER), BorderLayout.CENTER);
    }
}
