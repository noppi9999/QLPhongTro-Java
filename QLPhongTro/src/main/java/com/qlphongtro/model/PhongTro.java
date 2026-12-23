package com.qlphongtro.model;
import java.math.BigDecimal;
public class PhongTro {
     private String maPhong;
    private String tenPhong;
    private double dienTich;
    private BigDecimal giaPhong;
    private int toiDa;
    private int hienTai;
    private String trangThai;




    public PhongTro() { }

    public String getMaPhong() { return maPhong; }
    public void setMaPhong(String maPhong) { this.maPhong = maPhong; }
    
    public String getTenPhong() { return tenPhong; }
    public void setTenPhong(String tenPhong) { this.tenPhong = tenPhong; }
    
    public double getDienTich() { return dienTich; }
    public void setDienTich(double dienTich) { this.dienTich = dienTich; }
    
    public BigDecimal getGiaPhong() { return giaPhong; }
    public void setGiaPhong(BigDecimal giaPhong) { this.giaPhong = giaPhong; }
    
    public int getToiDa() { return toiDa; }
    public void setToiDa(int toiDa) { this.toiDa = toiDa; }
    
    public int getHienTai() { return hienTai; }
    public void setHienTai(int hienTai) { this.hienTai = hienTai; }
    
    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }
    
}
