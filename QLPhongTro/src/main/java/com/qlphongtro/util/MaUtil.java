package com.qlphongtro.util;

/**
 * Sinh mã mới theo quy ước: tiền tố + số có đệm 0 (NT001, HD001...).
 * @author TV1
 */
public final class MaUtil {
    private MaUtil() { }

    /**
     * @param tienTo  ví dụ "NT"
     * @param maCuoi  mã lớn nhất hiện có (null nếu bảng trống)
     * @param doDai   số chữ số, ví dụ 3 -> NT001
     */
    public static String generateMa(String tienTo, String maCuoi, int doDai) {
        int so = 0;
        if (maCuoi != null && maCuoi.startsWith(tienTo)) {
            try {
                so = Integer.parseInt(maCuoi.substring(tienTo.length()));
            } catch (NumberFormatException e) {
                so = 0;
            }
        }
        return tienTo + String.format("%0" + doDai + "d", so + 1);
    }
}
