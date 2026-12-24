/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.qlphongtro.model;

/**
 *
 * @author Admin
 */
public class DichVu {
    private String maDV; 
    private String tenDV; 
    private long donGia;
    private String donVi;
    
    public DichVu(){}

    public DichVu(String maDV, String tenDV, long donGia, String donVi) {
        this.maDV = maDV;
        this.tenDV = tenDV;
        this.donGia = donGia;
        this.donVi = donVi;
    }

    public String getMaDV() {
        return maDV;
    }

    public String getTenDV() {
        return tenDV;
    }

    public long getDonGia() {
        return donGia;
    }

    public String getDonVi() {
        return donVi;
    }

    public void setMaDV(String maDV) {
        this.maDV = maDV;
    }

    public void setTenDV(String tenDV) {
        this.tenDV = tenDV;
    }

    public void setDonGia(long donGia) {
        this.donGia = donGia;
    }

    public void setDonVi(String donVi) {
        this.donVi = donVi;
    }
    
    
}
