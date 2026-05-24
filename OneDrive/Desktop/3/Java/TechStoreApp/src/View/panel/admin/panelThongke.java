package View.panel.admin;

import Controller.DoanhSoController;
import java.awt.*;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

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
import java.io.FileOutputStream;
import java.io.File;
import java.time.format.DateTimeFormatter;

/**
 * Tab Thống kê (Insights & Strategy) - Toàn bộ xây bằng code thuần Java
 * Layout:
 *   [BỘ LỌC THÔNG MINH] (Preset, Từ ngày, Đến ngày)
 *   [CARD: Tăng trưởng đơn hàng] [CARD: Khách quay lại] [CARD: Top danh mục]
 *   [BIỂU ĐỒ ĐƯỜNG 60%] [BIỂU ĐỒ DONUT 40%]
 *   [BẢNG CHI TIẾT SẢN PHẨM: Hot (50%) & Dead (50%)]
 */
public class panelThongke extends JPanel {

    // === Components ===
    private JComboBox<String> cbxRange;
    private JSpinner spinFrom, spinTo;
    private Custom_Component.MyButton btnApply;

    // Metric labels
    private JLabel lblGrowth, lblRetention, lblTopCategories;
    private JLabel lblGrowthTitle, lblRetentionTitle, lblTopCategoriesTitle;

    // Charts
    private Custom_Component.SalesTrendChart trendChart;
    private Custom_Component.DonutChartPanel donutChart;

    // Hot & Dead tables
    private JTable tblHot, tblDead;
    private DefaultTableModel tblHotModel, tblDeadModel;

    // Controller
    private DoanhSoController controller;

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
    public panelThongke() {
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

        // 3. 3 Cards chỉ số tỷ lệ
        mainContent.add(buildMetricCards());
        mainContent.add(Box.createVerticalStrut(16));

        // 4. Charts (đường volume + donut segment)
        mainContent.add(buildChartsRow());
        mainContent.add(Box.createVerticalStrut(16));

        // 5. Bảng hot & dead side-by-side
        mainContent.add(buildTablesRow());

        JScrollPane scrollPane = new JScrollPane(mainContent);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(BG);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);

