package com.qlphongtro.util;

/**
 * Các chuỗi hằng dùng chung. Giá trị trạng thái phải KHỚP với CHECK trong DB.
 * @author TV1
 */
public final class HangSo {
    private HangSo() { }

    // PhongTro.TrangThai
    public static final String PHONG_TRONG = "Trống";
    public static final String PHONG_DANG_THUE = "Đang thuê";
    // HopDong.TrangThai
    public static final String HD_CON_HAN = "Còn hạn";
    public static final String HD_HET_HAN = "Hết hạn";
    // HoaDon.TrangThai
    public static final String HOA_DON_DA_THU = "Đã thu";
    public static final String HOA_DON_CHUA_THU = "Chưa thu";
    // ThietBi.TinhTrang
    public static final String TB_TOT = "Tốt";
    public static final String TB_HONG = "Hỏng";
    public static final String TB_DANG_SUA = "Đang sửa";
    // SuCo.TrangThai
    public static final String SC_CHO_XU_LY = "Chờ xử lý";
    public static final String SC_DANG_XU_LY = "Đang xử lý";
    public static final String SC_DA_XONG = "Đã xong";
    // ThanhToan.HinhThuc
    public static final String TT_TIEN_MAT = "Tiền mặt";
    public static final String TT_CHUYEN_KHOAN = "Chuyển khoản";
    // TaiKhoan.VaiTro
    public static final String VAI_TRO_ADMIN = "Admin";
    public static final String VAI_TRO_NHAN_VIEN = "NhanVien";
}
