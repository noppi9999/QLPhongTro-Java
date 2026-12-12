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
 * Trang báo và xử lý sự cố (bảng SuCo).
 * GIAO DIỆN ĐÃ DỰNG SẴN. TV2 chỉ cần viết phần xử lý trong các hàm có chữ TODO
 * (và tạo Model + DAO của bảng này). Bố cục chuẩn: trên = tìm kiếm, giữa = bảng, dưới = ô nhập + nút.
 * @author TV2
 */
public class SuCoPanel extends JPanel {
    // ---- Tìm kiếm / lọc
    private final JTextField txtTimKiem = new JTextField(20);
    private final JButton btnTimKiem = new JButton("Tìm kiếm");
    private final JButton btnHienTatCa = new JButton("Hiện tất cả");
    private final JComboBox<String> cboLocTrangThai = new JComboBox<>(new String[]{"Tất cả", "Chờ xử lý", "Đang xử lý", "Đã xong"});

    // ---- Bảng
    private final DefaultTableModel modelSuCo = UiHelper.taoModel("Mã sự cố", "Phòng", "Người báo", "Tiêu đề", "Ngày báo", "Ngày xong", "Chi phí", "Trạng thái");
    private final JTable tblSuCo = UiHelper.taoBang(modelSuCo);

    // ---- Ô nhập
    private final JTextField txtMaSuCo = new JTextField(14);
    private final JComboBox<String> cboPhong = new JComboBox<>(new String[]{"(chọn phòng)"});
    private final JComboBox<String> cboNguoiBao = new JComboBox<>(new String[]{"(không chọn)"});
    private final JTextField txtTieuDe = new JTextField(14);
    private final JTextField txtChiPhi = new JTextField(14);
    private final JComboBox<String> cboTrangThai = new JComboBox<>(new String[]{"Chờ xử lý", "Đang xử lý", "Đã xong"});
    private final JTextArea txaMoTa = new JTextArea(2, 14);

    // ---- Nút
    private final JButton btnThem = new JButton("Thêm");
    private final JButton btnSua = new JButton("Sửa");
    private final JButton btnXoa = new JButton("Xóa");
    private final JButton btnLamMoi = new JButton("Làm mới");
    private final JButton btnChuyenTrangThai = new JButton("Chuyển trạng thái tiếp");

    public SuCoPanel() {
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
        pnlTren.add(UiHelper.tieuDe("QUẢN LÝ SỰ CỐ"), BorderLayout.WEST);
        JPanel pnlTimKiem = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnlTimKiem.add(txtTimKiem);
        pnlTimKiem.add(btnTimKiem);
        pnlTimKiem.add(btnHienTatCa);
        pnlTren.add(pnlTimKiem, BorderLayout.EAST);
        JPanel pnlLoc = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pnlLoc.add(new JLabel("Lọc theo trạng thái:"));
        pnlLoc.add(cboLocTrangThai);
        JPanel pnlDau = new JPanel(new BorderLayout());
        pnlDau.add(pnlTren, BorderLayout.NORTH);
        pnlDau.add(pnlLoc, BorderLayout.SOUTH);
        add(pnlDau, BorderLayout.NORTH);

        add(new JScrollPane(tblSuCo), BorderLayout.CENTER);

        JPanel pnlDuoi = new JPanel(new BorderLayout());
        pnlDuoi.add(UiHelper.formLuoi(3, "Mã sự cố", txtMaSuCo, "Phòng", cboPhong, "Người báo", cboNguoiBao, "Tiêu đề", txtTieuDe, "Chi phí sửa (đ)", txtChiPhi, "Trạng thái", cboTrangThai, "Mô tả", new JScrollPane(txaMoTa)), BorderLayout.CENTER);
        pnlDuoi.add(UiHelper.hangNut(btnThem, btnSua, btnXoa, btnLamMoi, btnChuyenTrangThai), BorderLayout.SOUTH);
        add(pnlDuoi, BorderLayout.SOUTH);
        txtMaSuCo.setEditable(false);
    }

    private void addEvents() {
        btnThem.addActionListener(e -> addSuCo());
        btnSua.addActionListener(e -> editSuCo());
        btnXoa.addActionListener(e -> deleteSuCo());
        btnLamMoi.addActionListener(e -> clearForm());
        btnTimKiem.addActionListener(e -> searchSuCo());
        txtTimKiem.addActionListener(e -> searchSuCo());
        btnHienTatCa.addActionListener(e -> {
            txtTimKiem.setText("");
            loadDuLieu();
        });
        btnChuyenTrangThai.addActionListener(e -> nextTrangThaiSuCo());
        tblSuCo.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblSuCo.getSelectedRow() >= 0) {
                fillForm(tblSuCo.getSelectedRow());
            }
        });
    }

    // ============================================================ XỬ LÝ (TODO: bạn viết)
    /** Nạp danh sách phòng và người thuê vào cboPhong, cboNguoiBao. */
    private void loadCombobox() {
        // TODO: lấy dữ liệu từ DAO rồi addItem vào combobox
    }

    /** Đổ dữ liệu từ DAO lên bảng modelSuCo. */
    private void loadDuLieu() {
        // TODO: modelSuCo.setRowCount(0); gọi DAO.getAll(); addRow từng bản ghi
    }

    /** Đổ dòng đang chọn lên các ô nhập. */
    private void fillForm(int row) {
        // TODO: đọc modelSuCo.getValueAt(row, cột) rồi setText / setSelectedItem cho từng ô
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

    private void addSuCo() {
        // TODO (Thêm): validateInput() -> tạo đối tượng -> DAO.insert -> thông báo -> loadDuLieu() -> clearForm()
        ThongBao.showInfo(this, "TODO: chưa làm chức năng Thêm");
    }

    private void editSuCo() {
        // TODO (Sửa): chọn dòng -> validateInput() -> DAO.update -> loadDuLieu() -> clearForm()
        ThongBao.showInfo(this, "TODO: chưa làm chức năng Sửa");
    }

    private void deleteSuCo() {
        // TODO (Xóa): chọn dòng -> ThongBao.confirm -> DAO.delete (bắt lỗi khóa ngoại) -> loadDuLieu()
        ThongBao.showInfo(this, "TODO: chưa làm chức năng Xóa");
    }

    private void searchSuCo() {
        // TODO (Tìm kiếm): đọc txtTimKiem -> DAO.search -> hiển thị lên bảng
        ThongBao.showInfo(this, "TODO: chưa làm chức năng Tìm kiếm");
    }

    private void nextTrangThaiSuCo() {
        // TODO: Chờ xử lý -> Đang xử lý -> Đã xong; khi Đã xong thì ghi NgayXong = hôm nay
        ThongBao.showInfo(this, "TODO: chưa làm chức năng này");
    }

}
