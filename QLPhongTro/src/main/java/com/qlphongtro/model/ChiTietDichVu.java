package com.qlphongtro.model;

import java.math.BigDecimal;

public class ChiTietDichVu {
    private String maHoaDon,maDV,tenDV;
    private int soLuong;
    private BigDecimal donGia;
    
    public ChiTietDichVu(){}
    public String getMaHoaDon(){return maHoaDon;}
    public String getMaDV(){return maDV;}
    public String getTenDV(){return tenDV;}
    public int getSoLuong(){return soLuong;}
    public BigDecimal getDonGia(){return donGia;}
    public void setMaHoaDon(String maHoaDon){this.maHoaDon=maHoaDon;}
    public void setMaDV(String maDV){this.maDV=maDV;}
    public void setTenDV(String tenDV){this.tenDV=tenDV;}
    public void setSoLuong(int soLuong){this.soLuong=soLuong;}
    public void setDonGia(BigDecimal donGia){this.donGia=donGia;}
}
