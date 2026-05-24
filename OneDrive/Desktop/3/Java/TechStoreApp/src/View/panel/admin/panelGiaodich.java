package View.panel.admin;

import Controller.GiaoDichController;
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import java.awt.*;
import java.io.File;
import java.io.FileOutputStream;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Tab Doanh số (Financials & Performance) - Toàn bộ xây bằng code thuần Java
 * Layout:
 *   [BỘ LỌC THÔNG MINH] (Preset, Từ ngày, Đến ngày, phương thức thanh toán)
 *   [CARD: Doanh thu gộp] [CARD: Giảm giá] [CARD: Thực nhận] [CARD: Ước tính LN]
 *   [BIỂU ĐỒ CỘT 60%] [BIỂU ĐỒ DONUT 40%]
 *   [BẢNG CHI TIẾT SẢN PHẨM] & [NÚT XUẤT EXCEL]
 */
public class panelGiaodich extends JPanel {

    // === Components ===
    private JComboBox<String> cbxRange;
    private JComboBox<String> cbxPayment;
    private JSpinner spinFrom, spinTo;
    private Custom_Component.MyButton btnApply;

    // Metric labels
    private JLabel lblGross, lblDiscount, lblNet, lblProfit;
    private JLabel lblGrossTitle, lblDiscountTitle, lblNetTitle, lblProfitTitle;

    // Charts
    private Custom_Component.RevenueChartPanel barChart;
    private Custom_Component.DonutChartPanel donutChart;

    // Detail table
    private JTable tblDetail;
    private DefaultTableModel tblModel;
    private JLabel lblPageDetail;
    private Custom_Component.MyButton btnPrevDetail, btnNextDetail;
    private Custom_Component.MyButton btnExportExcel;

    // Pagination for table
    private List<Object[]> allDetailData;
    private int currentDetailPage = 1;
    private static final int ROWS_PER_PAGE = 10;
    private int totalDetailPages = 1;

    // Controller
    private GiaoDichController controller;

    // Colors
    private static final Color BG         = new Color(246, 248, 250);
    private static final Color CARD_BG    = Color.WHITE;
    private static final Color BORDER_CLR = new Color(229, 231, 235);
    private static final Color GRAY_700   = new Color(55, 65, 81);
    private static final Color GRAY_500   = new Color(107, 114, 128);
    private static final Color GRAY_900   = new Color(17, 24, 39);
    private static final Color INDIGO     = new Color(99, 102, 241);
    private static final Color TEAL       = new Color(20, 184, 166);
    private static final Color ORANGE     = new Color(249, 115, 22);
    private static final Color RED        = new Color(239, 68, 68);
    private static final Color GREEN      = new Color(34, 197, 94);

    // ========== CONSTRUCTOR ==========
    public panelGiaodich() {
        setLayout(new BorderLayout(0, 0));
        setBackground(BG);

        // Scroll bao ngoài toàn bộ nội dung
        JPanel mainContent = new JPanel();
        mainContent.setLayout(new BoxLayout(mainContent, BoxLayout.Y_AXIS));
        mainContent.setBackground(BG);
        mainContent.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        // 1. Header
        mainContent.add(buildHeader());
        mainContent.add(Box.createVerticalStrut(16));

        // 2. Bộ lọc
        mainContent.add(buildFilterBar());
        mainContent.add(Box.createVerticalStrut(16));

        // 3. 4 Cards chỉ số tiền tệ
        mainContent.add(buildMetricCards());
        mainContent.add(Box.createVerticalStrut(16));

        // 4. Charts (Cột thực nhận + Donut phương thức thanh toán)
        mainContent.add(buildChartsRow());
        mainContent.add(Box.createVerticalStrut(16));

        // 5. Bảng chi tiết
        mainContent.add(buildDetailTable());

        JScrollPane scrollPane = new JScrollPane(mainContent);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(BG);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);

