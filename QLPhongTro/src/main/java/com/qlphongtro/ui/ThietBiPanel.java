package com.qlphongtro.ui;

import com.qlphongtro.util.ThongBao;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Trang quản lý thiết bị trong phòng (bảng ThietBi).
 * GIAO DIỆN ĐÃ DỰNG SẴN. TV2 chỉ cần viết phần xử lý trong các hàm có chữ TODO
 * (và tạo Model + DAO của bảng này). Bố cục chuẩn: trên = tìm kiếm, giữa = bảng, dưới = ô nhập + nút.
 * @author TV2
 */
public class ThietBiPanel extends JPanel {
    // ---- Tìm kiếm / lọc
    private final JTextField txtTimKiem = new JTextField(20);
    private final JButton btnTimKiem = new JButton("Tìm kiếm");
    private final JButton btnHienTatCa = new JButton("Hiện tất cả");
    private final JComboBox<String> cboLocPhong = new JComboBox<>(new String[]{"Tất cả phòng"});
    private final JLabel lblSoThietBiHong = new JLabel("Thiết bị hỏng: 0");

    // ---- Bảng
    private final DefaultTableModel modelThietBi = UiHelper.taoModel("Mã TB", "Phòng", "Tên thiết bị", "Số lượng", "Tình trạng", "Ngày nhập", "Ghi chú");
    private final JTable tblThietBi = UiHelper.taoBang(modelThietBi);

    // ---- Ô nhập
    private final JTextField txtMaTB = new JTextField(14);
    private final JComboBox<String> cboPhong = new JComboBox<>(new String[]{"(chọn phòng)"});
    private final JTextField txtTenTB = new JTextField(14);
    private final JTextField txtSoLuong = new JTextField(14);
    private final JComboBox<String> cboTinhTrang = new JComboBox<>(new String[]{"Tốt", "Hỏng", "Đang sửa"});
    private final JSpinner spnNgayNhap = UiHelper.taoNgay();
    private final JTextField txtGhiChu = new JTextField(14);

    // ---- Nút
    private final JButton btnThem = new JButton("Thêm");
    private final JButton btnSua = new JButton("Sửa");
    private final JButton btnXoa = new JButton("Xóa");
    private final JButton btnLamMoi = new JButton("Làm mới");
    private final JButton btnDatTot = new JButton("Đặt: Tốt");
    private final JButton btnDatHong = new JButton("Đặt: Hỏng");
    private final JButton btnDatDangSua = new JButton("Đặt: Đang sửa");

    public ThietBiPanel() {
        buildUI();
        addEvents();
        loadComboPhong();
        loadDuLieu();
    }

    // ============================================================ GIAO DIỆN (đã xong)
    private void buildUI() {
        setLayout(new BorderLayout(8, 8));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel pnlTren = new JPanel(new BorderLayout());
        pnlTren.add(UiHelper.tieuDe("QUẢN LÝ THIẾT BỊ"), BorderLayout.WEST);
        JPanel pnlTimKiem = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnlTimKiem.add(txtTimKiem);
        pnlTimKiem.add(btnTimKiem);
        pnlTimKiem.add(btnHienTatCa);
        pnlTren.add(pnlTimKiem, BorderLayout.EAST);
        JPanel pnlLoc = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pnlLoc.add(new JLabel("Lọc theo phòng:"));
        pnlLoc.add(cboLocPhong);
        pnlLoc.add(lblSoThietBiHong);
        JPanel pnlDau = new JPanel(new BorderLayout());
        pnlDau.add(pnlTren, BorderLayout.NORTH);
        pnlDau.add(pnlLoc, BorderLayout.SOUTH);
        add(pnlDau, BorderLayout.NORTH);

        add(new JScrollPane(tblThietBi), BorderLayout.CENTER);

        JPanel pnlDuoi = new JPanel(new BorderLayout());
        pnlDuoi.add(UiHelper.formLuoi(3, "Mã thiết bị", txtMaTB, "Phòng", cboPhong, "Tên thiết bị", txtTenTB, "Số lượng", txtSoLuong, "Tình trạng", cboTinhTrang, "Ngày nhập", spnNgayNhap, "Ghi chú", txtGhiChu), BorderLayout.CENTER);
        pnlDuoi.add(UiHelper.hangNut(btnThem, btnSua, btnXoa, btnLamMoi, btnDatTot, btnDatHong, btnDatDangSua), BorderLayout.SOUTH);
        add(pnlDuoi, BorderLayout.SOUTH);
        txtMaTB.setEditable(false);
    }

