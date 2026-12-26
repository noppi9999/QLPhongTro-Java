package com.qlphongtro.ui;
import com.qlphongtro.dao.PhongTroDAO;
import com.qlphongtro.dao.SuCoDAO;
import com.qlphongtro.model.PhongTro;
import com.qlphongtro.model.SuCo;
import com.qlphongtro.util.ThongBao;
import java.awt.BorderLayout;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
public class SuCoPanel extends JPanel {
    private interface Viec { void chay() throws Exception; }
    private final SuCoDAO dao = new SuCoDAO();
    private List<SuCo> ds = new ArrayList<>();
    private final JTextField txtTim = new JTextField(20), txtMa = new JTextField(14), txtTieuDe = new JTextField(14), txtMoTa = new JTextField(14), txtChiPhi = new JTextField(14);
    private final JComboBox<String> cboLoc = new JComboBox<>(), cboPhong = new JComboBox<>(), cboNguoi = new JComboBox<>(),
            cboTT = new JComboBox<>(new String[]{"Chờ xử lý", "Đang xử lý", "Đã xong"});
    private final JSpinner spnNgay = UiHelper.taoNgay(), spnXong = UiHelper.taoNgay();
    private final JLabel lblChuaXong = new JLabel();
    private final DefaultTableModel model = UiHelper.taoModel("Mã SC", "Phòng", "Người báo", "Tiêu đề", "Mô tả", "Ngày báo", "Ngày xong", "Chi phí", "Trạng thái");
    private final JTable tbl = UiHelper.taoBang(model);
    public SuCoPanel() {
        setLayout(new BorderLayout(8, 8));
        txtMa.setEditable(false);
        spnXong.setEnabled(false);
        cboTT.addActionListener(e -> spnXong.setEnabled("Đã xong".equals(cboTT.getSelectedItem())));
        JPanel tim = new JPanel(), loc = new JPanel(), tren = new JPanel(new java.awt.GridLayout(2, 1));
        tim.add(UiHelper.tieuDe("QUẢN LÝ SỰ CỐ"));
        tim.add(txtTim);
        tim.add(nut("Tìm kiếm", this::taiDuLieu));
        tim.add(nut("Hiện tất cả", () -> {
            txtTim.setText("");
            cboLoc.setSelectedIndex(0);
        }));
        loc.add(new JLabel("Lọc theo phòng:"));
        loc.add(cboLoc);
        loc.add(lblChuaXong);
        tren.add(tim);
        tren.add(loc);
        JPanel duoi = new JPanel(new BorderLayout());
        duoi.add(UiHelper.formLuoi(3, "Mã sự cố", txtMa, "Phòng", cboPhong, "Người báo", cboNguoi, "Tiêu đề", txtTieuDe,
                "Mô tả", txtMoTa, "Ngày báo", spnNgay, "Ngày xong", spnXong, "Chi phí", txtChiPhi, "Trạng thái", cboTT));
        duoi.add(UiHelper.hangNut(nut("Thêm", () -> luu(true)), nut("Sửa", () -> luu(false)),
                nut("Xóa", this::xoa), nut("Làm mới", this::lamMoi)), BorderLayout.SOUTH);
        add(tren, BorderLayout.NORTH);
        add(new JScrollPane(tbl));
        add(duoi, BorderLayout.SOUTH);
        cboLoc.addActionListener(e -> chay(this::taiDuLieu));
        cboPhong.addActionListener(e -> chay(this::taiNguoi));
        tbl.getSelectionModel().addListSelectionListener(e -> hienLenForm());
        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & java.awt.event.HierarchyEvent.SHOWING_CHANGED) != 0 && isShowing()) chay(this::taiPhong);
        });
    }
    private void taiPhong() throws Exception {
        DefaultComboBoxModel<String> phong = new DefaultComboBoxModel<>(new String[]{"(chọn phòng)"}),
                loc = new DefaultComboBoxModel<>(new String[]{"Tất cả phòng"});
        for (PhongTro p : new PhongTroDAO().getAll()) {
            phong.addElement(p.getMaPhong());
            loc.addElement(p.getMaPhong());
        }
        cboPhong.setModel(phong);
        cboLoc.setModel(loc);
        taiNguoi();
        taiDuLieu();
    }
    private void taiNguoi() throws Exception {
        DefaultComboBoxModel<String> nguoi = new DefaultComboBoxModel<>(new String[]{"(chọn người)"});
        for (String ma : dao.layDsNguoi((String) cboPhong.getSelectedItem())) nguoi.addElement(ma);
        cboNguoi.setModel(nguoi);
    }
    private JButton nut(String ten, Viec viec) {
        JButton b = new JButton(ten);
        b.addActionListener(e -> chay(viec));
        return b;
    }
    private void chay(Viec viec) {
        try {
            viec.chay();
        } catch (Exception e) {
            ThongBao.showError(this, e.getMessage());
        }
    }
    private void taiDuLieu() throws Exception {
        ds = dao.timKiem(txtTim.getText().trim());
        if (cboLoc.getSelectedIndex() > 0) ds.removeIf(s -> !cboLoc.getSelectedItem().equals(s.getMP()));
        model.setRowCount(0);
        for (SuCo s : ds) {
            model.addRow(new Object[]{s.getMSC(), s.getMP(), s.getMN(), s.getTD(), s.getMT(),
                s.getNB() == null ? "" : s.getNB().toLocalDate(), s.getNX() == null ? "" : s.getNX().toLocalDate(), s.getCP(), s.getTT()});
        }
        lblChuaXong.setText("Sự cố chưa xong: " + dao.timKiem("").stream().filter(s -> !"Đã xong".equals(s.getTT())).count());
    }
    private SuCo dangChon() throws Exception {
        if (tbl.getSelectedRow() < 0) throw new Exception("Hãy chọn một sự cố");
        return ds.get(tbl.convertRowIndexToModel(tbl.getSelectedRow()));
    }
    private void hienLenForm() {
        if (tbl.getSelectedRow() < 0) return;
        SuCo s = ds.get(tbl.convertRowIndexToModel(tbl.getSelectedRow()));
        txtMa.setText(s.getMSC());
        cboPhong.setSelectedItem(s.getMP());
        cboNguoi.setSelectedItem(s.getMN());
        txtTieuDe.setText(s.getTD());
        txtMoTa.setText(s.getMT());
        datNgay(spnNgay, s.getNB());
        datNgay(spnXong, s.getNX());
        txtChiPhi.setText(s.getCP() == null ? "" : s.getCP().toPlainString());
        cboTT.setSelectedItem(s.getTT());
    }
    private void lamMoi() {
        tbl.clearSelection();
        for (JTextField o : new JTextField[]{txtMa, txtTieuDe, txtMoTa, txtChiPhi}) o.setText("");
        cboPhong.setSelectedIndex(0);
        cboNguoi.setSelectedIndex(0);
        cboTT.setSelectedIndex(0);
        spnNgay.setValue(new Date());
        spnXong.setValue(new Date());
    }
    private void luu(boolean laThem) throws Exception {
        SuCo cu = laThem ? null : dangChon();
        String chiPhi = txtChiPhi.getText().trim();
        if (cboPhong.getSelectedIndex() <= 0 || cboNguoi.getSelectedIndex() <= 0 || txtTieuDe.getText().trim().isEmpty() || !chiPhi.matches("\\d{0,10}"))
            throw new Exception("Hãy chọn phòng, người báo, nhập tiêu đề và chi phí là số không âm");
        SuCo s = new SuCo();
        s.setMSC(laThem ? dao.taoMaSC() : cu.getMSC());
        s.setMP((String) cboPhong.getSelectedItem());
        s.setMN((String) cboNguoi.getSelectedItem());
        s.setTD(txtTieuDe.getText().trim());
        s.setMT(txtMoTa.getText().trim());
        s.setNB(layNgay(spnNgay));
        s.setCP(chiPhi.isEmpty() ? BigDecimal.ZERO : new BigDecimal(chiPhi));
        s.setTT((String) cboTT.getSelectedItem());
        if (spnXong.isEnabled()) {
            s.setNX(layNgay(spnXong));
            if (s.getNX().toLocalDate().isBefore(s.getNB().toLocalDate())) throw new Exception("Ngày xong không được nhỏ hơn ngày báo");
        }
        if (laThem) dao.them(s);
        else dao.sua(s);
        xong();
    }
    private void datNgay(JSpinner o, LocalDateTime ngay) {
        o.setValue(ngay == null ? new Date() : Date.from(ngay.atZone(ZoneId.systemDefault()).toInstant()));
    }
    private LocalDateTime layNgay(JSpinner o) {
        return ((Date) o.getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
    }
    private void xoa() throws Exception {
        SuCo s = dangChon();
        if (!ThongBao.confirm(this, "Xóa sự cố " + s.getMSC() + "?")) return;
        dao.xoa(s.getMSC());
        xong();
    }
    private void xong() throws Exception {
        lamMoi();
        taiDuLieu();
        ThongBao.showInfo(this, "Thành công");
    }
}