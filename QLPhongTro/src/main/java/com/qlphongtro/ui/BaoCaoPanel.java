package com.qlphongtro.ui;
 
import com.qlphongtro.dao.BaoCaoDAO;
import com.qlphongtro.model.BaoCao;
import com.qlphongtro.util.DinhDang;
import com.qlphongtro.util.HangSo;
import com.qlphongtro.util.ThongBao;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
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
 * Trang báo cáo thống kê, chỉ Admin vào được (chỉ ĐỌC dữ liệu, không sửa bảng).
 * GIAO DIỆN ĐÃ DỰNG SẴN. TV3 chỉ cần viết phần xử lý trong các hàm có chữ TODO.
 * @author TV3
 */
public class BaoCaoPanel extends JPanel {
    private final BaoCaoDAO baoCaoDAO = new BaoCaoDAO();
    private final JComboBox<String> cboLoaiBaoCao = new JComboBox<>(new String[]{
        "Doanh thu theo tháng", "Doanh thu theo năm", "Công nợ theo phòng", "Tỷ lệ lấp đầy phòng"});
    private final JSpinner spnTuNgay = UiHelper.taoNgay();
    private final JSpinner spnDenNgay = UiHelper.taoNgay();
    private final JButton btnXem = new JButton("Xem báo cáo");
    private final JButton btnXuatExcel = new JButton("Xuất Excel");

    private final DefaultTableModel modelBaoCao = UiHelper.taoModel("Chỉ tiêu", "Giá trị");
    private final JTable tblBaoCao = UiHelper.taoBang(modelBaoCao);
    private final JLabel lblTong = new JLabel("Tổng: 0");
    /** Khung để vẽ biểu đồ (JFreeChart) nếu làm thêm; chưa có thì để trống. */
    private final JPanel pnlBieuDo = new JPanel(new BorderLayout());

    public BaoCaoPanel() {
        buildUI();
        addEvents();
    }

    // ============================================================ GIAO DIỆN (đã xong)
    private void buildUI() {
        setLayout(new BorderLayout(8, 8));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel pnlTren = new JPanel(new BorderLayout());
        pnlTren.add(UiHelper.tieuDe("BÁO CÁO THỐNG KÊ"), BorderLayout.NORTH);
        JPanel pnlLoc = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pnlLoc.add(new JLabel("Loại báo cáo:"));
        pnlLoc.add(cboLoaiBaoCao);
        pnlLoc.add(new JLabel("Từ ngày"));
        pnlLoc.add(spnTuNgay);
        pnlLoc.add(new JLabel("đến"));
        pnlLoc.add(spnDenNgay);
        pnlLoc.add(btnXem);
        pnlLoc.add(btnXuatExcel);
        pnlTren.add(pnlLoc, BorderLayout.CENTER);
        add(pnlTren, BorderLayout.NORTH);

        JPanel pnlGiua = new JPanel(new GridLayout(1, 2, 10, 0));
        JPanel pnlBang = new JPanel(new BorderLayout());
        pnlBang.add(new JScrollPane(tblBaoCao), BorderLayout.CENTER);
        pnlBang.add(lblTong, BorderLayout.SOUTH);
        pnlGiua.add(UiHelper.khungCoTieuDe("Số liệu", pnlBang));
        pnlGiua.add(UiHelper.khungCoTieuDe("Biểu đồ", pnlBieuDo));
        add(pnlGiua, BorderLayout.CENTER);
    }

    private void addEvents() {
        btnXem.addActionListener(e -> viewBaoCao());
        btnXuatExcel.addActionListener(e -> exportExcel());
    }

    // ============================================================ XỬ LÝ (TODO: bạn viết)
    /** Theo cboLoaiBaoCao và khoảng ngày: đổi tên cột modelBaoCao, đổ số liệu, cập nhật lblTong (và biểu đồ nếu có). */
     private void viewBaoCao() {
        // TODO: gọi BaoCaoDAO tương ứng với loại báo cáo
        int loai = cboLoaiBaoCao.getSelectedIndex();
        Date tu = (Date) spnTuNgay.getValue();
        Date den = (Date) spnDenNgay.getValue();
        // Chỉ báo cáo doanh thu mới dùng khoảng ngày
        if (loai <= 1 && new java.sql.Date(tu.getTime()).toString()
                .compareTo(new java.sql.Date(den.getTime()).toString()) > 0) {
            ThongBao.showError(this, "Từ ngày phải trước hoặc bằng đến ngày!");
            return;
        }
        try {
            List<BaoCao> soLieu;
            String[] cot;
            if (loai == 0) {
                soLieu = baoCaoDAO.doanhThuTheoThang(tu, den);
                cot = new String[]{"Tháng", "Doanh thu"};
            } else if (loai == 1) {
                soLieu = baoCaoDAO.doanhThuTheoNam(tu, den);
                cot = new String[]{"Năm", "Doanh thu"};
            } else if (loai == 2) {
                soLieu = baoCaoDAO.congNoTheoPhong();
                cot = new String[]{"Phòng", "Còn nợ"};
            } else {
                soLieu = baoCaoDAO.phongTheoTrangThai();
                cot = new String[]{"Trạng thái", "Số phòng"};
            }

            modelBaoCao.setColumnIdentifiers(cot);
            modelBaoCao.setRowCount(0);
            long tong = 0;
            long dangThue = 0;
            for (BaoCao dong : soLieu) {
                tong += dong.getGiaTri();
                if (HangSo.PHONG_DANG_THUE.equals(dong.getChiTieu())) {
                    dangThue = dong.getGiaTri();
                }
                Object giaTri = loai == 3 ? dong.getGiaTri() : DinhDang.tien(dong.getGiaTri());
                modelBaoCao.addRow(new Object[]{dong.getChiTieu(), giaTri});
            }

            if (loai == 3) {
                long tyLe = tong == 0 ? 0 : Math.round(dangThue * 100.0 / tong);
                lblTong.setText("Tỷ lệ lấp đầy: " + tyLe + "% (" + dangThue + "/" + tong + " phòng)");
            } else {
                lblTong.setText("Tổng: " + DinhDang.tien(tong));
            }
        } catch (RuntimeException ex) {
            ThongBao.showError(this, ex.getMessage());
        }
    }

