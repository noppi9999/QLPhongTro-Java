package com.qlphongtro.model;

import java.math.BigDecimal;
import java.util.Date;

public class HoaDon {
    private String maHoaDon,maHD,maPhong,trangThai;
    private int dienCu,dienMoi,nuocCu,nuocMoi,phiDV;
    private BigDecimal tienPhong,donGiaDien,donGiaNuoc,tong;
    private Date thoiGian;
    
    public HoaDon(){}
    public String getMaHoaDon(){return maHoaDon;}
    public String getMaHD(){return maHD;}
    public String getMaPhong(){return maPhong;}
    public String getTrangThai(){return trangThai;}
    public int getDienCu(){return dienCu;}
    public int getDienMoi(){return dienMoi;}
    public int getNuocCu(){return nuocCu;}
    public int getNuocMoi(){return nuocMoi;}
    public int getPhiDV(){return phiDV;}
    public BigDecimal getTienPhong(){return tienPhong;}
    public BigDecimal getDonGiaDien(){return donGiaDien;}
    public BigDecimal getDonGiaNuoc(){return donGiaNuoc;}
    public BigDecimal getTong(){return tong;}
    public Date getThoiGian(){return thoiGian;}
    
    public void setMaHoaDon(String maHoaDon){this.maHoaDon=maHoaDon;}
    public void setMaHD(String maHD){this.maHD=maHD;}
    public void setMaPhong(String maPhong){this.maPhong=maPhong;}
    public void setTrangThai(String trangThai){this.trangThai=trangThai;}
    public void setDienCu(int dienCu){this.dienCu=dienCu;}
    public void setDienMoi(int dienMoi){this.dienMoi=dienMoi;}
    public void setNuocCu(int nuocCu){this.nuocCu=nuocCu;}
    public void setNuocMoi(int nuocMoi){this.nuocMoi=nuocMoi;}
    public void setPhiDV(int phiDV){this.phiDV=phiDV;}
    public void setTienPhong(BigDecimal tienPhong){this.tienPhong=tienPhong;}
    public void setDonGiaDien(BigDecimal donGiaDien){this.donGiaDien=donGiaDien;}
    public void setDonGiaNuoc(BigDecimal donGiaNuoc){this.donGiaNuoc=donGiaNuoc;}
    public void setTong(BigDecimal tong){this.tong=tong;}
    public void setThoiGian(Date thoiGian){this.thoiGian=thoiGian;}  
}
