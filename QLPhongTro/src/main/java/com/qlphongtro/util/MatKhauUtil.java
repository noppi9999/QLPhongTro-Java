package com.qlphongtro.util;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Băm và kiểm tra mật khẩu bằng BCrypt.
 * @author TV1
 */
public final class MatKhauUtil {
    private MatKhauUtil() { }

    public static String bam(String matKhauTho) {
        return BCrypt.hashpw(matKhauTho, BCrypt.gensalt(10));
    }

    public static boolean kiemTra(String matKhauTho, String maBam) {
        try {
            return BCrypt.checkpw(matKhauTho, maBam);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
