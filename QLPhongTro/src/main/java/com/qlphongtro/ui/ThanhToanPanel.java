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

import com.qlphongtro.dao.ThanhToanDAO;
import com.qlphongtro.model.ThanhToan;
import com.qlphongtro.util.MaUtil;
import com.qlphongtro.util.PhienDangNhap;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

public class ThanhToanPanel extends JPanel {
    private final JTabbedPane tabThanhToan = new JTabbedPane();
    private final ThanhToanDAO thanhToanDAO = new ThanhToanDAO();
    private final DateTimeFormatter fmtNgayGio = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // ---- Tab 1: thu tiền
    private final DefaultTableModel modelHoaDonChuaThu = UiHelper.taoModel("Mã hóa đơn", "Phòng", "Thời gian", "Tổng", "Đã thu", "Còn nợ");
    private final JTable tblHoaDonChuaThu = UiHelper.taoBang(modelHoaDonChuaThu);
    private final JTextField txtMaTT = new JTextField(12);
    private final JTextField txtMaHoaDon = new JTextField(12);
    private final JTextField txtConNo = new JTextField(12);
    private final JTextField txtSoTien = new JTextField(12);
    private final JComboBox<String> cboHinhThuc = new JComboBox<>(new String[]{"Tiền mặt", "Chuyển khoản"});
    private final JTextField txtGhiChu = new JTextField(12);
    private final JButton btnThuTien = new JButton("Thu tiền");
    private final JButton btnLamMoi = new JButton("Làm mới");

    // ---- Tab 2: lịch sử
    private final JTextField txtTimKiem = new JTextField(16);
    private final JSpinner spnTuNgay = UiHelper.taoNgay();
    private final JSpinner spnDenNgay = UiHelper.taoNgay();
    private final JComboBox<String> cboLocHinhThuc = new JComboBox<>(new String[]{"Tất cả", "Tiền mặt", "Chuyển khoản"});
    private final JButton btnTimKiem = new JButton("Tìm kiếm");
    private final JButton btnHienTatCa = new JButton("Hiện tất cả");
    private final DefaultTableModel modelLichSu = UiHelper.taoModel("Mã TT", "Mã hóa đơn", "Phòng", "Ngày thu", "Số tiền", "Hình thức", "Người thu");
    private final JTable tblLichSu = UiHelper.taoBang(modelLichSu);
    private final JButton btnHuyPhieuThu = new JButton("Hủy phiếu thu (Admin)");

    public ThanhToanPanel() {
        buildUI();
        addEvents();
        loadDuLieu();
    }

    private void buildUI() {
        setLayout(new BorderLayout(8, 8));
        setBorder(new EmptyBorder(10, 10, 10, 10));
        add(UiHelper.tieuDe("THANH TOÁN"), BorderLayout.NORTH);
        tabThanhToan.addTab("Thu tiền", buildTabThuTien());
        tabThanhToan.addTab("Lịch sử thanh toán", buildTabLichSu());
        add(tabThanhToan, BorderLayout.CENTER);
    }

    private JPanel buildTabThuTien() {
        JPanel pnl = new JPanel(new BorderLayout(8, 8));
        pnl.setBorder(new EmptyBorder(8, 8, 8, 8));
        pnl.add(UiHelper.khungCoTieuDe("Hóa đơn chưa thu đủ", new JScrollPane(tblHoaDonChuaThu)), BorderLayout.CENTER);
        JPanel pnlDuoi = new JPanel(new BorderLayout());
        pnlDuoi.add(UiHelper.formLuoi(3, "Mã thanh toán", txtMaTT, "Mã hóa đơn", txtMaHoaDon, "Còn nợ (đ)", txtConNo,
                "Số tiền thu (đ)", txtSoTien, "Hình thức", cboHinhThuc, "Ghi chú", txtGhiChu), BorderLayout.CENTER);
        pnlDuoi.add(UiHelper.hangNut(btnThuTien, btnLamMoi), BorderLayout.SOUTH);
        pnl.add(pnlDuoi, BorderLayout.SOUTH);
        txtMaTT.setEditable(false);
        txtMaHoaDon.setEditable(false);
        txtConNo.setEditable(false);
        return pnl;
    }

    private JPanel buildTabLichSu() {
        JPanel pnl = new JPanel(new BorderLayout(8, 8));
        pnl.setBorder(new EmptyBorder(8, 8, 8, 8));
        JPanel pnlLoc = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pnlLoc.add(txtTimKiem);
        pnlLoc.add(new JLabel("Từ ngày"));
        pnlLoc.add(spnTuNgay);
        pnlLoc.add(new JLabel("đến"));
        pnlLoc.add(spnDenNgay);
        pnlLoc.add(cboLocHinhThuc);
        pnlLoc.add(btnTimKiem);
        pnlLoc.add(btnHienTatCa);
        pnl.add(pnlLoc, BorderLayout.NORTH);
        pnl.add(new JScrollPane(tblLichSu), BorderLayout.CENTER);
        pnl.add(UiHelper.hangNut(btnHuyPhieuThu), BorderLayout.SOUTH);
        return pnl;
    }

