/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.qlphongtro.dao;

import com.qlphongtro.config.DBConnection;
import com.qlphongtro.model.HopDong;
import com.qlphongtro.util.HangSo;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class HopDongDAO {
    private static final String CHON = "SELECT h.*, n.Hoten FROM HopDong h "
            + "JOIN NguoiThue n ON h.MaNguoi = n.MaNguoi ";

    public List<HopDong> getAll() {
        return search("");
    }

    public List<HopDong> search(String tuKhoa) {
        String k = "%" + tuKhoa + "%";
        return truyVan(CHON + "WHERE h.MaHD LIKE ? OR h.MaPhong LIKE ? OR n.Hoten LIKE ? ORDER BY h.MaHD", k, k, k);
    }

    // HĐ còn hạn, số ngày còn lại không quá SoNgayCanhBao
    public List<HopDong> getSapHetHan() {
        return truyVan(CHON + "WHERE h.TrangThai = ? AND DATEDIFF(h.DayEnd, CURDATE()) <= "
                + "COALESCE((SELECT SoNgayCanhBao FROM CauHinh LIMIT 1), 30) ORDER BY h.DayEnd",
                HangSo.HD_CON_HAN);
    }

    private List<HopDong> truyVan(String sql, Object... thamSo) {
        List<HopDong> ds = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = chuanBi(con, sql, thamSo);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                HopDong h = new HopDong();
                h.setMaHD(rs.getString("MaHD"));
                h.setMaPhong(rs.getString("MaPhong"));
                h.setMaNguoi(rs.getString("MaNguoi"));
                h.setTenNguoi(rs.getString("Hoten"));
                h.setDayStart(rs.getDate("DayStart"));
                h.setDayEnd(rs.getDate("DayEnd"));
                h.setTienCoc(rs.getLong("TienCoc"));
                h.setTrangThai(rs.getString("TrangThai"));
                ds.add(h);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi đọc hợp đồng: " + e.getMessage(), e);
        }
        return ds;
    }

    public List<String> getPhongTrong() {
        return layCot("SELECT MaPhong FROM PhongTro WHERE TrangThai = ? ORDER BY MaPhong", HangSo.PHONG_TRONG);
    }

    // Phòng đã có hợp đồng còn hạn khác chưa?
    public boolean phongDaThue(String maPhong, String maHDBoQua) {
        return !layCot("SELECT MaHD FROM HopDong WHERE MaPhong = ? AND TrangThai = ? AND MaHD <> ?",
                maPhong, HangSo.HD_CON_HAN, maHDBoQua).isEmpty();
    }

    public String getMaCuoi() {
        List<String> ds = layCot("SELECT MAX(MaHD) FROM HopDong WHERE MaHD REGEXP '^HD[0-9]+$'");
        return ds.isEmpty() ? null : ds.get(0);
    }

    private List<String> layCot(String sql, Object... thamSo) {
        List<String> ds = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = chuanBi(con, sql, thamSo);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ds.add(rs.getString(1));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi đọc dữ liệu: " + e.getMessage(), e);
        }
        return ds;
    }

    public void insert(HopDong h) {
        ghi(new Object[]{"INSERT INTO HopDong (MaHD, MaPhong, MaNguoi, DayStart, DayEnd, TienCoc, TrangThai) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)", h.getMaHD(), h.getMaPhong(), h.getMaNguoi(),
            ngaySql(h.getDayStart()), ngaySql(h.getDayEnd()), h.getTienCoc(), h.getTrangThai()},
                capNhatPhong(h.getMaPhong()));
    }

    public void update(HopDong h, String maPhongCu) {
        ghi(new Object[]{"UPDATE HopDong SET MaPhong = ?, MaNguoi = ?, DayStart = ?, DayEnd = ?, "
                + "TienCoc = ?, TrangThai = ? WHERE MaHD = ?", h.getMaPhong(), h.getMaNguoi(),
            ngaySql(h.getDayStart()), ngaySql(h.getDayEnd()), h.getTienCoc(), h.getTrangThai(), h.getMaHD()},
                capNhatPhong(maPhongCu), capNhatPhong(h.getMaPhong()));
    }

    public void delete(String maHD, String maPhong) {
        ghi(new Object[]{"DELETE FROM HopDong WHERE MaHD = ?", maHD}, capNhatPhong(maPhong));
    }

    public void giaHan(String maHD, Date ngayMoi) {
        ghi(new Object[]{"UPDATE HopDong SET DayEnd = ? WHERE MaHD = ?", ngaySql(ngayMoi), maHD});
    }

    public void thanhLy(String maHD, String maPhong, Date ngayTra) {
        ghi(new Object[]{"UPDATE HopDong SET DayEnd = ?, TrangThai = ? WHERE MaHD = ?",
            ngaySql(ngayTra), HangSo.HD_HET_HAN, maHD}, capNhatPhong(maPhong));
    }

    // Còn hợp đồng còn hạn thì phòng Đang thuê, không thì Trống
    private Object[] capNhatPhong(String maPhong) {
        return new Object[]{"UPDATE PhongTro SET TrangThai = IF(EXISTS(SELECT 1 FROM HopDong "
            + "WHERE MaPhong = ? AND TrangThai = ?), ?, ?) WHERE MaPhong = ?",
            maPhong, HangSo.HD_CON_HAN, HangSo.PHONG_DANG_THUE, HangSo.PHONG_TRONG, maPhong};
    }

    // Mỗi lệnh gồm: câu SQL rồi đến các tham số. Một lệnh lỗi thì hủy tất cả.
    private void ghi(Object[]... cacLenh) {
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                for (Object[] lenh : cacLenh) {
                    Object[] thamSo = java.util.Arrays.copyOfRange(lenh, 1, lenh.length);
                    try (PreparedStatement ps = chuanBi(con, (String) lenh[0], thamSo)) {
                        ps.executeUpdate();
                    }
                }
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi ghi hợp đồng: " + e.getMessage(), e);
        }
    }

    private PreparedStatement chuanBi(Connection con, String sql, Object... thamSo) throws SQLException {
        PreparedStatement ps = con.prepareStatement(sql);
        for (int i = 0; i < thamSo.length; i++) {
            ps.setObject(i + 1, thamSo[i]);
        }
        return ps;
    }

    private java.sql.Date ngaySql(Date d) {
        return new java.sql.Date(d.getTime());
    }
}