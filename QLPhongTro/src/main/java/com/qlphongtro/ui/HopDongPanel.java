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
 * Trang quản lý hợp đồng (bảng HopDong).
 * GIAO DIỆN ĐÃ DỰNG SẴN. TV3 chỉ cần viết phần xử lý trong các hàm có chữ TODO
 * (và tạo Model + DAO của bảng này). Bố cục chuẩn: trên = tìm kiếm, giữa = bảng, dưới = ô nhập + nút.
 * @author TV3
 */
public class HopDongPanel extends JPanel {
    // ---- Tìm kiếm / lọc
    private final JTextField txtTimKiem = new JTextField(20);
    private final JButton btnTimKiem = new JButton("Tìm kiếm");
    private final JButton btnHienTatCa = new JButton("Hiện tất cả");
    private final JButton btnSapHetHan = new JButton("Chỉ hiện HĐ sắp hết hạn");

    // ---- Bảng
    private final DefaultTableModel modelHopDong = UiHelper.taoModel("Mã HĐ", "Mã phòng", "Người thuê", "Ngày bắt đầu", "Ngày kết thúc", "Tiền cọc", "Trạng thái");
    private final JTable tblHopDong = UiHelper.taoBang(modelHopDong);

    // ---- Ô nhập
    private final JTextField txtMaHD = new JTextField(14);
    private final JComboBox<String> cboPhong = new JComboBox<>(new String[]{"(chọn phòng)"});
    private final JComboBox<String> cboNguoiThue = new JComboBox<>(new String[]{"(chọn người thuê)"});
    private final JSpinner spnDayStart = UiHelper.taoNgay();
    private final JSpinner spnDayEnd = UiHelper.taoNgay();
    private final JTextField txtTienCoc = new JTextField(14);
    private final JComboBox<String> cboTrangThai = new JComboBox<>(new String[]{"Còn hạn", "Hết hạn"});

    // ---- Nút
    private final JButton btnThem = new JButton("Thêm");
    private final JButton btnSua = new JButton("Sửa");
    private final JButton btnXoa = new JButton("Xóa");
    private final JButton btnLamMoi = new JButton("Làm mới");
    private final JButton btnGiaHan = new JButton("Gia hạn");
    private final JButton btnThanhLy = new JButton("Thanh lý");

    public HopDongPanel() {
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
        pnlTren.add(UiHelper.tieuDe("QUẢN LÝ HỢP ĐỒNG"), BorderLayout.WEST);
        JPanel pnlTimKiem = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnlTimKiem.add(txtTimKiem);
        pnlTimKiem.add(btnTimKiem);
        pnlTimKiem.add(btnHienTatCa);
        pnlTren.add(pnlTimKiem, BorderLayout.EAST);
        JPanel pnlLoc = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pnlLoc.add(btnSapHetHan);
        JPanel pnlDau = new JPanel(new BorderLayout());
        pnlDau.add(pnlTren, BorderLayout.NORTH);
        pnlDau.add(pnlLoc, BorderLayout.SOUTH);
        add(pnlDau, BorderLayout.NORTH);

        add(new JScrollPane(tblHopDong), BorderLayout.CENTER);

        JPanel pnlDuoi = new JPanel(new BorderLayout());
        pnlDuoi.add(UiHelper.formLuoi(3, "Mã hợp đồng", txtMaHD, "Phòng (chỉ phòng trống)", cboPhong, "Người thuê", cboNguoiThue, "Ngày bắt đầu", spnDayStart, "Ngày kết thúc", spnDayEnd, "Tiền cọc (đ)", txtTienCoc, "Trạng thái", cboTrangThai), BorderLayout.CENTER);
        pnlDuoi.add(UiHelper.hangNut(btnThem, btnSua, btnXoa, btnLamMoi, btnGiaHan, btnThanhLy), BorderLayout.SOUTH);
        add(pnlDuoi, BorderLayout.SOUTH);
        txtMaHD.setEditable(false);
    }

    private void addEvents() {
        btnThem.addActionListener(e -> addHopDong());
        btnSua.addActionListener(e -> editHopDong());
        btnXoa.addActionListener(e -> deleteHopDong());
        btnLamMoi.addActionListener(e -> clearForm());
        btnTimKiem.addActionListener(e -> searchHopDong());
        txtTimKiem.addActionListener(e -> searchHopDong());
        btnHienTatCa.addActionListener(e -> {
            txtTimKiem.setText("");
            loadDuLieu();
        });
        btnGiaHan.addActionListener(e -> openGiaHanDialog());
        btnThanhLy.addActionListener(e -> openThanhLyDialog());
        btnSapHetHan.addActionListener(e -> filterSapHetHan());
        tblHopDong.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblHopDong.getSelectedRow() >= 0) {
                fillForm(tblHopDong.getSelectedRow());
            }
        });
    }

    // ============================================================ XỬ LÝ (TODO: bạn viết)
    /** Nạp phòng Trống vào cboPhong và người thuê vào cboNguoiThue. */
    private void loadCombobox() {
        // TODO: lấy dữ liệu từ DAO rồi addItem vào combobox
    }

    /** Đổ dữ liệu từ DAO lên bảng modelHopDong. */
    private void loadDuLieu() {
        // TODO: modelHopDong.setRowCount(0); gọi DAO.getAll(); addRow từng bản ghi
    }

    /** Đổ dòng đang chọn lên các ô nhập. */
    private void fillForm(int row) {
        // TODO: đọc modelHopDong.getValueAt(row, cột) rồi setText / setSelectedItem cho từng ô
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

    private void addHopDong() {
        // TODO (Thêm): validateInput() -> tạo đối tượng -> DAO.insert -> thông báo -> loadDuLieu() -> clearForm()
        ThongBao.showInfo(this, "TODO: chưa làm chức năng Thêm");
    }

    private void editHopDong() {
        // TODO (Sửa): chọn dòng -> validateInput() -> DAO.update -> loadDuLieu() -> clearForm()
        ThongBao.showInfo(this, "TODO: chưa làm chức năng Sửa");
    }

    private void deleteHopDong() {
        // TODO (Xóa): chọn dòng -> ThongBao.confirm -> DAO.delete (bắt lỗi khóa ngoại) -> loadDuLieu()
        ThongBao.showInfo(this, "TODO: chưa làm chức năng Xóa");
    }

    private void searchHopDong() {
        // TODO (Tìm kiếm): đọc txtTimKiem -> DAO.search -> hiển thị lên bảng
        ThongBao.showInfo(this, "TODO: chưa làm chức năng Tìm kiếm");
    }

    private void openGiaHanDialog() {
        // TODO: mở dialog chọn ngày kết thúc mới, cập nhật DayEnd
        ThongBao.showInfo(this, "TODO: chưa làm chức năng này");
    }

    private void openThanhLyDialog() {
        // TODO: mở dialog ngày trả phòng + tiền cọc hoàn lại; HĐ -> Hết hạn, phòng -> Trống
        ThongBao.showInfo(this, "TODO: chưa làm chức năng này");
    }

    private void filterSapHetHan() {
        // TODO: chỉ hiện HĐ còn hạn và sắp hết hạn trong CauHinh.SoNgayCanhBao ngày
        ThongBao.showInfo(this, "TODO: chưa làm chức năng này");
    }

}
