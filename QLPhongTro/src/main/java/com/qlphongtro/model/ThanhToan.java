package com.qlphongtro.model;

import java.time.LocalDateTime;

public class ThanhToan {
    private String maTT;
    private String maHoaDon;
    private LocalDateTime ngayThu;
    private long soTien;
    private String hinhThuc;
    private Integer maTK;
    private String ghiChu;

    
    private String maPhong;
    private String nguoiThu;

    public ThanhToan() {
    }

    public ThanhToan(String maTT, String maHoaDon, LocalDateTime ngayThu,
                     long soTien, String hinhThuc, Integer maTK, String ghiChu) {
        this.maTT = maTT;
        this.maHoaDon = maHoaDon;
        this.ngayThu = ngayThu;
        this.soTien = soTien;
        this.hinhThuc = hinhThuc;
        this.maTK = maTK;
        this.ghiChu = ghiChu;
    }

    public String getMaTT() { return maTT; }
    public void setMaTT(String maTT) { this.maTT = maTT; }

    public String getMaHoaDon() { return maHoaDon; }
    public void setMaHoaDon(String maHoaDon) { this.maHoaDon = maHoaDon; }

    public LocalDateTime getNgayThu() { return ngayThu; }
    public void setNgayThu(LocalDateTime ngayThu) { this.ngayThu = ngayThu; }

    public long getSoTien() { return soTien; }
    public void setSoTien(long soTien) { this.soTien = soTien; }

    public String getHinhThuc() { return hinhThuc; }
    public void setHinhThuc(String hinhThuc) { this.hinhThuc = hinhThuc; }

    public Integer getMaTK() { return maTK; }
    public void setMaTK(Integer maTK) { this.maTK = maTK; }

    public String getGhiChu() { return ghiChu; }
    public void setGhiChu(String ghiChu) { this.ghiChu = ghiChu; }

    public String getMaPhong() { return maPhong; }
    public void setMaPhong(String maPhong) { this.maPhong = maPhong; }

    public String getNguoiThu() { return nguoiThu; }
    public void setNguoiThu(String nguoiThu) { this.nguoiThu = nguoiThu; }
}