    private void addEvents() {
        btnThem.addActionListener(e -> addThietBi());
        btnSua.addActionListener(e -> editThietBi());
        btnXoa.addActionListener(e -> deleteThietBi());
        btnLamMoi.addActionListener(e -> clearForm());
        btnTimKiem.addActionListener(e -> searchThietBi());
        txtTimKiem.addActionListener(e -> searchThietBi());
        btnHienTatCa.addActionListener(e -> {
            txtTimKiem.setText("");
            loadDuLieu();
        });
        btnDatTot.addActionListener(e -> setTinhTrangTot());
        btnDatHong.addActionListener(e -> setTinhTrangHong());
        btnDatDangSua.addActionListener(e -> setTinhTrangDangSua());
        tblThietBi.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblThietBi.getSelectedRow() >= 0) {
                fillForm(tblThietBi.getSelectedRow());
            }
        });
    }

    // ============================================================ XỬ LÝ (TODO: bạn viết)
    /** Nạp danh sách phòng vào cboPhong và cboLocPhong. */
    private void loadComboPhong() {
        // TODO: lấy dữ liệu từ DAO rồi addItem vào combobox
    }

    /** Đổ dữ liệu từ DAO lên bảng modelThietBi. */
    private void loadDuLieu() {
        // TODO: modelThietBi.setRowCount(0); gọi DAO.getAll(); addRow từng bản ghi
    }

    /** Đổ dòng đang chọn lên các ô nhập. */
    private void fillForm(int row) {
        // TODO: đọc modelThietBi.getValueAt(row, cột) rồi setText / setSelectedItem cho từng ô
    }

    /** Xóa trắng các ô nhập (nút Làm mới). */
    private void clearForm() {
        // TODO: setText("") cho các ô, đưa combobox về mục đầu, tbl.clearSelection()
    }

    /** Kiểm tra các ô nhập, báo lỗi bằng ThongBao.showError và trả về false nếu sai. */
    private boolean validateInput() {
        // TODO: kiểm tra rỗng / đúng định dạng (dùng Validator)
        return true;
    }

    private void addThietBi() {
        // TODO (Thêm): validateInput() -> tạo đối tượng -> DAO.insert -> thông báo -> loadDuLieu() -> clearForm()
        ThongBao.showInfo(this, "TODO: chưa làm chức năng Thêm");
    }

    private void editThietBi() {
        // TODO (Sửa): chọn dòng -> validateInput() -> DAO.update -> loadDuLieu() -> clearForm()
        ThongBao.showInfo(this, "TODO: chưa làm chức năng Sửa");
    }

    private void deleteThietBi() {
        // TODO (Xóa): chọn dòng -> ThongBao.confirm -> DAO.delete (bắt lỗi khóa ngoại) -> loadDuLieu()
        ThongBao.showInfo(this, "TODO: chưa làm chức năng Xóa");
    }

    private void searchThietBi() {
        // TODO (Tìm kiếm): đọc txtTimKiem -> DAO.search -> hiển thị lên bảng
        ThongBao.showInfo(this, "TODO: chưa làm chức năng Tìm kiếm");
    }

    private void setTinhTrangTot() {
        // TODO: đổi tình trạng thiết bị đang chọn thành 'Tốt'
        ThongBao.showInfo(this, "TODO: chưa làm chức năng này");
    }

    private void setTinhTrangHong() {
        // TODO: đổi thành 'Hỏng'
        ThongBao.showInfo(this, "TODO: chưa làm chức năng này");
    }

    private void setTinhTrangDangSua() {
        // TODO: đổi thành 'Đang sửa'
        ThongBao.showInfo(this, "TODO: chưa làm chức năng này");
    }

}
