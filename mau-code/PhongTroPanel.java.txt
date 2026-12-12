package com.qlphongtro.ui;

import com.qlphongtro.dao.PhongTroDAO;
import com.qlphongtro.model.PhongTro;
import com.qlphongtro.util.DinhDang;
import com.qlphongtro.util.HangSo;
import com.qlphongtro.util.ThongBao;
import com.qlphongtro.util.Validator;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Trang quản lý phòng trọ. ĐÂY LÀ FORM MẪU: cả nhóm làm theo cấu trúc và tên hàm của file này.
 * Bố cục: trên = tìm kiếm, giữa = bảng, dưới = ô nhập + nút.
 * @author TV2
 */
public class PhongTroPanel extends JPanel {
    private final PhongTroDAO phongTroDAO = new PhongTroDAO();

    // Tìm kiếm
    private final JTextField txtTimKiem = new JTextField(22);
    private final JButton btnTimKiem = new JButton("Tìm kiếm");
    private final JButton btnHienTatCa = new JButton("Hiện tất cả");

    // Bảng
    private final DefaultTableModel modelPhongTro = new DefaultTableModel(
            new String[]{"Mã phòng", "Tên phòng", "Diện tích (m²)", "Giá phòng", "Tối đa", "Hiện tại", "Trạng thái"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblPhongTro = new JTable(modelPhongTro);

    // Ô nhập
    private final JTextField txtMaPhong = new JTextField(14);
    private final JTextField txtTenPhong = new JTextField(14);
    private final JTextField txtDienTich = new JTextField(14);
    private final JTextField txtGiaPhong = new JTextField(14);
    private final JTextField txtToiDa = new JTextField(14);
    private final JComboBox<String> cboTrangThai =
            new JComboBox<>(new String[]{HangSo.PHONG_TRONG, HangSo.PHONG_DANG_THUE});

    // Nút
    private final JButton btnThem = new JButton("Thêm");
    private final JButton btnSua = new JButton("Sửa");
    private final JButton btnXoa = new JButton("Xóa");
    private final JButton btnLamMoi = new JButton("Làm mới");

    public PhongTroPanel() {
        buildUI();
        addEvents();
        loadDuLieu();
    }

    // ------------------------------------------------------------ giao diện
    private void buildUI() {
        setLayout(new BorderLayout(8, 8));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        // NORTH: tiêu đề + tìm kiếm
        JPanel pnlTren = new JPanel(new BorderLayout());
        JLabel lblTieuDe = new JLabel("QUẢN LÝ PHÒNG TRỌ");
        lblTieuDe.setFont(lblTieuDe.getFont().deriveFont(java.awt.Font.BOLD, 18f));
        pnlTren.add(lblTieuDe, BorderLayout.WEST);
        JPanel pnlTimKiem = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnlTimKiem.add(txtTimKiem);
        pnlTimKiem.add(btnTimKiem);
        pnlTimKiem.add(btnHienTatCa);
        pnlTren.add(pnlTimKiem, BorderLayout.EAST);
        add(pnlTren, BorderLayout.NORTH);

        // CENTER: bảng
        tblPhongTro.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblPhongTro.setRowHeight(24);
        add(new JScrollPane(tblPhongTro), BorderLayout.CENTER);

        // SOUTH: ô nhập + nút
        JPanel pnlDuoi = new JPanel(new BorderLayout());
        pnlDuoi.add(buildFormNhap(), BorderLayout.CENTER);
        JPanel pnlNut = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 6));
        pnlNut.add(btnThem);
        pnlNut.add(btnSua);
        pnlNut.add(btnXoa);
        pnlNut.add(btnLamMoi);
        pnlDuoi.add(pnlNut, BorderLayout.SOUTH);
        add(pnlDuoi, BorderLayout.SOUTH);
    }

    private JPanel buildFormNhap() {
        JPanel pnl = new JPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(4, 6, 4, 6);
        gc.anchor = GridBagConstraints.WEST;
        themDong(pnl, gc, 0, 0, "Mã phòng", txtMaPhong);
        themDong(pnl, gc, 0, 2, "Tên phòng", txtTenPhong);
        themDong(pnl, gc, 0, 4, "Diện tích (m²)", txtDienTich);
        themDong(pnl, gc, 1, 0, "Giá phòng (đ/tháng)", txtGiaPhong);
        themDong(pnl, gc, 1, 2, "Số người tối đa", txtToiDa);
        themDong(pnl, gc, 1, 4, "Trạng thái", cboTrangThai);
        return pnl;
    }

    private void themDong(JPanel pnl, GridBagConstraints gc, int dong, int cot, String nhan, java.awt.Component o) {
        gc.gridy = dong;
        gc.gridx = cot;
        pnl.add(new JLabel(nhan), gc);
        gc.gridx = cot + 1;
        pnl.add(o, gc);
    }