    private void exportExcel() {
        // TODO: xuất modelBaoCao ra file .xlsx (Apache POI, thêm thư viện vào pom.xml)
        // Ở đây tự ghi file .xlsx bằng java.util.zip nên không cần thêm thư viện
        if (modelBaoCao.getRowCount() == 0) {
            ThongBao.showError(this, "Chưa có số liệu, hãy bấm Xem báo cáo trước!");
            return;
        }
        JFileChooser chon = new JFileChooser();
        chon.setSelectedFile(new File("BaoCao.xlsx"));
        if (chon.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chon.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".xlsx")) {
            file = new File(file.getPath() + ".xlsx");
        }
        if (file.exists() && !ThongBao.confirm(this, "File đã tồn tại, ghi đè?")) {
            return;
        }
        try {
            ghiXlsx(file);
            ThongBao.showInfo(this, "Đã xuất file: " + file.getAbsolutePath());
        } catch (IOException | NumberFormatException ex) {
            ThongBao.showError(this, "Không xuất được file: " + ex.getMessage());
        }
    }

    /** File .xlsx thực chất là một file zip chứa vài file XML. */
    private void ghiXlsx(File file) throws IOException {
        StringBuilder dong = new StringBuilder();
        dong.append(dongXml(cboLoaiBaoCao.getSelectedItem()));
        dong.append(dongXml(modelBaoCao.getColumnName(0), modelBaoCao.getColumnName(1)));
        for (int i = 0; i < modelBaoCao.getRowCount(); i++) {
            // Chỉ giữ chữ số để Excel hiểu là số
            String so = String.valueOf(modelBaoCao.getValueAt(i, 1)).replaceAll("\\D", "");
            dong.append(dongXml(modelBaoCao.getValueAt(i, 0), Long.valueOf(so)));
        }
        dong.append(dongXml(lblTong.getText()));

        String goc = "http://schemas.openxmlformats.org/";
        String kieu = "application/vnd.openxmlformats-officedocument.spreadsheetml.";
        String lienKet = "<Relationships xmlns='" + goc + "package/2006/relationships'>"
                + "<Relationship Id='rId1' Type='" + goc + "officeDocument/2006/relationships/";
        try (ZipOutputStream zip = new ZipOutputStream(new FileOutputStream(file))) {
            ghiPhan(zip, "[Content_Types].xml", "<Types xmlns='" + goc + "package/2006/content-types'>"
                    + "<Default Extension='rels' ContentType='application/vnd.openxmlformats-package.relationships+xml'/>"
                    + "<Override PartName='/xl/workbook.xml' ContentType='" + kieu + "sheet.main+xml'/>"
                    + "<Override PartName='/xl/worksheets/sheet1.xml' ContentType='" + kieu + "worksheet+xml'/>"
                    + "</Types>");
            ghiPhan(zip, "_rels/.rels", lienKet + "officeDocument' Target='xl/workbook.xml'/></Relationships>");
            ghiPhan(zip, "xl/workbook.xml", "<workbook xmlns='" + goc + "spreadsheetml/2006/main' xmlns:r='"
                    + goc + "officeDocument/2006/relationships'>"
                    + "<sheets><sheet name='BaoCao' sheetId='1' r:id='rId1'/></sheets></workbook>");
            ghiPhan(zip, "xl/_rels/workbook.xml.rels",
                    lienKet + "worksheet' Target='worksheets/sheet1.xml'/></Relationships>");
            ghiPhan(zip, "xl/worksheets/sheet1.xml", "<worksheet xmlns='" + goc + "spreadsheetml/2006/main'>"
                    + "<cols><col min='1' max='2' width='25' customWidth='1'/></cols>"
                    + "<sheetData>" + dong + "</sheetData></worksheet>");
        }
    }

    private String dongXml(Object... cacO) {
        StringBuilder xml = new StringBuilder("<row>");
        for (Object o : cacO) {
            if (o instanceof Number) {
                xml.append("<c><v>").append(o).append("</v></c>");
            } else {
                String chu = String.valueOf(o).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
                xml.append("<c t='inlineStr'><is><t>").append(chu).append("</t></is></c>");
            }
        }
        return xml.append("</row>").toString();
    }

    private void ghiPhan(ZipOutputStream zip, String ten, String noiDung) throws IOException {
        zip.putNextEntry(new ZipEntry(ten));
        zip.write(noiDung.getBytes(StandardCharsets.UTF_8));
        zip.closeEntry();
    }
}
