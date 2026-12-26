/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.qlphongtro.model;

/** Một dòng báo cáo: chỉ tiêu và giá trị. */
public class BaoCao {
    private String chiTieu;
    private long giaTri;

    public BaoCao(String chiTieu, long giaTri) {
        this.chiTieu = chiTieu;
        this.giaTri = giaTri;
    }

    public String getChiTieu() { return chiTieu; }
    public void setChiTieu(String chiTieu) { this.chiTieu = chiTieu; }
    public long getGiaTri() { return giaTri; }
    public void setGiaTri(long giaTri) { this.giaTri = giaTri; }
}