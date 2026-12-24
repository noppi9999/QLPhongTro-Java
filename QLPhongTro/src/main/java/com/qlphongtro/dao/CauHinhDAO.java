/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.qlphongtro.dao;

import com.qlphongtro.config.DBConnection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Connection;
import java.sql.PreparedStatement;

/**
 *
 * @author Admin
 */
public class CauHinhDAO {
    public long getGiaTri(String tenThamSo){
        String sql = "SELECT GiaTri FROM cauhinh WHERE TenThamSo=?";
        try(Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)){
            ps.setString(1, tenThamSo);
            try(ResultSet rs = ps.executeQuery()){
                if(rs.next()){
                    return rs.getLong("GiaTri");
                }else {
                    return 0;
                }
            }
        }catch(SQLException e){
            throw new RuntimeException("Lỗi đọc cấu hình " + tenThamSo + ": " + e.getMessage(), e);
        }
    }
    
    public boolean update(String tenThamSo, long giaTri){
        String sql = "UPDATE cauhinh SET GiaTri = ? WHERE TenThamSo = ?";
        try(Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)){
            ps.setLong(1,giaTri);
            ps.setString(2,tenThamSo);
            return ps.executeUpdate() >0;
        }catch(SQLException e){
            throw new RuntimeException("Lỗi cập nhật cấu hình " + tenThamSo + ": " + e.getMessage(), e);
        }
    }
}
