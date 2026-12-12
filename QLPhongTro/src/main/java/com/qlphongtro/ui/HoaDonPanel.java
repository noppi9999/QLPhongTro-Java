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
 * Trang lập và quản lý hóa đơn (bảng HoaDon, ChiTietDichVu).
 * GIAO DIỆN ĐÃ DỰNG SẴN. TV4 chỉ cần viết phần xử lý trong các hàm có chữ TODO.
 * Công thức: Tong = TienPhong + (DienMoi - DienCu) x DonGiaDien + (NuocMoi - NuocCu) x DonGiaNuoc + PhiDV
 * @author TV4
 */
public class HoaDonPanel extends JPanel {
    // ---- Tìm kiếm / lọc
    private final JTextField txtTimKiem = new JTextField(20);
    private final JButton btnTimKiem = new JButton("Tìm kiếm");
    private final JButton btnHienTatCa = new JButton("Hiện tất cả");
    private final JComboBox<String> cboLocTrangThai = new JComboBox<>(new String[]{"Tất cả", "Chưa thu", "Đã thu"});
    private final JTextField txtLocThang = new JTextField(8);
    private final JButton btnLoc = new JButton("Lọc");

    // ---- Bảng hóa đơn
    private final DefaultTableModel modelHoaDon = UiHelper.taoModel("Mã hóa đơn", "Mã HĐ", "Phòng", "Thời gian",
            "Tiền phòng", "Tiền điện", "Tiền nước", "Phí DV", "Tổng", "Trạng thái");
    private final JTable tblHoaDon = UiHelper.taoBang(modelHoaDon);

    // ---- Ô nhập hóa đơn
    private final JTextField txtMaHoaDon = new JTextField(12);
    private final JComboBox<String> cboHopDong = new JComboBox<>(new String[]{"(chọn hợp đồng còn hạn)"});
    private final JTextField txtMaPhong = new JTextField(12);
    private final JSpinner spnThoiGian = UiHelper.taoNgay();
    private final JTextField txtTienPhong = new JTextField(12);
    private final JTextField txtDienCu = new JTextField(12);
    private final JTextField txtDienMoi = new JTextField(12);
    private final JTextField txtDonGiaDien = new JTextField(12);
    private final JTextField txtNuocCu = new JTextField(12);
    private final JTextField txtNuocMoi = new JTextField(12);
    private final JTextField txtDonGiaNuoc = new JTextField(12);
    private final JComboBox<String> cboTrangThai = new JComboBox<>(new String[]{"Chưa thu", "Đã thu"});

    // ---- Dịch vụ của hóa đơn
    private final JComboBox<String> cboDichVu = new JComboBox<>(new String[]{"(chọn dịch vụ)"});
    private final JTextField txtSoLuongDV = new JTextField("1", 4);
    private final JButton btnThemDichVu = new JButton("Thêm DV");
    private final JButton btnXoaDichVu = new JButton("Bỏ DV");
    private final DefaultTableModel modelChiTietDV = UiHelper.taoModel("Dịch vụ", "Số lượng", "Đơn giá", "Thành tiền");
    private final JTable tblChiTietDV = UiHelper.taoBang(modelChiTietDV);
    private final JLabel lblPhiDV = new JLabel("Phí dịch vụ: 0 đ");
    private final JLabel lblTong = new JLabel("TỔNG: 0 đ");

    // ---- Nút
    private final JButton btnThem = new JButton("Thêm");
    private final JButton btnSua = new JButton("Sửa");
    private final JButton btnXoa = new JButton("Xóa");
    private final JButton btnLamMoi = new JButton("Làm mới");
    private final JButton btnTinhTien = new JButton("Tính tiền");
    private final JButton btnThuTien = new JButton("Thu tiền");
    private final JButton btnInHoaDon = new JButton("In hóa đơn");

    public HoaDonPanel() {
        buildUI();
        addEvents();
        loadCombobox();
        loadDuLieu();
    }

