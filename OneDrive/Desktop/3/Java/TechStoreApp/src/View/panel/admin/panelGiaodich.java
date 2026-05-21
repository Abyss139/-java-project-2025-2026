package View.panel.admin;

import Controller.GiaoDichController;
import java.awt.*;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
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
    private JButton btnApply;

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
    private JButton btnPrevDetail, btnNextDetail;
    private JButton btnExportExcel;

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

        // Khởi tạo Controller và tải dữ liệu mặc định (30 ngày gần nhất)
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
        // Mặc định 30 ngày trước
        spinFrom.setValue(Date.from(LocalDate.now().minusDays(29).atStartOfDay(ZoneId.systemDefault()).toInstant()));
        card.add(spinTo);

        // Phương thức thanh toán
        card.add(createLabel("Phương thức thanh toán:"));
        cbxPayment = new JComboBox<>(new String[]{"All", "COD", "BANKING", "MOMO", "VNPAY", "ZALOPAY"});
        styleComboBox(cbxPayment);
        card.add(cbxPayment);

        // Nút áp dụng
        btnApply = new JButton("Áp dụng lọc");
        btnApply.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnApply.setBackground(INDIGO);
        btnApply.setForeground(Color.WHITE);
        btnApply.setFocusPainted(false);
        btnApply.setBorder(BorderFactory.createCompoundBorder(
            new javax.swing.border.LineBorder(new Color(79, 70, 229), 1, true),
            BorderFactory.createEmptyBorder(6, 16, 6, 16)
        ));
        btnApply.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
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

        btnExportExcel = new JButton("Tải báo cáo Excel");
        btnExportExcel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnExportExcel.setBackground(GREEN);
        btnExportExcel.setForeground(Color.WHITE);
        btnExportExcel.setFocusPainted(false);
        btnExportExcel.setBorder(BorderFactory.createCompoundBorder(
            new javax.swing.border.LineBorder(new Color(22, 163, 74), 1, true),
            BorderFactory.createEmptyBorder(5, 12, 5, 12)
        ));
        btnExportExcel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnExportExcel.addActionListener(e -> exportToCSV());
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

    private JButton createPageBtn(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setBackground(new Color(241, 245, 249));
        b.setForeground(GRAY_700);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(
            new javax.swing.border.LineBorder(BORDER_CLR, 1, true),
            BorderFactory.createEmptyBorder(4, 10, 4, 10)
        ));
        return b;
    }

    // ========== EXPORT TO EXCEL (CSV Format) ==========
    private void exportToCSV() {
        if (allDetailData == null || allDetailData.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Không có dữ liệu để xuất!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Lưu báo cáo doanh thu");
        fileChooser.setSelectedFile(new File("BaoCaoDoanhThu_" + LocalDate.now() + ".csv"));

        int userSelection = fileChooser.showSaveDialog(this);
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(fileToSave), StandardCharsets.UTF_8))) {
                // Ghi UTF-8 BOM để Excel hiển thị đúng tiếng Việt
                bw.write('\ufeff');

                // Header
                bw.write("Mã sản phẩm,Tên sản phẩm,Số lượng bán,Doanh thu gộp,Giảm giá,Doanh thu thuần\n");

                // Rows
                for (Object[] row : allDetailData) {
                    StringBuilder line = new StringBuilder();
                    for (int i = 0; i < row.length; i++) {
                        String cell = row[i].toString().replace("\"", "\"\"");
                        if (cell.contains(",") || cell.contains("\n")) {
                            cell = "\"" + cell + "\"";
                        }
                        line.append(cell);
                        if (i < row.length - 1) {
                            line.append(",");
                        }
                    }
                    bw.write(line.toString() + "\n");
                }
                JOptionPane.showMessageDialog(this, "Xuất báo cáo thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Có lỗi xảy ra khi lưu file: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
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
