package com.qlphongtro.ui;

import com.qlphongtro.dao.HoaDonDAO;
import com.qlphongtro.util.ThongBao;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.math.BigDecimal;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

public class ThuTienDialog extends JDialog {
    private final String maHoaDon;
    private final HoaDonDAO hoaDonDAO = new HoaDonDAO();
    private final JTextField txtMaHoaDon = new JTextField(15);
    private final JTextField txtSoTien = new JTextField(15);
    private final JComboBox<String> cboHinhThuc = new JComboBox<>(new String[]{"Tiền mặt", "Chuyển khoản"});
    private final JButton btnXacNhan = new JButton("Xác nhận thu");
    private final JButton btnHuy = new JButton("Hủy");

    public ThuTienDialog(Frame parent, boolean modal, String maHoaDon, BigDecimal soTien) {
        super(parent, "Thu tiền hóa đơn", modal);
        this.maHoaDon = maHoaDon;
        txtMaHoaDon.setText(maHoaDon);
        txtMaHoaDon.setEditable(false);
        txtSoTien.setText(soTien != null ? soTien.toPlainString() : "0");
        txtSoTien.setEditable(false);
        JPanel pnlForm = UiHelper.formLuoi(1,
                "Mã hóa đơn", txtMaHoaDon,
                "Số tiền", txtSoTien,
                "Hình thức", cboHinhThuc);
        pnlForm.setBorder(new EmptyBorder(10, 10, 10, 10));
        JPanel pnlNut = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnlNut.add(btnXacNhan);
        pnlNut.add(btnHuy);
        setLayout(new BorderLayout(8, 8));
        add(pnlForm, BorderLayout.CENTER);
        add(pnlNut, BorderLayout.SOUTH);
        btnXacNhan.addActionListener(e -> xacNhanThu());
        btnHuy.addActionListener(e -> dispose());
        pack();
        setLocationRelativeTo(parent);
    }
    private void xacNhanThu() {
        try {
            hoaDonDAO.updateTrangThai(maHoaDon, "Đã thu");
            ThongBao.showInfo(this, "Đã thu tiền hóa đơn " + maHoaDon + " (" + cboHinhThuc.getSelectedItem() + ")");
            dispose();
        } catch (Exception e) {
            ThongBao.showError(this, "Lỗi thu tiền: " + e.getMessage());
        }
    }
}