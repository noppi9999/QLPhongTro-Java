package com.qlphongtro.dao;
import com.qlphongtro.model.SuCo;
import com.qlphongtro.config.DBConnection;
import java.sql.*;
import java.util.*;
public class SuCoDAO {
    public List<SuCo> timKiem(String tuKhoa) throws SQLException {
        String sql = "SELECT * FROM SuCo WHERE CONCAT_WS(' ', MaSuCo, MaPhong, MaNguoi, TieuDe) LIKE ?";
        List<SuCo> ds = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + tuKhoa + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                SuCo s = new SuCo();
                s.setMSC(rs.getString("MaSuCo"));
                s.setMP(rs.getString("MaPhong"));
                s.setMN(rs.getString("MaNguoi"));
                s.setTD(rs.getString("TieuDe"));
                s.setMT(rs.getString("MoTa"));
                Timestamp nb = rs.getTimestamp("NgayBao"), nx = rs.getTimestamp("NgayXong");
                s.setNB(nb == null ? null : nb.toLocalDateTime());
                s.setNX(nx == null ? null : nx.toLocalDateTime());
                s.setCP(rs.getBigDecimal("ChiPhi"));
                s.setTT(rs.getString("TrangThai"));
                ds.add(s);
            }
        }
        return ds;
    }
    public void them(SuCo s) throws SQLException {
        thucThi("INSERT INTO SuCo (MaPhong, MaNguoi, TieuDe, MoTa, NgayBao, NgayXong, ChiPhi, TrangThai, MaSuCo) VALUES (?,?,?,?,?,?,?,?,?)",
                s.getMP(), s.getMN(), s.getTD(), s.getMT(), s.getNB(), s.getNX(), s.getCP(), s.getTT(), s.getMSC());
    }
    public void sua(SuCo s) throws SQLException {
        thucThi("UPDATE SuCo SET MaPhong=?, MaNguoi=?, TieuDe=?, MoTa=?, NgayBao=?, NgayXong=?, ChiPhi=?, TrangThai=? WHERE MaSuCo=?",
                s.getMP(), s.getMN(), s.getTD(), s.getMT(), s.getNB(), s.getNX(), s.getCP(), s.getTT(), s.getMSC());
    }
    public void xoa(String maSuCo) throws SQLException {
        thucThi("DELETE FROM SuCo WHERE MaSuCo=?", maSuCo);
    }
    public String taoMaSC() throws SQLException {
        String sql = "SELECT COALESCE(MAX(CAST(SUBSTRING(MaSuCo,3) AS UNSIGNED)),0)+1 FROM SuCo";
        try (Connection con = DBConnection.getConnection();
             ResultSet rs = con.createStatement().executeQuery(sql)) {
            rs.next();
            return String.format("SC%03d", rs.getInt(1));
        }
    }
    public List<String> layDsNguoi(String maPhong) throws SQLException {
        List<String> ds = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT DISTINCT h.MaNguoi FROM HopDong h JOIN NguoiThue n ON h.MaNguoi = n.MaNguoi WHERE h.MaPhong=?")) {
            ps.setString(1, maPhong);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) ds.add(rs.getString(1));
        }
        return ds;
    }
    private void thucThi(String sql, Object... p) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < p.length; i++) ps.setObject(i + 1, p[i]);
            ps.executeUpdate();
        }
    }
}