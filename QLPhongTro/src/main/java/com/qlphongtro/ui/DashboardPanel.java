package com.qlphongtro.ui;

import com.qlphongtro.util.ThongBao;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Trang chủ: thống kê nhanh và cảnh báo.
 * GIAO DIỆN ĐÃ DỰNG SẴN. TV1 chỉ cần viết phần xử lý trong các hàm có chữ TODO.
 * @author TV1
 */
public class DashboardPanel extends JPanel {
    private final JLabel lblTongPhong = new JLabel("0");
    private final JLabel lblDangThue = new JLabel("0");
    private final JLabel lblPhongTrong = new JLabel("0");
    private final JLabel lblDoanhThuThang = new JLabel("0 đ");

    private final DefaultTableModel modelHopDongSapHan = UiHelper.taoModel("Mã HĐ", "Phòng", "Người thuê", "Ngày kết thúc");
    private final DefaultTableModel modelHoaDonChuaThu = UiHelper.taoModel("Mã hóa đơn", "Phòng", "Thời gian", "Tổng");
    private final DefaultTableModel modelSuCoCho = UiHelper.taoModel("Mã sự cố", "Phòng", "Tiêu đề", "Ngày báo");
    /** Khung để vẽ biểu đồ doanh thu 6 tháng (JFreeChart) nếu làm thêm. */
    private final JPanel pnlBieuDo = new JPanel(new BorderLayout());
    private final JButton btnLamMoi = new JButton("Làm mới");

    public DashboardPanel() {
        buildUI();
        addEvents();
        loadDuLieu();
    }

    // ============================================================ GIAO DIỆN (đã xong)
    private void buildUI() {
        setLayout(new BorderLayout(8, 8));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel pnlTren = new JPanel(new BorderLayout());
        pnlTren.add(UiHelper.tieuDe("TRANG CHỦ"), BorderLayout.WEST);
        JPanel pnlNut = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnlNut.add(btnLamMoi);
        pnlTren.add(pnlNut, BorderLayout.EAST);
        JPanel pnlThe = new JPanel(new GridLayout(1, 4, 10, 0));
        pnlThe.add(UiHelper.the("Tổng số phòng", lblTongPhong));
        pnlThe.add(UiHelper.the("Đang thuê", lblDangThue));
        pnlThe.add(UiHelper.the("Phòng trống", lblPhongTrong));
        pnlThe.add(UiHelper.the("Doanh thu tháng này", lblDoanhThuThang));
        JPanel pnlDau = new JPanel(new BorderLayout(0, 8));
        pnlDau.add(pnlTren, BorderLayout.NORTH);
        pnlDau.add(pnlThe, BorderLayout.CENTER);
        add(pnlDau, BorderLayout.NORTH);

        JPanel pnlCanhBao = new JPanel(new GridLayout(1, 3, 10, 0));
        pnlCanhBao.add(UiHelper.khungCoTieuDe("Hợp đồng sắp hết hạn", new JScrollPane(UiHelper.taoBang(modelHopDongSapHan))));
        pnlCanhBao.add(UiHelper.khungCoTieuDe("Hóa đơn chưa thu", new JScrollPane(UiHelper.taoBang(modelHoaDonChuaThu))));
        pnlCanhBao.add(UiHelper.khungCoTieuDe("Sự cố chờ xử lý", new JScrollPane(UiHelper.taoBang(modelSuCoCho))));
        JPanel pnlGiua = new JPanel(new GridLayout(2, 1, 0, 10));
        pnlGiua.add(pnlCanhBao);
        pnlGiua.add(UiHelper.khungCoTieuDe("Doanh thu 6 tháng gần nhất", pnlBieuDo));
        add(pnlGiua, BorderLayout.CENTER);
    }

    private void addEvents() {
        btnLamMoi.addActionListener(e -> loadDuLieu());
    }

    // ============================================================ XỬ LÝ (TODO: bạn viết)
    /** Đọc DB rồi cập nhật 4 thẻ, 3 bảng cảnh báo (và biểu đồ nếu có). */
    private void loadDuLieu() {
        // TODO: đếm phòng theo trạng thái, doanh thu tháng này, HĐ sắp hết hạn (CauHinh.SoNgayCanhBao),
        //       hóa đơn chưa thu, sự cố chờ xử lý. Cần DAO của TV2, TV3, TV4 đã merge vào main.
    }
}
