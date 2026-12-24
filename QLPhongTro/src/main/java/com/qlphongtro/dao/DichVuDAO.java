/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.qlphongtro.dao;

import com.qlphongtro.config.DBConnection;
import com.qlphongtro.model.DichVu;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;


/**
 *
 * @author Admin
 */
public class DichVuDAO {
  private DichVu mapRow(ResultSet rs) throws SQLException {
      DichVu dv = new DichVu();
      dv.setMaDV(rs.getString("MaDv"));
      dv.setTenDV(rs.getString("TenDv"));
      dv.setDonGia(rs.getLong("DonGia"));
      dv.setDonVi(rs.getString("DonVi"));
      return dv;
  }
  
  private List<DichVu> query(String sql, Object...thamSo){
        List<DichVu> ds = new ArrayList<>();
        try(Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)){
            for(int i=0;i< thamSo.length;i++){
                ps.setObject(i+1, thamSo[i]);
            }
            try(ResultSet rs = ps.executeQuery()){
                while(rs.next()){
                    ds.add(mapRow(rs));
                }
            }
        }catch (SQLException e){
                throw new RuntimeException("Lỗi đọc bảng dichvu: " + e.getMessage(), e);
            }
            return ds;
  }
  
  public List<DichVu> getAll(){
      return query("SELECT * FROM dichvu ORDER BY MaDV");
  }
  
  public DichVu getByMa(String maDV){
      List<DichVu> ds = query("SELECT * FROM dichvu WHERE MaDV = ?",maDV);
      return ds.isEmpty() ? null : ds.get(0);
  }
  
  public List<DichVu> search(String tuKhoa){
      String sql = "SELECT * FROM dichvu WHERE MaDV LIKE ? OR TenDV LIKE ? "
        + "OR CAST(DonGia AS CHAR) LIKE ? OR DonVi LIKE ? ORDER BY MaDV";
      String mau = "%" + tuKhoa.trim() + "%";
      return query(sql,mau,mau,mau,mau);
  }
  
   public String getMaCuoi(){
       String sql = "SELECT MaDV FROM dichvu ORDER BY MaDV DESC LIMIT 1";
       try (Connection con = DBConnection.getConnection(); 
            PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()){
            return rs.next() ? rs.getString(1) : null;
       }catch (SQLException e){ 
           throw new RuntimeException("Lỗi lấy mã dịch vụ cuối: " + e.getMessage(), e);
       }
   }
   
   public boolean insert(DichVu dv){
       String sql = "INSERT INTO dichvu (MaDV, TenDV, DonGia, DonVi) VALUES (?, ?, ?, ?)";
       try (Connection con = DBConnection.getConnection(); 
            PreparedStatement ps = con.prepareStatement(sql)){
           ps.setString(1, dv.getMaDV());
           ps.setString(2, dv.getTenDV());
           ps.setLong(3, dv.getDonGia());
           ps.setString(4, dv.getDonVi());
           return ps.executeUpdate() > 0;
       }catch (SQLException e){
           throw new RuntimeException("Lỗi thêm dịch vụ: " + e.getMessage(), e);
       }
   }
   
   public boolean update(DichVu dv){
        String sql = "UPDATE dichvu SET TenDV = ?, DonGia = ?, DonVi = ? WHERE MaDV = ?";
        try (Connection con = DBConnection.getConnection(); 
            PreparedStatement ps = con.prepareStatement(sql)){
            ps.setString(1, dv.getTenDV());
            ps.setLong(2, dv.getDonGia());
            ps.setString(3, dv.getDonVi());
            ps.setString(4, dv.getMaDV());
            return ps.executeUpdate() > 0;
        }catch (SQLException e){
            throw new RuntimeException("Lỗi sửa dịch vụ: " + e.getMessage(), e);
        }
   }
   
   public boolean delete(String maDV){
       String sql = "DELETE FROM dichvu WHERE MaDV = ?";
        try (Connection con = DBConnection.getConnection(); 
            PreparedStatement ps = con.prepareStatement(sql)){
            ps.setString(1, maDV);
            return ps.executeUpdate() > 0;
        }catch (SQLIntegrityConstraintViolationException e){
            throw new RuntimeException("Dịch vụ này đã được dùng trong hóa đơn nên không xóa được.", e);
        }catch (SQLException e){
            throw new RuntimeException("Lỗi xóa dịch vụ: " + e.getMessage(), e);
        }
   }
}
