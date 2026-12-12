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
 * Trang quản lý phòng trọ (bảng PhongTro).
 * GIAO DIỆN ĐÃ DỰNG SẴN. TV2 chỉ cần viết phần xử lý trong các hàm có chữ TODO
 * (và tạo Model + DAO của bảng này). Bố cục chuẩn: trên = tìm kiếm, giữa = bảng, dưới = ô nhập + nút.
 * @author TV2
 */
public class PhongTroPanel extends JPanel {
    // ---- Tìm kiếm / lọc
    private final JTextField txtTimKiem = new JTextField(20);
    private final JButton btnTimKiem = new JButton("Tìm kiếm");
    private final JButton btnHienTatCa = new JButton("Hiện tất cả");
    private final JComboBox<String> cboLocTrangThai = new JComboBox<>(new String[]{"Tất cả", "Trống", "Đang thuê"});
    private final JTextField txtGiaTu = new JTextField(8);
    private final JTextField txtGiaDen = new JTextField(8);
    private final JButton btnLoc = new JButton("Lọc");

    // ---- Bảng
    private final DefaultTableModel modelPhongTro = UiHelper.taoModel("Mã phòng", "Tên phòng", "Diện tích (m²)", "Giá phòng", "Tối đa", "Hiện tại", "Trạng thái");
    private final JTable tblPhongTro = UiHelper.taoBang(modelPhongTro);

    // ---- Ô nhập
    private final JTextField txtMaPhong = new JTextField(14);
    private final JTextField txtTenPhong = new JTextField(14);
    private final JTextField txtDienTich = new JTextField(14);
    private final JTextField txtGiaPhong = new JTextField(14);
    private final JTextField txtToiDa = new JTextField(14);
    private final JComboBox<String> cboTrangThai = new JComboBox<>(new String[]{"Trống", "Đang thuê"});

    // ---- Nút
    private final JButton btnThem = new JButton("Thêm");
    private final JButton btnSua = new JButton("Sửa");
    private final JButton btnXoa = new JButton("Xóa");
    private final JButton btnLamMoi = new JButton("Làm mới");
    private final JButton btnXemChiTiet = new JButton("Xem chi tiết");

    public PhongTroPanel() {
        buildUI();
        addEvents();
        loadDuLieu();
    }

    // ============================================================ GIAO DIỆN (đã xong)
    private void buildUI() {
        setLayout(new BorderLayout(8, 8));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel pnlTren = new JPanel(new BorderLayout());
        pnlTren.add(UiHelper.tieuDe("QUẢN LÝ PHÒNG TRỌ"), BorderLayout.WEST);
        JPanel pnlTimKiem = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnlTimKiem.add(txtTimKiem);
        pnlTimKiem.add(btnTimKiem);
        pnlTimKiem.add(btnHienTatCa);
        pnlTren.add(pnlTimKiem, BorderLayout.EAST);
        JPanel pnlLoc = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pnlLoc.add(new JLabel("Trạng thái:"));
        pnlLoc.add(cboLocTrangThai);
        pnlLoc.add(new JLabel("Giá từ:"));
        pnlLoc.add(txtGiaTu);
        pnlLoc.add(new JLabel("đến:"));
        pnlLoc.add(txtGiaDen);
        pnlLoc.add(btnLoc);
        JPanel pnlDau = new JPanel(new BorderLayout());
        pnlDau.add(pnlTren, BorderLayout.NORTH);
        pnlDau.add(pnlLoc, BorderLayout.SOUTH);
        add(pnlDau, BorderLayout.NORTH);

        add(new JScrollPane(tblPhongTro), BorderLayout.CENTER);

        JPanel pnlDuoi = new JPanel(new BorderLayout());
        pnlDuoi.add(UiHelper.formLuoi(3, "Mã phòng", txtMaPhong, "Tên phòng", txtTenPhong, "Diện tích (m²)", txtDienTich, "Giá phòng (đ/tháng)", txtGiaPhong, "Số người tối đa", txtToiDa, "Trạng thái", cboTrangThai), BorderLayout.CENTER);
        pnlDuoi.add(UiHelper.hangNut(btnThem, btnSua, btnXoa, btnLamMoi, btnXemChiTiet), BorderLayout.SOUTH);
        add(pnlDuoi, BorderLayout.SOUTH);
    }

    private void addEvents() {
        btnThem.addActionListener(e -> addPhongTro());
        btnSua.addActionListener(e -> editPhongTro());
        btnXoa.addActionListener(e -> deletePhongTro());
        btnLamMoi.addActionListener(e -> clearForm());
        btnTimKiem.addActionListener(e -> searchPhongTro());
        txtTimKiem.addActionListener(e -> searchPhongTro());
        btnHienTatCa.addActionListener(e -> {
            txtTimKiem.setText("");
            loadDuLieu();
        });
        btnXemChiTiet.addActionListener(e -> openChiTietPhongDialog());
        btnLoc.addActionListener(e -> filterPhongTro());
        tblPhongTro.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblPhongTro.getSelectedRow() >= 0) {
                fillForm(tblPhongTro.getSelectedRow());
            }
        });
    }

    // ============================================================ XỬ LÝ (TODO: bạn viết)
    /** Đổ dữ liệu từ DAO lên bảng modelPhongTro. */
    private void loadDuLieu() {
        // TODO: modelPhongTro.setRowCount(0); gọi DAO.getAll(); addRow từng bản ghi
    }

    /** Đổ dòng đang chọn lên các ô nhập. */
    private void fillForm(int row) {
        // TODO: đọc modelPhongTro.getValueAt(row, cột) rồi setText / setSelectedItem cho từng ô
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

    private void addPhongTro() {
        // TODO (Thêm): validateInput() -> tạo đối tượng -> DAO.insert -> thông báo -> loadDuLieu() -> clearForm()
        ThongBao.showInfo(this, "TODO: chưa làm chức năng Thêm");
    }

    private void editPhongTro() {
        // TODO (Sửa): chọn dòng -> validateInput() -> DAO.update -> loadDuLieu() -> clearForm()
        ThongBao.showInfo(this, "TODO: chưa làm chức năng Sửa");
    }

    private void deletePhongTro() {
        // TODO (Xóa): chọn dòng -> ThongBao.confirm -> DAO.delete (bắt lỗi khóa ngoại) -> loadDuLieu()
        ThongBao.showInfo(this, "TODO: chưa làm chức năng Xóa");
    }

    private void searchPhongTro() {
        // TODO (Tìm kiếm): đọc txtTimKiem -> DAO.search -> hiển thị lên bảng
        ThongBao.showInfo(this, "TODO: chưa làm chức năng Tìm kiếm");
    }

    private void filterPhongTro() {
        // TODO: đọc cboLocTrangThai + txtGiaTu/txtGiaDen -> lọc theo DAO (gắn vào nút btnLoc)
        ThongBao.showInfo(this, "TODO: chưa làm chức năng này");
    }

    private void openChiTietPhongDialog() {
        // TODO: mở dialog ChiTietPhongDialog: người đang thuê, hợp đồng, thiết bị, sự cố của phòng đang chọn
        ThongBao.showInfo(this, "TODO: chưa làm chức năng này");
    }

}
