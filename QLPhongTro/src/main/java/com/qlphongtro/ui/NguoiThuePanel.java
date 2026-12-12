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
 * Trang quản lý người thuê (bảng NguoiThue).
 * GIAO DIỆN ĐÃ DỰNG SẴN. TV3 chỉ cần viết phần xử lý trong các hàm có chữ TODO
 * (và tạo Model + DAO của bảng này). Bố cục chuẩn: trên = tìm kiếm, giữa = bảng, dưới = ô nhập + nút.
 * @author TV3
 */
public class NguoiThuePanel extends JPanel {
    // ---- Tìm kiếm / lọc
    private final JTextField txtTimKiem = new JTextField(20);
    private final JButton btnTimKiem = new JButton("Tìm kiếm");
    private final JButton btnHienTatCa = new JButton("Hiện tất cả");

    // ---- Bảng
    private final DefaultTableModel modelNguoiThue = UiHelper.taoModel("Mã người", "Họ tên", "SĐT", "CCCD", "Địa chỉ", "Phòng đang thuê");
    private final JTable tblNguoiThue = UiHelper.taoBang(modelNguoiThue);

    // ---- Ô nhập
    private final JTextField txtMaNguoi = new JTextField(14);
    private final JTextField txtHoTen = new JTextField(14);
    private final JTextField txtSdt = new JTextField(14);
    private final JTextField txtCccd = new JTextField(14);
    private final JTextField txtDiaChi = new JTextField(14);

    // ---- Nút
    private final JButton btnThem = new JButton("Thêm");
    private final JButton btnSua = new JButton("Sửa");
    private final JButton btnXoa = new JButton("Xóa");
    private final JButton btnLamMoi = new JButton("Làm mới");
    private final JButton btnLichSuThue = new JButton("Lịch sử thuê");

    public NguoiThuePanel() {
        buildUI();
        addEvents();
        loadDuLieu();
    }

    // ============================================================ GIAO DIỆN (đã xong)
    private void buildUI() {
        setLayout(new BorderLayout(8, 8));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel pnlTren = new JPanel(new BorderLayout());
        pnlTren.add(UiHelper.tieuDe("QUẢN LÝ NGƯỜI THUÊ"), BorderLayout.WEST);
        JPanel pnlTimKiem = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnlTimKiem.add(txtTimKiem);
        pnlTimKiem.add(btnTimKiem);
        pnlTimKiem.add(btnHienTatCa);
        pnlTren.add(pnlTimKiem, BorderLayout.EAST);
        add(pnlTren, BorderLayout.NORTH);

        add(new JScrollPane(tblNguoiThue), BorderLayout.CENTER);

        JPanel pnlDuoi = new JPanel(new BorderLayout());
        pnlDuoi.add(UiHelper.formLuoi(3, "Mã người thuê", txtMaNguoi, "Họ tên", txtHoTen, "Số điện thoại", txtSdt, "CCCD", txtCccd, "Địa chỉ", txtDiaChi), BorderLayout.CENTER);
        pnlDuoi.add(UiHelper.hangNut(btnThem, btnSua, btnXoa, btnLamMoi, btnLichSuThue), BorderLayout.SOUTH);
        add(pnlDuoi, BorderLayout.SOUTH);
        txtMaNguoi.setEditable(false);
    }

    private void addEvents() {
        btnThem.addActionListener(e -> addNguoiThue());
        btnSua.addActionListener(e -> editNguoiThue());
        btnXoa.addActionListener(e -> deleteNguoiThue());
        btnLamMoi.addActionListener(e -> clearForm());
        btnTimKiem.addActionListener(e -> searchNguoiThue());
        txtTimKiem.addActionListener(e -> searchNguoiThue());
        btnHienTatCa.addActionListener(e -> {
            txtTimKiem.setText("");
            loadDuLieu();
        });
        btnLichSuThue.addActionListener(e -> openLichSuThue());
        tblNguoiThue.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblNguoiThue.getSelectedRow() >= 0) {
                fillForm(tblNguoiThue.getSelectedRow());
            }
        });
    }

    // ============================================================ XỬ LÝ (TODO: bạn viết)
    /** Đổ dữ liệu từ DAO lên bảng modelNguoiThue. */
    private void loadDuLieu() {
        // TODO: modelNguoiThue.setRowCount(0); gọi DAO.getAll(); addRow từng bản ghi
    }

    /** Đổ dòng đang chọn lên các ô nhập. */
    private void fillForm(int row) {
        // TODO: đọc modelNguoiThue.getValueAt(row, cột) rồi setText / setSelectedItem cho từng ô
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

    private void addNguoiThue() {
        // TODO (Thêm): validateInput() -> tạo đối tượng -> DAO.insert -> thông báo -> loadDuLieu() -> clearForm()
        ThongBao.showInfo(this, "TODO: chưa làm chức năng Thêm");
    }

    private void editNguoiThue() {
        // TODO (Sửa): chọn dòng -> validateInput() -> DAO.update -> loadDuLieu() -> clearForm()
        ThongBao.showInfo(this, "TODO: chưa làm chức năng Sửa");
    }

    private void deleteNguoiThue() {
        // TODO (Xóa): chọn dòng -> ThongBao.confirm -> DAO.delete (bắt lỗi khóa ngoại) -> loadDuLieu()
        ThongBao.showInfo(this, "TODO: chưa làm chức năng Xóa");
    }

    private void searchNguoiThue() {
        // TODO (Tìm kiếm): đọc txtTimKiem -> DAO.search -> hiển thị lên bảng
        ThongBao.showInfo(this, "TODO: chưa làm chức năng Tìm kiếm");
    }

    private void openLichSuThue() {
        // TODO: hiện các hợp đồng đã và đang có của người thuê đang chọn
        ThongBao.showInfo(this, "TODO: chưa làm chức năng này");
    }

}
