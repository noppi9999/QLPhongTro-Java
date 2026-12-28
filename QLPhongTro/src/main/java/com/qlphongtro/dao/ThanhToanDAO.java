package com.qlphongtro.dao;

import com.qlphongtro.config.DBConnection;
import com.qlphongtro.model.ThanhToan;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ThanhToanDAO {

    private static final String SELECT_BASE =
            "SELECT tt.*, hd.MaPhong, tk.HoTen AS NguoiThu "
          + "FROM thanhtoan tt "
          + "LEFT JOIN hoadon hd ON tt.MaHoaDon = hd.MaHoaDon "
          + "LEFT JOIN taikhoan tk ON tt.MaTK = tk.MaTK ";

    private ThanhToan mapRow(ResultSet rs) throws SQLException {
        ThanhToan tt = new ThanhToan();
        tt.setMaTT(rs.getString("MaTT"));
        tt.setMaHoaDon(rs.getString("MaHoaDon"));
        Timestamp ts = rs.getTimestamp("NgayThu");
        if (ts != null) {
            tt.setNgayThu(ts.toLocalDateTime());
        }
        tt.setSoTien(rs.getLong("SoTien"));
        tt.setHinhThuc(rs.getString("HinhThuc"));
        tt.setMaTK(rs.getObject("MaTK", Integer.class));
        tt.setGhiChu(rs.getString("GhiChu"));
        tt.setMaPhong(rs.getString("MaPhong"));
        tt.setNguoiThu(rs.getString("NguoiThu"));
        return tt;
    }

    private List<ThanhToan> query(String sql, Object... thamSo) {
        List<ThanhToan> ds = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < thamSo.length; i++) {
                ps.setObject(i + 1, thamSo[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi đọc bảng thanhtoan: " + e.getMessage(), e);
        }
        return ds;
    }

    public List<ThanhToan> getAll() {
        return query(SELECT_BASE + "ORDER BY tt.NgayThu DESC, tt.MaTT DESC");
    }

    public String getMaCuoi() {
        String sql = "SELECT MaTT FROM thanhtoan ORDER BY MaTT DESC LIMIT 1";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getString(1) : null;
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lấy mã thanh toán cuối: " + e.getMessage(), e);
        }
    }
    
    public List<Object[]> getHoaDonChuaThu(){
        List<Object[]> ds = new ArrayList<>();
        String sql = "SELECT hd.MaHoaDon, hd.MaPhong, hd.ThoiGian, "
           + "hd.Tong, COALESCE(SUM(tt.SoTien), 0) AS DaThu, "
           + "(hd.Tong - COALESCE(SUM(tt.SoTien), 0)) AS ConNo "
           + "FROM hoadon hd "
           + "LEFT JOIN thanhtoan tt ON hd.MaHoaDon = tt.MaHoaDon "
           + "WHERE (hd.TrangThai IS NULL OR hd.TrangThai <> 'Đã thu')"
           + "GROUP BY hd.MaHoaDon, hd.MaPhong, hd.ThoiGian, hd.Tong "
           + "HAVING ConNo > 0 "
           + "ORDER BY hd.ThoiGian DESC, hd.MaHoaDon";
        
        try(Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()) {
            while(rs.next()){
                ds.add(new Object[]{
                rs.getString("MaHoaDon"),
                rs.getString("MaPhong"),
                rs.getString("ThoiGian"),
                rs.getLong("Tong"),
                rs.getLong("DaThu"),
                rs.getLong("ConNo")
            });
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi đọc hóa đơn chưa thu: " + e.getMessage(), e);
        }
        return ds;
    }
    
    public List<ThanhToan> search(String tuKhoa, LocalDate tuNgay, LocalDate denNgay, String hinhThuc){
        StringBuilder sql = new StringBuilder(SELECT_BASE + "WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if(tuKhoa != null && !tuKhoa.trim().isEmpty()){
            sql.append("AND (tt.MaTT LIKE ? OR tt.MaHoaDon LIKE ? OR hd.MaPhong LIKE ?) ");
            String mau = "%" + tuKhoa.trim() + "%";
            params.add(mau);
            params.add(mau);
            params.add(mau);
        }
        
        if(tuNgay != null){
            sql.append("AND DATE(tt.NgayThu) >= ? ");
            params.add(java.sql.Date.valueOf(tuNgay));
        }
        
        if(denNgay != null){
            sql.append("AND DATE(tt.NgayThu) <= ? ");
            params.add(java.sql.Date.valueOf(denNgay));
        }
        
        if(hinhThuc != null && !hinhThuc.equals("Tất cả")){
            sql.append("AND tt.HinhThuc = ? ");
            params.add(hinhThuc);
        }
        
        sql.append("ORDER BY tt.NgayThu DESC, tt.MaTT DESC");
        return query(sql.toString(), params.toArray());
    }
    
    private void capNhatTrangThaiHoaDon(Connection con, String maHoaDon)throws SQLException{
        String sql = "UPDATE hoadon hd "
           + "SET hd.TrangThai = CASE "
           + "    WHEN (SELECT COALESCE(SUM(SoTien), 0) FROM thanhtoan WHERE MaHoaDon = hd.MaHoaDon) >= hd.Tong "
           + "    THEN 'Đã thu' ELSE 'Chưa thu' END "
           + "WHERE hd.MaHoaDon = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maHoaDon);
            ps.executeUpdate();
        }
    }
    
    public boolean insert(ThanhToan tt){
        String sql = "INSERT INTO thanhtoan (MaTT, MaHoaDon, SoTien, HinhThuc, MaTK, GhiChu) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection()){
            con.setAutoCommit(false);
            try(PreparedStatement ps = con.prepareStatement(sql);) {
                ps.setObject(1, tt.getMaTT());
                ps.setObject(2, tt.getMaHoaDon());
                ps.setObject(3, tt.getSoTien());
                ps.setObject(4, tt.getHinhThuc());
                ps.setObject(5, tt.getMaTK());
                ps.setObject(6, tt.getGhiChu());
                int rows = ps.executeUpdate();
                capNhatTrangThaiHoaDon(con, tt.getMaHoaDon());
                con.commit();
                return rows > 0;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }  
        }catch(SQLException e){
            throw new RuntimeException("Lỗi : " + e.getMessage(), e);
        }
    }
    
    public boolean delete(String maTT, String maHoaDon){
        String sql = "DELETE FROM thanhtoan WHERE MaTT = ?";
        try (Connection con = DBConnection.getConnection()){
            con.setAutoCommit(false);
            try(PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setObject(1, maTT);
                int rows = ps.executeUpdate();
                capNhatTrangThaiHoaDon(con, maHoaDon);
                con.commit();
                return rows > 0;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }   
        }catch(SQLException e){
            throw new RuntimeException("Lỗi : " + e.getMessage(), e);
        }
    }
}