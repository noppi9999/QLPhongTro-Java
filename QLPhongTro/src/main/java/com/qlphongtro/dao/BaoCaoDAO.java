package com.qlphongtro.dao;

import com.qlphongtro.config.DBConnection;
import com.qlphongtro.model.BaoCao;
import com.qlphongtro.util.HangSo;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Chỉ đọc dữ liệu. */
public class BaoCaoDAO {

    public List<BaoCao> doanhThuTheoThang(Date tu, Date den) {
        return doanhThu(false, tu, den);
    }

    public List<BaoCao> doanhThuTheoNam(Date tu, Date den) {
        return doanhThu(true, tu, den);
    }

    // Đọc từng phiếu thu, phiếu nào nằm trong khoảng ngày thì cộng vào tháng (hoặc năm) của nó
    private List<BaoCao> doanhThu(boolean theoNam, Date tu, Date den) {
        LocalDate batDau = new java.sql.Date(tu.getTime()).toLocalDate();
        LocalDate ketThuc = new java.sql.Date(den.getTime()).toLocalDate();
        Map<LocalDate, Long> tong = new TreeMap<>(); // TreeMap tự sắp theo thời gian
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement("SELECT * FROM ThanhToan");
                ResultSet rs = ps.executeQuery()) {
            int cotNgay = timCot(rs.getMetaData(), "ngay");
            int cotTien = timCot(rs.getMetaData(), "tien");
            while (rs.next()) {
                java.sql.Date ngayThu = rs.getDate(cotNgay);
                if (ngayThu == null) {
                    continue;
                }
                LocalDate ngay = ngayThu.toLocalDate();
                if (!ngay.isBefore(batDau) && !ngay.isAfter(ketThuc)) {
                    LocalDate ky = theoNam ? ngay.withDayOfYear(1) : ngay.withDayOfMonth(1);
                    tong.merge(ky, rs.getLong(cotTien), Long::sum);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi đọc báo cáo: " + e.getMessage(), e);
        }

        DateTimeFormatter kieu = DateTimeFormatter.ofPattern(theoNam ? "yyyy" : "MM/yyyy");
        List<BaoCao> ketQua = new ArrayList<>();
        for (Map.Entry<LocalDate, Long> dong : tong.entrySet()) {
            ketQua.add(new BaoCao(dong.getKey().format(kieu), dong.getValue()));
        }
        return ketQua;
    }

    // Tìm cột theo một phần tên, ví dụ "ngay" khớp NgayThu, "tien" khớp SoTien
    private int timCot(ResultSetMetaData cot, String phanTen) throws SQLException {
        for (int i = 1; i <= cot.getColumnCount(); i++) {
            if (cot.getColumnName(i).toLowerCase().contains(phanTen)) {
                return i;
            }
        }
        throw new SQLException("Bảng ThanhToan không có cột nào tên chứa '" + phanTen + "'");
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