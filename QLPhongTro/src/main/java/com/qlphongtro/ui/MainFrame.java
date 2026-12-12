package com.qlphongtro.ui;

import com.qlphongtro.util.PhienDangNhap;
import com.qlphongtro.util.ThongBao;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/**
 * Khung chính: menu bên trái + vùng nội dung CardLayout bên phải.
 * Mỗi trang là 1 JPanel. CHỈ TV1 được sửa file này.
 * Muốn thêm trang: thêm 1 dòng themTrang(...) trong buildMenu().
 * @author TV1
 */
public class MainFrame extends JFrame {
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel pnlNoiDung = new JPanel(cardLayout);
    private final JPanel pnlMenu = new JPanel(new GridLayout(0, 1, 0, 4));

    public MainFrame() {
        setTitle("Quản lý phòng trọ mini");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 700);
        setLocationRelativeTo(null);
        buildUI();
    }

    private void buildUI() {
        JPanel pnlTrai = new JPanel(new BorderLayout());
        pnlTrai.setPreferredSize(new Dimension(210, 0));
        pnlTrai.setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel lblNguoiDung = new JLabel("<html><b>" + PhienDangNhap.getTaiKhoan().getHoTen()
                + "</b><br>Vai trò: " + PhienDangNhap.getVaiTro() + "</html>");
        lblNguoiDung.setBorder(new EmptyBorder(0, 0, 10, 0));
        pnlTrai.add(lblNguoiDung, BorderLayout.NORTH);

        buildMenu();
        pnlTrai.add(pnlMenu, BorderLayout.CENTER);

        JButton btnDangXuat = new JButton("Đăng xuất");
        btnDangXuat.addActionListener(e -> dangXuat());
        pnlTrai.add(btnDangXuat, BorderLayout.SOUTH);

        add(pnlTrai, BorderLayout.WEST);
        add(pnlNoiDung, BorderLayout.CENTER);
        cardLayout.show(pnlNoiDung, "Trang chủ");
    }

    /** Đăng ký các trang. Tham số cuối = true nghĩa là chỉ Admin được thấy. */
    private void buildMenu() {
        themTrang("Trang chủ", new DashboardPanel(), false);
        themTrang("Phòng trọ", new PhongTroPanel(), false);
        themTrang("Thiết bị", new ThietBiPanel(), false);
        themTrang("Sự cố", new SuCoPanel(), false);
        themTrang("Người thuê", new NguoiThuePanel(), false);
        themTrang("Hợp đồng", new HopDongPanel(), false);
        themTrang("Hóa đơn", new HoaDonPanel(), false);
        themTrang("Thanh toán", new ThanhToanPanel(), false);
        themTrang("Dịch vụ", new DichVuPanel(), false);
        themTrang("Báo cáo", new BaoCaoPanel(), true);
        themTrang("Tài khoản", new TaiKhoanPanel(), true);
    }

    private void themTrang(String ten, JPanel panel, boolean chiAdmin) {
        if (chiAdmin && !PhienDangNhap.isAdmin()) {
            return;
        }
        pnlNoiDung.add(panel, ten);
        JButton btn = new JButton(ten);
        btn.addActionListener(e -> cardLayout.show(pnlNoiDung, ten));
        pnlMenu.add(btn);
    }

    private void dangXuat() {
        if (ThongBao.confirm(this, "Bạn có chắc muốn đăng xuất?")) {
            PhienDangNhap.dangXuat();
            new DangNhapFrame().setVisible(true);
            dispose();
        }
    }
}