    private void addEvents() {
        btnThem.addActionListener(e -> addPhongTro());
        btnSua.addActionListener(e -> editPhongTro());
        btnXoa.addActionListener(e -> deletePhongTro());
        btnLamMoi.addActionListener(e -> clearForm());
        btnTimKiem.addActionListener(e -> searchPhongTro());
        btnHienTatCa.addActionListener(e -> {
            txtTimKiem.setText("");
            loadDuLieu();
        });
        txtTimKiem.addActionListener(e -> searchPhongTro());
        tblPhongTro.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblPhongTro.getSelectedRow() >= 0) {
                fillForm(tblPhongTro.getSelectedRow());
            }
        });
    }

    // ------------------------------------------------------------ xử lý dữ liệu
    /** Đổ toàn bộ phòng từ DB lên bảng. */
    private void loadDuLieu() {
        try {
            hienThiBang(phongTroDAO.getAll());
        } catch (RuntimeException e) {
            ThongBao.showError(this, e.getMessage());
        }
    }

    private void hienThiBang(List<PhongTro> dsPhong) {
        modelPhongTro.setRowCount(0);
        for (PhongTro phong : dsPhong) {
            modelPhongTro.addRow(new Object[]{phong.getMaPhong(), phong.getTenPhong(), phong.getDienTich(),
                phong.getGiaPhong(), phong.getToiDa(), phong.getHienTai(), phong.getTrangThai()});
        }
    }

    /** Đổ dòng đang chọn lên các ô nhập. */
    private void fillForm(int row) {
        txtMaPhong.setText(String.valueOf(modelPhongTro.getValueAt(row, 0)));
        txtTenPhong.setText(String.valueOf(modelPhongTro.getValueAt(row, 1)));
        txtDienTich.setText(String.valueOf(modelPhongTro.getValueAt(row, 2)));
        txtGiaPhong.setText(String.valueOf(modelPhongTro.getValueAt(row, 3)));
        txtToiDa.setText(String.valueOf(modelPhongTro.getValueAt(row, 4)));
        cboTrangThai.setSelectedItem(String.valueOf(modelPhongTro.getValueAt(row, 6)));
        txtMaPhong.setEditable(false); // không cho sửa khóa chính khi đang chọn dòng
    }

    private void clearForm() {
        txtMaPhong.setText("");
        txtTenPhong.setText("");
        txtDienTich.setText("");
        txtGiaPhong.setText("");
        txtToiDa.setText("");
        cboTrangThai.setSelectedIndex(0);
        txtMaPhong.setEditable(true);
        tblPhongTro.clearSelection();
        txtMaPhong.requestFocus();
    }

    /** Kiểm tra các ô nhập, báo lỗi và trả về false nếu có ô sai. */
    private boolean validateInput() {
        if (Validator.isRong(txtMaPhong.getText())) {
            ThongBao.showError(this, "Vui lòng nhập Mã phòng!");
            return false;
        }
        if (Validator.isRong(txtTenPhong.getText())) {
            ThongBao.showError(this, "Vui lòng nhập Tên phòng!");
            return false;
        }
        if (!Validator.isSoThuc(txtDienTich.getText()) || Double.parseDouble(txtDienTich.getText().trim()) <= 0) {
            ThongBao.showError(this, "Diện tích phải là số lớn hơn 0!");
            return false;
        }
        if (!Validator.isSoNguyenDuong(txtGiaPhong.getText())) {
            ThongBao.showError(this, "Giá phòng phải là số nguyên dương!");
            return false;
        }
        if (!Validator.isSoNguyenDuong(txtToiDa.getText())) {
            ThongBao.showError(this, "Số người tối đa phải là số nguyên dương!");
            return false;
        }
        return true;
    }

    /** Đọc các ô nhập thành đối tượng PhongTro (HienTai giữ theo bảng, mặc định 0). */
    private PhongTro getFormData() {
        PhongTro phong = new PhongTro();
        phong.setMaPhong(txtMaPhong.getText().trim());
        phong.setTenPhong(txtTenPhong.getText().trim());
        phong.setDienTich(Double.parseDouble(txtDienTich.getText().trim()));
        phong.setGiaPhong(Long.parseLong(txtGiaPhong.getText().trim()));
        phong.setToiDa(Integer.parseInt(txtToiDa.getText().trim()));
        phong.setTrangThai((String) cboTrangThai.getSelectedItem());
        return phong;
    }

    // ------------------------------------------------------------ xử lý 4 nút
    private void addPhongTro() {
        if (!validateInput()) {
            return;
        }
        try {
            PhongTro phong = getFormData();
            if (phongTroDAO.isTonTai(phong.getMaPhong())) {
                ThongBao.showError(this, "Mã phòng đã tồn tại!");
                return;
            }
            phongTroDAO.insert(phong);
            ThongBao.showInfo(this, "Thêm phòng thành công!");
            loadDuLieu();
            clearForm();
        } catch (RuntimeException e) {
            ThongBao.showError(this, e.getMessage());
        }
    }

    private void editPhongTro() {
        if (tblPhongTro.getSelectedRow() < 0) {
            ThongBao.showError(this, "Hãy chọn một phòng trong bảng để sửa!");
            return;
        }
        if (!validateInput()) {
            return;
        }
        try {
            phongTroDAO.update(getFormData());
            ThongBao.showInfo(this, "Sửa phòng thành công!");
            loadDuLieu();
            clearForm();
        } catch (RuntimeException e) {
            ThongBao.showError(this, e.getMessage());
        }
    }

    private void deletePhongTro() {
        int row = tblPhongTro.getSelectedRow();
        if (row < 0) {
            ThongBao.showError(this, "Hãy chọn một phòng trong bảng để xóa!");
            return;
        }
        String maPhong = String.valueOf(modelPhongTro.getValueAt(row, 0));
        if (!ThongBao.confirm(this, "Xóa phòng " + maPhong + "?")) {
            return;
        }
        try {
            phongTroDAO.delete(maPhong);
            ThongBao.showInfo(this, "Xóa phòng thành công!");
            loadDuLieu();
            clearForm();
        } catch (RuntimeException e) {
            ThongBao.showError(this, e.getMessage());
        }
    }

    private void searchPhongTro() {
        String tuKhoa = txtTimKiem.getText();
        if (Validator.isRong(tuKhoa)) {
            loadDuLieu();
            return;
        }
        try {
            hienThiBang(phongTroDAO.search(tuKhoa));
        } catch (RuntimeException e) {
            ThongBao.showError(this, e.getMessage());
        }
    }
}
