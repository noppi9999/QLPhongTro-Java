package com.qlphongtro.util;

import com.qlphongtro.model.TaiKhoan;

/**
 * Lưu tài khoản đang đăng nhập để mọi form dùng chung.
 * @author TV1
 */
public final class PhienDangNhap {
    private static TaiKhoan taiKhoanHienTai;

    private PhienDangNhap() { }

    public static void dangNhap(TaiKhoan taiKhoan) { taiKhoanHienTai = taiKhoan; }

    public static void dangXuat() { taiKhoanHienTai = null; }

    public static TaiKhoan getTaiKhoan() { return taiKhoanHienTai; }

    public static String getVaiTro() {
        return taiKhoanHienTai == null ? "" : taiKhoanHienTai.getVaiTro();
    }

    public static boolean isAdmin() {
        return HangSo.VAI_TRO_ADMIN.equals(getVaiTro());
    }
}
