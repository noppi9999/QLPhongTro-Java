package com.qlphongtro.ui;
 
import com.qlphongtro.dao.HopDongDAO;
import com.qlphongtro.dao.NguoiThueDAO;
import com.qlphongtro.model.HopDong;
import com.qlphongtro.model.NguoiThue;
import com.qlphongtro.util.DinhDang;
import com.qlphongtro.util.HangSo;
import com.qlphongtro.util.MaUtil;
import com.qlphongtro.util.ThongBao;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Trang quản lý hợp đồng (bảng HopDong).
 * GIAO DIỆN ĐÃ DỰNG SẴN. TV3 chỉ cần viết phần xử lý trong các hàm có chữ TODO
 * (và tạo Model + DAO của bảng này). Bố cục chuẩn: trên = tìm kiếm, giữa = bảng, dưới = ô nhập + nút.
 * @author TV3
 */
public class HopDongPanel extends JPanel {
    private final HopDongDAO hopDongDAO = new HopDongDAO();
    private final NguoiThueDAO nguoiThueDAO = new NguoiThueDAO();
    
    // ---- Tìm kiếm / lọc
    private final JTextField txtTimKiem = new JTextField(20);
    private final JButton btnTimKiem = new JButton("Tìm kiếm");
    private final JButton btnHienTatCa = new JButton("Hiện tất cả");
    private final JButton btnSapHetHan = new JButton("Chỉ hiện HĐ sắp hết hạn");

    // ---- Bảng
    private final DefaultTableModel modelHopDong = UiHelper.taoModel("Mã HĐ", "Mã phòng", "Người thuê", "Ngày bắt đầu", "Ngày kết thúc", "Tiền cọc", "Trạng thái");
    private final JTable tblHopDong = UiHelper.taoBang(modelHopDong);

    // ---- Ô nhập
    private final JTextField txtMaHD = new JTextField(14);
    private final JComboBox<String> cboPhong = new JComboBox<>(new String[]{"(chọn phòng)"});
    private final JComboBox<String> cboNguoiThue = new JComboBox<>(new String[]{"(chọn người thuê)"});
    private final JSpinner spnDayStart = UiHelper.taoNgay();
    private final JSpinner spnDayEnd = UiHelper.taoNgay();
    private final JTextField txtTienCoc = new JTextField(14);
    private final JComboBox<String> cboTrangThai = new JComboBox<>(new String[]{"Còn hạn", "Hết hạn"});

    // ---- Nút
    private final JButton btnThem = new JButton("Thêm");
    private final JButton btnSua = new JButton("Sửa");
    private final JButton btnXoa = new JButton("Xóa");
    private final JButton btnLamMoi = new JButton("Làm mới");
    private final JButton btnGiaHan = new JButton("Gia hạn");
    private final JButton btnThanhLy = new JButton("Thanh lý");

    public HopDongPanel() {
        buildUI();
        addEvents();
        loadCombobox();
        loadDuLieu();
    }

    // ============================================================ GIAO DIỆN (đã xong)
    private void buildUI() {
        setLayout(new BorderLayout(8, 8));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel pnlTren = new JPanel(new BorderLayout());
        pnlTren.add(UiHelper.tieuDe("QUẢN LÝ HỢP ĐỒNG"), BorderLayout.WEST);
        JPanel pnlTimKiem = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnlTimKiem.add(txtTimKiem);
        pnlTimKiem.add(btnTimKiem);
        pnlTimKiem.add(btnHienTatCa);
        pnlTren.add(pnlTimKiem, BorderLayout.EAST);
        JPanel pnlLoc = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pnlLoc.add(btnSapHetHan);
        JPanel pnlDau = new JPanel(new BorderLayout());
        pnlDau.add(pnlTren, BorderLayout.NORTH);
        pnlDau.add(pnlLoc, BorderLayout.SOUTH);
        add(pnlDau, BorderLayout.NORTH);

        add(new JScrollPane(tblHopDong), BorderLayout.CENTER);

        JPanel pnlDuoi = new JPanel(new BorderLayout());
        pnlDuoi.add(UiHelper.formLuoi(3, "Mã hợp đồng", txtMaHD, "Phòng (chỉ phòng trống)", cboPhong, "Người thuê", cboNguoiThue, "Ngày bắt đầu", spnDayStart, "Ngày kết thúc", spnDayEnd, "Tiền cọc (đ)", txtTienCoc, "Trạng thái", cboTrangThai), BorderLayout.CENTER);
        pnlDuoi.add(UiHelper.hangNut(btnThem, btnSua, btnXoa, btnLamMoi, btnGiaHan, btnThanhLy), BorderLayout.SOUTH);
        add(pnlDuoi, BorderLayout.SOUTH);
        txtMaHD.setEditable(false);
    }

