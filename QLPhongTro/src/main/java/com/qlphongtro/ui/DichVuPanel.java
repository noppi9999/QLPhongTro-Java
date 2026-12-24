package com.qlphongtro.ui;

import com.qlphongtro.util.MaUtil;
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
import com.qlphongtro.dao.CauHinhDAO;
import com.qlphongtro.dao.DichVuDAO;
import com.qlphongtro.model.DichVu;
import com.qlphongtro.util.PhienDangNhap;
import java.util.List;

public class DichVuPanel extends JPanel {
    private final JTabbedPane tabDichVu = new JTabbedPane();
    private final DichVuDAO dichVuDAO = new DichVuDAO();
    private final CauHinhDAO cauHinhDAO = new CauHinhDAO();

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

    private void doDuLieu(List<DichVu> ds){
        modelDichVu.setRowCount(0);
        for(DichVu dv:ds){
            modelDichVu.addRow(new Object[]{
                dv.getMaDV(),dv.getTenDV(),dv.getDonGia(), dv.getDonVi()
            });
        }
    }
    private void loadDuLieu() {
       try{
           doDuLieu(dichVuDAO.getAll());
        }catch (RuntimeException e){
            ThongBao.showError(this, e.getMessage());
        }
    }
    
    public void loadCauHinh(){
        try {
            txtDonGiaDien.setText(String.valueOf(cauHinhDAO.getGiaTri("DonGiaDien")));
            txtDonGiaNuoc.setText(String.valueOf(cauHinhDAO.getGiaTri("DonGiaNuoc")));
            txtSoNgayCanhBao.setText(String.valueOf(cauHinhDAO.getGiaTri("SoNgayCanhBao")));
        } catch (RuntimeException e) { 
            ThongBao.showError(this, e.getMessage());
        }
    }
    
    private void fillForm(int row) {
        txtMaDV.setText(String.valueOf(modelDichVu.getValueAt(row, 0)));
        txtTenDV.setText(String.valueOf(modelDichVu.getValueAt(row, 1)));
        txtDonGia.setText(String.valueOf(modelDichVu.getValueAt(row, 2)));
        txtDonVi.setText(String.valueOf(modelDichVu.getValueAt(row, 3)));
    }

    private void clearForm() {
        txtMaDV.setText("");
        txtTenDV.setText("");
        txtDonGia.setText("");
        txtDonVi.setText("");
        tblDichVu.clearSelection();
    }

    private boolean validateInput() {
        String ten = txtTenDV.getText().trim();
        if(ten.isEmpty()){
            ThongBao.showError(this, "Vui lòng nhập tên dịch vụ!");
            txtTenDV.requestFocus();
            return false;
        }
        
        try {
            long gia = Long.parseLong(txtDonGia.getText().trim());
            if(gia <= 0){
                ThongBao.showError(this, "Đơn giá phải là số nguyên dương!");
                txtDonGia.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            ThongBao.showError(this, "Đơn giá phải là số hợp lệ!");
            txtDonGia.requestFocus();
            return false;
        }
        
        String donvi = txtDonVi.getText().trim();
        if(donvi.isEmpty()){
            ThongBao.showError(this, "Vui lòng nhập đơn vị!");
            txtDonVi.requestFocus();
            return false;
        }
        return true;
    }

    private void addDichVu() {
        if(!validateInput()) return;
        
        try {
            String maMoi = MaUtil.generateMa("DV", dichVuDAO.getMaCuoi(), 2);
            DichVu dv = new DichVu(
                maMoi,
                txtTenDV.getText().trim(),
                Long.parseLong(txtDonGia.getText().trim()),
                txtDonVi.getText().trim()
            );
            if(dichVuDAO.insert(dv)){
                ThongBao.showInfo(this, "Thêm dịch vụ thành công!");
                loadDuLieu();
                clearForm();
            }
        } catch (RuntimeException e) {
            ThongBao.showError(this, e.getMessage());
        }
    }

    private void editDichVu() {
        String ma = txtMaDV.getText().trim();
       
        if(ma.isEmpty()){
          ThongBao.showError(this, "Vui lòng chọn dịch vụ cần sửa trên bảng!");
          return;
        }
        
        if (!validateInput()) return;
        
        try {
            DichVu dv = new DichVu(
                ma,
                txtTenDV.getText().trim(),
                Long.parseLong(txtDonGia.getText().trim()),
                txtDonVi.getText().trim()
            );
            if(dichVuDAO.update(dv)){
                ThongBao.showInfo(this, "Cập nhât dịch vụ thành công!");
                loadDuLieu();
                clearForm();
            }
        } catch (RuntimeException e) {
            ThongBao.showError(this, e.getMessage());
        }
    }

    private void deleteDichVu() {
        String ma = txtMaDV.getText().trim();
       
        if(ma.isEmpty()){
          ThongBao.showError(this, "Vui lòng chọn dịch vụ cần xóa trên bảng!");
          return;
        }
        if (!ThongBao.confirm(this, "Bạn có chắc muốn xóa dịch vụ này không?")) return;
        try {
            if(dichVuDAO.delete(ma)){
                ThongBao.showInfo(this, "Xóa dịch vụ thành công!");
                loadDuLieu();
                clearForm();
            }
        } catch (RuntimeException e) {
            ThongBao.showError(this, e.getMessage());
        }
    }

    private void searchDichVu() {
        String tuKhoa = txtTimKiem.getText().trim();
        try {
            if(tuKhoa.isEmpty()){
                loadDuLieu();
            }else{
                doDuLieu(dichVuDAO.search(tuKhoa));
            }
        } catch (RuntimeException e) {
            ThongBao.showError(this, e.getMessage());
        }
    }

    private void saveCauHinh() {
        if(!PhienDangNhap.isAdmin()){
            ThongBao.showError(this, "Chỉ Admin mới có quyền thay đổi cấu hình giá!");
            return;
        }
        try {
            long giaDien = Long.parseLong(txtDonGiaDien.getText().trim());
            long giaNuoc = Long.parseLong(txtDonGiaNuoc.getText().trim());
            long soNgay = Long.parseLong(txtSoNgayCanhBao.getText().trim());
            if(giaDien <=0 || giaNuoc <=0 || soNgay <=0){
                ThongBao.showError(this,"Các giá trị cấu hình phải là số nguyên dương!");
                return; 
            }
            try {
                cauHinhDAO.update("DonGiaDien", giaDien);
                cauHinhDAO.update("DonGiaNuoc", giaNuoc);
                cauHinhDAO.update("SoNgayCanhBao", soNgay);
                ThongBao.showInfo(this, "Lưu cấu hình thành công!");
                loadCauHinh();
            } catch (RuntimeException e) {
                ThongBao.showError(this, e.getMessage());
            }
            
        } catch (NumberFormatException e) {
            ThongBao.showError(this,"Vui lòng chỉ nhập số nguyên hợp lệ!");
            return;
        }
        
        
    }
}
