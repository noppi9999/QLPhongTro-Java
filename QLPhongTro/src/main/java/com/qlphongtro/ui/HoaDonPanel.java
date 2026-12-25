package com.qlphongtro.ui;

import com.qlphongtro.dao.CauHinhDAO;
import com.qlphongtro.dao.ChiTietDichVuDAO;
import com.qlphongtro.dao.DichVuDAO;
import com.qlphongtro.dao.HoaDonDAO;
import com.qlphongtro.dao.HopDongDAO;
import com.qlphongtro.dao.PhongTroDAO;
import com.qlphongtro.model.ChiTietDichVu;
import com.qlphongtro.model.DichVu;
import com.qlphongtro.model.HoaDon;
import com.qlphongtro.model.HopDong;
import com.qlphongtro.model.PhongTro;
import com.qlphongtro.util.HangSo;
import com.qlphongtro.util.ThongBao;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.Frame;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.util.List;
import javax.swing.JFileChooser;
import javax.swing.SwingUtilities;

public class HoaDonPanel extends JPanel {
    private final JTextField txtTimKiem = new JTextField(20);
    private final JButton btnTimKiem = new JButton("Tìm kiếm");
    private final JButton btnHienTatCa = new JButton("Hiện tất cả");
    private final JComboBox<String> cboLocTrangThai = new JComboBox<>(new String[]{"Tất cả", "Chưa thu", "Đã thu"});
    private final JTextField txtLocThang = new JTextField(8);
    private final JButton btnLoc = new JButton("Lọc");

    private final DefaultTableModel modelHoaDon = UiHelper.taoModel("Mã hóa đơn", "Mã HĐ", "Phòng", "Thời gian",
            "Tiền phòng", "Tiền điện", "Tiền nước", "Phí DV", "Tổng", "Trạng thái");
    private final JTable tblHoaDon = UiHelper.taoBang(modelHoaDon);

    private final JTextField txtMaHoaDon = new JTextField(12);
    private final JComboBox<String> cboHopDong = new JComboBox<>(new String[]{"(chọn hợp đồng còn hạn)"});
    private final JTextField txtMaPhong = new JTextField(12);
    private final JSpinner spnThoiGian = UiHelper.taoNgay();
    private final JTextField txtTienPhong = new JTextField(12);
    private final JTextField txtDienCu = new JTextField(12);
    private final JTextField txtDienMoi = new JTextField(12);
    private final JTextField txtDonGiaDien = new JTextField(12);
    private final JTextField txtNuocCu = new JTextField(12);
    private final JTextField txtNuocMoi = new JTextField(12);
    private final JTextField txtDonGiaNuoc = new JTextField(12);
    private final JComboBox<String> cboTrangThai = new JComboBox<>(new String[]{"Chưa thu", "Đã thu"});

    private final JComboBox<String> cboDichVu = new JComboBox<>(new String[]{"(chọn dịch vụ)"});
    private final JTextField txtSoLuongDV = new JTextField("1", 4);
    private final JButton btnThemDichVu = new JButton("Thêm DV");
    private final JButton btnXoaDichVu = new JButton("Bỏ DV");
    private final DefaultTableModel modelChiTietDV = UiHelper.taoModel("Dịch vụ", "Số lượng", "Đơn giá", "Thành tiền");
    private final JTable tblChiTietDV = UiHelper.taoBang(modelChiTietDV);
    private final JLabel lblPhiDV = new JLabel("Phí dịch vụ: 0 đ");
    private final JLabel lblTong = new JLabel("TỔNG: 0 đ");

    private final JButton btnThem = new JButton("Thêm");
    private final JButton btnSua = new JButton("Sửa");
    private final JButton btnXoa = new JButton("Xóa");
    private final JButton btnLamMoi = new JButton("Làm mới");
    private final JButton btnTinhTien = new JButton("Tính tiền");
    private final JButton btnThuTien = new JButton("Thu tiền");
    private final JButton btnInHoaDon = new JButton("In hóa đơn");
    
