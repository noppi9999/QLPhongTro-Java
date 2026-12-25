package com.qlphongtro.ui;
import com.qlphongtro.dao.PhongTroDAO;
import com.qlphongtro.dao.ThietBiDAO;
import com.qlphongtro.model.PhongTro;
import com.qlphongtro.model.ThietBi;
import com.qlphongtro.util.ThongBao;
import java.awt.BorderLayout;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
public class ThietBiPanel extends JPanel {
    private interface Viec { void chay() throws Exception; }
    private final ThietBiDAO dao = new ThietBiDAO();
    private List<ThietBi> ds = new ArrayList<>();
    private final JTextField txtTim = new JTextField(20), txtMa = new JTextField(14), txtTen = new JTextField(14),
            txtSL = new JTextField(14), txtGhiChu = new JTextField(14);
    private final JComboBox<String> cboLoc = new JComboBox<>(), cboPhong = new JComboBox<>(),
            cboTT = new JComboBox<>(new String[]{"Tốt", "Hỏng", "Đang sửa"});
    private final JSpinner spnNgay = UiHelper.taoNgay();
    private final JLabel lblHong = new JLabel();
    private final DefaultTableModel model = UiHelper.taoModel("Mã TB", "Phòng", "Tên thiết bị", "Số lượng", "Tình trạng", "Ngày nhập", "Ghi chú");
    private final JTable tbl = UiHelper.taoBang(model);
    public ThietBiPanel() {
        setLayout(new BorderLayout(8, 8));
        txtMa.setEditable(false);
        JPanel tim = new JPanel(), loc = new JPanel(), tren = new JPanel(new java.awt.GridLayout(2, 1));
        tim.add(UiHelper.tieuDe("QUẢN LÝ THIẾT BỊ"));
        tim.add(txtTim);
        tim.add(nut("Tìm kiếm", this::taiDuLieu));
        tim.add(nut("Hiện tất cả", () -> {
            txtTim.setText("");
            cboLoc.setSelectedIndex(0);
        }));
        loc.add(new JLabel("Lọc theo phòng:"));
        loc.add(cboLoc);
        loc.add(lblHong);
        tren.add(tim);
        tren.add(loc);
        JPanel duoi = new JPanel(new BorderLayout());
        duoi.add(UiHelper.formLuoi(3, "Mã thiết bị", txtMa, "Phòng", cboPhong, "Tên thiết bị", txtTen,
                "Số lượng", txtSL, "Tình trạng", cboTT, "Ngày nhập", spnNgay, "Ghi chú", txtGhiChu));
        duoi.add(UiHelper.hangNut(
                nut("Thêm", () -> luu(true)), nut("Sửa", () -> luu(false)), nut("Xóa", this::xoa), nut("Làm mới", this::lamMoi),
                nut("Đặt: Tốt", () -> datTinhTrang("Tốt")),
                nut("Đặt: Hỏng", () -> datTinhTrang("Hỏng")),
                nut("Đặt: Đang sửa", () -> datTinhTrang("Đang sửa"))), BorderLayout.SOUTH);
        add(tren, BorderLayout.NORTH);
        add(new JScrollPane(tbl));
        add(duoi, BorderLayout.SOUTH);
        cboLoc.addActionListener(e -> chay(this::taiDuLieu));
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
        taiDuLieu();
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
        if (cboLoc.getSelectedIndex() > 0) ds.removeIf(t -> !cboLoc.getSelectedItem().equals(t.getMP()));
        model.setRowCount(0);
        for (ThietBi t : ds) {
            model.addRow(new Object[]{t.getMaTB(), t.getMP(), t.getTTP(), t.getSL(), t.getTT(),
                t.getNN() == null ? "" : t.getNN().toLocalDate(), t.getGC()});
        }
        lblHong.setText("Thiết bị hỏng: " + dao.timKiem("").stream().filter(t -> "Hỏng".equals(t.getTT())).count());
    }
    private ThietBi dangChon() throws Exception {
        if (tbl.getSelectedRow() < 0) throw new Exception("Hãy chọn một thiết bị");
        return ds.get(tbl.convertRowIndexToModel(tbl.getSelectedRow()));
    }
    private void hienLenForm() {
        if (tbl.getSelectedRow() < 0) return;
        ThietBi t = ds.get(tbl.convertRowIndexToModel(tbl.getSelectedRow()));
        txtMa.setText(t.getMaTB());
        cboPhong.setSelectedItem(t.getMP());
        txtTen.setText(t.getTTP());
        txtSL.setText(String.valueOf(t.getSL()));
        cboTT.setSelectedItem(t.getTT());
        if (t.getNN() != null) spnNgay.setValue(Date.from(t.getNN().atZone(ZoneId.systemDefault()).toInstant()));
        txtGhiChu.setText(t.getGC());
    }
    private void lamMoi() {
        tbl.clearSelection();
        for (JTextField o : new JTextField[]{txtMa, txtTen, txtSL, txtGhiChu}) o.setText("");
        cboPhong.setSelectedIndex(0);
        cboTT.setSelectedIndex(0);
        spnNgay.setValue(new Date());
    }
    private void luu(boolean laThem) throws Exception {
        if (!laThem) dangChon();
        if (cboPhong.getSelectedIndex() <= 0 || txtTen.getText().trim().isEmpty() || !txtSL.getText().trim().matches("[1-9]\\d{0,8}"))
            throw new Exception("Hãy chọn phòng, nhập tên thiết bị và số lượng lớn hơn 0");
        ThietBi t = new ThietBi();
        t.setMaTB(laThem ? dao.taoMaTB() : txtMa.getText());
        t.setMP((String) cboPhong.getSelectedItem());
        t.setTTP(txtTen.getText().trim());
        t.setSL(Integer.parseInt(txtSL.getText().trim()));
        t.setTT((String) cboTT.getSelectedItem());
        t.setNN(((Date) spnNgay.getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime());
        t.setGC(txtGhiChu.getText().trim());
        if (laThem) dao.them(t);
        else dao.sua(t);
        xong();
    }
    private void xoa() throws Exception {
        ThietBi t = dangChon();
        if (!ThongBao.confirm(this, "Xóa thiết bị " + t.getMaTB() + "?")) return;
        dao.xoa(t.getMaTB());
        xong();
    }
    private void datTinhTrang(String tinhTrang) throws Exception {
        ThietBi t = dangChon();
        t.setTT(tinhTrang);
        dao.sua(t);
        xong();
    }
    private void xong() throws Exception {
        lamMoi();
        taiDuLieu();
        ThongBao.showInfo(this, "Thành công");
    }
}