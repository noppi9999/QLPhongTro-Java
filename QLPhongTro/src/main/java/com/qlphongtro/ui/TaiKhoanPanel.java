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
 * Trang quản lý tài khoản, chỉ Admin vào được (bảng TaiKhoan).
 * GIAO DIỆN ĐÃ DỰNG SẴN. TV1 chỉ cần viết phần xử lý trong các hàm có chữ TODO
 * (và tạo Model + DAO của bảng này). Bố cục chuẩn: trên = tìm kiếm, giữa = bảng, dưới = ô nhập + nút.
 * @author TV1
 */
public class TaiKhoanPanel extends JPanel {
    // ---- Tìm kiếm / lọc
    private final JTextField txtTimKiem = new JTextField(20);
    private final JButton btnTimKiem = new JButton("Tìm kiếm");
    private final JButton btnHienTatCa = new JButton("Hiện tất cả");

    // ---- Bảng
    private final DefaultTableModel modelTaiKhoan = UiHelper.taoModel("Mã TK", "Tên đăng nhập", "Họ tên", "Email", "SĐT", "Vai trò", "Ngày tạo");
    private final JTable tblTaiKhoan = UiHelper.taoBang(modelTaiKhoan);

    // ---- Ô nhập
    private final JTextField txtMaTK = new JTextField(14);
    private final JTextField txtTenDangNhap = new JTextField(14);
    private final JTextField txtHoTen = new JTextField(14);
    private final JTextField txtEmail = new JTextField(14);
    private final JTextField txtSoDienThoai = new JTextField(14);
    private final JPasswordField pwdMatKhau = new JPasswordField(14);
    private final JComboBox<String> cboVaiTro = new JComboBox<>(new String[]{"NhanVien", "Admin"});

    // ---- Nút
    private final JButton btnThem = new JButton("Thêm");
    private final JButton btnSua = new JButton("Sửa");
    private final JButton btnXoa = new JButton("Xóa");
    private final JButton btnLamMoi = new JButton("Làm mới");
    private final JButton btnDatLaiMatKhau = new JButton("Đặt lại mật khẩu");
    private final JButton btnDoiMatKhau = new JButton("Đổi mật khẩu của tôi");

    public TaiKhoanPanel() {
        buildUI();
        addEvents();
        loadDuLieu();
    }

    // ============================================================ GIAO DIỆN (đã xong)
    private void buildUI() {
        setLayout(new BorderLayout(8, 8));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel pnlTren = new JPanel(new BorderLayout());
        pnlTren.add(UiHelper.tieuDe("QUẢN LÝ TÀI KHOẢN"), BorderLayout.WEST);
        JPanel pnlTimKiem = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnlTimKiem.add(txtTimKiem);
        pnlTimKiem.add(btnTimKiem);
        pnlTimKiem.add(btnHienTatCa);
        pnlTren.add(pnlTimKiem, BorderLayout.EAST);
        add(pnlTren, BorderLayout.NORTH);

        add(new JScrollPane(tblTaiKhoan), BorderLayout.CENTER);

        JPanel pnlDuoi = new JPanel(new BorderLayout());
        pnlDuoi.add(UiHelper.formLuoi(3, "Mã TK", txtMaTK, "Tên đăng nhập", txtTenDangNhap, "Họ tên", txtHoTen, "Email", txtEmail, "Số điện thoại", txtSoDienThoai, "Mật khẩu (khi thêm)", pwdMatKhau, "Vai trò", cboVaiTro), BorderLayout.CENTER);
        pnlDuoi.add(UiHelper.hangNut(btnThem, btnSua, btnXoa, btnLamMoi, btnDatLaiMatKhau, btnDoiMatKhau), BorderLayout.SOUTH);
        add(pnlDuoi, BorderLayout.SOUTH);
        txtMaTK.setEditable(false);
    }

    private void addEvents() {
        btnThem.addActionListener(e -> addTaiKhoan());
        btnSua.addActionListener(e -> editTaiKhoan());
        btnXoa.addActionListener(e -> deleteTaiKhoan());
        btnLamMoi.addActionListener(e -> clearForm());
        btnTimKiem.addActionListener(e -> searchTaiKhoan());
        txtTimKiem.addActionListener(e -> searchTaiKhoan());
        btnHienTatCa.addActionListener(e -> {
            txtTimKiem.setText("");
            loadDuLieu();
        });
        btnDatLaiMatKhau.addActionListener(e -> resetMatKhau());
        btnDoiMatKhau.addActionListener(e -> openDoiMatKhauDialog());
        tblTaiKhoan.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblTaiKhoan.getSelectedRow() >= 0) {
                fillForm(tblTaiKhoan.getSelectedRow());
            }
        });
    }

    // ============================================================ XỬ LÝ (TODO: bạn viết)
    /** Đổ dữ liệu từ DAO lên bảng modelTaiKhoan. */
    private void loadDuLieu() {
        // TODO: modelTaiKhoan.setRowCount(0); gọi DAO.getAll(); addRow từng bản ghi
    }

    /** Đổ dòng đang chọn lên các ô nhập. */
    private void fillForm(int row) {
        // TODO: đọc modelTaiKhoan.getValueAt(row, cột) rồi setText / setSelectedItem cho từng ô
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

    private void addTaiKhoan() {
        // TODO (Thêm): validateInput() -> tạo đối tượng -> DAO.insert -> thông báo -> loadDuLieu() -> clearForm()
        ThongBao.showInfo(this, "TODO: chưa làm chức năng Thêm");
    }

    private void editTaiKhoan() {
        // TODO (Sửa): chọn dòng -> validateInput() -> DAO.update -> loadDuLieu() -> clearForm()
        ThongBao.showInfo(this, "TODO: chưa làm chức năng Sửa");
    }

    private void deleteTaiKhoan() {
        // TODO (Xóa): chọn dòng -> ThongBao.confirm -> DAO.delete (bắt lỗi khóa ngoại) -> loadDuLieu()
        ThongBao.showInfo(this, "TODO: chưa làm chức năng Xóa");
    }

    private void searchTaiKhoan() {
        // TODO (Tìm kiếm): đọc txtTimKiem -> DAO.search -> hiển thị lên bảng
        ThongBao.showInfo(this, "TODO: chưa làm chức năng Tìm kiếm");
    }

    private void resetMatKhau() {
        // TODO: đặt mật khẩu tài khoản đang chọn về mặc định (băm bằng MatKhauUtil.bam)
        ThongBao.showInfo(this, "TODO: chưa làm chức năng này");
    }

    private void openDoiMatKhauDialog() {
        // TODO: dialog: mật khẩu cũ, mới, nhập lại; kiểm tra bằng MatKhauUtil.kiemTra
        ThongBao.showInfo(this, "TODO: chưa làm chức năng này");
    }

}
