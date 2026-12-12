package com.qlphongtro.ui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Calendar;
import java.util.Date;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerDateModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

/**
 * Hàm dựng giao diện dùng chung để mọi trang trông giống nhau. CHỈ TV1 được sửa file này.
 * @author TV1
 */
public final class UiHelper {
    private UiHelper() { }

    /** Tiêu đề trang (chữ to, đậm). */
    public static JLabel tieuDe(String noiDung) {
        JLabel lbl = new JLabel(noiDung);
        lbl.setFont(lbl.getFont().deriveFont(Font.BOLD, 18f));
        return lbl;
    }

    /** Model bảng không cho sửa trực tiếp trên ô. */
    public static DefaultTableModel taoModel(String... tenCot) {
        return new DefaultTableModel(tenCot, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public static JTable taoBang(DefaultTableModel model) {
        JTable tbl = new JTable(model);
        tbl.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tbl.setRowHeight(24);
        return tbl;
    }

    /**
     * Lưới ô nhập: truyền xen kẽ (nhãn, ô nhập, nhãn, ô nhập...). soCap = số cặp nhãn+ô trên 1 dòng.
     */
    public static JPanel formLuoi(int soCap, Object... nhanVaO) {
        JPanel pnl = new JPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(4, 6, 4, 6);
        gc.anchor = GridBagConstraints.WEST;
        gc.fill = GridBagConstraints.HORIZONTAL;
        int so = nhanVaO.length / 2;
        for (int i = 0; i < so; i++) {
            gc.gridy = i / soCap;
            gc.gridx = (i % soCap) * 2;
            gc.weightx = 0;
            pnl.add(new JLabel(String.valueOf(nhanVaO[i * 2])), gc);
            gc.gridx++;
            gc.weightx = 1;
            pnl.add((Component) nhanVaO[i * 2 + 1], gc);
        }
        return pnl;
    }

    /** Hàng nút căn giữa. */
    public static JPanel hangNut(JButton... cacNut) {
        JPanel pnl = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 6));
        for (JButton nut : cacNut) {
            pnl.add(nut);
        }
        return pnl;
    }

    /** Ô chọn ngày dạng dd/MM/yyyy (đọc giá trị: (java.util.Date) spn.getValue()). */
    public static JSpinner taoNgay() {
        JSpinner spn = new JSpinner(new SpinnerDateModel(new Date(), null, null, Calendar.DAY_OF_MONTH));
        spn.setEditor(new JSpinner.DateEditor(spn, "dd/MM/yyyy"));
        spn.setPreferredSize(new Dimension(130, spn.getPreferredSize().height));
        return spn;
    }

    /** Khung có viền và tiêu đề bao quanh một thành phần. */
    public static JPanel khungCoTieuDe(String tieuDe, JComponent noiDung) {
        JPanel pnl = new JPanel(new BorderLayout());
        pnl.setBorder(BorderFactory.createTitledBorder(tieuDe));
        pnl.add(noiDung, BorderLayout.CENTER);
        return pnl;
    }

    /** Thẻ thống kê: tiêu đề nhỏ + con số to. */
    public static JPanel the(String tieuDe, JLabel giaTri) {
        JPanel pnl = new JPanel(new BorderLayout());
        pnl.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(java.awt.Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        JLabel lblTieuDe = new JLabel(tieuDe);
        giaTri.setFont(giaTri.getFont().deriveFont(Font.BOLD, 26f));
        giaTri.setHorizontalAlignment(SwingConstants.LEFT);
        pnl.add(lblTieuDe, BorderLayout.NORTH);
        pnl.add(giaTri, BorderLayout.CENTER);
        return pnl;
    }
}
