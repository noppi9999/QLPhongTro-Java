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
 * Trang thu tiền và lịch sử thanh toán (bảng ThanhToan, HoaDon).
 * GIAO DIỆN ĐÃ DỰNG SẴN. TV4 chỉ cần viết phần xử lý trong các hàm có chữ TODO.
 * Khi tổng tiền đã thu >= Tong thì hóa đơn tự chuyển sang 'Đã thu'.
 * @author TV4
 */
public class ThanhToanPanel extends JPanel {
    private final JTabbedPane tabThanhToan = new JTabbedPane();

    // ---- Tab 1: thu tiền
    private final DefaultTableModel modelHoaDonChuaThu = UiHelper.taoModel("Mã hóa đơn", "Phòng", "Thời gian", "Tổng", "Đã thu", "Còn nợ");
    private final JTable tblHoaDonChuaThu = UiHelper.taoBang(modelHoaDonChuaThu);
    private final JTextField txtMaTT = new JTextField(12);
    private final JTextField txtMaHoaDon = new JTextField(12);
    private final JTextField txtConNo = new JTextField(12);
    private final JTextField txtSoTien = new JTextField(12);
    private final JComboBox<String> cboHinhThuc = new JComboBox<>(new String[]{"Tiền mặt", "Chuyển khoản"});
    private final JTextField txtGhiChu = new JTextField(12);
    private final JButton btnThuTien = new JButton("Thu tiền");
    private final JButton btnLamMoi = new JButton("Làm mới");

    // ---- Tab 2: lịch sử
    private final JTextField txtTimKiem = new JTextField(16);
    private final JSpinner spnTuNgay = UiHelper.taoNgay();
    private final JSpinner spnDenNgay = UiHelper.taoNgay();
    private final JComboBox<String> cboLocHinhThuc = new JComboBox<>(new String[]{"Tất cả", "Tiền mặt", "Chuyển khoản"});
    private final JButton btnTimKiem = new JButton("Tìm kiếm");
    private final JButton btnHienTatCa = new JButton("Hiện tất cả");
    private final DefaultTableModel modelLichSu = UiHelper.taoModel("Mã TT", "Mã hóa đơn", "Phòng", "Ngày thu", "Số tiền", "Hình thức", "Người thu");
    private final JTable tblLichSu = UiHelper.taoBang(modelLichSu);
    private final JButton btnHuyPhieuThu = new JButton("Hủy phiếu thu (Admin)");

    public ThanhToanPanel() {
        buildUI();
        addEvents();
        loadDuLieu();
    }

    // ============================================================ GIAO DIỆN (đã xong)
    private void buildUI() {
        setLayout(new BorderLayout(8, 8));
        setBorder(new EmptyBorder(10, 10, 10, 10));
        add(UiHelper.tieuDe("THANH TOÁN"), BorderLayout.NORTH);
        tabThanhToan.addTab("Thu tiền", buildTabThuTien());
        tabThanhToan.addTab("Lịch sử thanh toán", buildTabLichSu());
        add(tabThanhToan, BorderLayout.CENTER);
    }

    private JPanel buildTabThuTien() {
        JPanel pnl = new JPanel(new BorderLayout(8, 8));
        pnl.setBorder(new EmptyBorder(8, 8, 8, 8));
        pnl.add(UiHelper.khungCoTieuDe("Hóa đơn chưa thu đủ", new JScrollPane(tblHoaDonChuaThu)), BorderLayout.CENTER);
        JPanel pnlDuoi = new JPanel(new BorderLayout());
        pnlDuoi.add(UiHelper.formLuoi(3, "Mã thanh toán", txtMaTT, "Mã hóa đơn", txtMaHoaDon, "Còn nợ (đ)", txtConNo,
                "Số tiền thu (đ)", txtSoTien, "Hình thức", cboHinhThuc, "Ghi chú", txtGhiChu), BorderLayout.CENTER);
        pnlDuoi.add(UiHelper.hangNut(btnThuTien, btnLamMoi), BorderLayout.SOUTH);
        pnl.add(pnlDuoi, BorderLayout.SOUTH);
        txtMaTT.setEditable(false);
        txtMaHoaDon.setEditable(false);
        txtConNo.setEditable(false);
        return pnl;
    }

    private JPanel buildTabLichSu() {
        JPanel pnl = new JPanel(new BorderLayout(8, 8));
        pnl.setBorder(new EmptyBorder(8, 8, 8, 8));
        JPanel pnlLoc = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pnlLoc.add(txtTimKiem);
        pnlLoc.add(new JLabel("Từ ngày"));
        pnlLoc.add(spnTuNgay);
        pnlLoc.add(new JLabel("đến"));
        pnlLoc.add(spnDenNgay);
        pnlLoc.add(cboLocHinhThuc);
        pnlLoc.add(btnTimKiem);
        pnlLoc.add(btnHienTatCa);
        pnl.add(pnlLoc, BorderLayout.NORTH);
        pnl.add(new JScrollPane(tblLichSu), BorderLayout.CENTER);
        pnl.add(UiHelper.hangNut(btnHuyPhieuThu), BorderLayout.SOUTH);
        return pnl;
    }

    private void addEvents() {
        btnThuTien.addActionListener(e -> addThanhToan());
        btnLamMoi.addActionListener(e -> clearForm());
        btnTimKiem.addActionListener(e -> searchThanhToan());
        txtTimKiem.addActionListener(e -> searchThanhToan());
        btnHienTatCa.addActionListener(e -> {
            txtTimKiem.setText("");
            loadDuLieu();
        });
        btnHuyPhieuThu.addActionListener(e -> cancelThanhToan());
        tblHoaDonChuaThu.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblHoaDonChuaThu.getSelectedRow() >= 0) {
                fillForm(tblHoaDonChuaThu.getSelectedRow());
            }
        });
    }

    // ============================================================ XỬ LÝ (TODO: bạn viết)
    /** Nạp hóa đơn chưa thu và lịch sử thanh toán lên 2 bảng. */
    private void loadDuLieu() {
        // TODO: modelHoaDonChuaThu, modelLichSu
    }

    /** Chọn hóa đơn thì điền mã hóa đơn, số tiền còn nợ và sinh mã thanh toán mới (TT001...). */
    private void fillForm(int row) {
        // TODO
    }

    private void clearForm() {
        // TODO
    }

    private boolean validateInput() {
        // TODO: đã chọn hóa đơn, số tiền > 0 và không vượt quá còn nợ
        return true;
    }

    private void addThanhToan() {
        // TODO: validateInput() -> insert ThanhToan (người thu = PhienDangNhap.getTaiKhoan().getMaTK()) -> cập nhật HoaDon.TrangThai nếu đủ tiền
        ThongBao.showInfo(this, "TODO: chưa làm chức năng Thu tiền");
    }

    private void searchThanhToan() {
        // TODO: tìm theo mã TT, mã hóa đơn, phòng, khoảng ngày, hình thức
        ThongBao.showInfo(this, "TODO: chưa làm chức năng Tìm kiếm");
    }

    private void cancelThanhToan() {
        // TODO: chỉ Admin; xóa phiếu thu đang chọn, hóa đơn trở lại 'Chưa thu' nếu không còn đủ tiền
        ThongBao.showInfo(this, "TODO: chưa làm chức năng Hủy phiếu thu");
    }
}
