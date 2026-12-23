package com.qlphongtro.model;

import java.sql.Timestamp;

public class TaiKhoan {
    private int maTK;
    private String tenDangNhap,hoTen,email,soDienThoai,matKhau,vaiTro;
    private Timestamp ngayTao;
    public TaiKhoan(){}
    public int getMaTK(){return maTK;}
    public String getTenDangNhap(){return tenDangNhap;}
    public String getHoTen(){return hoTen;}
    public String getEmail(){return email;}
    public String getSoDienThoai(){return soDienThoai;}
    public String getMatKhau(){return matKhau;}
    public String getVaiTro(){return vaiTro;}
    public Timestamp getNgayTao(){return ngayTao;}
    public void setMaTK(int maTK){ this.maTK=maTK;}
    public void setTenDangNhap(String tenDangNhap){this.tenDangNhap=tenDangNhap;}
    public void setHoTen(String hoTen){this.hoTen=hoTen;}
    public void setEmail(String email){this.email=email;}
    public void setSoDienThoai(String soDienThoai){this.soDienThoai=soDienThoai;}
    public void setMatKhau(String matKhau){this.matKhau=matKhau;}
    public void setVaiTro(String vaiTro){this.vaiTro=vaiTro;}
    public void setNgayTao(Timestamp ngayTao){this.ngayTao=ngayTao;}
}