    // ============================================================ GIAO DIỆN (đã xong)
    private void buildUI() {
        setLayout(new BorderLayout(8, 8));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel pnlTren = new JPanel(new BorderLayout());
        pnlTren.add(UiHelper.tieuDe("QUẢN LÝ HÓA ĐƠN"), BorderLayout.WEST);
        JPanel pnlTimKiem = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnlTimKiem.add(txtTimKiem);
        pnlTimKiem.add(btnTimKiem);
        pnlTimKiem.add(btnHienTatCa);
        pnlTren.add(pnlTimKiem, BorderLayout.EAST);
        JPanel pnlLoc = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pnlLoc.add(new JLabel("Trạng thái:"));
        pnlLoc.add(cboLocTrangThai);
        pnlLoc.add(new JLabel("Tháng/năm (MM/yyyy):"));
        pnlLoc.add(txtLocThang);
        pnlLoc.add(btnLoc);
        JPanel pnlDau = new JPanel(new BorderLayout());
        pnlDau.add(pnlTren, BorderLayout.NORTH);
        pnlDau.add(pnlLoc, BorderLayout.SOUTH);
        add(pnlDau, BorderLayout.NORTH);

        add(new JScrollPane(tblHoaDon), BorderLayout.CENTER);

        // Dưới: bên trái là ô nhập hóa đơn, bên phải là dịch vụ
        JPanel pnlForm = UiHelper.formLuoi(2,
                "Mã hóa đơn", txtMaHoaDon, "Hợp đồng", cboHopDong,
                "Phòng", txtMaPhong, "Thời gian", spnThoiGian,
                "Tiền phòng", txtTienPhong, "Trạng thái", cboTrangThai,
                "Điện cũ", txtDienCu, "Điện mới", txtDienMoi,
                "Đơn giá điện", txtDonGiaDien, "Nước cũ", txtNuocCu,
                "Nước mới", txtNuocMoi, "Đơn giá nước", txtDonGiaNuoc);
        JPanel pnlThemDV = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pnlThemDV.add(cboDichVu);
        pnlThemDV.add(new JLabel("SL:"));
        pnlThemDV.add(txtSoLuongDV);
        pnlThemDV.add(btnThemDichVu);
        pnlThemDV.add(btnXoaDichVu);
        JPanel pnlTongTien = new JPanel(new GridLayout(2, 1));
        pnlTongTien.add(lblPhiDV);
        pnlTongTien.add(lblTong);
        JPanel pnlDV = new JPanel(new BorderLayout());
        pnlDV.add(pnlThemDV, BorderLayout.NORTH);
        pnlDV.add(new JScrollPane(tblChiTietDV), BorderLayout.CENTER);
        pnlDV.add(pnlTongTien, BorderLayout.SOUTH);
        pnlDV.setPreferredSize(new java.awt.Dimension(420, 200));

        JPanel pnlGiua = new JPanel(new BorderLayout(10, 0));
        pnlGiua.add(pnlForm, BorderLayout.CENTER);
        pnlGiua.add(UiHelper.khungCoTieuDe("Dịch vụ dùng trong tháng", pnlDV), BorderLayout.EAST);
        JPanel pnlDuoi = new JPanel(new BorderLayout());
        pnlDuoi.add(pnlGiua, BorderLayout.CENTER);
        pnlDuoi.add(UiHelper.hangNut(btnThem, btnSua, btnXoa, btnLamMoi, btnTinhTien, btnThuTien, btnInHoaDon), BorderLayout.SOUTH);
        add(pnlDuoi, BorderLayout.SOUTH);

        for (JTextField o : new JTextField[]{txtMaHoaDon, txtMaPhong, txtTienPhong, txtDonGiaDien, txtDonGiaNuoc}) {
            o.setEditable(false); // các ô này tự điền, không nhập tay
        }
    }

