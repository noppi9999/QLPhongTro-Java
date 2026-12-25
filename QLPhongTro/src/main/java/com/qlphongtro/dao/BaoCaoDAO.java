/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.qlphongtro.dao;

import com.qlphongtro.config.DBConnection;
import com.qlphongtro.model.BaoCao;
import com.qlphongtro.util.HangSo;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/** Chỉ đọc dữ liệu. */
public class BaoCaoDAO {

    public List<BaoCao> doanhThuTheoThang(Date tu, Date den) {
        return doanhThu("%m/%Y", tu, den);
    }

    public List<BaoCao> doanhThuTheoNam(Date tu, Date den) {
        return doanhThu("%Y", tu, den);
    }

    private List<BaoCao> doanhThu(String dinhDang, Date tu, Date den) {
        return truyVan("SELECT DATE_FORMAT(NgayThanhToan, ?) AS ky, SUM(SoTien) FROM ThanhToan "
                + "WHERE DATE(NgayThanhToan) BETWEEN ? AND ? GROUP BY ky ORDER BY MIN(NgayThanhToan)",
                dinhDang, new java.sql.Date(tu.getTime()), new java.sql.Date(den.getTime()));
    }

    // Tổng tiền các hóa đơn chưa thu, gom theo phòng
    public List<BaoCao> congNoTheoPhong() {
        return truyVan("SELECT h.MaPhong, SUM(d.TongTien) FROM HoaDon d "
                + "JOIN HopDong h ON d.MaHD = h.MaHD WHERE d.TrangThai = ? "
                + "GROUP BY h.MaPhong ORDER BY h.MaPhong", HangSo.HOA_DON_CHUA_THU);
    }

    // Số phòng theo từng trạng thái
    public List<BaoCao> phongTheoTrangThai() {
        return truyVan("SELECT TrangThai, COUNT(*) FROM PhongTro GROUP BY TrangThai");
    }

    private List<BaoCao> truyVan(String sql, Object... thamSo) {
        List<BaoCao> ketQua = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < thamSo.length; i++) {
                ps.setObject(i + 1, thamSo[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ketQua.add(new BaoCao(rs.getString(1), rs.getLong(2)));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi đọc báo cáo: " + e.getMessage(), e);
        }
        return ketQua;
    }
}