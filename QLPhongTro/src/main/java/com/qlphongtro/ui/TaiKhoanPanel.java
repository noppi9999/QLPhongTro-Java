package com.qlphongtro.ui;

import com.qlphongtro.dao.TaiKhoanDAO;
import com.qlphongtro.model.TaiKhoan;
import com.qlphongtro.util.MatKhauUtil;
import com.qlphongtro.util.PhienDangNhap;
import com.qlphongtro.util.ThongBao;
import com.qlphongtro.util.Validator;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class TaiKhoanPanel extends JPanel {
    private final JTextField txtTimKiem = new JTextField(20);
    private final JButton btnTimKiem = new JButton("Tìm kiếm");
    private final JButton btnHienTatCa = new JButton("Hiện tất cả");

    private final DefaultTableModel modelTaiKhoan = UiHelper.taoModel("Mã TK", "Tên đăng nhập", "Họ tên", "Email", "SĐT", "Vai trò", "Ngày tạo");
    private final JTable tblTaiKhoan = UiHelper.taoBang(modelTaiKhoan);

    private final JTextField txtMaTK = new JTextField(14);
    private final JTextField txtTenDangNhap = new JTextField(14);
    private final JTextField txtHoTen = new JTextField(14);
    private final JTextField txtEmail = new JTextField(14);
    private final JTextField txtSoDienThoai = new JTextField(14);
    private final JPasswordField pwdMatKhau = new JPasswordField(14);
    private final JComboBox<String> cboVaiTro = new JComboBox<>(new String[]{"NhanVien", "Admin"});

    private final JButton btnThem = new JButton("Thêm");
    private final JButton btnSua = new JButton("Sửa");
    private final JButton btnXoa = new JButton("Xóa");
    private final JButton btnLamMoi = new JButton("Làm mới");
    private final JButton btnDatLaiMatKhau = new JButton("Đặt lại mật khẩu");
    private final JButton btnDoiMatKhau = new JButton("Đổi mật khẩu của tôi");

    private final TaiKhoanDAO taiKhoanDAO = new TaiKhoanDAO();

    public TaiKhoanPanel() {
        buildUI();
        addEvents();
        loadDuLieu();
    }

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
        pnlDuoi.add(UiHelper.formLuoi(3,
                "Mã TK", txtMaTK, "Tên đăng nhập", txtTenDangNhap, "Họ tên", txtHoTen,
                "Email", txtEmail, "Số điện thoại", txtSoDienThoai,
                "Mật khẩu (khi thêm)", pwdMatKhau, "Vai trò", cboVaiTro), BorderLayout.CENTER);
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

    private void hienThiDanhSach(ArrayList<TaiKhoan> ds){
        modelTaiKhoan.setRowCount(0);
        for(TaiKhoan tk:ds){
            modelTaiKhoan.addRow(new Object[]{
                tk.getMaTK(),tk.getTenDangNhap(),tk.getHoTen(),
                tk.getEmail(),tk.getSoDienThoai(),tk.getVaiTro(),tk.getNgayTao()
            });
        }
    }
    private void loadDuLieu(){
        hienThiDanhSach(new ArrayList<>(taiKhoanDAO.getAll()));
    }
    private void fillForm(int row){
        txtMaTK.setText(getCellText(row,0));
        txtTenDangNhap.setText(getCellText(row,1));
        txtHoTen.setText(getCellText(row,2));
        txtEmail.setText(getCellText(row,3));
        txtSoDienThoai.setText(getCellText(row,4));
        cboVaiTro.setSelectedItem(getCellText(row,5));
        pwdMatKhau.setText("");
    }
    private String getCellText(int row,int col){
        Object value=modelTaiKhoan.getValueAt(row,col);
        return value==null ? "" : value.toString();
    }
    private void clearForm(){
        txtMaTK.setText("");
        txtTenDangNhap.setText("");
        txtHoTen.setText("");
        txtEmail.setText("");
        txtSoDienThoai.setText("");
        cboVaiTro.setSelectedIndex(0);
        pwdMatKhau.setText("");
        tblTaiKhoan.clearSelection();
        txtTenDangNhap.requestFocusInWindow();
    }
    private boolean validateInput(){
        if(Validator.isRong(txtTenDangNhap.getText()) || Validator.isRong(txtHoTen.getText())){
            ThongBao.showError(this,"Tên đăng nhập và họ tên không được để trống!");
            return false;
        }
        if(!Validator.isSoDienThoai(txtSoDienThoai.getText().trim())){
            ThongBao.showError(this,"SĐT phải bắt đầu bằng 0 và gồm 10 số!");
            return false;
        }
        String email=txtEmail.getText().trim();
        if(!Validator.isRong(email) && !email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")){
            ThongBao.showError(this,"Email không đúng định dạng!");
            return false;
        }
        return true;
    }
    private void addTaiKhoan(){
        if(!validateInput())return;
        String matKhau=new String(pwdMatKhau.getPassword());
        if(Validator.isRong(matKhau)){
            ThongBao.showError(this,"Vui lòng nhập mật khẩu khi thêm mới!");
            pwdMatKhau.requestFocusInWindow();
            return;
        }
        TaiKhoan tk=new TaiKhoan();
        tk.setTenDangNhap(txtTenDangNhap.getText().trim());
        tk.setHoTen(txtHoTen.getText().trim());
        tk.setEmail(txtEmail.getText().trim());
        tk.setSoDienThoai(txtSoDienThoai.getText().trim());
        tk.setMatKhau(MatKhauUtil.bam(matKhau));
        tk.setVaiTro(cboVaiTro.getSelectedItem().toString());
        try{
            taiKhoanDAO.addTaiKhoan(tk);
            ThongBao.showInfo(this,"Thêm tài khoản thành công!");
            loadDuLieu();
            clearForm();
        }catch(SQLException e){
            ThongBao.showError(this,"Lỗi thêm tài khoản: "+e.getMessage());
        }
    }
    private void editTaiKhoan(){
        if(Validator.isRong(txtMaTK.getText())){
            ThongBao.showError(this,"Vui lòng chọn một tài khoản trên bảng để sửa!");
            return;
        }
        if(!validateInput())return;
        int maTK=Integer.parseInt(txtMaTK.getText().trim());
        String vaiTroMoi=cboVaiTro.getSelectedItem().toString();
        if(PhienDangNhap.getTaiKhoan()!=null && maTK==PhienDangNhap.getTaiKhoan().getMaTK()
                && !vaiTroMoi.equalsIgnoreCase("Admin")){
            ThongBao.showError(this,"Không thể tự hạ quyền của tài khoản đang đăng nhập!");
            return;
        }
        TaiKhoan tk=new TaiKhoan();
        tk.setMaTK(maTK);
        tk.setTenDangNhap(txtTenDangNhap.getText().trim());
        tk.setHoTen(txtHoTen.getText().trim());
        tk.setEmail(txtEmail.getText().trim());
        tk.setSoDienThoai(txtSoDienThoai.getText().trim());
        tk.setVaiTro(vaiTroMoi);
        try{
            taiKhoanDAO.updateTaiKhoan(tk);
            ThongBao.showInfo(this,"Cập nhật tài khoản thành công!");
            loadDuLieu();
            clearForm();
        }catch(SQLException e){
            ThongBao.showError(this,"Lỗi cập nhật tài khoản: "+e.getMessage());
        }
    }
    private void deleteTaiKhoan(){
        int row=tblTaiKhoan.getSelectedRow();
        if(row<0){
            ThongBao.showError(this,"Vui lòng chọn một tài khoản trên bảng để xóa!");
            return;
        }
        int maTK=Integer.parseInt(txtMaTK.getText().trim());
        if(PhienDangNhap.getTaiKhoan()!=null && maTK==PhienDangNhap.getTaiKhoan().getMaTK()){
            ThongBao.showError(this,"Không thể tự xóa tài khoản đang đăng nhập!");
            return;
        }
        if(!ThongBao.confirm(this,"Bạn có chắc muốn xóa tài khoản đang chọn?"))return;
        TaiKhoan tk=new TaiKhoan();
        tk.setMaTK(maTK);
        try{
            taiKhoanDAO.deleteTaiKhoan(tk);
            ThongBao.showInfo(this,"Xóa tài khoản thành công!");
            loadDuLieu();
            clearForm();
        }catch(SQLException e){
            ThongBao.showError(this,"Không thể xóa tài khoản này (có thể đang được liên kết dữ liệu khác)!\nChi tiết: "+e.getMessage());
        }
    }
    private void searchTaiKhoan(){
        String tukhoa=txtTimKiem.getText().trim();
        if(Validator.isRong(tukhoa)){
            loadDuLieu();
            return;
        }
        try{
            hienThiDanhSach(taiKhoanDAO.search(tukhoa));
        }catch(SQLException e){
            ThongBao.showError(this,"Lỗi tìm kiếm: "+e.getMessage());
        }
    }
    private void resetMatKhau(){
        int row=tblTaiKhoan.getSelectedRow();
        if(row<0){
            ThongBao.showError(this,"Vui lòng chọn một tài khoản trên bảng để đặt lại mật khẩu!");
            return;
        }
        int maTK=Integer.parseInt(modelTaiKhoan.getValueAt(row,0).toString());
        String tenDangNhap=modelTaiKhoan.getValueAt(row,1).toString();
        String matKhauMacDinh="123456";
        if(!ThongBao.confirm(this,"Đặt lại mật khẩu của \""+tenDangNhap+"\" về \""+matKhauMacDinh+"\"?"))return;
        try{
            taiKhoanDAO.resetMatKhau(maTK,MatKhauUtil.bam(matKhauMacDinh));
            ThongBao.showInfo(this,"Đặt lại mật khẩu thành công! Mật khẩu mới: "+matKhauMacDinh);
            pwdMatKhau.setText("");
        }catch(SQLException e){
            ThongBao.showError(this,"Lỗi đặt lại mật khẩu: "+e.getMessage());
        }
    }
    private void openDoiMatKhauDialog(){
        int row=tblTaiKhoan.getSelectedRow();
        if(row<0){
            ThongBao.showError(this,"Vui lòng chọn một tài khoản trên bảng để đổi mật khẩu!");
            return;
        }
        int maTK=Integer.parseInt(modelTaiKhoan.getValueAt(row,0).toString());
        JPasswordField pwdCu=new JPasswordField();
        JPasswordField pwdMoi=new JPasswordField();
        JPasswordField pwdNhapLai=new JPasswordField();
        JPanel panel=new JPanel(new GridLayout(3,2,5,5));
        panel.add(new JLabel("Mật khẩu cũ:"));panel.add(pwdCu);
        panel.add(new JLabel("Mật khẩu mới:"));panel.add(pwdMoi);
        panel.add(new JLabel("Nhập lại mật khẩu mới:"));panel.add(pwdNhapLai);
        int result=JOptionPane.showConfirmDialog(this,panel,"Đổi mật khẩu",JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE);
        if(result!=JOptionPane.OK_OPTION)return;
        String matKhauCu=new String(pwdCu.getPassword());
        String matKhauMoi=new String(pwdMoi.getPassword());
        String nhapLai=new String(pwdNhapLai.getPassword());
        if(Validator.isRong(matKhauCu) || Validator.isRong(matKhauMoi) || Validator.isRong(nhapLai)){
            ThongBao.showError(this,"Vui lòng nhập đầy đủ cả 3 ô mật khẩu!");
            return;
        }
        if(!matKhauMoi.equals(nhapLai)){
            ThongBao.showError(this,"Mật khẩu mới và mật khẩu nhập lại không khớp!");
            return;
        }
        try{
            String matKhauHashHienTai=taiKhoanDAO.getMatKhauById(maTK);
            if(matKhauHashHienTai==null || !MatKhauUtil.kiemTra(matKhauCu,matKhauHashHienTai)){
                ThongBao.showError(this,"Mật khẩu cũ không chính xác!");
                return;
            }
            taiKhoanDAO.resetMatKhau(maTK,MatKhauUtil.bam(matKhauMoi));
            ThongBao.showInfo(this,"Đổi mật khẩu thành công!");
        }catch(SQLException e){
            ThongBao.showError(this,"Lỗi đổi mật khẩu: "+e.getMessage());
        }
    }
}