    private void addEvents() {
        btnThem.addActionListener(e -> addHoaDon());
        btnSua.addActionListener(e -> editHoaDon());
        btnXoa.addActionListener(e -> deleteHoaDon());
        btnLamMoi.addActionListener(e -> clearForm());
        btnTimKiem.addActionListener(e -> searchHoaDon());
        txtTimKiem.addActionListener(e -> searchHoaDon());
        btnHienTatCa.addActionListener(e -> {
            txtTimKiem.setText("");
            loadDuLieu();
        });
        btnLoc.addActionListener(e -> filterHoaDon());
        btnTinhTien.addActionListener(e -> calcTongTien());
        btnThuTien.addActionListener(e -> openThuTienDialog());
        btnInHoaDon.addActionListener(e -> printHoaDon());
        btnThemDichVu.addActionListener(e -> addDichVu());
        btnXoaDichVu.addActionListener(e -> removeDichVu());
        cboHopDong.addActionListener(e -> fillTuHopDong());
        tblHoaDon.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblHoaDon.getSelectedRow() >= 0) {
                fillForm(tblHoaDon.getSelectedRow());
            }
        });
    }

    // ============================================================ XỬ LÝ (TODO: bạn viết)
    /** Nạp hợp đồng còn hạn vào cboHopDong và dịch vụ vào cboDichVu. */
    private void loadCombobox() {
        // TODO: lấy từ HopDongDAO / DichVuDAO rồi addItem
    }

    /** Đổ danh sách hóa đơn lên bảng modelHoaDon. */
    private void loadDuLieu() {
        // TODO: modelHoaDon.setRowCount(0); DAO.getAll(); addRow
    }

    /** Chọn hợp đồng thì tự điền phòng, tiền phòng, chỉ số cũ (= số mới tháng trước), đơn giá điện/nước từ CauHinh. */
    private void fillTuHopDong() {
        // TODO
    }

    private void fillForm(int row) {
        // TODO: đổ dòng đang chọn lên ô nhập và bảng dịch vụ
    }

    private void clearForm() {
        // TODO: xóa trắng ô nhập, modelChiTietDV.setRowCount(0), đặt lại lblPhiDV, lblTong
    }

    private boolean validateInput() {
        // TODO: số mới >= số cũ, đã chọn hợp đồng, chưa có hóa đơn cùng hợp đồng cùng tháng
        return true;
    }

    /** Tính PhiDV và Tong theo công thức ở đầu file, hiển thị lên lblPhiDV và lblTong. */
    private void calcTongTien() {
        // TODO
        ThongBao.showInfo(this, "TODO: chưa làm chức năng Tính tiền");
    }

    private void addDichVu() {
        // TODO: thêm dòng vào modelChiTietDV (dịch vụ, số lượng, đơn giá), rồi calcTongTien()
        ThongBao.showInfo(this, "TODO: chưa làm chức năng Thêm dịch vụ");
    }

    private void removeDichVu() {
        // TODO: bỏ dòng đang chọn trong tblChiTietDV, rồi calcTongTien()
        ThongBao.showInfo(this, "TODO: chưa làm chức năng Bỏ dịch vụ");
    }

    private void addHoaDon() {
        // TODO: validateInput() -> calcTongTien() -> lưu HoaDon + ChiTietDichVu trong 1 transaction -> loadDuLieu()
        ThongBao.showInfo(this, "TODO: chưa làm chức năng Thêm");
    }

    private void editHoaDon() {
        // TODO
        ThongBao.showInfo(this, "TODO: chưa làm chức năng Sửa");
    }

    private void deleteHoaDon() {
        // TODO: chỉ cho xóa hóa đơn 'Chưa thu'; ThongBao.confirm trước khi xóa
        ThongBao.showInfo(this, "TODO: chưa làm chức năng Xóa");
    }

    private void searchHoaDon() {
        // TODO: tìm theo mã hóa đơn, mã HĐ, phòng, trạng thái
        ThongBao.showInfo(this, "TODO: chưa làm chức năng Tìm kiếm");
    }

    private void filterHoaDon() {
        // TODO: lọc theo cboLocTrangThai và txtLocThang
        ThongBao.showInfo(this, "TODO: chưa làm chức năng Lọc");
    }

    private void openThuTienDialog() {
        // TODO: mở dialog thu tiền cho hóa đơn đang chọn (dùng chung với ThanhToanPanel)
        ThongBao.showInfo(this, "TODO: chưa làm chức năng Thu tiền");
    }

    private void printHoaDon() {
        // TODO: xem trước và xuất PDF (OpenPDF)
        ThongBao.showInfo(this, "TODO: chưa làm chức năng In hóa đơn");
    }
}