    private void addEvents() {
        btnThuTien.addActionListener(e -> addThanhToan());
        btnLamMoi.addActionListener(e -> { clearForm(); loadDuLieu(); });
        btnTimKiem.addActionListener(e -> searchThanhToan());
        txtTimKiem.addActionListener(e -> searchThanhToan());
        btnHienTatCa.addActionListener(e -> {
            txtTimKiem.setText("");
            loadDuLieu();
        });
        btnHuyPhieuThu.addActionListener(e -> cancelThanhToan());
        tblHoaDonChuaThu.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblHoaDonChuaThu.getSelectedRow() >= 0) {
                fillForm(tblHoaDonChuaThu.getSelectedRow());
            }
        });
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
            loadDuLieu();
        }
});
    }

    private void doDuLieuHoaDon(List<Object[]> ds) {
        modelHoaDonChuaThu.setRowCount(0);
        for (Object[] row : ds) {
            modelHoaDonChuaThu.addRow(row);
        }
    }
    
    private void doDuLieuLichSu(List<ThanhToan> ds) {
        modelLichSu.setRowCount(0);
        for (ThanhToan tt : ds) {
            String ngayThu = tt.getNgayThu() == null ? "" : tt.getNgayThu().format(fmtNgayGio);
            modelLichSu.addRow(new Object[]{
                tt.getMaTT(), tt.getMaHoaDon(), tt.getMaPhong(),
                ngayThu, tt.getSoTien(), tt.getHinhThuc(), tt.getNguoiThu()
            });
        }
    }
    
    private void loadDuLieu() {
        try {
            doDuLieuHoaDon(thanhToanDAO.getHoaDonChuaThu());
            doDuLieuLichSu(thanhToanDAO.getAll());
        } catch (RuntimeException e) {
            ThongBao.showError(this, e.getMessage());
        }
    }

    private void fillForm(int row) {
        txtMaHoaDon.setText(String.valueOf(modelHoaDonChuaThu.getValueAt(row, 0)));
        String conNo = String.valueOf(modelHoaDonChuaThu.getValueAt(row, 5));
        txtConNo.setText(conNo);
        txtSoTien.setText(conNo);
        try {
            txtMaTT.setText(MaUtil.generateMa("TT", thanhToanDAO.getMaCuoi(), 3));
        } catch (RuntimeException e) {
            ThongBao.showError(this, e.getMessage());
        }
    }

    private void clearForm() {
        txtMaTT.setText("");
        txtMaHoaDon.setText("");
        txtConNo.setText("");
        txtSoTien.setText("");
        cboHinhThuc.setSelectedIndex(0);
        txtGhiChu.setText("");
        tblHoaDonChuaThu.clearSelection();
    }

    private boolean validateInput() {
        if (txtMaHoaDon.getText().trim().isEmpty()) {
        ThongBao.showError(this, "Vui lòng chọn một hóa đơn cần thu trên bảng!");
        return false;
        }
        try {
            long soTien = Long.parseLong(txtSoTien.getText().trim());
            long conNo = Long.parseLong(txtConNo.getText().trim());
            if (soTien <= 0) {
                ThongBao.showError(this, "Số tiền thu phải lớn hơn 0!");
                txtSoTien.requestFocus();
                return false;
            }
            if (soTien > conNo) {
                ThongBao.showError(this, "Số tiền thu không được vượt quá số còn nợ!");
                txtSoTien.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            ThongBao.showError(this, "Số tiền thu phải là số nguyên hợp lệ!");
            txtSoTien.requestFocus();
            return false;
        }
        return true;
    }

    private void addThanhToan() {
        if (!validateInput()) return;
        Integer maTK = (PhienDangNhap.getTaiKhoan() != null) ? PhienDangNhap.getTaiKhoan().getMaTK() : null;
        try {
            String maTT = MaUtil.generateMa("TT", thanhToanDAO.getMaCuoi(), 3);
            ThanhToan tt = new ThanhToan(
                maTT, 
                txtMaHoaDon.getText().trim(), 
                null, 
                Long.parseLong(txtSoTien.getText().trim()), 
                String.valueOf(cboHinhThuc.getSelectedItem()), 
                maTK, 
                txtGhiChu.getText().trim()
            );
            if(thanhToanDAO.insert(tt)){
                ThongBao.showInfo(this, "Thu tiền thành công!");
                loadDuLieu();
                clearForm();
            }
        } catch (RuntimeException e) {
            ThongBao.showError(this, e.getMessage());
        }
    }
    
    private LocalDate layNgay(JSpinner spn) {
        Date d = (Date) spn.getValue();
        return d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }
    
    private void searchThanhToan() {
        String tuKhoa = txtTimKiem.getText().trim();
        LocalDate tuNgay = layNgay(spnTuNgay);
        LocalDate denNgay = layNgay(spnDenNgay);
        String hinhThuc = String.valueOf(cboLocHinhThuc.getSelectedItem());
        
        if(tuNgay.isAfter(denNgay)){
            ThongBao.showError(this,"Từ ngày không được lớn hơn Đến ngày!");
            return;
        }
        
        try {
            doDuLieuLichSu(thanhToanDAO.search(tuKhoa, tuNgay, denNgay, hinhThuc));
        } catch (RuntimeException e) {
            ThongBao.showError(this, e.getMessage());
        }
    }

    private void cancelThanhToan() {
        if (!PhienDangNhap.isAdmin()){
            ThongBao.showError(this,"Chỉ Admin mới có quyền hủy phiếu thu!");
            return;
        }
        int row = tblLichSu.getSelectedRow();
        
        if(row < 0){
            ThongBao.showError(this, "Vui lòng chọn phiếu thu cần hủy trên bảng lịch sử!");
            return;
        }
        
        String maTT = String.valueOf(modelLichSu.getValueAt(row, 0));
        String maHoaDon = String.valueOf(modelLichSu.getValueAt(row, 1));
        
        if (!ThongBao.confirm(this, "Bạn có chắc muốn hủy phiếu thu " + maTT + "?")) return;
        
        try {
            if(thanhToanDAO.delete(maTT, maHoaDon)){
                ThongBao.showInfo(this, "Đã hủy phiếu thu thành công!");
                loadDuLieu();
                clearForm();
            }
        } catch (RuntimeException e) {
            ThongBao.showError(this, e.getMessage());
        }
    }
}
