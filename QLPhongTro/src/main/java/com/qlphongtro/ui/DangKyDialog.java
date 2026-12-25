/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.qlphongtro.ui;

import com.qlphongtro.dao.TaiKhoanDAO;
import com.qlphongtro.model.TaiKhoan;
import com.qlphongtro.util.MatKhauUtil;
import com.qlphongtro.util.ThongBao;
import com.qlphongtro.util.Validator;
import java.sql.SQLException;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
/**
 *
 * @author Admin
 */
public class DangKyDialog extends JDialog{
    private final TaiKhoanDAO taiKhoanDAO = new TaiKhoanDAO();
    
    private final JTextField txtTenDangNhap = new JTextField(18);
    private final JTextField txtHoTen = new JTextField(18);
    private final JTextField txtEmail = new JTextField(18);
    private final JTextField txtSoDienThoai = new JTextField(18);
    
    private final JPasswordField pwdMatKhau = new JPasswordField(18);
    private final JPasswordField pwdXacNhan = new JPasswordField(18);
    private final JButton btnDangKy = new JButton("Đăng ký");
    private final JButton btnHuy = new JButton("Hủy");
    
    public DangKyDialog(JFrame parent){
        super(parent, "Đăng ký tài khoản", true);
        buildUI();
        addEvents();
        pack();
        setResizable(false);
        setLocationRelativeTo(parent);
    }
    
    private void buildUI() {
        JPanel pnl = new JPanel(new BorderLayout(8, 8));
        pnl.setBorder(new EmptyBorder(15, 20, 15, 20));
        pnl.add(UiHelper.tieuDe("ĐĂNG KÝ TÀI KHOẢN"), BorderLayout.NORTH);
        pnl.add(UiHelper.formLuoi(1,
            "Tên đăng nhập", txtTenDangNhap,
            "Họ tên", txtHoTen,
            "Email", txtEmail,
            "Số điện thoại", txtSoDienThoai,
            "Mật khẩu", pwdMatKhau,
            "Xác nhận mật khẩu", pwdXacNhan), BorderLayout.CENTER);
        pnl.add(UiHelper.hangNut(btnDangKy, btnHuy), BorderLayout.SOUTH);
        setContentPane(pnl);
        getRootPane().setDefaultButton(btnDangKy);
    }
    
    private void addEvents() {
        btnDangKy.addActionListener(e -> dangky());
        btnHuy.addActionListener(e -> dispose());
    }
    
    private void dangky(){
        String tenDangNhap = txtTenDangNhap.getText().trim();
        String Hoten = txtHoTen.getText().trim();
        String email = txtEmail.getText().trim();
        String sdt = txtSoDienThoai.getText().trim();
        String matKhau = new String(pwdMatKhau.getPassword());
        String xacnhan = new String(pwdXacNhan.getPassword());
        
        if (Validator.isRong(tenDangNhap)) {
            ThongBao.showError(this, "Vui lòng nhập tên đăng nhập");
            return;
        }else if(Validator.isRong(Hoten)){
            ThongBao.showError(this, "Vui lòng nhập họ tên");
            return;
        }else if(Validator.isRong(email)){
            ThongBao.showError(this, "Vui lòng nhập email");
            return;
        }else if(Validator.isRong(sdt)){
            ThongBao.showError(this, "Vui lòng nhập số điện thoại");
            return;
        }else if(Validator.isRong(matKhau)){
            ThongBao.showError(this, "Vui lòng nhập mật khẩu");
            return;
        }else if(Validator.isRong(xacnhan)){
            ThongBao.showError(this, "Vui lòng nhập xác nhận mật khẩu");
            return;
        }
        
        if(!matKhau.equals(xacnhan)){
            ThongBao.showError(this, "Mật khẩu xác nhận không khớp!");
            return;
        }
        
        try {
            if(taiKhoanDAO.getByTenDangNhap(tenDangNhap) != null){
                ThongBao.showError(this, "Tên đăng nhập đã tồn tại!");
                return; 
            }
            
            if(taiKhoanDAO.isTonTaiEmail(email)){
                ThongBao.showError(this, "Email đã được sử dụng!");
                return; 
            }
            
           TaiKhoan tk = new TaiKhoan();
            tk.setTenDangNhap(tenDangNhap);
            tk.setHoTen(Hoten);
            tk.setEmail(email);
            tk.setSoDienThoai(sdt);
            tk.setMatKhau(MatKhauUtil.bam(matKhau));
            tk.setVaiTro("NhanVien");
            
            taiKhoanDAO.addTaiKhoan(tk);
            ThongBao.showInfo(this, "Đăng ký thành công! Bạn có thể đăng nhập ngay.");
            dispose();
            
        } catch (SQLException | RuntimeException e) {
            ThongBao.showError(this, "Lỗi đăng ký tài khoản: " + e.getMessage());
        }
    }
}
