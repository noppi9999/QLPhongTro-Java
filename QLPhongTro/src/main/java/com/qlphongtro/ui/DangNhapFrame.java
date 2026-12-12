package com.qlphongtro.ui;

import com.qlphongtro.dao.TaiKhoanDAO;
import com.qlphongtro.model.TaiKhoan;
import com.qlphongtro.util.MatKhauUtil;
import com.qlphongtro.util.PhienDangNhap;
import com.qlphongtro.util.ThongBao;
import com.qlphongtro.util.Validator;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/**
 * Màn hình đăng nhập. TV1 hoàn thiện thêm: quên mật khẩu.
 * @author TV1
 */
public class DangNhapFrame extends JFrame {
    private final TaiKhoanDAO taiKhoanDAO = new TaiKhoanDAO();

    private final JTextField txtTenDangNhap = new JTextField(18);
    private final JPasswordField pwdMatKhau = new JPasswordField(18);
    private final JCheckBox chkHienMatKhau = new JCheckBox("Hiện mật khẩu");
    private final JButton btnDangNhap = new JButton("Đăng nhập");
    private final JButton btnThoat = new JButton("Thoát");
    private final JButton btnQuenMatKhau = new JButton("Quên mật khẩu?");

    public DangNhapFrame() {
        setTitle("Đăng nhập - Quản lý phòng trọ");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        buildUI();
        addEvents();
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private void buildUI() {
        JPanel pnl = new JPanel(new GridBagLayout());
        pnl.setBorder(new EmptyBorder(20, 30, 20, 30));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 4, 6, 4);
        gc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblTieuDe = new JLabel("QUẢN LÝ PHÒNG TRỌ", SwingConstants.CENTER);
        lblTieuDe.setFont(lblTieuDe.getFont().deriveFont(java.awt.Font.BOLD, 20f));
        gc.gridx = 0; gc.gridy = 0; gc.gridwidth = 2;
        pnl.add(lblTieuDe, gc);

        gc.gridwidth = 1; gc.gridy = 1;
        pnl.add(new JLabel("Tên đăng nhập"), gc);
        gc.gridx = 1; pnl.add(txtTenDangNhap, gc);

        gc.gridx = 0; gc.gridy = 2;
        pnl.add(new JLabel("Mật khẩu"), gc);
        gc.gridx = 1; pnl.add(pwdMatKhau, gc);

        gc.gridx = 1; gc.gridy = 3;
        pnl.add(chkHienMatKhau, gc);

        JPanel pnlNut = new JPanel();
        pnlNut.add(btnDangNhap);
        pnlNut.add(btnThoat);
        gc.gridx = 0; gc.gridy = 4; gc.gridwidth = 2;
        pnl.add(pnlNut, gc);

        gc.gridy = 5;
        btnQuenMatKhau.setBorderPainted(false);
        btnQuenMatKhau.setContentAreaFilled(false);
        pnl.add(btnQuenMatKhau, gc);

        setContentPane(pnl);
        getRootPane().setDefaultButton(btnDangNhap);
    }

    private void addEvents() {
        char kyTuMacDinh = pwdMatKhau.getEchoChar();
        chkHienMatKhau.addActionListener(e ->
                pwdMatKhau.setEchoChar(chkHienMatKhau.isSelected() ? (char) 0 : kyTuMacDinh));
        btnDangNhap.addActionListener(e -> dangNhap());
        btnThoat.addActionListener(e -> System.exit(0));
        btnQuenMatKhau.addActionListener(e ->
                ThongBao.showInfo(this, "Chức năng Quên mật khẩu do TV1 làm (xem file phân công)."));
    }

    private void dangNhap() {
        String tenDangNhap = txtTenDangNhap.getText().trim();
        String matKhau = new String(pwdMatKhau.getPassword());
        if (Validator.isRong(tenDangNhap) || Validator.isRong(matKhau)) {
            ThongBao.showError(this, "Vui lòng nhập tên đăng nhập và mật khẩu!");
            return;
        }
        try {
            TaiKhoan tk = taiKhoanDAO.getByTenDangNhap(tenDangNhap);
            if (tk == null || !MatKhauUtil.kiemTra(matKhau, tk.getMatKhau())) {
                ThongBao.showError(this, "Sai tên đăng nhập hoặc mật khẩu!");
                return;
            }
            PhienDangNhap.dangNhap(tk);
            new MainFrame().setVisible(true);
            dispose();
        } catch (RuntimeException e) {
            ThongBao.showError(this, "Không kết nối được CSDL. Kiểm tra XAMPP (MySQL đã Start chưa) "
                    + "và file db.properties.\nChi tiết: " + e.getMessage());
        }
    }
}
