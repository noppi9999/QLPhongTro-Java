package com.qlphongtro.dao;
import com.qlphongtro.model.ThietBi;
import com.qlphongtro.config.DBConnection;
import java.sql.*;
import java.util.*;
public class ThietBiDAO {
public List<ThietBi> timKiem(String tuKhoa) throws SQLException {
        String sql = "SELECT * FROM ThietBi WHERE CONCAT_WS(' ', MaTB, MaPhong, TenTB) LIKE ?";
        List<ThietBi> ds = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + tuKhoa + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                ThietBi tb = new ThietBi();
                tb.setMaTB(rs.getString("MaTB"));
                tb.setMP(rs.getString("MaPhong"));
                tb.setTTP(rs.getString("TenTB"));
                tb.setSL(rs.getInt("SoLuong"));
                tb.setTT(rs.getString("TinhTrang"));
                Timestamp ngay = rs.getTimestamp("NgayNhap");
                tb.setNN(ngay == null ? null : ngay.toLocalDateTime());
                tb.setGC(rs.getString("GhiChu"));
                ds.add(tb);
            }
        }
        return ds;
    }
    public void them(ThietBi t) throws SQLException {
        thucThi("INSERT INTO ThietBi (MaPhong, TenTB, SoLuong, TinhTrang, NgayNhap, GhiChu, MaTB) VALUES (?,?,?,?,?,?,?)",
                t.getMP(), t.getTTP(), t.getSL(), t.getTT(), t.getNN(), t.getGC(), t.getMaTB());
    }
    public void sua(ThietBi t) throws SQLException {
        thucThi("UPDATE ThietBi SET MaPhong=?, TenTB=?, SoLuong=?, TinhTrang=?, NgayNhap=?, GhiChu=? WHERE MaTB=?",
                t.getMP(), t.getTTP(), t.getSL(), t.getTT(), t.getNN(), t.getGC(), t.getMaTB());
    }

    
    public void xoa(String maTB) throws SQLException {
        thucThi("DELETE FROM ThietBi WHERE MaTB=?", maTB);
    }
public String taoMaTB() throws SQLException {
        String sql = "SELECT COALESCE(MAX(CAST(SUBSTRING(MaTB,3) AS UNSIGNED)),0)+1 FROM ThietBi";
        try (Connection con = DBConnection.getConnection();
             ResultSet rs = con.createStatement().executeQuery(sql)) {
            rs.next();
            return String.format("TB%03d", rs.getInt(1));
        }
    }
 private void thucThi(String sql, Object... p) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < p.length; i++) ps.setObject(i + 1, p[i]);
            ps.executeUpdate();
        }
    }
}
    

    

   