/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.qlphongtro.model;

import java.util.Date;

public class HopDong {
    private String maHD;
    private String maPhong;
    private String maNguoi;
    private String tenNguoi;
    private Date dayStart;
    private Date dayEnd;
    private long tienCoc;
    private String trangThai;

    public String getMaHD() { return maHD; }
    public void setMaHD(String maHD) { this.maHD = maHD; }
    public String getMaPhong() { return maPhong; }
    public void setMaPhong(String maPhong) { this.maPhong = maPhong; }
    public String getMaNguoi() { return maNguoi; }
    public void setMaNguoi(String maNguoi) { this.maNguoi = maNguoi; }
    public String getTenNguoi() { return tenNguoi; }
    public void setTenNguoi(String tenNguoi) { this.tenNguoi = tenNguoi; }
    public Date getDayStart() { return dayStart; }
    public void setDayStart(Date dayStart) { this.dayStart = dayStart; }
    public Date getDayEnd() { return dayEnd; }
    public void setDayEnd(Date dayEnd) { this.dayEnd = dayEnd; }
    public long getTienCoc() { return tienCoc; }
    public void setTienCoc(long tienCoc) { this.tienCoc = tienCoc; }
    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }
}