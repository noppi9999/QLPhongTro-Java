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

import com.qlphongtro.dao.NguoiThueDAO;
import com.qlphongtro.model.NguoiThue;
import com.qlphongtro.util.MaUtil;
import com.qlphongtro.util.Validator;

/**
 * Trang quản lý người thuê (bảng NguoiThue).
 * GIAO DIỆN ĐÃ DỰNG SẴN. TV3 chỉ cần viết phần xử lý trong các hàm có chữ TODO
 * (và tạo Model + DAO của bảng này). Bố cục chuẩn: trên = tìm kiếm, giữa = bảng, dưới = ô nhập + nút.
 * @author TV3
 */
public class NguoiThuePanel extends JPanel {
    private final NguoiThueDAO nguoiThueDAO = new NguoiThueDAO();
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
        try {
            modelNguoiThue.setRowCount(0);
            for (NguoiThue n : nguoiThueDAO.getAll()) {
                modelNguoiThue.addRow(new Object[]{n.getMaNguoi(), n.getHoTen(), n.getSdt(),
                    n.getCccd(), n.getDiaChi(), ""});
            }
        } catch (RuntimeException ex) {
            ThongBao.showError(this, ex.getMessage());
        }
    }

    /** Đổ dòng đang chọn lên các ô nhập. */
    private void fillForm(int row) {
        int r = tblNguoiThue.convertRowIndexToModel(row);
        JTextField[] o = {txtMaNguoi, txtHoTen, txtSdt, txtCccd, txtDiaChi};
        for (int i = 0; i < o.length; i++) {
            Object giaTri = modelNguoiThue.getValueAt(r, i);
            o[i].setText(giaTri == null ? "" : giaTri.toString());
        }
    }

    /** Xóa trắng các ô nhập (nút Làm mới). */
    private void clearForm() {
        txtMaNguoi.setText("");
        txtHoTen.setText("");
        txtSdt.setText("");
        txtCccd.setText("");
        txtDiaChi.setText("");
        tblNguoiThue.clearSelection();
    }

    /** Kiểm tra các ô nhập, báo lỗi bằng ThongBao.showError và trả về false nếu sai. */
    private boolean validateInput() {
        if (Validator.isRong(txtHoTen.getText())) {
            ThongBao.showError(this, "Vui lòng nhập họ tên!");
            return false;
        }
        if (!Validator.isSoDienThoai(txtSdt.getText().trim())) {
            ThongBao.showError(this, "Số điện thoại phải có 10 số, bắt đầu bằng 0!");
            return false;
        }
        if (!Validator.isCccd(txtCccd.getText().trim())) {
            ThongBao.showError(this, "CCCD phải có đúng 12 số!");
            return false;
        }
        if (Validator.isRong(txtDiaChi.getText())) {
            ThongBao.showError(this, "Vui lòng nhập địa chỉ!");
            return false;
        }
        return true;
    }

    private void addNguoiThue() {
        if (!validateInput()) {
            return;
        }
        try {
            NguoiThue n = new NguoiThue();
            String ma = txtMaNguoi.getText().trim();
            n.setMaNguoi(ma.isEmpty() ? MaUtil.generateMa("NT", nguoiThueDAO.getMaCuoi(), 3) : ma);
            n.setHoTen(txtHoTen.getText().trim());
            n.setSdt(txtSdt.getText().trim());
            n.setCccd(txtCccd.getText().trim());
            n.setDiaChi(txtDiaChi.getText().trim());
            nguoiThueDAO.insert(n);
            ThongBao.showInfo(this, "Thêm người thuê thành công!");
            loadDuLieu();
            clearForm();
        } catch (RuntimeException ex) {
            ThongBao.showError(this, ex.getCause() instanceof java.sql.SQLIntegrityConstraintViolationException
                    ? "Mã người thuê hoặc CCCD đã tồn tại!" : ex.getMessage());
        }
    }

    private void editNguoiThue() {
        int row = tblNguoiThue.getSelectedRow();
        if (row < 0 || !tblNguoiThue.getValueAt(row, 0).toString().equals(txtMaNguoi.getText())) {
            ThongBao.showError(this, "Hãy chọn một dòng để sửa và giữ nguyên mã!");
            return;
        }
        if (!validateInput()) {
            return;
        }
        try {
            NguoiThue n = new NguoiThue();
            n.setMaNguoi(txtMaNguoi.getText());
            n.setHoTen(txtHoTen.getText().trim());
            n.setSdt(txtSdt.getText().trim());
            n.setCccd(txtCccd.getText().trim());
            n.setDiaChi(txtDiaChi.getText().trim());
            nguoiThueDAO.update(n);
            ThongBao.showInfo(this, "Sửa thành công!");
            loadDuLieu();
            clearForm();
        } catch (RuntimeException ex) {
            ThongBao.showError(this, ex.getMessage());
        }
    }

    private void deleteNguoiThue() {
        int row = tblNguoiThue.getSelectedRow();
        if (row < 0) {
            ThongBao.showError(this, "Vui lòng chọn người thuê cần xóa!");
            return;
        }
        String ma = tblNguoiThue.getValueAt(row, 0).toString();
        if (!ThongBao.confirm(this, "Xóa người thuê " + ma + "?")) {
            return;
        }
        try {
            nguoiThueDAO.delete(ma);
            loadDuLieu();
            clearForm();
        } catch (RuntimeException ex) {
            // lỗi khóa ngoại: người này đã có hợp đồng
            ThongBao.showError(this, ex.getCause() instanceof java.sql.SQLIntegrityConstraintViolationException
                    ? "Không thể xóa: người này đã có hợp đồng!" : ex.getMessage());
        }
    }

    private void searchNguoiThue() {
        try {
            clearForm();
            modelNguoiThue.setRowCount(0);
            for (NguoiThue n : nguoiThueDAO.search(txtTimKiem.getText().trim())) {
                modelNguoiThue.addRow(new Object[]{n.getMaNguoi(), n.getHoTen(), n.getSdt(),
                    n.getCccd(), n.getDiaChi(), ""});
            }
        } catch (RuntimeException ex) {
            ThongBao.showError(this, ex.getMessage());
        }
    }

    private void openLichSuThue() {
        String ma = txtMaNguoi.getText();
        if (Validator.isRong(ma)) {
            ThongBao.showError(this, "Vui lòng chọn người thuê!");
            return;
        }
        try {
            String lichSu = nguoiThueDAO.getLichSuThue(ma);
            ThongBao.showInfo(this, lichSu.isEmpty() ? "Người này chưa có hợp đồng nào." : lichSu);
        } catch (RuntimeException ex) {
            ThongBao.showError(this, ex.getMessage());
        }
    }

}
