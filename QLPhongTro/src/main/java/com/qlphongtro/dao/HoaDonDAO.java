package com.qlphongtro.dao;

import com.qlphongtro.config.DBConnection;
import com.qlphongtro.model.ChiTietDichVu;
import com.qlphongtro.model.HoaDon;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class HoaDonDAO {
    public void addHoaDon(HoaDon hd) throws SQLException{
        String sql="INSERT INTO hoadon (MaHoaDon,MaHD,MaPhong,ThoiGian,TienPhong,DienCu,DienMoi,DonGiaDien,NuocCu,NuocMoi,"
                + "DonGiaNuoc,PhiDV,Tong,TrangThai) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
        try(Connection con=DBConnection.getConnection();
            PreparedStatement ps=con.prepareStatement(sql)){
                ps.setString(1,hd.getMaHoaDon());
                ps.setString(2,hd.getMaHD());
                ps.setString(3,hd.getMaPhong());
                ps.setDate(4,new java.sql.Date(hd.getThoiGian().getTime()));
                ps.setBigDecimal(5,hd.getTienPhong());
                ps.setInt(6,hd.getDienCu());
                ps.setInt(7,hd.getDienMoi());
                ps.setBigDecimal(8,hd.getDonGiaDien());
                ps.setInt(9,hd.getNuocCu());
                ps.setInt(10,hd.getNuocMoi());
                ps.setBigDecimal(11,hd.getDonGiaNuoc());
                ps.setInt(12,hd.getPhiDV());
                ps.setBigDecimal(13,hd.getTong());
                ps.setString(14,hd.getTrangThai());
                ps.executeUpdate();
        }
    }
    public void insertChiTietDV(String maHoaDon, ArrayList<ChiTietDichVu> dsDV) throws SQLException{
        String sql="INSERT INTO ChiTietDichVu (MaHoaDon,MaDV,SoLuong,DonGia) VALUES (?,?,?,?)";
        try(Connection conn=DBConnection.getConnection();
            PreparedStatement ps=conn.prepareStatement(sql)){
            for(ChiTietDichVu ct:dsDV){
                ps.setString(1,maHoaDon);
                ps.setString(2,ct.getMaDV());
                ps.setInt(3,ct.getSoLuong());
                ps.setBigDecimal(4,ct.getDonGia());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }
    public void updateHoaDon(HoaDon hd) throws SQLException{
        String sql="UPDATE hoadon SET MaHD=?,MaPhong=?,ThoiGian=?,TienPhong=?,DienCu=?,DienMoi=?,"
                + "DonGiaDien=?,NuocCu=?,NuocMoi=?,DonGiaNuoc=?,PhiDV=?,Tong=?,TrangThai=? WHERE MaHoaDon=?";
        try(Connection con=DBConnection.getConnection();
            PreparedStatement ps=con.prepareStatement(sql)){
                ps.setString(1,hd.getMaHD());
                ps.setString(2,hd.getMaPhong());
                ps.setDate(3,new java.sql.Date(hd.getThoiGian().getTime()));
                ps.setBigDecimal(4,hd.getTienPhong());
                ps.setInt(5,hd.getDienCu());
                ps.setInt(6,hd.getDienMoi());
                ps.setBigDecimal(7,hd.getDonGiaDien());
                ps.setInt(8,hd.getNuocCu());
                ps.setInt(9,hd.getNuocMoi());
                ps.setBigDecimal(10,hd.getDonGiaNuoc());
                ps.setInt(11,hd.getPhiDV());
                ps.setBigDecimal(12,hd.getTong());
                ps.setString(13,hd.getTrangThai());
                ps.setString(14,hd.getMaHoaDon());
                ps.executeUpdate();
        }
    }
    public void updateTrangThai(String maHoaDon,String trangThai) throws SQLException{
        String sql="UPDATE hoadon SET TrangThai=? WHERE MaHoaDon=?";
        try(Connection con=DBConnection.getConnection();
            PreparedStatement ps=con.prepareStatement(sql)){
                ps.setString(1,trangThai);
                ps.setString(2,maHoaDon);
                ps.executeUpdate();
        }
    }
    public void deleteHoaDon(String maHoaDon) throws SQLException{
        String sql="DELETE FROM hoadon WHERE MaHoaDon=?";
        try(Connection con=DBConnection.getConnection();
            PreparedStatement ps=con.prepareStatement(sql)){
                ps.setString(1,maHoaDon);
                ps.executeUpdate();
        }
    }
    public ArrayList<HoaDon> getAll() throws SQLException{
        ArrayList<HoaDon> ds=new ArrayList<>();
        String sql="SELECT * FROM hoadon ORDER BY MaHoaDon";
        try(Connection con=DBConnection.getConnection();
            PreparedStatement ps=con.prepareStatement(sql);
            ResultSet rs=ps.executeQuery()){
                while(rs.next()){
                    ds.add(mapRow(rs));
                }
        }
        return ds;
    }
    public HoaDon getById(String maHoaDon) throws SQLException{
        String sql="SELECT * FROM hoadon WHERE MaHoaDon=?";
        try(Connection con=DBConnection.getConnection();
            PreparedStatement ps=con.prepareStatement(sql)){
                ps.setString(1,maHoaDon);
                try(ResultSet rs=ps.executeQuery()){
                    if(rs.next()){
                        return mapRow(rs);
                    }
                }
        }
        return null;
    }
    public HoaDon getChiSoMoiNhat(String maHD) throws SQLException{
        String sql="SELECT * FROM hoadon WHERE MaHD=? ORDER BY ThoiGian DESC, MaHoaDon DESC LIMIT 1";
        try(Connection con=DBConnection.getConnection();
            PreparedStatement ps=con.prepareStatement(sql)){
                ps.setString(1,maHD);
                try(ResultSet rs=ps.executeQuery()){
                    if(rs.next()){
                        return mapRow(rs);
                    }
                }
        }
        return null;
    }
    public ArrayList<HoaDon> filter(String trangThai,int thang,int nam) throws SQLException{
        ArrayList<HoaDon> ds=new ArrayList<>();
        String sql="SELECT * FROM hoadon "
                   + "WHERE (? = 'Tất cả' OR TrangThai = ?) "
                   + "AND (? = 0 OR (MONTH(ThoiGian) = ? AND YEAR(ThoiGian) = ?)) "
                   + "ORDER BY ThoiGian DESC, MaHoaDon DESC";
        try(Connection con=DBConnection.getConnection();
            PreparedStatement ps=con.prepareStatement(sql)){
                ps.setString(1,trangThai);
                ps.setString(2,trangThai);
                ps.setInt(3,thang);
                ps.setInt(4,thang);
                ps.setInt(5,nam);
                try(ResultSet rs=ps.executeQuery()){
                    while(rs.next()){
                        ds.add(mapRow(rs));
                    }
                }
        }
        return ds;
    }
    public boolean trungHoaDon(String maHD,int thang,int nam) throws SQLException{
        String sql="SELECT 1 FROM hoadon WHERE MaHD=? AND MONTH(ThoiGian)=? AND YEAR(ThoiGian)=? LIMIT 1";
        try(Connection con=DBConnection.getConnection();
            PreparedStatement ps=con.prepareStatement(sql)){
                ps.setString(1,maHD);
                ps.setInt(2,thang);
                ps.setInt(3,nam);
                try(ResultSet rs=ps.executeQuery()){
                    return rs.next();
                }
        }
    }
    public ArrayList<HoaDon> search(String keyword) throws SQLException{
        ArrayList<HoaDon> ds=new ArrayList<>();
        String sql="SELECT * FROM hoadon "
                   + "WHERE MaHoaDon LIKE ? OR MaHD LIKE ? OR MaPhong LIKE ? OR TrangThai LIKE ? "
                   + "ORDER BY ThoiGian DESC, MaHoaDon DESC";
        String key="%"+keyword.trim()+"%";
        try(Connection con=DBConnection.getConnection();
            PreparedStatement ps=con.prepareStatement(sql)){
                ps.setString(1,key);
                ps.setString(2,key);
                ps.setString(3,key);
                ps.setString(4,key);
                try(ResultSet rs=ps.executeQuery()){
                    while(rs.next()){
                        ds.add(mapRow(rs));
                    }
                }
        }
        return ds;
    }
    private HoaDon mapRow(ResultSet rs) throws SQLException{
        HoaDon hd=new HoaDon();
        hd.setMaHoaDon(rs.getString("MaHoaDon"));
        hd.setMaHD(rs.getString("MaHD"));
        hd.setMaPhong(rs.getString("MaPhong"));
        hd.setThoiGian(rs.getDate("ThoiGian"));
        hd.setTienPhong(rs.getBigDecimal("TienPhong"));
        hd.setDienCu(rs.getInt("DienCu"));
        hd.setDienMoi(rs.getInt("DienMoi"));
        hd.setDonGiaDien(rs.getBigDecimal("DonGiaDien"));
        hd.setNuocCu(rs.getInt("NuocCu"));
        hd.setNuocMoi(rs.getInt("NuocMoi"));
        hd.setDonGiaNuoc(rs.getBigDecimal("DonGiaNuoc"));
        hd.setPhiDV(rs.getInt("PhiDV"));
        hd.setTong(rs.getBigDecimal("Tong"));
        hd.setTrangThai(rs.getString("TrangThai"));
        return hd;
    }
}