    private void addEvents() {
        btnThem.addActionListener(e -> addHopDong());
        btnSua.addActionListener(e -> editHopDong());
        btnXoa.addActionListener(e -> deleteHopDong());
        btnLamMoi.addActionListener(e -> clearForm());
        btnTimKiem.addActionListener(e -> searchHopDong());
        txtTimKiem.addActionListener(e -> searchHopDong());
        btnHienTatCa.addActionListener(e -> {
            txtTimKiem.setText("");
            loadDuLieu();
        });
        btnGiaHan.addActionListener(e -> openGiaHanDialog());
        btnThanhLy.addActionListener(e -> openThanhLyDialog());
        btnSapHetHan.addActionListener(e -> filterSapHetHan());
        tblHopDong.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblHopDong.getSelectedRow() >= 0) {
                fillForm(tblHopDong.getSelectedRow());
            }
        });
    }

    // ============================================================ XỬ LÝ (TODO: bạn viết)
    /** Nạp phòng Trống vào cboPhong và người thuê vào cboNguoiThue. */
    private void loadCombobox() {
        // TODO: lấy dữ liệu từ DAO rồi addItem vào combobox
        try {
            cboPhong.removeAllItems();
            cboPhong.addItem("(chọn phòng)");
            for (String ma : hopDongDAO.getPhongTrong()) {
                cboPhong.addItem(ma);
            }
            cboNguoiThue.removeAllItems();
            cboNguoiThue.addItem("(chọn người thuê)");
            for (NguoiThue n : nguoiThueDAO.getAll()) {
                cboNguoiThue.addItem(n.getMaNguoi() + " - " + n.getHoTen());
            }
        } catch (RuntimeException ex) {
            ThongBao.showError(this, ex.getMessage());
        }
    }

    /** Đổ dữ liệu từ DAO lên bảng modelHopDong. */
    private void loadDuLieu() {
        // TODO: modelHopDong.setRowCount(0); gọi DAO.getAll(); addRow từng bản ghi
        try {
            hienThi(hopDongDAO.getAll());
        } catch (RuntimeException ex) {
            ThongBao.showError(this, ex.getMessage());
        }
    }

    private void hienThi(List<HopDong> ds) {
        modelHopDong.setRowCount(0);
        for (HopDong h : ds) {
            modelHopDong.addRow(new Object[]{h.getMaHD(), h.getMaPhong(),
                h.getMaNguoi() + " - " + h.getTenNguoi(), DinhDang.ngay(h.getDayStart()),
                DinhDang.ngay(h.getDayEnd()), DinhDang.tien(h.getTienCoc()), h.getTrangThai()});
        }
    }

    /** Lấy chữ ở một ô của dòng đang chọn. */
    private String o(int row, int cot) {
        return String.valueOf(tblHopDong.getValueAt(row, cot));
    }

    private Date doiNgay(String chu) {
        try {
            return new SimpleDateFormat("dd/MM/yyyy").parse(chu);
        } catch (ParseException e) {
            throw new RuntimeException("Ngày không hợp lệ: " + chu);
        }
    }

    /** Đổ dòng đang chọn lên các ô nhập. */
    private void fillForm(int row) {
        // TODO: đọc modelHopDong.getValueAt(row, cột) rồi setText / setSelectedItem cho từng ô
        loadCombobox();
        String maPhong = o(row, 1);
        cboPhong.addItem(maPhong); // phòng đang thuê không có trong danh sách phòng trống
        cboPhong.setSelectedItem(maPhong);
        txtMaHD.setText(o(row, 0));
        cboNguoiThue.setSelectedItem(o(row, 2));
        spnDayStart.setValue(doiNgay(o(row, 3)));
        spnDayEnd.setValue(doiNgay(o(row, 4)));
        txtTienCoc.setText(o(row, 5).replaceAll("\\D", ""));
        cboTrangThai.setSelectedItem(o(row, 6));
    }

    /** Xóa trắng các ô nhập (nút Làm mới). */
    private void clearForm() {
        // TODO: setText("") cho các ô, đưa combobox về mục đầu, tbl.clearSelection()
        tblHopDong.clearSelection();
        txtMaHD.setText("");
        loadCombobox();
        spnDayStart.setValue(new Date());
        spnDayEnd.setValue(new Date());
        txtTienCoc.setText("");
        cboTrangThai.setSelectedIndex(0);
    }

    /** Kiểm tra các ô nhập, báo lỗi bằng ThongBao.showError và trả về false nếu sai. */
    private boolean validateInput() {
        // TODO: kiểm tra rỗng / đúng định dạng (dùng Validator)
        String loi = null;
        if (cboPhong.getSelectedIndex() <= 0) {
            loi = "Vui lòng chọn phòng!";
        } else if (cboNguoiThue.getSelectedIndex() <= 0) {
            loi = "Vui lòng chọn người thuê!";
        } else if (!sauNgay((Date) spnDayEnd.getValue(), (Date) spnDayStart.getValue())) {
            loi = "Ngày kết thúc phải sau ngày bắt đầu!";
        } else if (!txtTienCoc.getText().trim().matches("\\d{1,12}")) {
            loi = "Tiền cọc chỉ gồm chữ số!";
        }
        if (loi != null) {
            ThongBao.showError(this, loi);
        }
        return loi == null;
    }

    // So sánh theo ngày, bỏ qua giờ phút
    private boolean sauNgay(Date a, Date b) {
        return new java.sql.Date(a.getTime()).toLocalDate().isAfter(new java.sql.Date(b.getTime()).toLocalDate());
    }

    private HopDong layTuForm(String maHD) {
        HopDong h = new HopDong();
        h.setMaHD(maHD);
        h.setMaPhong((String) cboPhong.getSelectedItem());
        h.setMaNguoi(((String) cboNguoiThue.getSelectedItem()).split(" - ")[0]);
        h.setDayStart((Date) spnDayStart.getValue());
        h.setDayEnd((Date) spnDayEnd.getValue());
        h.setTienCoc(Long.parseLong(txtTienCoc.getText().trim()));
        h.setTrangThai((String) cboTrangThai.getSelectedItem());
        return h;
    }

    private void addHopDong() {
        // TODO (Thêm): validateInput() -> tạo đối tượng -> DAO.insert -> thông báo -> loadDuLieu() -> clearForm()
        if (!validateInput()) {
            return;
        }
        try {
            String ma = txtMaHD.getText().trim();
            if (ma.isEmpty()) {
                ma = MaUtil.generateMa("HD", hopDongDAO.getMaCuoi(), 3);
            }
            HopDong h = layTuForm(ma);
            if (HangSo.HD_CON_HAN.equals(h.getTrangThai()) && hopDongDAO.phongDaThue(h.getMaPhong(), "")) {
                ThongBao.showError(this, "Phòng này đang có người thuê!");
                return;
            }
            hopDongDAO.insert(h);
            ThongBao.showInfo(this, "Thêm hợp đồng thành công!");
            loadDuLieu();
            clearForm();
        } catch (RuntimeException ex) {
            baoLoi(ex, "Mã hợp đồng bị trùng hoặc dữ liệu liên kết không hợp lệ!");
        }
    }

    private void editHopDong() {
        // TODO (Sửa): chọn dòng -> validateInput() -> DAO.update -> loadDuLieu() -> clearForm()
        int row = tblHopDong.getSelectedRow();
        if (row < 0 || !o(row, 0).equals(txtMaHD.getText())) {
            ThongBao.showError(this, "Hãy chọn một dòng để sửa và giữ nguyên mã!");
            return;
        }
        if (!validateInput()) {
            return;
        }
        try {
            HopDong h = layTuForm(o(row, 0));
            if (HangSo.HD_CON_HAN.equals(h.getTrangThai()) && hopDongDAO.phongDaThue(h.getMaPhong(), h.getMaHD())) {
                ThongBao.showError(this, "Phòng này đang có người thuê!");
                return;
            }
            hopDongDAO.update(h, o(row, 1));
            ThongBao.showInfo(this, "Sửa thành công!");
            loadDuLieu();
            clearForm();
        } catch (RuntimeException ex) {
            baoLoi(ex, "Dữ liệu liên kết không hợp lệ!");
        }
    }

    private void deleteHopDong() {
        // TODO (Xóa): chọn dòng -> ThongBao.confirm -> DAO.delete (bắt lỗi khóa ngoại) -> loadDuLieu()
        int row = tblHopDong.getSelectedRow();
        if (row < 0) {
            ThongBao.showError(this, "Vui lòng chọn hợp đồng cần xóa!");
            return;
        }
        if (!ThongBao.confirm(this, "Xóa hợp đồng " + o(row, 0) + "?")) {
            return;
        }
        try {
            hopDongDAO.delete(o(row, 0), o(row, 1));
            loadDuLieu();
            clearForm();
        } catch (RuntimeException ex) {
            baoLoi(ex, "Không thể xóa: hợp đồng đã có hóa đơn!");
        }
    }

    private void baoLoi(RuntimeException ex, String loiRangBuoc) {
        ThongBao.showError(this, ex.getCause() instanceof java.sql.SQLIntegrityConstraintViolationException
                ? loiRangBuoc : ex.getMessage());
    }

    private void searchHopDong() {
        // TODO (Tìm kiếm): đọc txtTimKiem -> DAO.search -> hiển thị lên bảng
        try {
            clearForm();
            hienThi(hopDongDAO.search(txtTimKiem.getText().trim()));
        } catch (RuntimeException ex) {
            ThongBao.showError(this, ex.getMessage());
        }
    }

    // Trả về dòng đang chọn nếu hợp đồng còn hạn, ngược lại trả về -1
    private int dongConHan() {
        int row = tblHopDong.getSelectedRow();
        if (row < 0 || !HangSo.HD_CON_HAN.equals(o(row, 6))) {
            ThongBao.showError(this, "Vui lòng chọn một hợp đồng còn hạn!");
            return -1;
        }
        return row;
    }

    private void openGiaHanDialog() {
        // TODO: mở dialog chọn ngày kết thúc mới, cập nhật DayEnd
        int row = dongConHan();
        if (row < 0) {
            return;
        }
        JSpinner spnMoi = UiHelper.taoNgay();
        spnMoi.setValue(doiNgay(o(row, 4)));
        int chon = JOptionPane.showConfirmDialog(this, new Object[]{"Ngày kết thúc mới:", spnMoi},
                "Gia hạn " + o(row, 0), JOptionPane.OK_CANCEL_OPTION);
        if (chon != JOptionPane.OK_OPTION) {
            return;
        }
        if (!sauNgay((Date) spnMoi.getValue(), doiNgay(o(row, 4)))) {
            ThongBao.showError(this, "Ngày mới phải sau ngày kết thúc cũ!");
            return;
        }
        try {
            hopDongDAO.giaHan(o(row, 0), (Date) spnMoi.getValue());
            loadDuLieu();
            clearForm();
        } catch (RuntimeException ex) {
            ThongBao.showError(this, ex.getMessage());
        }
    }

    private void openThanhLyDialog() {
        // TODO: mở dialog ngày trả phòng + tiền cọc hoàn lại; HĐ -> Hết hạn, phòng -> Trống
        int row = dongConHan();
        if (row < 0) {
            return;
        }
        String coc = o(row, 5).replaceAll("\\D", "");
        JSpinner spnTra = UiHelper.taoNgay();
        JTextField txtHoan = new JTextField(coc);
        int chon = JOptionPane.showConfirmDialog(this,
                new Object[]{"Ngày trả phòng:", spnTra, "Tiền cọc hoàn lại (đ):", txtHoan},
                "Thanh lý " + o(row, 0), JOptionPane.OK_CANCEL_OPTION);
        if (chon != JOptionPane.OK_OPTION) {
            return;
        }
        Date ngayTra = (Date) spnTra.getValue();
        String hoan = txtHoan.getText().trim();
        if (sauNgay(doiNgay(o(row, 3)), ngayTra)) {
            ThongBao.showError(this, "Ngày trả không được trước ngày bắt đầu!");
            return;
        }
        if (!hoan.matches("\\d{1,12}") || Long.parseLong(hoan) > Long.parseLong(coc)) {
            ThongBao.showError(this, "Tiền hoàn phải từ 0 đến số tiền cọc!");
            return;
        }
        try {
            hopDongDAO.thanhLy(o(row, 0), o(row, 1), ngayTra);
            ThongBao.showInfo(this, "Đã thanh lý. Tiền cọc hoàn lại: " + DinhDang.tien(Long.parseLong(hoan)));
            loadDuLieu();
            clearForm();
        } catch (RuntimeException ex) {
            ThongBao.showError(this, ex.getMessage());
        }
    }

    private void filterSapHetHan() {
        // TODO: chỉ hiện HĐ còn hạn và sắp hết hạn trong CauHinh.SoNgayCanhBao ngày
        try {
            clearForm();
            hienThi(hopDongDAO.getSapHetHan());
        } catch (RuntimeException ex) {
            ThongBao.showError(this, ex.getMessage());
        }
    }

}