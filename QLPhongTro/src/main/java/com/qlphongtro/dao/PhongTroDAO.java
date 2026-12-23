package com.qlphongtro.dao;
import com.qlphongtro.config.DBConnection;
import com.qlphongtro.model.PhongTro;
import java.sql.*;
import java.util.*;

public class PhongTroDAO {

    // Xem
    public List<PhongTro> getAll() throws SQLException {
        List<PhongTro> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             ResultSet rs = con.createStatement().executeQuery("SELECT * FROM PhongTro")) {
            while (rs.next()) {
                PhongTro p = new PhongTro();
                p.setMaPhong(rs.getString("MaPhong"));
                p.setTenPhong(rs.getString("TenPhong"));
                p.setDienTich(rs.getDouble("DienTich"));
                p.setGiaPhong(rs.getBigDecimal("GiaPhong"));
                p.setToiDa(rs.getInt("ToiDa"));
                p.setHienTai(rs.getInt("HienTai"));
                p.setTrangThai(rs.getString("TrangThai"));
                list.add(p);
            }
        }
        return list;
    }

    // Thêm
    public boolean insert(PhongTro p) throws SQLException {
        return chay("INSERT INTO PhongTro (MaPhong, TenPhong, DienTich, GiaPhong, ToiDa, HienTai, TrangThai) VALUES (?,?,?,?,?,?,?)",
                p.getMaPhong(), p.getTenPhong(), p.getDienTich(), p.getGiaPhong(),
                p.getToiDa(), p.getHienTai(), p.getTrangThai());
    }

    // Sửa
    public boolean update(PhongTro p) throws SQLException {
        return chay("UPDATE PhongTro SET TenPhong=?, DienTich=?, GiaPhong=?, ToiDa=?, HienTai=?, TrangThai=? WHERE MaPhong=?",
                p.getTenPhong(), p.getDienTich(), p.getGiaPhong(),
                p.getToiDa(), p.getHienTai(), p.getTrangThai(), p.getMaPhong());
    }

    // Xóa
    public boolean delete(String maPhong) throws SQLException {
        return chay("DELETE FROM PhongTro WHERE MaPhong=?", maPhong);
    }

    // Hàm dùng chung: điền giá trị vào các dấu ? rồi chạy lệnh
    private boolean chay(String sql, Object... giaTri) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < giaTri.length; i++) {
                ps.setObject(i + 1, giaTri[i]);
            }
            return ps.executeUpdate() > 0;
        }
    }
}