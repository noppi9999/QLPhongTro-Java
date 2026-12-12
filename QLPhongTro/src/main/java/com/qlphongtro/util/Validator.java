package com.qlphongtro.util;

/**
 * Các hàm kiểm tra dữ liệu nhập dùng chung.
 * @author TV1
 */
public final class Validator {
    private Validator() { }

    public static boolean isRong(String s) {
        return s == null || s.trim().isEmpty();
    }

    public static boolean isSoDienThoai(String s) {
        return s != null && s.matches("0\\d{9}");
    }

    public static boolean isCccd(String s) {
        return s != null && s.matches("\\d{12}");
    }

    public static boolean isSoNguyenDuong(String s) {
        return s != null && s.trim().matches("\\d+") && Long.parseLong(s.trim()) > 0;
    }

    public static boolean isSoThuc(String s) {
        try {
            Double.parseDouble(s.trim());
            return true;
        } catch (RuntimeException e) {
            return false;
        }
    }
}