        // Khởi tạo Controller và tải dữ liệu mặc định (7 ngày gần nhất)
        controller = new DoanhSoController(this);
        loadWithCurrentFilter();
    }

    // ========== HEADER ==========
    private JPanel buildHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

        JLabel title = new JLabel("THỐNG KÊ (INSIGHTS & STRATEGY)");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(new Color(255, 102, 0)); // Đồng màu cam chủ đạo

        JLabel subtitle = new JLabel("Theo dõi tỷ lệ, xu hướng đơn hàng và hành vi khách hàng");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(GRAY_500);

        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        textPanel.setOpaque(false);
        textPanel.add(title);
        textPanel.add(subtitle);
        p.add(textPanel, BorderLayout.WEST);

        Custom_Component.MyButton btnExportReport = new Custom_Component.MyButton();
        btnExportReport.setText("🖨  Xuất báo cáo");
        btnExportReport.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnExportReport.setBackground(new Color(255, 102, 0));
        btnExportReport.setForeground(Color.WHITE);
        btnExportReport.setColorHover(new Color(255, 122, 33));
        btnExportReport.setColorClick(new Color(230, 92, 0));
        btnExportReport.setRound(12);
        btnExportReport.setFocusPainted(false);
        btnExportReport.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        btnExportReport.addActionListener(e -> exportToReport());
        p.add(btnExportReport, BorderLayout.EAST);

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

    // ========== 3 METRIC CARDS ==========
    private JPanel buildMetricCards() {
        JPanel p = new JPanel(new GridLayout(1, 3, 12, 0));
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        // Card 1: Tăng trưởng đơn hàng (Indigo)
        lblGrowthTitle = new JLabel("TĂNG TRƯỞNG ĐƠN HÀNG");
        lblGrowth = new JLabel("0.0%");
        p.add(buildMetricCard(lblGrowthTitle, lblGrowth, "So với kỳ trước cùng số ngày", INDIGO, false));

        // Card 2: Khách quay lại (Teal)
        lblRetentionTitle = new JLabel("TỶ LỆ KHÁCH QUAY LẠI");
        lblRetention = new JLabel("0.0%");
        p.add(buildMetricCard(lblRetentionTitle, lblRetention, "Tỷ lệ mua hàng >= 2 lần", TEAL, false));

        // Card 3: Top 3 danh mục phổ biến (Orange)
        lblTopCategoriesTitle = new JLabel("TOP 3 DANH MỤC PHỔ BIẾN");
        lblTopCategories = new JLabel("Không có dữ liệu");
        p.add(buildMetricCard(lblTopCategoriesTitle, lblTopCategories, "Theo số lượng đã bán", ORANGE, true));

        return p;
    }

    private JPanel buildMetricCard(JLabel titleLbl, JLabel valueLbl, String subtitle, Color accentColor, boolean isTextValue) {
        JPanel card = createCard(12);
        card.setLayout(new BorderLayout(0, 4));
        card.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(12, BORDER_CLR),
            BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));

        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        titleLbl.setForeground(accentColor);

        if (isTextValue) {
            valueLbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        } else {
            valueLbl.setFont(new Font("Segoe UI", Font.BOLD, 22));
        }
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

        // Biểu đồ đường (60%)
        JPanel trendCard = createCard(12);
        trendCard.setLayout(new BorderLayout(0, 6));
        trendCard.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(12, BORDER_CLR),
            BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));
        JLabel trendTitle = new JLabel("XU HƯỚNG SỐ LƯỢNG ĐƠN HÀNG");
        trendTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        trendTitle.setForeground(GRAY_700);
        trendChart = new Custom_Component.SalesTrendChart();
        trendChart.setPreferredSize(new Dimension(0, 250));
        trendChart.setOpaque(false);
        trendCard.add(trendTitle, BorderLayout.NORTH);
        trendCard.add(trendChart, BorderLayout.CENTER);

        gbc.gridx = 0; gbc.weightx = 0.6;
        p.add(trendCard, gbc);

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
        JLabel donutTitle = new JLabel("PHÂN KHÚC KHÁCH HÀNG (MỚI VS CŨ)");
        donutTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        donutTitle.setForeground(GRAY_700);
        donutChart = new Custom_Component.DonutChartPanel();
        donutChart.setUnit("khách");
        donutChart.setPreferredSize(new Dimension(0, 250));
        donutChart.setOpaque(false);
        donutCard.add(donutTitle, BorderLayout.NORTH);
        donutCard.add(donutChart, BorderLayout.CENTER);

        gbc.gridx = 2; gbc.weightx = 0.4;
        gbc.insets = new Insets(0, 0, 0, 0);
        p.add(donutCard, gbc);

        return p;
    }

    // ========== BẢNG HOT & DEAD SIDE-BY-SIDE ==========
    private JPanel buildTablesRow() {
        JPanel container = new JPanel(new GridLayout(1, 2, 12, 0));
        container.setOpaque(false);
        container.setMaximumSize(new Dimension(Integer.MAX_VALUE, 320));

        // 1. Bảng sản phẩm Hot (Bán chạy)
        JPanel hotCard = createCard(12);
        hotCard.setLayout(new BorderLayout(0, 8));
        hotCard.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(12, BORDER_CLR),
            BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));
        JLabel hotTitle = new JLabel("SẢN PHẨM BÁN CHẠY (TOP 10)");
        hotTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        hotTitle.setForeground(GREEN);
        hotCard.add(hotTitle, BorderLayout.NORTH);

        String[] colsHot = {"Mã SP", "Tên sản phẩm", "SL Bán"};
        tblHotModel = new DefaultTableModel(colsHot, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblHot = new JTable(tblHotModel);
        styleTable(tblHot);

        JScrollPane scrollHot = new JScrollPane(tblHot);
        scrollHot.setBorder(null);
        scrollHot.getViewport().setBackground(Color.WHITE);
        hotCard.add(scrollHot, BorderLayout.CENTER);
        container.add(hotCard);

        // 2. Bảng sản phẩm Dead (Không bán được)
        JPanel deadCard = createCard(12);
        deadCard.setLayout(new BorderLayout(0, 8));
        deadCard.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(12, BORDER_CLR),
            BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));
        JLabel deadTitle = new JLabel("SẢN PHẨM CHẬM BÁN / TỒN KHO LÂU (TOP 10)");
        deadTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        deadTitle.setForeground(RED);
        deadCard.add(deadTitle, BorderLayout.NORTH);

        String[] colsDead = {"Mã SP", "Tên sản phẩm", "Tồn Kho"};
        tblDeadModel = new DefaultTableModel(colsDead, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblDead = new JTable(tblDeadModel);
        styleTable(tblDead);

        JScrollPane scrollDead = new JScrollPane(tblDead);
        scrollDead.setBorder(null);
        scrollDead.getViewport().setBackground(Color.WHITE);
        deadCard.add(scrollDead, BorderLayout.CENTER);
        container.add(deadCard);

        return container;
    }

    private void styleTable(JTable table) {
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setForeground(Color.BLACK);
        table.setBackground(Color.WHITE);
        table.setRowHeight(26);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(new Color(240, 240, 240));
        table.setSelectionBackground(new Color(245, 245, 245));
        table.setSelectionForeground(Color.BLACK);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(Color.WHITE);
        table.getTableHeader().setForeground(GRAY_500);
        table.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_CLR));
        table.setAutoCreateRowSorter(false);

        // Canh giữa tất cả các cột theo yêu cầu của user
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
    }

    // ========== DATA UPDATE METHODS (Called by Controller) ==========
    public void updateMetricCards(double growthRate, double retentionRate, List<String> topCategories) {
        String growthText = String.format("%.1f%%", Math.abs(growthRate));
        if (growthRate > 0) {
            lblGrowth.setText("+" + growthText);
            lblGrowth.setForeground(GREEN);
        } else if (growthRate < 0) {
            lblGrowth.setText("-" + growthText);
            lblGrowth.setForeground(RED);
        } else {
            lblGrowth.setText("0.0%");
            lblGrowth.setForeground(GRAY_900);
        }

        lblRetention.setText(String.format("%.1f%%", retentionRate));

        if (topCategories == null || topCategories.isEmpty()) {
            lblTopCategories.setText("Không có dữ liệu");
        } else {
            lblTopCategories.setText(String.join(", ", topCategories));
        }
    }

    public void updateTrendChart(Map<String, Double> data) {
        if (trendChart != null) trendChart.setData(data);
    }

    public void updateDonutChart(Map<String, Double> data) {
        if (donutChart != null) donutChart.setData(data);
    }

    public void updateTables(List<Object[]> hot, List<Object[]> dead) {
        tblHotModel.setRowCount(0);
        if (hot != null) {
            for (Object[] row : hot) {
                tblHotModel.addRow(row);
            }
        }
        tblDeadModel.setRowCount(0);
        if (dead != null) {
            for (Object[] row : dead) {
                tblDeadModel.addRow(row);
            }
        }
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
        controller.loadData(sqlFrom, sqlTo);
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

    private void exportToReport() {
        if (tblHotModel.getRowCount() == 0 && tblDeadModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Không có dữ liệu thống kê để xuất báo cáo!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Util.PdfReportHelper.initReportsDir();

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Lưu báo cáo PDF");
        chooser.setSelectedFile(new File(
            "reports/BaoCaoThongKe_SMARTHUB_"
            + LocalDate.now().format(DateTimeFormatter.ofPattern("ddMMyyyy")) + "_" + System.currentTimeMillis() % 10000 + ".pdf"
        ));
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("PDF Files (*.pdf)", "pdf"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File outFile = chooser.getSelectedFile();
        if (!outFile.getName().toLowerCase().endsWith(".pdf")) {
            outFile = new File(outFile.getAbsolutePath() + ".pdf");
        }

        String periodLabel = cbxRange.getSelectedItem() != null
            ? cbxRange.getSelectedItem().toString() : "Tùy chỉnh";
        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

        BaseColor BRAND_BLUE  = new BaseColor(30,  64, 175);  // Blue-800
        BaseColor HEADER_BG   = new BaseColor(241, 245, 249); // Slate-100
        BaseColor BORDER_C    = new BaseColor(203, 213, 225); // Slate-300
        BaseColor TEXT_GRAY   = new BaseColor(100, 116, 139); // Slate-500
        BaseColor ALT_ROW     = new BaseColor(248, 250, 252); // Slate-50

        try {
            String fontPath = "C:/Windows/Fonts/arial.ttf";
            BaseFont bfBase = BaseFont.createFont(fontPath, BaseFont.IDENTITY_H, BaseFont.EMBEDDED);

            com.itextpdf.text.Font fontTitle    = new com.itextpdf.text.Font(bfBase, 18, com.itextpdf.text.Font.BOLD, BRAND_BLUE);
            com.itextpdf.text.Font fontCompany  = new com.itextpdf.text.Font(bfBase, 14, com.itextpdf.text.Font.BOLD, BaseColor.BLACK);
            com.itextpdf.text.Font fontAddress  = new com.itextpdf.text.Font(bfBase, 10, com.itextpdf.text.Font.NORMAL, TEXT_GRAY);
            com.itextpdf.text.Font fontDate     = new com.itextpdf.text.Font(bfBase, 10, com.itextpdf.text.Font.ITALIC, TEXT_GRAY);
            com.itextpdf.text.Font fontTblHead  = new com.itextpdf.text.Font(bfBase, 10, com.itextpdf.text.Font.BOLD, BaseColor.BLACK);
            com.itextpdf.text.Font fontTblBody  = new com.itextpdf.text.Font(bfBase, 10, com.itextpdf.text.Font.NORMAL, BaseColor.BLACK);
            com.itextpdf.text.Font fontSig      = new com.itextpdf.text.Font(bfBase, 10, com.itextpdf.text.Font.BOLD, BaseColor.BLACK);
            com.itextpdf.text.Font fontSigSub   = new com.itextpdf.text.Font(bfBase, 9,  com.itextpdf.text.Font.ITALIC, TEXT_GRAY);
            com.itextpdf.text.Font fontSubtitle = new com.itextpdf.text.Font(bfBase, 10, com.itextpdf.text.Font.NORMAL, TEXT_GRAY);

            Document doc = new Document(PageSize.A4, 50, 50, 50, 50);
            PdfWriter writer = PdfWriter.getInstance(doc, new FileOutputStream(outFile));
            writer.setPageEvent(new Util.PdfReportHelper.PageNumberEvent());
            doc.open();

            // ═══════════════════════════════════════════════════════════════════
            // 1. HEADER CÔNG TY
            // ═══════════════════════════════════════════════════════════════════
            PdfPTable headerTable = new PdfPTable(2);
            headerTable.setWidthPercentage(100);
            headerTable.setWidths(new float[]{3f, 1.2f});
            headerTable.setSpacingAfter(4);

            PdfPCell cellLeft = new PdfPCell();
            cellLeft.setBorder(com.itextpdf.text.Rectangle.NO_BORDER);
            cellLeft.setPaddingBottom(4);
            cellLeft.addElement(new Paragraph("SMARTHUB - CỬA HÀNG CÔNG NGHỆ", fontCompany));
            cellLeft.addElement(new Paragraph("Địa chỉ: Khu phố 6, Phường Linh Trung, Thành phố Thủ Đức, Thành phố Hồ Chí Minh", fontAddress));
            headerTable.addCell(cellLeft);

            PdfPCell cellRight = new PdfPCell();
            cellRight.setBorder(com.itextpdf.text.Rectangle.NO_BORDER);
            cellRight.setHorizontalAlignment(Element.ALIGN_RIGHT);
            Paragraph dateP = new Paragraph("Ngày in: " + dateStr, fontDate);
            dateP.setAlignment(Element.ALIGN_RIGHT);
            cellRight.addElement(dateP);
            headerTable.addCell(cellRight);

            doc.add(headerTable);

            doc.add(new Chunk(new com.itextpdf.text.pdf.draw.LineSeparator(0.8f, 100f, BORDER_C, Element.ALIGN_CENTER, -2)));
            doc.add(Chunk.NEWLINE);

            // ═══════════════════════════════════════════════════════════════════
            // 2. TIÊU ĐỀ
            // ═══════════════════════════════════════════════════════════════════
            Paragraph title = new Paragraph("BÁO CÁO PHÂN TÍCH THỐNG KÊ - " + periodLabel.toUpperCase(), fontTitle);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingBefore(4);
            title.setSpacingAfter(4);
            doc.add(title);

            Paragraph subtitle = new Paragraph("Kỳ báo cáo: " + periodLabel + "   |   Ngày xuất: " + dateStr, fontSubtitle);
            subtitle.setAlignment(Element.ALIGN_CENTER);
            subtitle.setSpacingAfter(14);
            doc.add(subtitle);

            // Overview Metrics cards values
            PdfPTable overviewTable = new PdfPTable(3);
            overviewTable.setWidthPercentage(100);
            overviewTable.setSpacingAfter(20);
            String[] metricsTitles = {"TĂNG TRƯỞNG ĐƠN HÀNG", "TỶ LỆ KHÁCH QUAY LẠI", "DANH MỤC PHỔ BIẾN"};
            String[] metricsValues = {lblGrowth.getText(), lblRetention.getText(), lblTopCategories.getText()};
            for (int i = 0; i < 3; i++) {
                PdfPCell cell = new PdfPCell();
                cell.setBackgroundColor(HEADER_BG);
                cell.setBorderColor(BORDER_C);
                cell.setPadding(8);
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                Paragraph pTitle = new Paragraph(metricsTitles[i], new com.itextpdf.text.Font(bfBase, 8, com.itextpdf.text.Font.BOLD, BRAND_BLUE));
                pTitle.setAlignment(Element.ALIGN_CENTER);
                Paragraph pVal = new Paragraph(metricsValues[i], new com.itextpdf.text.Font(bfBase, 10, com.itextpdf.text.Font.BOLD, BaseColor.BLACK));
                pVal.setAlignment(Element.ALIGN_CENTER);
                cell.addElement(pTitle);
                cell.addElement(pVal);
                overviewTable.addCell(cell);
            }
            doc.add(overviewTable);

            // ═══════════════════════════════════════════════════════════════════
            // 3. BIỂU ĐỒ (Chụp ảnh biểu đồ Swing)
            // ═══════════════════════════════════════════════════════════════════
            doc.add(new Paragraph("I. BIỂU ĐỒ XU HƯỚNG ĐƠN HÀNG & PHÂN KHÚC KHÁCH HÀNG", fontSig));
            doc.add(Chunk.NEWLINE);

            try {
                // Capture Trend Chart
                com.itextpdf.text.Image imgTrend = Util.PdfReportHelper.getComponentImage(trendChart, 500, 240);
                imgTrend.setAlignment(Element.ALIGN_CENTER);
                imgTrend.setSpacingAfter(15);
                doc.add(imgTrend);

                doc.newPage(); // Sang trang cho biểu đồ Donut

                // Capture Donut Chart
                com.itextpdf.text.Image imgDonut = Util.PdfReportHelper.getComponentImage(donutChart, 500, 240);
                imgDonut.setAlignment(Element.ALIGN_CENTER);
                imgDonut.setSpacingAfter(15);
                doc.add(imgDonut);

                doc.newPage(); // Sang trang mới cho bảng số liệu
            } catch (Exception ex) {
                ex.printStackTrace();
            }

            // ═══════════════════════════════════════════════════════════════════
            // 4. BẢNG DỮ LIỆU HOT (TOP BÁN CHẠY) & DEAD (TOP CHẬM BÁN)
            // ═══════════════════════════════════════════════════════════════════
            doc.add(new Paragraph("II. DANH SÁCH SẢN PHẨM TIÊU BIỂU", fontSig));
            doc.add(Chunk.NEWLINE);

            // 4a. Bảng sản phẩm bán chạy (Hot)
            doc.add(new Paragraph("1. Sản phẩm bán chạy nhất:", fontTblHead));
            doc.add(Chunk.NEWLINE);
            PdfPTable tblHot = new PdfPTable(3);
            tblHot.setWidthPercentage(100);
            tblHot.setWidths(new float[]{1f, 3f, 1.5f});
            tblHot.setSpacingAfter(15);
            
            // Header Hot
            for (String h : new String[]{"MÃ SẢN PHẨM", "TÊN SẢN PHẨM", "SỐ LƯỢNG BÁN"}) {
                PdfPCell hCell = new PdfPCell(new Phrase(h, fontTblHead));
                hCell.setBackgroundColor(HEADER_BG);
                hCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                hCell.setPadding(6);
                hCell.setBorderColor(BORDER_C);
                tblHot.addCell(hCell);
            }
            
            // Rows Hot
            for (int i = 0; i < tblHotModel.getRowCount(); i++) {
                BaseColor bg = (i % 2 == 0) ? ALT_ROW : BaseColor.WHITE;
                for (int j = 0; j < 3; j++) {
                    PdfPCell cell = new PdfPCell(new Phrase(tblHotModel.getValueAt(i, j).toString(), fontTblBody));
                    cell.setBackgroundColor(bg);
                    cell.setPadding(5);
                    cell.setBorderColor(BORDER_C);
                    if (j == 0 || j == 2) cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    else cell.setHorizontalAlignment(Element.ALIGN_LEFT);
                    tblHot.addCell(cell);
                }
            }
            doc.add(tblHot);

            // 4b. Bảng sản phẩm chậm bán (Dead)
            doc.add(new Paragraph("2. Sản phẩm tồn kho lâu / chậm bán:", fontTblHead));
            doc.add(Chunk.NEWLINE);
            PdfPTable tblDead = new PdfPTable(3);
            tblDead.setWidthPercentage(100);
            tblDead.setWidths(new float[]{1f, 3f, 1.5f});
            tblDead.setSpacingAfter(0);

            // Header Dead
            for (String h : new String[]{"MÃ SẢN PHẨM", "TÊN SẢN PHẨM", "SỐ LƯỢNG TỒN"}) {
                PdfPCell hCell = new PdfPCell(new Phrase(h, fontTblHead));
                hCell.setBackgroundColor(HEADER_BG);
                hCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                hCell.setPadding(6);
                hCell.setBorderColor(BORDER_C);
                tblDead.addCell(hCell);
            }

            // Rows Dead
            for (int i = 0; i < tblDeadModel.getRowCount(); i++) {
                BaseColor bg = (i % 2 == 0) ? ALT_ROW : BaseColor.WHITE;
                for (int j = 0; j < 3; j++) {
                    PdfPCell cell = new PdfPCell(new Phrase(tblDeadModel.getValueAt(i, j).toString(), fontTblBody));
                    cell.setBackgroundColor(bg);
                    cell.setPadding(5);
                    cell.setBorderColor(BORDER_C);
                    if (j == 0 || j == 2) cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    else cell.setHorizontalAlignment(Element.ALIGN_LEFT);
                    tblDead.addCell(cell);
                }
            }
            doc.add(tblDead);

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

                sc.addElement(new Paragraph(role, fontSig));
                sc.addElement(new Paragraph("(Ký, ghi rõ họ tên)", fontSigSub));
                sc.addElement(new Paragraph("\n\n\n", fontSigSub));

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

            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(outFile);
            }
            JOptionPane.showMessageDialog(this,
                "Xuất báo cáo PDF thành công!\nFile: " + outFile.getAbsolutePath(),
                "Thành công", JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi khi xuất PDF: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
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