    private final HopDongDAO hopDongDAO = new HopDongDAO();
    private final DichVuDAO dichVuDAO = new DichVuDAO();
    private final HoaDonDAO hoaDonDAO = new HoaDonDAO();
    private final PhongTroDAO phongTroDAO = new PhongTroDAO();
    private final CauHinhDAO cauHinhDAO = new CauHinhDAO();
    private final ChiTietDichVuDAO chiTietDichVuDAO = new ChiTietDichVuDAO();
    
    public HoaDonPanel() {
        buildUI();
        addEvents();
        loadCombobox();
        loadDuLieu();
    }

    private void buildUI() {
        setLayout(new BorderLayout(8, 8));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel pnlTren = new JPanel(new BorderLayout());
        pnlTren.add(UiHelper.tieuDe("QUẢN LÝ HÓA ĐƠN"), BorderLayout.WEST);
        JPanel pnlTimKiem = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnlTimKiem.add(txtTimKiem);
        pnlTimKiem.add(btnTimKiem);
        pnlTimKiem.add(btnHienTatCa);
        pnlTren.add(pnlTimKiem, BorderLayout.EAST);
        JPanel pnlLoc = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pnlLoc.add(new JLabel("Trạng thái:"));
        pnlLoc.add(cboLocTrangThai);
        pnlLoc.add(new JLabel("Tháng/năm (MM/yyyy):"));
        pnlLoc.add(txtLocThang);
        pnlLoc.add(btnLoc);
        JPanel pnlDau = new JPanel(new BorderLayout());
        pnlDau.add(pnlTren, BorderLayout.NORTH);
        pnlDau.add(pnlLoc, BorderLayout.SOUTH);
        add(pnlDau, BorderLayout.NORTH);

        add(new JScrollPane(tblHoaDon), BorderLayout.CENTER);

        // Dưới: bên trái là ô nhập hóa đơn, bên phải là dịch vụ
        JPanel pnlForm = UiHelper.formLuoi(2,
                "Mã hóa đơn", txtMaHoaDon, "Hợp đồng", cboHopDong,
                "Phòng", txtMaPhong, "Thời gian", spnThoiGian,
                "Tiền phòng", txtTienPhong, "Trạng thái", cboTrangThai,
                "Điện cũ", txtDienCu, "Điện mới", txtDienMoi,
                "Đơn giá điện", txtDonGiaDien, "Nước cũ", txtNuocCu,
                "Nước mới", txtNuocMoi, "Đơn giá nước", txtDonGiaNuoc);
        JPanel pnlThemDV = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pnlThemDV.add(cboDichVu);
        pnlThemDV.add(new JLabel("SL:"));
        pnlThemDV.add(txtSoLuongDV);
        pnlThemDV.add(btnThemDichVu);
        pnlThemDV.add(btnXoaDichVu);
        JPanel pnlTongTien = new JPanel(new GridLayout(2, 1));
        pnlTongTien.add(lblPhiDV);
        pnlTongTien.add(lblTong);
        JPanel pnlDV = new JPanel(new BorderLayout());
        pnlDV.add(pnlThemDV, BorderLayout.NORTH);
        pnlDV.add(new JScrollPane(tblChiTietDV), BorderLayout.CENTER);
        pnlDV.add(pnlTongTien, BorderLayout.SOUTH);
        pnlDV.setPreferredSize(new java.awt.Dimension(420, 200));

        JPanel pnlGiua = new JPanel(new BorderLayout(10, 0));
        pnlGiua.add(pnlForm, BorderLayout.CENTER);
        pnlGiua.add(UiHelper.khungCoTieuDe("Dịch vụ dùng trong tháng", pnlDV), BorderLayout.EAST);
        JPanel pnlDuoi = new JPanel(new BorderLayout());
        pnlDuoi.add(pnlGiua, BorderLayout.CENTER);
        pnlDuoi.add(UiHelper.hangNut(btnThem, btnSua, btnXoa, btnLamMoi, btnTinhTien, btnThuTien, btnInHoaDon), BorderLayout.SOUTH);
        add(pnlDuoi, BorderLayout.SOUTH);

        for (JTextField o : new JTextField[]{txtMaHoaDon, txtMaPhong, txtTienPhong, txtDonGiaDien, txtDonGiaNuoc}) {
            o.setEditable(false); 
        }
    }