        // Khởi tạo Controller và tải dữ liệu mặc định (7 ngày gần nhất)
        controller = new GiaoDichController(this);
        loadWithCurrentFilter();
    }

    // ========== HEADER ==========
    private JPanel buildHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

        JLabel title = new JLabel("BÁO CÁO DOANH SỐ (FINANCIALS)");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(new Color(255, 102, 0)); // Đồng màu cam chủ đạo

        JLabel subtitle = new JLabel("Theo dõi dòng tiền, doanh thu gộp, giảm giá, thực nhận và lợi nhuận");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(GRAY_500);

        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        textPanel.setOpaque(false);
        textPanel.add(title);
        textPanel.add(subtitle);
        p.add(textPanel, BorderLayout.WEST);
        return p;
    }

    // ========== BỘ LỌC THÔNG MINH ==========
    private JPanel buildFilterBar() {
        JPanel card = createCard(8);
        card.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 10));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));

        // Label
        JLabel lbl = new JLabel("Lọc theo:");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(GRAY_700);
        card.add(lbl);

        // Preset range
        cbxRange = new JComboBox<>(new String[]{"7 ngày qua", "30 ngày qua", "Tháng này", "Quý này", "Năm này", "Tùy chỉnh"});
        styleComboBox(cbxRange);
        cbxRange.addActionListener(e -> onRangeChanged());
        card.add(cbxRange);

        // Từ ngày
        card.add(createLabel("Từ:"));
        spinFrom = createDateSpinner();
        card.add(spinFrom);

        // Đến ngày
        card.add(createLabel("Đến:"));
        spinTo = createDateSpinner();
        // Mặc định hôm nay
        spinTo.setValue(Date.from(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant()));
        // Mặc định 7 ngày trước (khớp với "7 ngày qua")
        spinFrom.setValue(Date.from(LocalDate.now().minusDays(6).atStartOfDay(ZoneId.systemDefault()).toInstant()));
        card.add(spinTo);

        // Phương thức thanh toán
        card.add(createLabel("Phương thức thanh toán:"));
        cbxPayment = new JComboBox<>(new String[]{"All", "COD", "BANKING", "MOMO", "VNPAY", "ZALOPAY"});
        styleComboBox(cbxPayment);
        card.add(cbxPayment);

        // Nút áp dụng
        btnApply = new Custom_Component.MyButton();
        btnApply.setText("Áp dụng lọc");
        btnApply.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnApply.setBackground(INDIGO);
        btnApply.setForeground(Color.WHITE);
        btnApply.setColorHover(new Color(120, 123, 243));
        btnApply.setColorClick(new Color(79, 70, 229));
        btnApply.setRound(12);
        btnApply.setFocusPainted(false);
        btnApply.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        btnApply.addActionListener(e -> loadWithCurrentFilter());
        card.add(btnApply);

        return card;
    }

    private void onRangeChanged() {
        String sel = (String) cbxRange.getSelectedItem();
        LocalDate today = LocalDate.now();
        LocalDate from = today;
        switch (sel) {
            case "7 ngày qua":   from = today.minusDays(6); break;
            case "30 ngày qua":  from = today.minusDays(29); break;
            case "Tháng này":    from = today.withDayOfMonth(1); break;
            case "Quý này":
                int quarter = (today.getMonthValue() - 1) / 3;
                from = today.withMonth(quarter * 3 + 1).withDayOfMonth(1); break;
            case "Năm này":      from = today.withDayOfYear(1); break;
            default: return; // Tùy chỉnh
        }
        spinFrom.setValue(Date.from(from.atStartOfDay(ZoneId.systemDefault()).toInstant()));
        spinTo.setValue(Date.from(today.atStartOfDay(ZoneId.systemDefault()).toInstant()));
    }

    // ========== 4 METRIC CARDS ==========
    private JPanel buildMetricCards() {
        JPanel p = new JPanel(new GridLayout(1, 4, 12, 0));
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        // Card 1: Doanh thu gộp (Indigo)
        lblGrossTitle = new JLabel("DOANH THU GỘP");
        lblGross = new JLabel("0 VNĐ");
        p.add(buildMetricCard(lblGrossTitle, lblGross, "Giá trị hàng trước giảm giá", INDIGO));

        // Card 2: Chi phí khuyến mãi (Red/Rose)
        lblDiscountTitle = new JLabel("CHI PHÍ KHUYẾN MÃI");
        lblDiscount = new JLabel("0 VNĐ");
        p.add(buildMetricCard(lblDiscountTitle, lblDiscount, "Tổng giảm giá đã áp dụng", RED));

        // Card 3: Thực nhận (Teal/Emerald)
        lblNetTitle = new JLabel("DOANH THU THỰC NHẬN");
        lblNet = new JLabel("0 VNĐ");
        p.add(buildMetricCard(lblNetTitle, lblNet, "Sau khi trừ KM + phí ship", TEAL));

        // Card 4: Ước tính lợi nhuận (Orange/Amber)
        lblProfitTitle = new JLabel("LỢI NHUẬN ƯỚC TÍNH");
        lblProfit = new JLabel("0 VNĐ");
        p.add(buildMetricCard(lblProfitTitle, lblProfit, "Ước tính 35% doanh thu thực", ORANGE));

        return p;
    }

    private JPanel buildMetricCard(JLabel titleLbl, JLabel valueLbl, String subtitle, Color accentColor) {
        JPanel card = createCard(12);
        card.setLayout(new BorderLayout(0, 4));
        card.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(12, BORDER_CLR),
            BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));

        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        titleLbl.setForeground(accentColor);

        valueLbl.setFont(new Font("Segoe UI", Font.BOLD, 22));
        valueLbl.setForeground(GRAY_900);

        JLabel subLbl = new JLabel(subtitle);
        subLbl.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        subLbl.setForeground(GRAY_500);

        JPanel textPanel = new JPanel(new GridLayout(3, 1, 0, 2));
        textPanel.setOpaque(false);
        textPanel.add(titleLbl);
        textPanel.add(valueLbl);
        textPanel.add(subLbl);

        card.add(textPanel, BorderLayout.CENTER);
        return card;
    }

    // ========== CHARTS ROW ==========
    private JPanel buildChartsRow() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 300));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;
        gbc.insets = new Insets(0, 0, 0, 0);

        // Biểu đồ cột (60%)
        JPanel barCard = createCard(12);
        barCard.setLayout(new BorderLayout(0, 6));
        barCard.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(12, BORDER_CLR),
            BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));
        JLabel barTitle = new JLabel("DOANH THU THỰC NHẬN THEO NGÀY");
        barTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        barTitle.setForeground(GRAY_700);
        barChart = new Custom_Component.RevenueChartPanel();
        barChart.setPreferredSize(new Dimension(0, 250));
        barChart.setOpaque(false);
        barCard.add(barTitle, BorderLayout.NORTH);
        barCard.add(barChart, BorderLayout.CENTER);

        gbc.gridx = 0; gbc.weightx = 0.6;
        p.add(barCard, gbc);

        // Gap
        gbc.gridx = 1; gbc.weightx = 0.0;
        gbc.insets = new Insets(0, 12, 0, 0);
        p.add(Box.createHorizontalStrut(0), gbc);

        // Biểu đồ donut (40%)
        JPanel donutCard = createCard(12);
        donutCard.setLayout(new BorderLayout(0, 6));
        donutCard.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(12, BORDER_CLR),
            BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));
        JLabel donutTitle = new JLabel("TỶ TRỌNG DOANH THU THEO PHƯƠNG THỨC THANH TOÁN");
        donutTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        donutTitle.setForeground(GRAY_700);
        donutChart = new Custom_Component.DonutChartPanel();
        donutChart.setUnit("VNĐ");
        donutChart.setPreferredSize(new Dimension(0, 250));
        donutChart.setOpaque(false);
        donutCard.add(donutTitle, BorderLayout.NORTH);
        donutCard.add(donutChart, BorderLayout.CENTER);

        gbc.gridx = 2; gbc.weightx = 0.4;
        gbc.insets = new Insets(0, 0, 0, 0);
        p.add(donutCard, gbc);

        return p;
    }

    // ========== BẢNG CHI TIẾT SẢN PHẨM & NÚT XUẤT EXCEL ==========
    private JPanel buildDetailTable() {
        JPanel card = createCard(12);
        card.setLayout(new BorderLayout(0, 8));
        card.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(12, BORDER_CLR),
            BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));

        // Tiêu đề & Nút xuất excel
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        JLabel title = new JLabel("PHÂN TÍCH DOANH THU CHI TIẾT SẢN PHẨM");
        title.setFont(new Font("Segoe UI", Font.BOLD, 13));
        title.setForeground(GRAY_700);
        topPanel.add(title, BorderLayout.WEST);

        btnExportExcel = new Custom_Component.MyButton();
        btnExportExcel.setText("🖨  Xuất báo cáo");
        btnExportExcel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnExportExcel.setBackground(new Color(255, 102, 0));
        btnExportExcel.setForeground(Color.WHITE);
        btnExportExcel.setColorHover(new Color(255, 122, 33));
        btnExportExcel.setColorClick(new Color(230, 92, 0));
        btnExportExcel.setRound(12);
        btnExportExcel.setFocusPainted(false);
        btnExportExcel.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        btnExportExcel.addActionListener(e -> exportToReport());
        topPanel.add(btnExportExcel, BorderLayout.EAST);
        card.add(topPanel, BorderLayout.NORTH);

        // Bảng
        String[] cols = {"Mã sản phẩm", "Tên sản phẩm", "Số lượng bán", "Doanh thu gộp", "Giảm giá", "Doanh thu thuần"};
        tblModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblDetail = new JTable(tblModel);
        tblDetail.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tblDetail.setForeground(Color.BLACK);
        tblDetail.setBackground(Color.WHITE);
        tblDetail.setRowHeight(40);
        tblDetail.setShowVerticalLines(false);
        tblDetail.setShowHorizontalLines(true);
        tblDetail.setGridColor(new Color(240, 240, 240));
        tblDetail.setSelectionBackground(new Color(245, 245, 245));
        tblDetail.setSelectionForeground(Color.BLACK);
        tblDetail.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tblDetail.getTableHeader().setBackground(Color.WHITE);
        tblDetail.getTableHeader().setForeground(GRAY_500);
        tblDetail.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_CLR));
        tblDetail.setAutoCreateRowSorter(false);

        // Canh giữa Mã SP, Tên SP, SL bán theo yêu cầu của user
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        tblDetail.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        tblDetail.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);
        tblDetail.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);

        // Canh phải các cột tiền tệ
        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        tblDetail.getColumnModel().getColumn(3).setCellRenderer(rightRenderer);
        tblDetail.getColumnModel().getColumn(4).setCellRenderer(rightRenderer);
        tblDetail.getColumnModel().getColumn(5).setCellRenderer(rightRenderer);

        JScrollPane scroll = new JScrollPane(tblDetail);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setPreferredSize(new Dimension(0, 280));
        card.add(scroll, BorderLayout.CENTER);

        // Phân trang
        JPanel pagingPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        pagingPanel.setOpaque(false);
        btnPrevDetail = createPageBtn("<");
        btnNextDetail = createPageBtn(">");
        lblPageDetail = new JLabel("Trang 1 / 1");
        lblPageDetail.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblPageDetail.setForeground(GRAY_500);
        btnPrevDetail.addActionListener(e -> {
            if (currentDetailPage > 1) { currentDetailPage--; renderDetailPage(); }
        });
        btnNextDetail.addActionListener(e -> {
            if (currentDetailPage < totalDetailPages) { currentDetailPage++; renderDetailPage(); }
        });
        pagingPanel.add(btnPrevDetail);
        pagingPanel.add(lblPageDetail);
        pagingPanel.add(btnNextDetail);
        card.add(pagingPanel, BorderLayout.SOUTH);

        return card;
    }

    private Custom_Component.MyButton createPageBtn(String text) {
        Custom_Component.MyButton b = new Custom_Component.MyButton();
        b.setText(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setBackground(new Color(241, 245, 249));
        b.setForeground(GRAY_700);
        b.setColorHover(new Color(226, 232, 240));
        b.setColorClick(new Color(203, 213, 225));
        b.setRound(8);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        return b;
    }

    // ========== XUẤT BÁO CÁO PDF (iText 5) ==========
    private void exportToReport() {
        if (allDetailData == null || allDetailData.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Không có dữ liệu để xuất báo cáo!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Khởi tạo thư mục reports
        Util.PdfReportHelper.initReportsDir();

        // ── Chọn nơi lưu file ──────────────────────────────────────────────────
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Lưu báo cáo PDF");
        chooser.setSelectedFile(new File(
            "reports/BaoCaoDoanhThu_SMARTHUB_"
            + LocalDate.now().format(DateTimeFormatter.ofPattern("ddMMyyyy")) + "_" + System.currentTimeMillis() % 10000 + ".pdf"
        ));
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("PDF Files (*.pdf)", "pdf"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File outFile = chooser.getSelectedFile();
        if (!outFile.getName().toLowerCase().endsWith(".pdf")) {
            outFile = new File(outFile.getAbsolutePath() + ".pdf");
        }

        // ── Tính tổng doanh thu thuần ──────────────────────────────────────────
        double tongDoanhThu = 0;
        for (Object[] row : allDetailData) {
            if (row != null && row[5] != null) {
                try {
                    String s = row[5].toString().replace(",", "").replace(" VNĐ", "").trim();
                    tongDoanhThu += Double.parseDouble(s);
                } catch (NumberFormatException ignored) {}
            }
        }

        String periodLabel = cbxRange.getSelectedItem() != null
            ? cbxRange.getSelectedItem().toString() : "Tùy chỉnh";
        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        DecimalFormat dfmt = new DecimalFormat("#,###");

        // ── Màu sắc thương hiệu ───────────────────────────────────────────────
        BaseColor BRAND_BLUE  = new BaseColor(30,  64, 175);  // Blue-800
        BaseColor HEADER_BG   = new BaseColor(241, 245, 249); // Slate-100
        BaseColor TOTAL_BG    = new BaseColor(219, 234, 254); // Blue-100
        BaseColor BORDER_C    = new BaseColor(203, 213, 225); // Slate-300
        BaseColor TEXT_GRAY   = new BaseColor(100, 116, 139); // Slate-500
        BaseColor ALT_ROW     = new BaseColor(248, 250, 252); // Slate-50

        try {
            // ── Font hỗ trợ tiếng Việt ─────────────────────────────────────────
            String fontPath = "C:/Windows/Fonts/arial.ttf";
            BaseFont bfBase = BaseFont.createFont(fontPath, BaseFont.IDENTITY_H, BaseFont.EMBEDDED);

            com.itextpdf.text.Font fontTitle    = new com.itextpdf.text.Font(bfBase, 18, com.itextpdf.text.Font.BOLD, BRAND_BLUE);
            com.itextpdf.text.Font fontCompany  = new com.itextpdf.text.Font(bfBase, 14, com.itextpdf.text.Font.BOLD, BaseColor.BLACK);
            com.itextpdf.text.Font fontAddress  = new com.itextpdf.text.Font(bfBase, 10, com.itextpdf.text.Font.NORMAL, TEXT_GRAY);
            com.itextpdf.text.Font fontDate     = new com.itextpdf.text.Font(bfBase, 10, com.itextpdf.text.Font.ITALIC, TEXT_GRAY);
            com.itextpdf.text.Font fontTblHead  = new com.itextpdf.text.Font(bfBase, 10, com.itextpdf.text.Font.BOLD, BaseColor.BLACK);
            com.itextpdf.text.Font fontTblBody  = new com.itextpdf.text.Font(bfBase, 10, com.itextpdf.text.Font.NORMAL, BaseColor.BLACK);
            com.itextpdf.text.Font fontTotal    = new com.itextpdf.text.Font(bfBase, 10, com.itextpdf.text.Font.BOLD, BRAND_BLUE);
            com.itextpdf.text.Font fontSig      = new com.itextpdf.text.Font(bfBase, 10, com.itextpdf.text.Font.BOLD, BaseColor.BLACK);
            com.itextpdf.text.Font fontSigSub   = new com.itextpdf.text.Font(bfBase, 9,  com.itextpdf.text.Font.ITALIC, TEXT_GRAY);
            com.itextpdf.text.Font fontSubtitle = new com.itextpdf.text.Font(bfBase, 10, com.itextpdf.text.Font.NORMAL, TEXT_GRAY);

            // ── Tạo Document A4 ────────────────────────────────────────────────
            Document doc = new Document(PageSize.A4, 50, 50, 50, 50);
            PdfWriter writer = PdfWriter.getInstance(doc, new FileOutputStream(outFile));
            // Đăng ký sự kiện đánh số trang
            writer.setPageEvent(new Util.PdfReportHelper.PageNumberEvent());
            doc.open();

            // ═══════════════════════════════════════════════════════════════════
            // 1. HEADER CÔNG TY (2 cột: thông tin công ty | ngày tháng)
            // ═══════════════════════════════════════════════════════════════════
            PdfPTable headerTable = new PdfPTable(2);
            headerTable.setWidthPercentage(100);
            headerTable.setWidths(new float[]{3f, 1.2f});
            headerTable.setSpacingAfter(4);

            // Cột trái – tên + địa chỉ
            PdfPCell cellLeft = new PdfPCell();
            cellLeft.setBorder(com.itextpdf.text.Rectangle.NO_BORDER);
            cellLeft.setPaddingBottom(4);
            Paragraph companyName = new Paragraph("SMARTHUB - CỬA HÀNG CÔNG NGHỆ", fontCompany);
            Paragraph address = new Paragraph(
                "Địa chỉ: Khu phố 6, Phường Linh Trung, Thành phố Thủ Đức, Thành phố Hồ Chí Minh",
                fontAddress
            );
            cellLeft.addElement(companyName);
            cellLeft.addElement(address);
            headerTable.addCell(cellLeft);

            // Cột phải – ngày in
            PdfPCell cellRight = new PdfPCell();
            cellRight.setBorder(com.itextpdf.text.Rectangle.NO_BORDER);
            cellRight.setHorizontalAlignment(Element.ALIGN_RIGHT);
            Paragraph dateP = new Paragraph("Ngày in: " + dateStr, fontDate);
            dateP.setAlignment(Element.ALIGN_RIGHT);
            cellRight.addElement(dateP);
            headerTable.addCell(cellRight);

            doc.add(headerTable);

            // Đường kẻ phân cách
            doc.add(new Chunk(new com.itextpdf.text.pdf.draw.LineSeparator(
                0.8f, 100f, BORDER_C, Element.ALIGN_CENTER, -2
            )));
            doc.add(Chunk.NEWLINE);

            // ═══════════════════════════════════════════════════════════════════
            // 2. TIÊU ĐỀ BÁO CÁO
            // ═══════════════════════════════════════════════════════════════════
            Paragraph title = new Paragraph(
                "BÁO CÁO DOANH THU & DOANH SỐ - " + periodLabel.toUpperCase(),
                fontTitle
            );
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingBefore(4);
            title.setSpacingAfter(4);
            doc.add(title);

            Paragraph subtitle = new Paragraph(
                "Kỳ báo cáo: " + periodLabel + "   |   Ngày xuất: " + dateStr,
                fontSubtitle
            );
            subtitle.setAlignment(Element.ALIGN_CENTER);
            subtitle.setSpacingAfter(14);
            doc.add(subtitle);

            // Bảng tóm tắt chỉ số tài chính (Overview metrics)
            PdfPTable overviewTable = new PdfPTable(4);
            overviewTable.setWidthPercentage(100);
            overviewTable.setSpacingAfter(20);
            String[] metricsTitles = {"DOANH THU GỘP", "KHUYẾN MÃI", "DOANH THU THỰC NHẬN", "LỢI NHUẬN ƯỚC TÍNH"};
            String[] metricsValues = {lblGross.getText(), lblDiscount.getText(), lblNet.getText(), lblProfit.getText()};
            for (int i = 0; i < 4; i++) {
                PdfPCell cell = new PdfPCell();
                cell.setBackgroundColor(HEADER_BG);
                cell.setBorderColor(BORDER_C);
                cell.setPadding(8);
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                Paragraph pTitle = new Paragraph(metricsTitles[i], new com.itextpdf.text.Font(bfBase, 8, com.itextpdf.text.Font.BOLD, BRAND_BLUE));
                pTitle.setAlignment(Element.ALIGN_CENTER);
                Paragraph pVal = new Paragraph(metricsValues[i], new com.itextpdf.text.Font(bfBase, 11, com.itextpdf.text.Font.BOLD, BaseColor.BLACK));
                pVal.setAlignment(Element.ALIGN_CENTER);
                cell.addElement(pTitle);
                cell.addElement(pVal);
                overviewTable.addCell(cell);
            }
            doc.add(overviewTable);

            // ═══════════════════════════════════════════════════════════════════
            // 3. BIỂU ĐỒ (Chụp ảnh biểu đồ Swing)
            // ═══════════════════════════════════════════════════════════════════
            doc.add(new Paragraph("I. BIỂU ĐỒ PHÂN TÍCH DOANH THU & PHƯƠNG THỨC THANH TOÁN", fontSig));
            doc.add(Chunk.NEWLINE);

            try {
                // Capture Bar Chart
                com.itextpdf.text.Image imgBar = Util.PdfReportHelper.getComponentImage(barChart, 500, 240);
                imgBar.setAlignment(Element.ALIGN_CENTER);
                imgBar.setSpacingAfter(15);
                doc.add(imgBar);

                doc.newPage(); // Sang trang cho biểu đồ Donut

                // Capture Donut Chart
                com.itextpdf.text.Image imgDonut = Util.PdfReportHelper.getComponentImage(donutChart, 500, 240);
                imgDonut.setAlignment(Element.ALIGN_CENTER);
                imgDonut.setSpacingAfter(15);
                doc.add(imgDonut);

                doc.newPage(); // Sang trang mới cho bảng chi tiết sản phẩm
            } catch (Exception ex) {
                ex.printStackTrace();
            }

            // ═══════════════════════════════════════════════════════════════════
            // 4. BẢNG DỮ LIỆU CHI TIẾT SẢN PHẨM
            // ═══════════════════════════════════════════════════════════════════
            doc.add(new Paragraph("II. CHI TIẾT DOANH THU THEO SẢN PHẨM", fontSig));
            doc.add(Chunk.NEWLINE);

            PdfPTable tbl = new PdfPTable(6);
            tbl.setWidthPercentage(100);
            tbl.setWidths(new float[]{0.7f, 3.1f, 1.2f, 1.8f, 1.4f, 1.8f});
            tbl.setSpacingAfter(0);
            tbl.setHeaderRows(1);

            // Helper để tạo cell header
            String[] colHeaders = {"STT", "TÊN SẢN PHẨM", "SỐ LƯỢNG", "TỔNG TIỀN HÀNG", "GIẢM GIÁ", "DOANH THU RÒNG"};
            for (String h : colHeaders) {
                PdfPCell hCell = new PdfPCell(new Phrase(h, fontTblHead));
                hCell.setBackgroundColor(HEADER_BG);
                hCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                hCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                hCell.setPadding(7);
                hCell.setBorderColor(BORDER_C);
                hCell.setBorderWidth(0.5f);
                tbl.addCell(hCell);
            }

            // Các dòng dữ liệu
            int stt = 1;
            for (Object[] row : allDetailData) {
                BaseColor rowBg = (stt % 2 == 0) ? ALT_ROW : BaseColor.WHITE;

                // STT
                PdfPCell cStt = new PdfPCell(new Phrase(String.valueOf(stt), fontTblBody));
                cStt.setHorizontalAlignment(Element.ALIGN_CENTER);
                cStt.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cStt.setBackgroundColor(rowBg);
                cStt.setPadding(6); cStt.setBorderColor(BORDER_C); cStt.setBorderWidth(0.5f);
                tbl.addCell(cStt);

                // Tên SP
                String tenSP = row[1] != null ? row[1].toString() : "";
                PdfPCell cName = new PdfPCell(new Phrase(tenSP, fontTblBody));
                cName.setHorizontalAlignment(Element.ALIGN_LEFT);
                cName.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cName.setBackgroundColor(rowBg);
                cName.setPadding(6); cName.setBorderColor(BORDER_C); cName.setBorderWidth(0.5f);
                tbl.addCell(cName);

                // Số lượng
                String sl = row[2] != null ? row[2].toString() : "0";
                PdfPCell cSl = new PdfPCell(new Phrase(sl, fontTblBody));
                cSl.setHorizontalAlignment(Element.ALIGN_CENTER);
                cSl.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cSl.setBackgroundColor(rowBg);
                cSl.setPadding(6); cSl.setBorderColor(BORDER_C); cSl.setBorderWidth(0.5f);
                tbl.addCell(cSl);

                // Doanh thu gộp
                String dtGop = row[3] != null ? row[3].toString() : "0";
                PdfPCell cGop = new PdfPCell(new Phrase(dtGop, fontTblBody));
                cGop.setHorizontalAlignment(Element.ALIGN_RIGHT);
                cGop.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cGop.setBackgroundColor(rowBg);
                cGop.setPadding(6); cGop.setBorderColor(BORDER_C); cGop.setBorderWidth(0.5f);
                tbl.addCell(cGop);

                // Giảm giá
                String giam = row[4] != null ? row[4].toString() : "0";
                PdfPCell cGiam = new PdfPCell(new Phrase(giam, fontTblBody));
                cGiam.setHorizontalAlignment(Element.ALIGN_RIGHT);
                cGiam.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cGiam.setBackgroundColor(rowBg);
                cGiam.setPadding(6); cGiam.setBorderColor(BORDER_C); cGiam.setBorderWidth(0.5f);
                tbl.addCell(cGiam);

                // Doanh thu thuần
                String dtThuan = row[5] != null ? row[5].toString() : "0";
                PdfPCell cThuan = new PdfPCell(new Phrase(dtThuan, fontTblBody));
                cThuan.setHorizontalAlignment(Element.ALIGN_RIGHT);
                cThuan.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cThuan.setBackgroundColor(rowBg);
                cThuan.setPadding(6); cThuan.setBorderColor(BORDER_C); cThuan.setBorderWidth(0.5f);
                tbl.addCell(cThuan);

                stt++;
            }

            // Dòng tổng cộng
            PdfPCell cTongLabel = new PdfPCell(new Phrase("TỔNG DOANH THU THỰC NHẬN", fontTotal));
            cTongLabel.setColspan(5);
            cTongLabel.setHorizontalAlignment(Element.ALIGN_RIGHT);
            cTongLabel.setVerticalAlignment(Element.ALIGN_MIDDLE);
            cTongLabel.setBackgroundColor(TOTAL_BG);
            cTongLabel.setPadding(8);
            cTongLabel.setBorderColor(BORDER_C);
            cTongLabel.setBorderWidth(0.8f);
            tbl.addCell(cTongLabel);

            PdfPCell cTongVal = new PdfPCell(new Phrase(dfmt.format((long) tongDoanhThu) + " VNĐ", fontTotal));
            cTongVal.setHorizontalAlignment(Element.ALIGN_RIGHT);
            cTongVal.setVerticalAlignment(Element.ALIGN_MIDDLE);
            cTongVal.setBackgroundColor(TOTAL_BG);
            cTongVal.setPadding(8);
            cTongVal.setBorderColor(BORDER_C);
            cTongVal.setBorderWidth(0.8f);
            tbl.addCell(cTongVal);

            doc.add(tbl);

            // ═══════════════════════════════════════════════════════════════════
            // 5. KÝ TÊN
            // ═══════════════════════════════════════════════════════════════════
            PdfPTable sigTable = new PdfPTable(2);
            sigTable.setWidthPercentage(100);
            sigTable.setSpacingBefore(30);

            for (String role : new String[]{"NGƯỜI LẬP BÁO CÁO", "BAN GIÁM ĐỐC"}) {
                PdfPCell sc = new PdfPCell();
                sc.setBorder(com.itextpdf.text.Rectangle.NO_BORDER);
                sc.setHorizontalAlignment(Element.ALIGN_CENTER);
                sc.setPadding(4);

                Paragraph roleP = new Paragraph(role, fontSig);
                roleP.setAlignment(Element.ALIGN_CENTER);
                Paragraph noteP = new Paragraph("(Ký, ghi rõ họ tên)", fontSigSub);
                noteP.setAlignment(Element.ALIGN_CENTER);
                Paragraph spaceP = new Paragraph("\n\n\n", fontSigSub);

                sc.addElement(roleP);
                sc.addElement(noteP);
                sc.addElement(spaceP);

                PdfPTable lineTable = new PdfPTable(1);
                lineTable.setWidthPercentage(60);
                PdfPCell lineCell = new PdfPCell(new Phrase(" "));
                lineCell.setBorder(com.itextpdf.text.Rectangle.BOTTOM);
                lineCell.setBorderColor(new BaseColor(150, 150, 150));
                lineCell.setBorderWidth(0.7f);
                lineCell.setPaddingBottom(2);
                lineTable.addCell(lineCell);
                sc.addElement(lineTable);

                sigTable.addCell(sc);
            }
            doc.add(sigTable);

            doc.close();

            // Mở file PDF vừa xuất
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(outFile);
            }
            JOptionPane.showMessageDialog(this,
                "Xuất báo cáo PDF thành công!\nFile: " + outFile.getAbsolutePath(),
                "Thành công", JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "Lỗi khi xuất PDF: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }


    // ========== DATA UPDATE METHODS (Called by Controller) ==========
    public void updateMetricCards(double gross, double discount, double net, double profit) {
        lblGross.setText(formatLargeNum(gross));
        lblDiscount.setText(formatLargeNum(discount));
        lblNet.setText(formatLargeNum(net));
        lblProfit.setText(formatLargeNum(profit));
    }

    public void updateBarChart(Map<String, Double> data) {
        if (barChart != null) barChart.setData(data);
    }

    public void updateDonutChart(Map<String, Double> data) {
        if (donutChart != null) donutChart.setData(data);
    }

    public void updateDetailTable(List<Object[]> data) {
        this.allDetailData = data;
        this.currentDetailPage = 1;
        this.totalDetailPages = Math.max(1, (int) Math.ceil((double) data.size() / ROWS_PER_PAGE));
        renderDetailPage();
    }

    private void renderDetailPage() {
        tblModel.setRowCount(0);
        if (allDetailData == null) return;
        int start = (currentDetailPage - 1) * ROWS_PER_PAGE;
        int end = Math.min(start + ROWS_PER_PAGE, allDetailData.size());
        for (int i = start; i < end; i++) {
            tblModel.addRow(allDetailData.get(i));
        }
        lblPageDetail.setText("Trang " + currentDetailPage + " / " + totalDetailPages);
    }

    // ========== FILTER TRIGGER ==========
    private void loadWithCurrentFilter() {
        Date from = (Date) spinFrom.getValue();
        Date to   = (Date) spinTo.getValue();
        if (from.after(to)) {
            JOptionPane.showMessageDialog(this, "Ngày bắt đầu phải trước ngày kết thúc!", "Lỗi lọc", JOptionPane.WARNING_MESSAGE);
            return;
        }
        java.sql.Date sqlFrom = new java.sql.Date(from.getTime());
        java.sql.Date sqlTo   = new java.sql.Date(to.getTime());
        String paymentMethod  = (String) cbxPayment.getSelectedItem();
        controller.loadData(sqlFrom, sqlTo, paymentMethod);
    }

    // ========== UTILITY HELPERS ==========
    private JPanel createCard(int radius) {
        JPanel p = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
                g2.setColor(BORDER_CLR);
                g2.setStroke(new BasicStroke(1));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        return p;
    }

    private JLabel createLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        l.setForeground(GRAY_700);
        return l;
    }

    private void styleComboBox(JComboBox<?> cbx) {
        cbx.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cbx.setBackground(Color.WHITE);
        cbx.setFocusable(false);
    }

    private JSpinner createDateSpinner() {
        SpinnerDateModel model = new SpinnerDateModel();
        JSpinner spinner = new JSpinner(model);
        JSpinner.DateEditor editor = new JSpinner.DateEditor(spinner, "dd/MM/yyyy");
        spinner.setEditor(editor);
        spinner.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return spinner;
    }

    private String formatLargeNum(double val) {
        DecimalFormat fmt = new DecimalFormat("#,###");
        return fmt.format((long) val) + " VNĐ";
    }

    // ========== ROUNDED BORDER INNER CLASS ==========
    private static class RoundedBorder extends AbstractBorder {
        private final int radius;
        private final Color color;

        RoundedBorder(int radius, Color color) {
            this.radius = radius;
            this.color = color;
        }

        @Override public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1));
            g2.drawRoundRect(x, y, w - 1, h - 1, radius, radius);
            g2.dispose();
        }

        @Override public Insets getBorderInsets(Component c) { return new Insets(radius, radius, radius, radius); }
        @Override public Insets getBorderInsets(Component c, Insets i) {
            i.set(radius, radius, radius, radius); return i;
        }
    }
}
