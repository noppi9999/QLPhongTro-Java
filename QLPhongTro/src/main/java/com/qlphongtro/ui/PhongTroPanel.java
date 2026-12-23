package com.qlphongtro.ui;

import com.qlphongtro.dao.PhongTroDAO;
import com.qlphongtro.model.PhongTro;
import com.qlphongtro.util.ThongBao;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;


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

    // ============================================================ GIAO DIỆN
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
        ////
        tblPhongTro.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblPhongTro.getSelectedRow() >= 0) {
                fillForm(tblPhongTro.getSelectedRow());
            }
        });
    }

    // ============================================================ XỬ LÝ
    private final PhongTroDAO dao = new PhongTroDAO();

    /** Đổ dữ liệu từ DAO lên bảng. */
    private void loadDuLieu() {
        hienThi("", "Tất cả", null, null);
    }

    /** Lấy dữ liệu, lọc theo điều kiện rồi đưa lên bảng. */
    private void hienThi(String tuKhoa, String trangThai, BigDecimal giaTu, BigDecimal giaDen) {
        try {
            List<PhongTro> list = dao.getAll();
            tblPhongTro.clearSelection();
            modelPhongTro.setRowCount(0);
            for (PhongTro p : list) {
                String chuoi = (p.getMaPhong() + " " + p.getTenPhong()).toLowerCase();
                if (!chuoi.contains(tuKhoa.toLowerCase())) continue;
                if (!trangThai.equals("Tất cả") && !trangThai.equals(p.getTrangThai())) continue;
                if (giaTu != null && p.getGiaPhong().compareTo(giaTu) < 0) continue;
                if (giaDen != null && p.getGiaPhong().compareTo(giaDen) > 0) continue;
                modelPhongTro.addRow(new Object[]{p.getMaPhong(), p.getTenPhong(), p.getDienTich(),
                    p.getGiaPhong(), p.getToiDa(), p.getHienTai(), p.getTrangThai()});
            }
        } catch (SQLException e) {
            ThongBao.showError(this, "Lỗi tải dữ liệu: " + e.getMessage());
        }
    }

    /** Lấy giá trị một ô trong bảng dưới dạng chuỗi. */
    private String o(int row, int col) {
        return String.valueOf(modelPhongTro.getValueAt(row, col));
    }

    private void fillForm(int row) {
        txtMaPhong.setText(o(row, 0));
        txtMaPhong.setEditable(false); // không cho sửa khóa chính
        txtTenPhong.setText(o(row, 1));
        txtDienTich.setText(o(row, 2));
        txtGiaPhong.setText(o(row, 3));
        txtToiDa.setText(o(row, 4));
        cboTrangThai.setSelectedItem(o(row, 6));
    }

    private void clearForm() {
        txtMaPhong.setText("");
        txtMaPhong.setEditable(true);
        txtTenPhong.setText("");
        txtDienTich.setText("");
        txtGiaPhong.setText("");
        txtToiDa.setText("");
        cboTrangThai.setSelectedIndex(0);
        tblPhongTro.clearSelection();
    }

    private boolean validateInput() {
        if (txtMaPhong.getText().trim().isEmpty() || txtTenPhong.getText().trim().isEmpty()) {
            ThongBao.showError(this, "Chưa nhập mã phòng hoặc tên phòng");
            return false;
        }
        try {
            double dienTich = Double.parseDouble(txtDienTich.getText().trim());
            BigDecimal gia = new BigDecimal(txtGiaPhong.getText().trim());
            int toiDa = Integer.parseInt(txtToiDa.getText().trim());
            if (dienTich <= 0 || gia.signum() < 0 || toiDa <= 0) {
                ThongBao.showError(this, "Diện tích, số người phải > 0 và giá không được âm");
                return false;
            }
        } catch (NumberFormatException e) {
            ThongBao.showError(this, "Diện tích, giá, số người phải là số");
            return false;
        }
        return true;
    }

    private PhongTro docForm() {
        PhongTro p = new PhongTro();
        p.setMaPhong(txtMaPhong.getText().trim());
        p.setTenPhong(txtTenPhong.getText().trim());
        p.setDienTich(Double.parseDouble(txtDienTich.getText().trim()));
        p.setGiaPhong(new BigDecimal(txtGiaPhong.getText().trim()));
        p.setToiDa(Integer.parseInt(txtToiDa.getText().trim()));
        p.setTrangThai((String) cboTrangThai.getSelectedItem());
        return p;
    }

    private void addPhongTro() {
        if (!txtMaPhong.isEditable()) {
            ThongBao.showError(this, "Bấm Làm mới trước khi thêm phòng");
            return;
        }
        if (!validateInput()) return;
        try {
            dao.insert(docForm()); // phòng mới có hiện tại = 0
            ThongBao.showInfo(this, "Thêm thành công");
            loadDuLieu();
            clearForm();
        } catch (SQLException e) {
            ThongBao.showError(this, "Không thêm được (có thể trùng mã): " + e.getMessage());
        }
    }

    private void editPhongTro() {
        int row = tblPhongTro.getSelectedRow();
        if (row < 0) {
            ThongBao.showError(this, "Chọn phòng cần sửa");
            return;
        }
        if (!validateInput()) return;
        PhongTro p = docForm();
        p.setHienTai(Integer.parseInt(o(row, 5))); // giữ số người hiện tại
        if (p.getToiDa() < p.getHienTai()) {
            ThongBao.showError(this, "Số người tối đa nhỏ hơn số người đang ở");
            return;
        }
        try {
            dao.update(p);
            ThongBao.showInfo(this, "Sửa thành công");
            loadDuLieu();
            clearForm();
        } catch (SQLException e) {
            ThongBao.showError(this, "Không sửa được: " + e.getMessage());
        }
    }

    private void deletePhongTro() {
        int row = tblPhongTro.getSelectedRow();
        if (row < 0) {
            ThongBao.showError(this, "Chọn phòng cần xóa");
            return;
        }
        String ma = o(row, 0);
        if (!ThongBao.confirm(this, "Xóa phòng " + ma + "?")) return;
        try {
            dao.delete(ma);
            loadDuLieu();
            clearForm();
        } catch (SQLException e) {
            ThongBao.showError(this, "Không xóa được (phòng có thể đang có hợp đồng): " + e.getMessage());
        }
    }

    private void searchPhongTro() {
        clearForm();
        hienThi(txtTimKiem.getText().trim(), "Tất cả", null, null);
    }

    private void filterPhongTro() {
        try {
            String tu = txtGiaTu.getText().trim();
            String den = txtGiaDen.getText().trim();
            BigDecimal giaTu = tu.isEmpty() ? null : new BigDecimal(tu);
            BigDecimal giaDen = den.isEmpty() ? null : new BigDecimal(den);
            clearForm();
            hienThi(txtTimKiem.getText().trim(), (String) cboLocTrangThai.getSelectedItem(), giaTu, giaDen);
        } catch (NumberFormatException e) {
            ThongBao.showError(this, "Giá lọc phải là số");
        }
    }

    private void openChiTietPhongDialog() {
        // Bản đơn giản: chỉ hiện thông tin phòng
        int row = tblPhongTro.getSelectedRow();
        if (row < 0) {
            ThongBao.showError(this, "Chọn một phòng để xem");
            return;
        }
        ThongBao.showInfo(this, "Phòng: " + o(row, 0) + " - " + o(row, 1)
                + "\nDiện tích: " + o(row, 2) + " m²"
                + "\nGiá: " + o(row, 3) + " đ/tháng"
                + "\nSố người: " + o(row, 5) + "/" + o(row, 4)
                + "\nTrạng thái: " + o(row, 6));
    }
}