    private void addEvents() {
        btnThem.addActionListener(e -> addHoaDon());
        btnSua.addActionListener(e -> editHoaDon());
        btnXoa.addActionListener(e -> deleteHoaDon());
        btnLamMoi.addActionListener(e -> clearForm());
        btnTimKiem.addActionListener(e -> searchHoaDon());
        txtTimKiem.addActionListener(e -> searchHoaDon());
        btnHienTatCa.addActionListener(e -> {
            txtTimKiem.setText("");
            loadDuLieu();
        });
        btnLoc.addActionListener(e -> filterHoaDon());
        btnTinhTien.addActionListener(e -> calcTongTien());
        btnThuTien.addActionListener(e -> openThuTienDialog());
        btnInHoaDon.addActionListener(e -> printHoaDon());
        btnThemDichVu.addActionListener(e -> addDichVu());
        btnXoaDichVu.addActionListener(e -> removeDichVu());
        cboHopDong.addActionListener(e -> fillTuHopDong());
        tblHoaDon.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblHoaDon.getSelectedRow() >= 0) {
                fillForm(tblHoaDon.getSelectedRow());
            }
        });
    }
    public void loadCombobox() {
        cboHopDong.removeAllItems();
        cboHopDong.addItem("(chọn hợp đồng còn hạn)");
        try {
            for(HopDong hd:hopDongDAO.getAll()){
                if(HangSo.HD_CON_HAN.equals(hd.getTrangThai())){
                    cboHopDong.addItem(hd.getMaHD()+" - "+hd.getMaPhong()+" ("+hd.getTenNguoi()+")");
                }
            }
        }catch(Exception e){
            ThongBao.showError(this,"Lỗi tải danh sách hợp đồng:"+e.getMessage());
        }
        cboDichVu.removeAllItems();
        cboDichVu.addItem("(chọn dịch vụ)");
        try{
            for(DichVu dv:dichVuDAO.getAll()){
                cboDichVu.addItem(dv.getMaDV()+" - "+dv.getTenDV());
            }
        }catch(Exception e){
            ThongBao.showError(this,"Lỗi tải danh sách dịch vụ:"+e.getMessage());
        }
    }
    private void hienThiDanhSach(ArrayList<HoaDon> ds) {
        modelHoaDon.setRowCount(0);
        for(HoaDon hd:ds){
            BigDecimal tienDien=hd.getDonGiaDien().multiply(BigDecimal.valueOf(hd.getDienMoi()-hd.getDienCu()));
            BigDecimal tienNuoc=hd.getDonGiaNuoc().multiply(BigDecimal.valueOf(hd.getNuocMoi()-hd.getNuocCu()));
            modelHoaDon.addRow(new Object[]{
                hd.getMaHoaDon(),
                hd.getMaHD(),
                hd.getMaPhong(),
                hd.getThoiGian(),
                hd.getTienPhong(),
                tienDien,
                tienNuoc,
                hd.getPhiDV(),
                hd.getTong(),
                hd.getTrangThai()
            });
        }
    }
    private void loadDuLieu() {
        try{
            hienThiDanhSach(hoaDonDAO.getAll());
        }catch(SQLException e){
            ThongBao.showError(this,"Lỗi tải danh sách hóa đơn:"+e.getMessage());
        }
    }
    private void fillTuHopDong() {
        if(cboHopDong.getSelectedIndex()<=0)return;
        String maHD=cboHopDong.getSelectedItem().toString().split(" - ")[0];
        String maPhong=cboHopDong.getSelectedItem().toString().split(" - ")[1].split(" ")[0];
        try{
            txtMaPhong.setText(maPhong);
            txtTienPhong.setText("0");
            for(PhongTro pt:phongTroDAO.getAll()){
                if(pt.getMaPhong().equals(maPhong)){
                    txtTienPhong.setText(String.valueOf(pt.getGiaPhong()));
                    break;
                }
            }
            HoaDon hdCu=hoaDonDAO.getChiSoMoiNhat(maHD);
            txtDienCu.setText(hdCu!=null ? String.valueOf(hdCu.getDienMoi()) : "0");
            txtNuocCu.setText(hdCu!=null ? String.valueOf(hdCu.getNuocMoi()) : "0");
            txtDonGiaDien.setText(String.valueOf(cauHinhDAO.getGiaTri("DonGiaDien")));
            txtDonGiaNuoc.setText(String.valueOf(cauHinhDAO.getGiaTri("DonGiaNuoc")));
        }catch(Exception e){
            ThongBao.showError(this,"Lỗi:"+e.getMessage());
        }
    }
    private void fillForm(int row) {
        if(row<0)return;
        String maHoaDon=modelHoaDon.getValueAt(row,0).toString();
        try{
            for(HoaDon hd:hoaDonDAO.getAll()){
                if(hd.getMaHoaDon().equals(maHoaDon)){
                    txtMaHoaDon.setText(hd.getMaHoaDon());
                    txtMaPhong.setText(hd.getMaPhong());
                    if(hd.getThoiGian()!=null){
                        spnThoiGian.setValue(hd.getThoiGian());
                    }
                    txtTienPhong.setText(String.valueOf(hd.getTienPhong()));
                    txtDienCu.setText(String.valueOf(hd.getDienCu()));
                    txtDienMoi.setText(String.valueOf(hd.getDienMoi()));
                    txtDonGiaDien.setText(String.valueOf(hd.getDonGiaDien()));
                    txtNuocCu.setText(String.valueOf(hd.getNuocCu()));
                    txtNuocMoi.setText(String.valueOf(hd.getNuocMoi()));
                    txtDonGiaNuoc.setText(String.valueOf(hd.getDonGiaNuoc()));
                    cboTrangThai.setSelectedItem(hd.getTrangThai());
                    for(int i=1;i<cboHopDong.getItemCount();i++){
                        if(cboHopDong.getItemAt(i).startsWith(hd.getMaHD()+" - ")){
                            cboHopDong.setSelectedIndex(i);
                            break;
                        }
                    }
                    break;
                }
            }
            modelChiTietDV.setRowCount(0);
            for(ChiTietDichVu ct:chiTietDichVuDAO.getByMaHoaDon(maHoaDon)){
                BigDecimal thanhTien=ct.getDonGia().multiply(BigDecimal.valueOf(ct.getSoLuong()));
                modelChiTietDV.addRow(new Object[]{
                    ct.getTenDV(),
                    ct.getSoLuong(),
                    ct.getDonGia(),
                    thanhTien
                });
            }
            calcTongTien();
        }catch(Exception e){
            ThongBao.showError(this,"Lỗi hiển thị hóa đơn: "+e.getMessage());
        }
    }
    private void clearForm(){
        txtMaHoaDon.setText("");
        cboHopDong.setSelectedIndex(0);
        txtMaPhong.setText("");
        spnThoiGian.setValue(new java.util.Date());
        txtTienPhong.setText("");
        txtDienCu.setText("");
        txtDienMoi.setText("");
        txtDonGiaDien.setText("");
        txtNuocCu.setText("");
        txtNuocMoi.setText("");
        txtDonGiaNuoc.setText("");
        cboTrangThai.setSelectedIndex(0);
        cboDichVu.setSelectedIndex(0);
        txtSoLuongDV.setText("1");
        modelChiTietDV.setRowCount(0);
        lblPhiDV.setText("Phí dịch vụ: 0 đ");
        lblTong.setText("TỔNG: 0 đ");
        tblHoaDon.clearSelection();
        loadCombobox();
    }
    private boolean validateInput() {
        if(cboHopDong.getSelectedIndex()<=0){
            ThongBao.showError(this,"Vui lòng chọn hợp đồng!");
            return false;
        }
        try{
            int dienCu=Integer.parseInt(txtDienCu.getText().trim());
            int dienMoi=Integer.parseInt(txtDienMoi.getText().trim());
            int nuocCu=Integer.parseInt(txtNuocCu.getText().trim());
            int nuocMoi=Integer.parseInt(txtNuocMoi.getText().trim());
            if(dienMoi<dienCu || nuocMoi<nuocCu){
                ThongBao.showError(this,"Chỉ số mới phải >= chỉ số cũ!");
                return false;
            }
            String maHD=cboHopDong.getSelectedItem().toString().split(" - ")[0];
            String maHienTai=txtMaHoaDon.getText().trim();
            var sdf=new java.text.SimpleDateFormat("MM/yyyy");
            String thang=sdf.format((java.util.Date) spnThoiGian.getValue());
            for(HoaDon hd:hoaDonDAO.getAll()){
                if(!hd.getMaHoaDon().equals(maHienTai) && hd.getMaHD().equals(maHD)
                    && hd.getThoiGian()!=null && sdf.format(hd.getThoiGian()).equals(thang)){
                        ThongBao.showError(this,"Hợp đồng đã có hóa đơn tháng "+thang+"!");
                        return false;
                }
            }
            return true;
        }catch(NumberFormatException e){
            ThongBao.showError(this,"Chỉ số điện/nước phải là số nguyên!");
            return false;
        }catch(SQLException e){
            ThongBao.showError(this,"Lỗi: "+e.getMessage());
            return false;
        }
    }
    private void calcTongTien() {
        try{
            BigDecimal phiDV=BigDecimal.ZERO;
            for(int i=0;i<modelChiTietDV.getRowCount();i++){
                phiDV=phiDV.add(new BigDecimal(modelChiTietDV.getValueAt(i,3).toString()));
            }
            BigDecimal tienPhong=new BigDecimal(txtTienPhong.getText().trim());
            BigDecimal tienDien=new BigDecimal(txtDonGiaDien.getText().trim())
                        .multiply(BigDecimal.valueOf(Integer.parseInt(txtDienMoi.getText().trim())-Integer.parseInt(txtDienCu.getText().trim())));
            BigDecimal tienNuoc=new BigDecimal(txtDonGiaNuoc.getText().trim())
                        .multiply(BigDecimal.valueOf(Integer.parseInt(txtNuocMoi.getText().trim())-Integer.parseInt(txtNuocCu.getText().trim())));
            BigDecimal tong=tienPhong.add(tienDien).add(tienNuoc).add(phiDV);
            lblPhiDV.setText(String.format("Phí dịch vụ: %,.0f đ",phiDV));
            lblTong.setText(String.format("TỔNG: %,.0f đ",tong));
        }catch(Exception e){
            ThongBao.showError(this,"Vui lòng nhập đầy đủ số hợp lệ trước khi tính tiền!");
        }
    }
    private void addDichVu() {
        if(cboDichVu.getSelectedIndex()<=0){
            ThongBao.showError(this,"Vui lòng chọn dịch vụ!");
            return;
        }
        try{
            int sl=Integer.parseInt(txtSoLuongDV.getText().trim());
            if(sl<=0)throw new NumberFormatException();
            String maDV=cboDichVu.getSelectedItem().toString().split(" - ")[0];
            for(DichVu dv:dichVuDAO.getAll()){
                if(dv.getMaDV().equals(maDV)){
                    modelChiTietDV.addRow(new Object[]{
                        dv.getTenDV(),sl,dv.getDonGia(),
                        dv.getDonGia()*sl
                    });
                    break;
                }
            }
            calcTongTien();
        }catch(NumberFormatException e){
            ThongBao.showError(this,"Số lượng phải là số nguyên > 0!");
        }catch(Exception e){
            ThongBao.showError(this,"Lỗi: "+e.getMessage());
        }
    }
    private void removeDichVu() {
        int row=tblChiTietDV.getSelectedRow();
        if(row<0){
            ThongBao.showError(this,"Vui lòng chọn dịch vụ cần bỏ!");
            return;
        }
        modelChiTietDV.removeRow(row);
        calcTongTien();
    }
    private void addHoaDon() {
        if(!validateInput())return;
        calcTongTien();
        try{
            HoaDon hd=new HoaDon();
            hd.setMaHoaDon(taoMaHoaDonMoi());
            hd.setMaHD(cboHopDong.getSelectedItem().toString().split(" - ")[0]);
            hd.setMaPhong(txtMaPhong.getText().trim());
            hd.setThoiGian((java.util.Date) spnThoiGian.getValue());
            BigDecimal tienPhong=new BigDecimal(txtTienPhong.getText().trim());
            int dienCu=Integer.parseInt(txtDienCu.getText().trim());
            int dienMoi=Integer.parseInt(txtDienMoi.getText().trim());
            BigDecimal donGiaDien=new BigDecimal(txtDonGiaDien.getText().trim());
            int nuocCu=Integer.parseInt(txtNuocCu.getText().trim());
            int nuocMoi=Integer.parseInt(txtNuocMoi.getText().trim());
            BigDecimal donGiaNuoc=new BigDecimal(txtDonGiaNuoc.getText().trim());
            
            hd.setTienPhong(tienPhong);
            hd.setDienCu(dienCu);
            hd.setDienMoi(dienMoi);
            hd.setDonGiaDien(donGiaDien);
            hd.setNuocCu(nuocCu);
            hd.setNuocMoi(nuocMoi);
            hd.setDonGiaNuoc(donGiaNuoc);
            
            ArrayList<ChiTietDichVu> dsDV=new ArrayList<>();
            List<DichVu> ds=dichVuDAO.getAll();
            BigDecimal phiDV=BigDecimal.ZERO;
            for(int i=0;i<modelChiTietDV.getRowCount();i++){
                String tenDV=modelChiTietDV.getValueAt(i,0).toString();
                int soLuong=Integer.parseInt(modelChiTietDV.getValueAt(i,1).toString());
                BigDecimal donGia=new BigDecimal(modelChiTietDV.getValueAt(i,2).toString());
                ChiTietDichVu ct=new ChiTietDichVu();
                ct.setTenDV(tenDV);
                for(DichVu dv:ds){
                    if(dv.getTenDV().equalsIgnoreCase(tenDV)){
                        ct.setMaDV(dv.getMaDV());
                        break;
                    }
                }
                ct.setSoLuong(soLuong);
                ct.setDonGia(donGia);
                dsDV.add(ct);
                phiDV=phiDV.add(donGia.multiply(BigDecimal.valueOf(soLuong)));
            }
            BigDecimal tienDien=donGiaDien.multiply(BigDecimal.valueOf(dienMoi-dienCu));
            BigDecimal tienNuoc=donGiaNuoc.multiply(BigDecimal.valueOf(nuocMoi-nuocCu));
            BigDecimal tong=tienPhong.add(tienDien).add(tienNuoc).add(phiDV);

            hd.setPhiDV(phiDV.intValue());
            hd.setTong(tong);
            hd.setTrangThai(cboTrangThai.getSelectedItem().toString());

            hoaDonDAO.addHoaDon(hd);
            if(!dsDV.isEmpty()){
                hoaDonDAO.insertChiTietDV(hd.getMaHoaDon(),dsDV);
            }
            ThongBao.showInfo(this,"Thêm hóa đơn thành công!");
            clearForm();
            loadDuLieu();
        }catch(Exception e){
            ThongBao.showError(this,"Lỗi thêm hóa đơn: "+e.getMessage());
        }
    }
    private String taoMaHoaDonMoi(){
        String maCuoi="HD000";
        try{
            for(HoaDon h:hoaDonDAO.getAll()){
                String ma=h.getMaHoaDon();
                if(ma!=null && ma.startsWith("HD") && ma.compareTo(maCuoi)>0){
                    maCuoi=ma;
                }
            }
        }catch(Exception ignored){
        }
        int so=Integer.parseInt(maCuoi.substring(2))+1;
        return String.format("HD%03d",so);
    }
    private void editHoaDon() {
        int row=tblHoaDon.getSelectedRow();
        if(row<0){
            ThongBao.showError(this,"Vui lòng chọn hóa đơn cần sửa!");
            return;
        }
        if(!validateInput())return;
        calcTongTien();
        try{
            HoaDon hd=new HoaDon();
            hd.setMaHoaDon(tblHoaDon.getValueAt(row,0).toString());
            hd.setMaHD(cboHopDong.getSelectedItem().toString().split(" - ")[0]);
            hd.setMaPhong(txtMaPhong.getText().trim());
            hd.setThoiGian((java.util.Date) spnThoiGian.getValue());
            BigDecimal tienPhong=new BigDecimal(txtTienPhong.getText().trim());
            int dienCu=Integer.parseInt(txtDienCu.getText().trim());
            int dienMoi=Integer.parseInt(txtDienMoi.getText().trim());
            BigDecimal donGiaDien=new BigDecimal(txtDonGiaDien.getText().trim());
            int nuocCu=Integer.parseInt(txtNuocCu.getText().trim());
            int nuocMoi=Integer.parseInt(txtNuocMoi.getText().trim());
            BigDecimal donGiaNuoc=new BigDecimal(txtDonGiaNuoc.getText().trim());

            BigDecimal phiDV=BigDecimal.ZERO;
            for(int i=0;i<modelChiTietDV.getRowCount();i++){
                phiDV=phiDV.add(new BigDecimal(modelChiTietDV.getValueAt(i,3).toString()));
            }
            BigDecimal tienDien=donGiaDien.multiply(BigDecimal.valueOf(dienMoi-dienCu));
            BigDecimal tienNuoc=donGiaNuoc.multiply(BigDecimal.valueOf(nuocMoi-nuocCu));
            BigDecimal tong=tienPhong.add(tienDien).add(tienNuoc).add(phiDV);

            hd.setTienPhong(tienPhong);
            hd.setDienCu(dienCu);
            hd.setDienMoi(dienMoi);
            hd.setDonGiaDien(donGiaDien);
            hd.setNuocCu(nuocCu);
            hd.setNuocMoi(nuocMoi);
            hd.setDonGiaNuoc(donGiaNuoc);
            hd.setPhiDV(phiDV.intValue());
            hd.setTong(tong);
            hd.setTrangThai(cboTrangThai.getSelectedItem().toString());

            hoaDonDAO.updateHoaDon(hd);
            ThongBao.showInfo(this,"Cập nhật hóa đơn thành công!");
            clearForm();
            loadDuLieu();
        }catch(Exception e){
            ThongBao.showError(this,"Lỗi sửa hóa đơn: "+e.getMessage());
        }
    }
    private void deleteHoaDon() {
        int row=tblHoaDon.getSelectedRow();
        if(row<0){
            ThongBao.showError(this,"Vui lòng chọn hóa đơn cần xóa!");
            return;
        }
        String trangThai=String.valueOf(tblHoaDon.getValueAt(row,9));
        if(!trangThai.equalsIgnoreCase("Chưa thu")){
            ThongBao.showError(this,"Chỉ được xóa hóa đơn ở trạng thái 'Chưa thu'!");
            return;
        }
        String maHoaDon=tblHoaDon.getValueAt(row,0).toString();
        if(!ThongBao.confirm(this,"Bạn có chắc muốn xóa hóa đơn "+maHoaDon+"?")){
            return;
        }
        try{
            hoaDonDAO.deleteHoaDon(maHoaDon);
            ThongBao.showInfo(this,"Xóa hóa đơn thành công!");
            clearForm();
            loadDuLieu();
        }catch(Exception e){
            ThongBao.showError(this,"Lỗi xóa hóa đơn: "+e.getMessage());
        }
    }
    private void searchHoaDon(){
        String key=txtTimKiem.getText().trim();
        try{
            hienThiDanhSach(hoaDonDAO.search(key));
        }catch(Exception e){
            ThongBao.showError(this,"Lỗi tìm kiếm: "+e.getMessage());
        }
    }
    private void filterHoaDon() {
        String trangThai=cboLocTrangThai.getSelectedItem().toString();
        String thangNam=txtLocThang.getText().trim();
        int thang=0,nam=0;
        if(!thangNam.isEmpty()){
            try{
                String[] parts=thangNam.split("/");
                thang=Integer.parseInt(parts[0].trim());
                nam=Integer.parseInt(parts[1].trim());
            }catch(Exception e){
                ThongBao.showError(this,"Vui lòng nhập tháng/năm đúng định dạng MM/yyyy!");
                return;
            }
        }
        try{
            hienThiDanhSach(hoaDonDAO.filter(trangThai,thang,nam));
        }catch(Exception e){
            ThongBao.showError(this,"Lỗi lọc: "+e.getMessage());
        }
    }
    private void openThuTienDialog() {
        int row=tblHoaDon.getSelectedRow();
        if(row<0){
            ThongBao.showError(this,"Vui lòng chọn hóa đơn cần thu tiền!");
            return;
        }
        String trangThai=String.valueOf(tblHoaDon.getValueAt(row,9));
        if(trangThai.equalsIgnoreCase("Đã thu")){
            ThongBao.showInfo(this,"Hóa đơn này đã thu tiền rồi!");
            return;
        }
        String maHoaDon=tblHoaDon.getValueAt(row,0).toString();
        BigDecimal tongTien=new BigDecimal(String.valueOf(tblHoaDon.getValueAt(row,8)));
        Frame parent=(Frame) SwingUtilities.getWindowAncestor(this);
        ThuTienDialog dialog=new ThuTienDialog(parent,true,maHoaDon,tongTien);
        dialog.setVisible(true);
        loadDuLieu();
    }
    private void printHoaDon() {
        int row=tblHoaDon.getSelectedRow();
        if(row<0){
            ThongBao.showError(this,"Vui lòng chọn hóa đơn cần in!");
            return;
        }
        String maHoaDon=tblHoaDon.getValueAt(row,0).toString();
        JFileChooser chooser=new JFileChooser();
        chooser.setSelectedFile(new File("HoaDon_"+maHoaDon+".txt"));
        if(chooser.showSaveDialog(this)!=JFileChooser.APPROVE_OPTION)return;
        try{
            FileWriter fw=new FileWriter(chooser.getSelectedFile());
            BufferedWriter bw=new BufferedWriter(fw);
            bw.write("=== HÓA ĐƠN TIỀN PHÒNG ===");bw.newLine();
            bw.write("Mã hóa đơn: "+maHoaDon);bw.newLine();
            bw.write("Mã hợp đồng: "+tblHoaDon.getValueAt(row,1));bw.newLine();
            bw.write("Phòng: "+tblHoaDon.getValueAt(row,2));bw.newLine();
            bw.write("Thời gian: "+tblHoaDon.getValueAt(row,3));bw.newLine();
            bw.write("Tiền phòng: "+tblHoaDon.getValueAt(row,4));bw.newLine();
            bw.write("Tiền điện: "+tblHoaDon.getValueAt(row,5));bw.newLine();
            bw.write("Tiền nước: "+tblHoaDon.getValueAt(row,6));bw.newLine();
            bw.write("Phí dịch vụ: "+tblHoaDon.getValueAt(row,7));bw.newLine();
            bw.write("Tổng tiền: "+tblHoaDon.getValueAt(row,8));bw.newLine();
            bw.write("Trạng thái: "+tblHoaDon.getValueAt(row,9));bw.newLine();
            bw.close();
            ThongBao.showInfo(this,"Xuất file thành công!");
        }catch(Exception e){
            ThongBao.showError(this,"Lỗi xuất file: "+e.getMessage());
        }
    }
}