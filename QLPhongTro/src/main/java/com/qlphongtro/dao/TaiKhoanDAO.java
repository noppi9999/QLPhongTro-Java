package com.qlphongtro.dao;

import com.qlphongtro.config.DBConnection;
import com.qlphongtro.model.TaiKhoan;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

public class TaiKhoanDAO {  
    public TaiKhoan getByTenDangNhap(String tenDangNhap) {
        String sql = "SELECT * FROM taikhoan WHERE TenDangNhap = ?";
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
    public String getMatKhauById(int maTK) throws SQLException {
    String sql = "SELECT MatKhau FROM taikhoan WHERE MaTK=?";
    try (Connection con = DBConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setInt(1, maTK);
        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getString("MatKhau");
            }
        }
    }
    return null;
}
    public void addTaiKhoan(TaiKhoan tk) throws SQLException{
        String sql="INSERT INTO taikhoan(TenDangNhap,HoTen,Email,SoDienThoai,MatKhau,VaiTro) VALUES(?,?,?,?,?,?)";
        try(Connection con=DBConnection.getConnection();
            PreparedStatement ps=con.prepareStatement(sql)){
                ps.setString(1,tk.getTenDangNhap());
                ps.setString(2,tk.getHoTen());
                ps.setString(3,tk.getEmail());
                ps.setString(4,tk.getSoDienThoai());
                ps.setString(5,tk.getMatKhau());
                ps.setString(6,tk.getVaiTro());
                ps.executeUpdate();
        }
    }
    public void updateTaiKhoan(TaiKhoan tk) throws SQLException{
        String sql="UPDATE taikhoan SET TenDangNhap=?,HoTen=?,Email=?,SoDienThoai=?,VaiTro=? WHERE MaTK=?";
        try(Connection con=DBConnection.getConnection();
            PreparedStatement ps=con.prepareStatement(sql)){
                ps.setString(1,tk.getTenDangNhap());
                ps.setString(2,tk.getHoTen());
                ps.setString(3,tk.getEmail());
                ps.setString(4,tk.getSoDienThoai());
                ps.setString(5,tk.getVaiTro());
                ps.setInt(6,tk.getMaTK());
                ps.executeUpdate();
        }
    }
    public void resetMatKhau(int maTK, String matKhauDaBam) throws SQLException {
        String sql = "UPDATE taikhoan SET MatKhau=? WHERE MaTK=?";
        try (Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, matKhauDaBam);
            ps.setInt(2, maTK);
            ps.executeUpdate();
        }
    }
    public void deleteTaiKhoan(TaiKhoan tk) throws SQLException{
        String sql="DELETE FROM taikhoan WHERE MaTK=?";
        String resetSql = "ALTER TABLE taikhoan AUTO_INCREMENT = 1";
        try(Connection con=DBConnection.getConnection();
            PreparedStatement ps=con.prepareStatement(sql);
            Statement st=con.createStatement()){
                ps.setInt(1,tk.getMaTK());
                ps.executeUpdate();
                st.executeUpdate(resetSql);
        }
    }
    public ArrayList<TaiKhoan> getAll(){
        ArrayList<TaiKhoan> ds=new ArrayList<>();
        String sql="SELECT * FROM taikhoan ORDER BY MaTK";
        try(Connection con=DBConnection.getConnection();
            PreparedStatement ps=con.prepareStatement(sql);
            ResultSet rs=ps.executeQuery();){
                while(rs.next()){
                    ds.add(mapRow(rs));
                }
        }catch (SQLException e) {
            throw new RuntimeException("Lỗi đọc bảng TaiKhoan: " + e.getMessage(), e);
        }
        return ds;
    }
    public ArrayList<TaiKhoan> search(String tuKhoa) throws SQLException{
        ArrayList<TaiKhoan> ds=new ArrayList<>();
        String sql="SELECT * FROM taikhoan WHERE CAST(MaTK AS CHAR) LIKE ? OR TenDangNhap LIKE ? OR HoTen LIKE ? OR Email LIKE ?";
        try(Connection con=DBConnection.getConnection();
            PreparedStatement ps=con.prepareStatement(sql);){
            String tk="%"+tuKhoa.trim()+"%";
            ps.setString(1,tk);
            ps.setString(2,tk);
            ps.setString(3,tk);
            ps.setString(4,tk);
            try(ResultSet rs=ps.executeQuery()){
                while(rs.next()){
                ds.add(mapRow(rs));
                }
            }       
        }
        return ds;
    }
    
    public boolean isTonTaiEmail(String email) throws SQLException {
    String sql = "SELECT 1 FROM taikhoan WHERE Email = ?";
    try (Connection con = DBConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setString(1, email);
        try (ResultSet rs = ps.executeQuery()) {
            return rs.next();
        }
    }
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
        tk.setNgayTao(rs.getTimestamp("NgayTao"));
        return tk;
    }
}
