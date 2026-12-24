/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.qlphongtro.model;

/**
 *
 * @author Admin
 */
public class CauHinh {
    private String tenThamSo;
    private long giaTri;
    private String moTa;
    
    public CauHinh() {}
    
    public CauHinh(String tenThamSo, long giaTri, String moTa) {
        this.tenThamSo = tenThamSo;
        this.giaTri = giaTri;
        this.moTa = moTa;
    }

    public String getTenThamSo() {
        return tenThamSo;
    }

    public long getGiaTri() {
        return giaTri;
    }

    public String getMoTa() {
        return moTa;
    }

    public void setTenThamSo(String tenThamSo) {
        this.tenThamSo = tenThamSo;
    }

    public void setGiaTri(long giaTri) {
        this.giaTri = giaTri;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }

   
    
    
}
