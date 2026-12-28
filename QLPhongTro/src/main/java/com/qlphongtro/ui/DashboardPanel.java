package com.qlphongtro.ui;

import com.qlphongtro.dao.HoaDonDAO;
import com.qlphongtro.dao.HopDongDAO;
import com.qlphongtro.dao.PhongTroDAO;
import com.qlphongtro.dao.SuCoDAO;
import com.qlphongtro.model.HoaDon;
import com.qlphongtro.model.HopDong;
import com.qlphongtro.model.PhongTro;
import com.qlphongtro.model.SuCo;
import com.qlphongtro.util.DinhDang;
import com.qlphongtro.util.ThongBao;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class DashboardPanel extends JPanel {
    private final JLabel lblTongPhong = new JLabel("0");
    private final JLabel lblDangThue = new JLabel("0");
    private final JLabel lblPhongTrong = new JLabel("0");
    private final JLabel lblDoanhThuThang = new JLabel("0 đ");

    private final DefaultTableModel modelHopDongSapHan = UiHelper.taoModel("Mã HĐ", "Phòng", "Người thuê", "Ngày kết thúc");
    private final DefaultTableModel modelHoaDonChuaThu = UiHelper.taoModel("Mã hóa đơn", "Phòng", "Thời gian", "Tổng");
    private final DefaultTableModel modelSuCoCho = UiHelper.taoModel("Mã sự cố", "Phòng", "Tiêu đề", "Ngày báo");
    private final JButton btnLamMoi = new JButton("Làm mới");

    private final PhongTroDAO phongTroDAO = new PhongTroDAO();
    private final HopDongDAO hopDongDAO = new HopDongDAO();
    private final HoaDonDAO hoaDonDAO = new HoaDonDAO();
    private final SuCoDAO suCoDAO = new SuCoDAO();

    public DashboardPanel() {
        buildUI();
        addEvents();
        loadDuLieu();
    }

    // ============================================================ GIAO DIỆN
    private void buildUI() {
        setLayout(new BorderLayout(8, 8));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel pnlTren = new JPanel(new BorderLayout());
        pnlTren.add(UiHelper.tieuDe("TRANG CHỦ"), BorderLayout.WEST);
        JPanel pnlNut = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnlNut.add(btnLamMoi);
        pnlTren.add(pnlNut, BorderLayout.EAST);
        JPanel pnlThe = new JPanel(new GridLayout(1, 4, 10, 0));
        pnlThe.add(UiHelper.the("Tổng số phòng", lblTongPhong));
        pnlThe.add(UiHelper.the("Đang thuê", lblDangThue));
        pnlThe.add(UiHelper.the("Phòng trống", lblPhongTrong));
        pnlThe.add(UiHelper.the("Doanh thu tháng này", lblDoanhThuThang));
        JPanel pnlDau = new JPanel(new BorderLayout(0, 8));
        pnlDau.add(pnlTren, BorderLayout.NORTH);
        pnlDau.add(pnlThe, BorderLayout.CENTER);
        add(pnlDau, BorderLayout.NORTH);

        JPanel pnlCanhBao = new JPanel(new GridLayout(1, 3, 10, 0));
        pnlCanhBao.add(UiHelper.khungCoTieuDe("Hợp đồng sắp hết hạn", new JScrollPane(UiHelper.taoBang(modelHopDongSapHan))));
        pnlCanhBao.add(UiHelper.khungCoTieuDe("Hóa đơn chưa thu", new JScrollPane(UiHelper.taoBang(modelHoaDonChuaThu))));
        pnlCanhBao.add(UiHelper.khungCoTieuDe("Sự cố chờ xử lý", new JScrollPane(UiHelper.taoBang(modelSuCoCho))));
        add(pnlCanhBao, BorderLayout.CENTER);
    }
    private void addEvents() {
        btnLamMoi.addActionListener(e -> loadDuLieu());
        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & java.awt.event.HierarchyEvent.SHOWING_CHANGED) != 0 && isShowing()) {
                loadDuLieu();
            }
        });
    }
    public void loadDuLieu() {
        try{
            int tongPhong=0,dangThue=0,phongTrong=0;
            for(PhongTro p:phongTroDAO.getAll()){
                tongPhong++;
                if("Đang thuê".equalsIgnoreCase(p.getTrangThai())) dangThue++;
                else if("Trống".equalsIgnoreCase(p.getTrangThai())) phongTrong++;
            }
            lblTongPhong.setText(String.valueOf(tongPhong));
            lblDangThue.setText(String.valueOf(dangThue));
            lblPhongTrong.setText(String.valueOf(phongTrong));

            modelHopDongSapHan.setRowCount(0);
            for(HopDong hd:hopDongDAO.getSapHetHan()){
                modelHopDongSapHan.addRow(new Object[]{
                    hd.getMaHD(),hd.getMaPhong(),hd.getTenNguoi(),DinhDang.ngay(hd.getDayEnd())
                });
            }

            modelHoaDonChuaThu.setRowCount(0);
            BigDecimal doanhThu=BigDecimal.ZERO;
            LocalDate now=LocalDate.now();
            for(HoaDon hd:hoaDonDAO.getAll()){
                BigDecimal tong=hd.getTong()==null ? BigDecimal.ZERO : hd.getTong();
                if("Chưa thu".equalsIgnoreCase(hd.getTrangThai())){
                    modelHoaDonChuaThu.addRow(new Object[]{
                        hd.getMaHoaDon(),hd.getMaPhong(),
                        hd.getThoiGian()==null ? "" : DinhDang.ngay(hd.getThoiGian()),
                        DinhDang.tien(tong.longValue())
                    });
                }else if("Đã thu".equalsIgnoreCase(hd.getTrangThai()) && hd.getThoiGian()!=null){
                    LocalDate ngay=new java.sql.Date(hd.getThoiGian().getTime()).toLocalDate();
                    if(ngay.getMonthValue()==now.getMonthValue() && ngay.getYear()==now.getYear()){
                        doanhThu=doanhThu.add(tong);
                    }
                }
            }
            lblDoanhThuThang.setText(DinhDang.tien(doanhThu.longValue()));

            modelSuCoCho.setRowCount(0);
            for(SuCo s:suCoDAO.timKiem("")){
                if("Chờ xử lý".equalsIgnoreCase(s.getTT())){
                    modelSuCoCho.addRow(new Object[]{
                        s.getMSC(),s.getMP(),s.getTD(),s.getNB()==null ? "" : s.getNB().toLocalDate()
                    });
                }
            }
        }catch(Exception e){
            ThongBao.showError(this,"Lỗi tải trang chủ: "+e.getMessage());
        }
    }
}