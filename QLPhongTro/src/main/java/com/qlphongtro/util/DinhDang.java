package com.qlphongtro.util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Định dạng tiền và ngày để hiển thị.
 * @author TV1
 */
public final class DinhDang {
    private DinhDang() { }

    /** 1500000 -> "1.500.000 đ" */
    public static String tien(long soTien) {
        DecimalFormatSymbols kyHieu = new DecimalFormatSymbols();
        kyHieu.setGroupingSeparator('.');
        return new DecimalFormat("#,###", kyHieu).format(soTien) + " đ";
    }

    /** Ngày dạng dd/MM/yyyy. */
    public static String ngay(Date ngay) {
        return ngay == null ? "" : new SimpleDateFormat("dd/MM/yyyy").format(ngay);
    }
}
