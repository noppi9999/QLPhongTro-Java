package com.qlphongtro.dao;

import com.qlphongtro.config.DBConnection;
import com.qlphongtro.model.TaiKhoan;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Truy vấn bảng TaiKhoan. TV1 mở rộng thêm insert/update/delete. @author TV1 */
public class TaiKhoanDAO {

    /** Lấy tài khoản theo tên đăng nhập, không có thì trả về null. */
    public TaiKhoan getByTenDangNhap(String tenDangNhap) {
        String sql = "SELECT * FROM TaiKhoan WHERE TenDangNhap = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, tenDangNhap);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi đọc bảng TaiKhoan: " + e.getMessage(), e);
        }
        return null;
    }

    private TaiKhoan mapRow(ResultSet rs) throws SQLException {
        TaiKhoan tk = new TaiKhoan();
        tk.setMaTK(rs.getInt("MaTK"));
        tk.setTenDangNhap(rs.getString("TenDangNhap"));
        tk.setHoTen(rs.getString("HoTen"));
        tk.setEmail(rs.getString("Email"));
        tk.setSoDienThoai(rs.getString("SoDienThoai"));
        tk.setMatKhau(rs.getString("MatKhau"));
        tk.setVaiTro(rs.getString("VaiTro"));
        return tk;
    }
}
