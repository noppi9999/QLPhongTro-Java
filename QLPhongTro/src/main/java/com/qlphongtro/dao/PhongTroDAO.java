package com.qlphongtro.dao;

import com.qlphongtro.config.DBConnection;
import com.qlphongtro.model.PhongTro;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

/** Truy vấn bảng PhongTro. Mẫu để các thành viên làm DAO của mình theo. @author TV2 */
public class PhongTroDAO {

    /** Lấy toàn bộ phòng. */
    public List<PhongTro> getAll() {
        return query("SELECT * FROM PhongTro ORDER BY MaPhong");
    }

    /** Tìm theo mã, tên, diện tích, giá, tối đa hoặc trạng thái. */
    public List<PhongTro> search(String tuKhoa) {
        String sql = "SELECT * FROM PhongTro WHERE MaPhong LIKE ? OR TenPhong LIKE ? "
                + "OR CAST(DienTich AS CHAR) LIKE ? OR CAST(GiaPhong AS CHAR) LIKE ? "
                + "OR CAST(ToiDa AS CHAR) LIKE ? OR TrangThai LIKE ? ORDER BY MaPhong";
        String mau = "%" + tuKhoa.trim() + "%";
        return query(sql, mau, mau, mau, mau, mau, mau);
    }

    /** Lấy 1 phòng theo mã, không có thì trả về null. */
    public PhongTro getByMa(String maPhong) {
        List<PhongTro> ds = query("SELECT * FROM PhongTro WHERE MaPhong = ?", maPhong);
        return ds.isEmpty() ? null : ds.get(0);
    }

    public boolean isTonTai(String maPhong) {
        return getByMa(maPhong) != null;
    }

    public boolean insert(PhongTro phong) {
        String sql = "INSERT INTO PhongTro (MaPhong, TenPhong, DienTich, GiaPhong, ToiDa, HienTai, TrangThai) "
                + "VALUES (?,?,?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, phong.getMaPhong());
            ps.setString(2, phong.getTenPhong());
            ps.setDouble(3, phong.getDienTich());
            ps.setLong(4, phong.getGiaPhong());
            ps.setInt(5, phong.getToiDa());
            ps.setInt(6, phong.getHienTai());
            ps.setString(7, phong.getTrangThai());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi thêm phòng: " + e.getMessage(), e);
        }
    }

    public boolean update(PhongTro phong) {
        String sql = "UPDATE PhongTro SET TenPhong=?, DienTich=?, GiaPhong=?, ToiDa=?, TrangThai=? WHERE MaPhong=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, phong.getTenPhong());
            ps.setDouble(2, phong.getDienTich());
            ps.setLong(3, phong.getGiaPhong());
            ps.setInt(4, phong.getToiDa());
            ps.setString(5, phong.getTrangThai());
            ps.setString(6, phong.getMaPhong());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi sửa phòng: " + e.getMessage(), e);
        }
    }

    public boolean delete(String maPhong) {
        String sql = "DELETE FROM PhongTro WHERE MaPhong = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maPhong);
            return ps.executeUpdate() > 0;
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new RuntimeException("Phòng này đã có hợp đồng/hóa đơn/thiết bị/sự cố nên không xóa được.", e);
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi xóa phòng: " + e.getMessage(), e);
        }
    }

    /** Chạy câu SELECT có tham số và đổi kết quả thành danh sách PhongTro. */
    private List<PhongTro> query(String sql, Object... thamSo) {
        List<PhongTro> dsPhong = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < thamSo.length; i++) {
                ps.setObject(i + 1, thamSo[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    dsPhong.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi đọc bảng PhongTro: " + e.getMessage(), e);
        }
        return dsPhong;
    }

    private PhongTro mapRow(ResultSet rs) throws SQLException {
        PhongTro phong = new PhongTro();
        phong.setMaPhong(rs.getString("MaPhong"));
        phong.setTenPhong(rs.getString("TenPhong"));
        phong.setDienTich(rs.getDouble("DienTich"));
        phong.setGiaPhong(rs.getLong("GiaPhong"));
        phong.setToiDa(rs.getInt("ToiDa"));
        phong.setHienTai(rs.getInt("HienTai"));
        phong.setTrangThai(rs.getString("TrangThai"));
        return phong;
    }
}
