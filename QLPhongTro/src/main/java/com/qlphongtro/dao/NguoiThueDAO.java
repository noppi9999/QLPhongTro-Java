/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.qlphongtro.dao;

import com.qlphongtro.config.DBConnection;
import com.qlphongtro.model.NguoiThue;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import com.qlphongtro.util.HangSo;

public class NguoiThueDAO {

    // Lấy tất cả: tìm với từ khóa rỗng
    public List<NguoiThue> getAll() {
        return search("");
    }

    public List<NguoiThue> search(String tuKhoa) {
    List<NguoiThue> ds = new ArrayList<>();
    String sql = "SELECT n.*, "
            + "(SELECT GROUP_CONCAT(h.MaPhong SEPARATOR ', ') FROM HopDong h "
            + " WHERE h.MaNguoi = n.MaNguoi AND h.TrangThai = ?) AS PhongDangThue "
            + "FROM NguoiThue n "
            + "WHERE n.MaNguoi LIKE ? OR n.Hoten LIKE ? OR n.SDT LIKE ? OR n.CCCD LIKE ? "
            + "ORDER BY n.MaNguoi";
    try (Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setString(1, HangSo.HD_CON_HAN);
        for (int i = 2; i <= 5; i++) {
            ps.setString(i, "%" + tuKhoa + "%");
        }
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            NguoiThue n = new NguoiThue();
            n.setMaNguoi(rs.getString("MaNguoi"));
            n.setHoTen(rs.getString("Hoten"));
            n.setSdt(rs.getString("SDT"));
            n.setCccd(rs.getString("CCCD"));
            n.setDiaChi(rs.getString("DiaChi"));
            n.setPhongDangThue(rs.getString("PhongDangThue"));
            ds.add(n);
        }
    } catch (SQLException e) {
        throw new RuntimeException("Lỗi đọc bảng NguoiThue: " + e.getMessage(), e);
    }
    return ds;
}

    // Mã lớn nhất hiện có, dùng để sinh mã mới
    public String getMaCuoi() {
        String sql = "SELECT MAX(MaNguoi) FROM NguoiThue WHERE MaNguoi REGEXP '^NT[0-9]+$'";
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getString(1) : null;
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lấy mã người thuê: " + e.getMessage(), e);
        }
    }

    public void insert(NguoiThue n) {
        execute("INSERT INTO NguoiThue (MaNguoi, Hoten, SDT, CCCD, DiaChi) VALUES (?, ?, ?, ?, ?)",
                n.getMaNguoi(), n.getHoTen(), n.getSdt(), n.getCccd(), n.getDiaChi());
    }

    public void update(NguoiThue n) {
        execute("UPDATE NguoiThue SET Hoten = ?, SDT = ?, CCCD = ?, DiaChi = ? WHERE MaNguoi = ?",
                n.getHoTen(), n.getSdt(), n.getCccd(), n.getDiaChi(), n.getMaNguoi());
    }

    public void delete(String maNguoi) {
        execute("DELETE FROM NguoiThue WHERE MaNguoi = ?", maNguoi);
    }

    // Mỗi hợp đồng của người này là một dòng chữ
    public String getLichSuThue(String maNguoi) {
        StringBuilder ketQua = new StringBuilder();
        String sql = "SELECT * FROM HopDong WHERE MaNguoi = ?";
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maNguoi);
            try (ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData cot = rs.getMetaData();
                while (rs.next()) {
                    for (int i = 1; i <= cot.getColumnCount(); i++) {
                        ketQua.append(cot.getColumnLabel(i)).append(": ").append(rs.getString(i)).append("   ");
                    }
                    ketQua.append("\n");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi đọc bảng HopDong: " + e.getMessage(), e);
        }
        return ketQua.toString();
    }

    // Dùng chung cho thêm, sửa, xóa
    private void execute(String sql, String... thamSo) {
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < thamSo.length; i++) {
                ps.setString(i + 1, thamSo[i]);
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi ghi bảng NguoiThue: " + e.getMessage(), e);
        }
    }
}