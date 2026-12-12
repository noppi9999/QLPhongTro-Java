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
 * Trang báo cáo thống kê, chỉ Admin vào được (chỉ ĐỌC dữ liệu, không sửa bảng).
 * GIAO DIỆN ĐÃ DỰNG SẴN. TV3 chỉ cần viết phần xử lý trong các hàm có chữ TODO.
 * @author TV3
 */
public class BaoCaoPanel extends JPanel {
    private final JComboBox<String> cboLoaiBaoCao = new JComboBox<>(new String[]{
        "Doanh thu theo tháng", "Doanh thu theo năm", "Công nợ theo phòng", "Tỷ lệ lấp đầy phòng"});
    private final JSpinner spnTuNgay = UiHelper.taoNgay();
    private final JSpinner spnDenNgay = UiHelper.taoNgay();
    private final JButton btnXem = new JButton("Xem báo cáo");
    private final JButton btnXuatExcel = new JButton("Xuất Excel");

    private final DefaultTableModel modelBaoCao = UiHelper.taoModel("Chỉ tiêu", "Giá trị");
    private final JTable tblBaoCao = UiHelper.taoBang(modelBaoCao);
    private final JLabel lblTong = new JLabel("Tổng: 0");
    /** Khung để vẽ biểu đồ (JFreeChart) nếu làm thêm; chưa có thì để trống. */
    private final JPanel pnlBieuDo = new JPanel(new BorderLayout());

    public BaoCaoPanel() {
        buildUI();
        addEvents();
    }

    // ============================================================ GIAO DIỆN (đã xong)
    private void buildUI() {
        setLayout(new BorderLayout(8, 8));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel pnlTren = new JPanel(new BorderLayout());
        pnlTren.add(UiHelper.tieuDe("BÁO CÁO THỐNG KÊ"), BorderLayout.NORTH);
        JPanel pnlLoc = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pnlLoc.add(new JLabel("Loại báo cáo:"));
        pnlLoc.add(cboLoaiBaoCao);
        pnlLoc.add(new JLabel("Từ ngày"));
        pnlLoc.add(spnTuNgay);
        pnlLoc.add(new JLabel("đến"));
        pnlLoc.add(spnDenNgay);
        pnlLoc.add(btnXem);
        pnlLoc.add(btnXuatExcel);
        pnlTren.add(pnlLoc, BorderLayout.CENTER);
        add(pnlTren, BorderLayout.NORTH);

        JPanel pnlGiua = new JPanel(new GridLayout(1, 2, 10, 0));
        JPanel pnlBang = new JPanel(new BorderLayout());
        pnlBang.add(new JScrollPane(tblBaoCao), BorderLayout.CENTER);
        pnlBang.add(lblTong, BorderLayout.SOUTH);
        pnlGiua.add(UiHelper.khungCoTieuDe("Số liệu", pnlBang));
        pnlGiua.add(UiHelper.khungCoTieuDe("Biểu đồ", pnlBieuDo));
        add(pnlGiua, BorderLayout.CENTER);
    }

    private void addEvents() {
        btnXem.addActionListener(e -> viewBaoCao());
        btnXuatExcel.addActionListener(e -> exportExcel());
    }

    // ============================================================ XỬ LÝ (TODO: bạn viết)
    /** Theo cboLoaiBaoCao và khoảng ngày: đổi tên cột modelBaoCao, đổ số liệu, cập nhật lblTong (và biểu đồ nếu có). */
    private void viewBaoCao() {
        // TODO: gọi BaoCaoDAO tương ứng với loại báo cáo
        ThongBao.showInfo(this, "TODO: chưa làm chức năng Xem báo cáo");
    }

    private void exportExcel() {
        // TODO: xuất modelBaoCao ra file .xlsx (Apache POI, thêm thư viện vào pom.xml)
        ThongBao.showInfo(this, "TODO: chưa làm chức năng Xuất Excel");
    }
}
