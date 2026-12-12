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
 * Trang quản lý dịch vụ và cấu hình giá (bảng DichVu, CauHinh).
 * GIAO DIỆN ĐÃ DỰNG SẴN. TV4 chỉ cần viết phần xử lý trong các hàm có chữ TODO.
 * @author TV4
 */
public class DichVuPanel extends JPanel {
    private final JTabbedPane tabDichVu = new JTabbedPane();

    // ---- Tab 1: dịch vụ
    private final JTextField txtTimKiem = new JTextField(20);
    private final JButton btnTimKiem = new JButton("Tìm kiếm");
    private final JButton btnHienTatCa = new JButton("Hiện tất cả");
    private final DefaultTableModel modelDichVu = UiHelper.taoModel("Mã DV", "Tên dịch vụ", "Đơn giá", "Đơn vị");
    private final JTable tblDichVu = UiHelper.taoBang(modelDichVu);
    private final JTextField txtMaDV = new JTextField(14);
    private final JTextField txtTenDV = new JTextField(14);
    private final JTextField txtDonGia = new JTextField(14);
    private final JTextField txtDonVi = new JTextField(14);
    private final JButton btnThem = new JButton("Thêm");
    private final JButton btnSua = new JButton("Sửa");
    private final JButton btnXoa = new JButton("Xóa");
    private final JButton btnLamMoi = new JButton("Làm mới");

    // ---- Tab 2: cấu hình giá (chỉ Admin)
    private final JTextField txtDonGiaDien = new JTextField(14);
    private final JTextField txtDonGiaNuoc = new JTextField(14);
    private final JTextField txtSoNgayCanhBao = new JTextField(14);
    private final JButton btnLuuCauHinh = new JButton("Lưu cấu hình");

    public DichVuPanel() {
        buildUI();
        addEvents();
        loadDuLieu();
        loadCauHinh();
    }

    // ============================================================ GIAO DIỆN (đã xong)
    private void buildUI() {
        setLayout(new BorderLayout(8, 8));
        setBorder(new EmptyBorder(10, 10, 10, 10));
        add(UiHelper.tieuDe("QUẢN LÝ DỊCH VỤ"), BorderLayout.NORTH);
        tabDichVu.addTab("Dịch vụ", buildTabDichVu());
        tabDichVu.addTab("Cấu hình giá (Admin)", buildTabCauHinh());
        add(tabDichVu, BorderLayout.CENTER);
    }

    private JPanel buildTabDichVu() {
        JPanel pnl = new JPanel(new BorderLayout(8, 8));
        pnl.setBorder(new EmptyBorder(8, 8, 8, 8));
        JPanel pnlTimKiem = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnlTimKiem.add(txtTimKiem);
        pnlTimKiem.add(btnTimKiem);
        pnlTimKiem.add(btnHienTatCa);
        pnl.add(pnlTimKiem, BorderLayout.NORTH);
        pnl.add(new JScrollPane(tblDichVu), BorderLayout.CENTER);
        JPanel pnlDuoi = new JPanel(new BorderLayout());
        pnlDuoi.add(UiHelper.formLuoi(2, "Mã dịch vụ", txtMaDV, "Tên dịch vụ", txtTenDV,
                "Đơn giá (đ)", txtDonGia, "Đơn vị tính", txtDonVi), BorderLayout.CENTER);
        pnlDuoi.add(UiHelper.hangNut(btnThem, btnSua, btnXoa, btnLamMoi), BorderLayout.SOUTH);
        pnl.add(pnlDuoi, BorderLayout.SOUTH);
        txtMaDV.setEditable(false);
        return pnl;
    }

    private JPanel buildTabCauHinh() {
        JPanel pnl = new JPanel(new BorderLayout());
        pnl.setBorder(new EmptyBorder(20, 20, 20, 20));
        JPanel pnlForm = UiHelper.formLuoi(1, "Đơn giá điện (đ/kWh)", txtDonGiaDien,
                "Đơn giá nước (đ/m³)", txtDonGiaNuoc, "Cảnh báo HĐ sắp hết hạn trước (ngày)", txtSoNgayCanhBao);
        JPanel pnlTren = new JPanel(new BorderLayout());
        pnlTren.add(pnlForm, BorderLayout.NORTH);
        pnl.add(pnlTren, BorderLayout.CENTER);
        pnl.add(UiHelper.hangNut(btnLuuCauHinh), BorderLayout.SOUTH);
        return pnl;
    }

    private void addEvents() {
        btnThem.addActionListener(e -> addDichVu());
        btnSua.addActionListener(e -> editDichVu());
        btnXoa.addActionListener(e -> deleteDichVu());
        btnLamMoi.addActionListener(e -> clearForm());
        btnTimKiem.addActionListener(e -> searchDichVu());
        txtTimKiem.addActionListener(e -> searchDichVu());
        btnHienTatCa.addActionListener(e -> {
            txtTimKiem.setText("");
            loadDuLieu();
        });
        btnLuuCauHinh.addActionListener(e -> saveCauHinh());
        tblDichVu.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblDichVu.getSelectedRow() >= 0) {
                fillForm(tblDichVu.getSelectedRow());
            }
        });
    }

    // ============================================================ XỬ LÝ (TODO: bạn viết)
    private void loadDuLieu() {
        // TODO: modelDichVu.setRowCount(0); DAO.getAll(); addRow
    }

    /** Đọc bảng CauHinh rồi đổ vào 3 ô ở tab cấu hình. */
    private void loadCauHinh() {
        // TODO: DonGiaDien, DonGiaNuoc, SoNgayCanhBao
    }

    private void fillForm(int row) {
        // TODO
    }

    private void clearForm() {
        // TODO
    }

    private boolean validateInput() {
        // TODO: tên không rỗng, đơn giá là số nguyên dương
        return true;
    }

    private void addDichVu() {
        // TODO: mã tự sinh bằng MaUtil.generateMa("DV", dao.getMaCuoi(), 2)
        ThongBao.showInfo(this, "TODO: chưa làm chức năng Thêm");
    }

    private void editDichVu() {
        // TODO
        ThongBao.showInfo(this, "TODO: chưa làm chức năng Sửa");
    }

    private void deleteDichVu() {
        // TODO: không cho xóa dịch vụ đã dùng trong hóa đơn
        ThongBao.showInfo(this, "TODO: chưa làm chức năng Xóa");
    }

    private void searchDichVu() {
        // TODO: tìm theo mã, tên, đơn giá
        ThongBao.showInfo(this, "TODO: chưa làm chức năng Tìm kiếm");
    }

    private void saveCauHinh() {
        // TODO: chỉ Admin (PhienDangNhap.isAdmin()); kiểm tra là số rồi UPDATE bảng CauHinh
        ThongBao.showInfo(this, "TODO: chưa làm chức năng Lưu cấu hình");
    }
}
