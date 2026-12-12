package com.qlphongtro.util;

import java.awt.Component;
import javax.swing.JOptionPane;

/**
 * Hộp thoại thông báo thống nhất cho cả nhóm.
 * @author TV1
 */
public final class ThongBao {
    private ThongBao() { }

    public static void showInfo(Component parent, String noiDung) {
        JOptionPane.showMessageDialog(parent, noiDung, "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void showError(Component parent, String noiDung) {
        JOptionPane.showMessageDialog(parent, noiDung, "Lỗi", JOptionPane.ERROR_MESSAGE);
    }

    /** Hỏi Có/Không, trả về true nếu người dùng chọn Có. */
    public static boolean confirm(Component parent, String cauHoi) {
        return JOptionPane.showConfirmDialog(parent, cauHoi, "Xác nhận",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }
}
