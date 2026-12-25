package com.qlphongtro.dao;

import com.qlphongtro.config.DBConnection;
import com.qlphongtro.model.ChiTietDichVu;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class ChiTietDichVuDAO {
    public ChiTietDichVu mapRow(ResultSet rs) throws SQLException{
        ChiTietDichVu ct=new ChiTietDichVu();
        ct.setMaHoaDon(rs.getString("MaHoaDon"));
        ct.setMaDV(rs.getString("MaDV"));
        ct.setTenDV(rs.getString("TenDV"));
        ct.setSoLuong(rs.getInt("SoLuong"));
        ct.setDonGia(rs.getBigDecimal("DonGia"));
        return ct;
    }
    public ArrayList<ChiTietDichVu> getByMaHoaDon(String maHoaDon) throws SQLException{
        ArrayList<ChiTietDichVu> ds = new ArrayList<>();
        String sql="SELECT ct.MaHoaDon, ct.MaDV, dv.TenDV, ct.SoLuong, ct.DonGia "
                   + "FROM chitietdichvu ct "
                   + "JOIN dichvu dv ON ct.MaDV = dv.MaDV "
                   + "WHERE ct.MaHoaDon = ?";
        try(Connection con=DBConnection.getConnection();
            PreparedStatement ps=con.prepareStatement(sql)){
                ps.setString(1,maHoaDon);
                try(ResultSet rs=ps.executeQuery()){
                    while(rs.next()){
                        ds.add(mapRow(rs));
                    }
                }
        }
        return ds;
    }
    public void add(ChiTietDichVu ct) throws SQLException{
        String sql="INSERT INTO chitietdichvu (MaHoaDon, MaDV, SoLuong, DonGia) VALUES (?, ?, ?, ?)";
        try(Connection con=DBConnection.getConnection();
            PreparedStatement ps=con.prepareStatement(sql)){
                ps.setString(1,ct.getMaHoaDon());
                ps.setString(2,ct.getMaDV());
                ps.setInt(3,ct.getSoLuong());
                ps.setBigDecimal(4,ct.getDonGia());
                ps.executeUpdate();
        }
    }
    public void delete(String maHoaDon) throws SQLException{
        String sql="DELETE FROM chitietdichvu WHERE MaHoaDon = ?";
        try(Connection con=DBConnection.getConnection();
            PreparedStatement ps=con.prepareStatement(sql)){
                ps.setString(1,maHoaDon);
                ps.executeUpdate();
        }
    }
    public BigDecimal tinhTongPhiDV(String maHoaDon) throws SQLException{
        String sql = "SELECT COALESCE(SUM(SoLuong * DonGia), 0) FROM chitietdichvu WHERE MaHoaDon = ?";
        try(Connection con=DBConnection.getConnection();
            PreparedStatement ps=con.prepareStatement(sql)){
                ps.setString(1,maHoaDon);
                try(ResultSet rs=ps.executeQuery()){
                    if(rs.next()){
                        return rs.getBigDecimal(1);
                    }
                }
        }
        return BigDecimal.ZERO;
    }
}
