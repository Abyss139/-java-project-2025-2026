package View.dialog;

import DAO.DonHangDAO;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Dialog hiển thị lịch sử mua hàng của một khách hàng
 *
 * @author HUY0406
 */
public class LichSuMuaHangDialog extends javax.swing.JDialog {

    private static final java.util.logging.Logger logger =
            java.util.logging.Logger.getLogger(LichSuMuaHangDialog.class.getName());

    private final DonHangDAO donHangDAO = new DonHangDAO();
    private int userId;
    private String customerName;

    // Map tên hiển thị tiếng Việt → giá trị DB tiếng Anh (dùng để filter)
    private static final String[] STATUS_DISPLAY = {
        "Tất cả", "Chờ xác nhận", "Đã xác nhận", "Đang giao", "Đã giao", "Đã hủy"
    };
    private static final String[] STATUS_DB = {
        "", "PENDING", "CONFIRMED", "SHIPPING", "DELIVERED", "CANCELLED"
    };

    // ──────── Components ────────
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblCustomerName;

    private javax.swing.JPanel pnlFilter;
    private javax.swing.JLabel lblSearch;
    private javax.swing.JTextField txtSearch;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JComboBox<String> cbxStatus;
    private javax.swing.JButton btnSearch;

    private javax.swing.JScrollPane scrollPane;
    private javax.swing.JTable tblOrders;

    private javax.swing.JPanel pnlBottom;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JButton btnViewDetail;
    private javax.swing.JButton btnClose;

    public LichSuMuaHangDialog(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        Util.ModernUIStyler.styleDialog(this);
    }

    // ──────── Public API ────────

    public void setCustomer(int userId, String customerName) {
        this.userId = userId;
        this.customerName = customerName;
        lblCustomerName.setText("Khách hàng: " + customerName);
        loadOrders("");
    }

    // ──────── Private Logic ────────

    /**
     * filterStatus: giá trị DB tiếng Anh (PENDING, DELIVERED...) hoặc "" = Tất cả
     */
    private void loadOrders(String filterStatus) {
        List<Object[]> data = donHangDAO.getOrdersByUserId(userId);
        DefaultTableModel model = (DefaultTableModel) tblOrders.getModel();
        model.setRowCount(0);

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        int count = 0;

        for (Object[] row : data) {
            String statusDb = String.valueOf(row[3]); // Giá trị gốc tiếng Anh từ DB

            // Lọc theo trạng thái (so sánh với giá trị DB gốc)
            if (!filterStatus.isEmpty() && !statusDb.equalsIgnoreCase(filterStatus)) {
                continue;
            }

            // Lọc theo từ khóa tìm kiếm
            String keyword = txtSearch.getText().trim().toLowerCase();
            if (!keyword.isEmpty()) {
                String orderId = String.valueOf(row[0]).toLowerCase();
                String addr = row[6] != null ? String.valueOf(row[6]).toLowerCase() : "";
                if (!orderId.contains(keyword) && !addr.contains(keyword)) {
                    continue;
                }
            }

            String dateStr = "";
            if (row[1] != null) {
                dateStr = sdf.format(row[1]);
            }

            model.addRow(new Object[]{
                row[0],                                                          // Mã đơn hàng
                dateStr,                                                         // Ngày đặt
                row[2],                                                          // Tổng tiền
                translateStatus(statusDb),                                       // Trạng thái (dịch sang TV)
                translatePaymentStatus(String.valueOf(row[4])),                  // TT Thanh toán
                translatePaymentMethod(String.valueOf(row[5])),                  // Phương thức
                row[6]                                                           // Địa chỉ
            });
            count++;
        }
        lblTotal.setText("Tổng số đơn: " + count);
    }

    /** Lấy giá trị DB (tiếng Anh) từ lựa chọn dropdown tiếng Việt */
    private String getDbStatusFromSelected() {
        int idx = cbxStatus.getSelectedIndex();
        if (idx <= 0 || idx >= STATUS_DB.length) return "";
        return STATUS_DB[idx];
    }

    private String translateStatus(String s) {
        if (s == null) return "";
        switch (s.toUpperCase()) {
            case "PENDING":    return "Chờ xác nhận";
            case "CONFIRMED":  return "Đã xác nhận";
            case "SHIPPING":   return "Đang giao hàng";
            case "DELIVERED":  return "Đã giao";
            case "CANCELLED":  return "Đã hủy";
            default:           return s;
        }
    }

    private String translatePaymentStatus(String s) {
        if (s == null) return "";
        switch (s.toUpperCase()) {
            case "PENDING":  return "Chờ thanh toán";
            case "SUCCESS":  return "Đã thanh toán";
            case "PAID":     return "Đã thanh toán";
            case "FAILED":   return "Thất bại";
            case "REFUNDED": return "Hoàn tiền";
            default:         return s;
        }
    }

    private String translatePaymentMethod(String m) {
        if (m == null || "-".equals(m)) return "-";
        switch (m.toUpperCase()) {
            case "CASH":    return "Tiền mặt";
            case "BANKING": return "Chuyển khoản";
            case "MOMO":    return "Ví Momo";
            case "QRCODE":
            case "QR_CODE":
            case "QR":      return "QR Code";
            default:        return m;
        }
    }

    private void openOrderDetail() {
        int row = tblOrders.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một đơn hàng để xem chi tiết!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Lấy ORDER_ID từ cột 0 (dạng "ORD123")
        String orderIdStr = String.valueOf(tblOrders.getValueAt(row, 0)).replace("ORD", "").trim();
        try {
            int orderId = Integer.parseInt(orderIdStr);
            DonHangDAO dao = new DonHangDAO();
            Object[] info = dao.getOrderInfoForDialog(orderId);
            List<Object[]> products = dao.getOrderDetailProducts(orderId);

            if (info != null) {
                ChiTietDonHangDialog detailDlg = new ChiTietDonHangDialog(
                        (java.awt.Frame) SwingUtilities.getWindowAncestor(this), true);
                detailDlg.fillData(orderId,
                        String.valueOf(info[0]),
                        String.valueOf(info[1]),
                        String.valueOf(info[2]),
                        String.valueOf(info[3]),
                        String.valueOf(info[4]),
                        String.valueOf(info[5]),
                        products);
                detailDlg.setLocationRelativeTo(this);
                detailDlg.setVisible(true);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Lỗi định dạng mã đơn hàng!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Helper: load ImageIcon từ /Resource/, trả null nếu không tìm thấy */
    private ImageIcon loadIcon(String resourcePath) {
        try {
            java.net.URL url = getClass().getResource(resourcePath);
            if (url != null) return new ImageIcon(url);
        } catch (Exception ignored) {}
        return null;
    }

    /** Scale icon về kích thước mong muốn */
    private ImageIcon scaleIcon(ImageIcon icon, int w, int h) {
        if (icon == null) return null;
        Image scaled = icon.getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH);
        return new ImageIcon(scaled);
    }

    // ──────── UI Init ────────

    private void initComponents() {
        setTitle("Lịch sử mua hàng");
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setPreferredSize(new Dimension(1050, 650));

        // ── Header ──
        pnlHeader = new JPanel();
        pnlHeader.setBackground(new Color(255, 102, 0));
        pnlHeader.setLayout(new BorderLayout(10, 0));
        pnlHeader.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        // Icon giỏ hàng trong header
        ImageIcon cartIcon = scaleIcon(loadIcon("/Resource/icons8-cart-32.png"), 30, 30);

        lblTitle = new JLabel("  LỊCH SỬ MUA HÀNG", cartIcon, JLabel.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setHorizontalAlignment(SwingConstants.CENTER);
        lblTitle.setIconTextGap(10);

        lblCustomerName = new JLabel("Khách hàng: ");
        lblCustomerName.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblCustomerName.setForeground(new Color(255, 220, 180));
        lblCustomerName.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel pnlTitleWrap = new JPanel(new GridLayout(2, 1, 0, 2));
        pnlTitleWrap.setOpaque(false);
        pnlTitleWrap.add(lblTitle);
        pnlTitleWrap.add(lblCustomerName);
        pnlHeader.add(pnlTitleWrap, BorderLayout.CENTER);

        // ── Filter bar ──
        pnlFilter = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        pnlFilter.setBackground(new Color(241, 245, 249));

        // Icon tìm kiếm
        ImageIcon searchIcon = scaleIcon(loadIcon("/Resource/icons8-search-18.png"), 16, 16);
        lblSearch = searchIcon != null
                ? new JLabel("Tìm kiếm:", searchIcon, JLabel.LEFT)
                : new JLabel("Tìm kiếm:");
        lblSearch.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSearch.setIconTextGap(6);

        txtSearch = new JTextField(20);
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtSearch.setPreferredSize(new Dimension(220, 32));

        lblStatus = new JLabel("Trạng thái:");
        lblStatus.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        // Dropdown hiển thị tiếng Việt
        cbxStatus = new JComboBox<>(STATUS_DISPLAY);
        cbxStatus.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cbxStatus.setPreferredSize(new Dimension(165, 32));

        // Nút Tìm có icon
        ImageIcon searchBtnIcon = scaleIcon(loadIcon("/Resource/icons8-search-18.png"), 15, 15);
        btnSearch = searchBtnIcon != null
                ? new JButton("Tìm", searchBtnIcon)
                : new JButton("Tìm");
        btnSearch.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnSearch.setBackground(new Color(255, 102, 0));
        btnSearch.setForeground(Color.WHITE);
        btnSearch.setFocusPainted(false);
        btnSearch.setBorderPainted(false);
        btnSearch.setPreferredSize(new Dimension(90, 32));
        btnSearch.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnSearch.setIconTextGap(6);

        pnlFilter.add(lblSearch);
        pnlFilter.add(txtSearch);
        pnlFilter.add(lblStatus);
        pnlFilter.add(cbxStatus);
        pnlFilter.add(btnSearch);

        // ── Table ──
        String[] columns = {"Mã đơn hàng", "Ngày đặt", "Tổng tiền", "Trạng thái", "Thanh toán", "Phương thức", "Địa chỉ giao hàng"};
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        tblOrders = new JTable(tableModel);
        tblOrders.setRowHeight(36);
        tblOrders.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tblOrders.setSelectionBackground(new Color(255, 230, 200));
        tblOrders.setSelectionForeground(new Color(15, 23, 42));
        tblOrders.setShowVerticalLines(false);
        tblOrders.setGridColor(new Color(226, 232, 240));
        tblOrders.setIntercellSpacing(new Dimension(0, 1));
        tblOrders.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tblOrders.getTableHeader().setBackground(Color.WHITE);
        tblOrders.getTableHeader().setForeground(new Color(100, 116, 139));
        tblOrders.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(255, 102, 0)));
        tblOrders.getTableHeader().setReorderingAllowed(false);
        tblOrders.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Column widths
        int[] colWidths = {110, 140, 140, 150, 130, 120, 200};
        for (int i = 0; i < colWidths.length; i++) {
            tblOrders.getColumnModel().getColumn(i).setPreferredWidth(colWidths[i]);
        }

        // Center all columns except địa chỉ
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < 6; i++) {
            tblOrders.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        // Status column renderer (colored, no emoji)
        tblOrders.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(JLabel.CENTER);
                String v = value == null ? "" : value.toString();
                if (!isSelected) {
                    if (v.contains("Đã giao"))          setForeground(new Color(22, 163, 74));
                    else if (v.contains("Đang giao"))   setForeground(new Color(37, 99, 235));
                    else if (v.contains("Đã hủy"))      setForeground(new Color(220, 38, 38));
                    else if (v.contains("Chờ"))         setForeground(new Color(217, 119, 6));
                    else if (v.contains("xác nhận"))    setForeground(new Color(22, 163, 74));
                    else                                setForeground(new Color(15, 23, 42));
                } else {
                    setForeground(new Color(15, 23, 42));
                }
                return this;
            }
        });

        // Payment status column renderer (colored)
        tblOrders.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(JLabel.CENTER);
                String v = value == null ? "" : value.toString();
                if (!isSelected) {
                    if (v.contains("Đã thanh toán"))    setForeground(new Color(22, 163, 74));
                    else if (v.contains("Chờ"))         setForeground(new Color(217, 119, 6));
                    else if (v.contains("Thất bại"))    setForeground(new Color(220, 38, 38));
                    else if (v.contains("Hoàn tiền"))   setForeground(new Color(99, 102, 241));
                    else                                setForeground(new Color(15, 23, 42));
                } else {
                    setForeground(new Color(15, 23, 42));
                }
                return this;
            }
        });

        scrollPane = new JScrollPane(tblOrders);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 16));
        scrollPane.getViewport().setBackground(Color.WHITE);

        // ── Bottom bar ──
        pnlBottom = new JPanel(new BorderLayout(10, 0));
        pnlBottom.setBackground(new Color(241, 245, 249));
        pnlBottom.setBorder(BorderFactory.createEmptyBorder(10, 16, 12, 16));

        lblTotal = new JLabel("Tổng số đơn: 0");
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTotal.setForeground(new Color(100, 116, 139));

        JPanel pnlBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pnlBtns.setOpaque(false);

        // Nút "Xem chi tiết đơn" với icon từ resource
        ImageIcon detailIcon = scaleIcon(loadIcon("/Resource/icons8-opened-folder-36.png"), 18, 18);
        btnViewDetail = detailIcon != null
                ? new JButton("Xem chi tiết đơn", detailIcon)
                : new JButton("Xem chi tiết đơn");
        btnViewDetail.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnViewDetail.setBackground(new Color(255, 102, 0));
        btnViewDetail.setForeground(Color.WHITE);
        btnViewDetail.setFocusPainted(false);
        btnViewDetail.setBorderPainted(false);
        btnViewDetail.setPreferredSize(new Dimension(185, 36));
        btnViewDetail.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnViewDetail.setIconTextGap(8);

        btnClose = new JButton("Đóng");
        btnClose.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnClose.setBackground(new Color(200, 200, 200));
        btnClose.setForeground(Color.WHITE);
        btnClose.setFocusPainted(false);
        btnClose.setBorderPainted(false);
        btnClose.setPreferredSize(new Dimension(100, 36));
        btnClose.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        pnlBtns.add(btnViewDetail);
        pnlBtns.add(btnClose);

        pnlBottom.add(lblTotal, BorderLayout.WEST);
        pnlBottom.add(pnlBtns, BorderLayout.EAST);

        // ── Layout ──
        JPanel pnlCenter = new JPanel(new BorderLayout());
        pnlCenter.add(pnlFilter, BorderLayout.NORTH);
        pnlCenter.add(scrollPane, BorderLayout.CENTER);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(pnlHeader, BorderLayout.NORTH);
        getContentPane().add(pnlCenter, BorderLayout.CENTER);
        getContentPane().add(pnlBottom, BorderLayout.SOUTH);

        // ── Events ──
        btnSearch.addActionListener(e -> loadOrders(getDbStatusFromSelected()));
        txtSearch.addActionListener(e -> loadOrders(getDbStatusFromSelected()));
        cbxStatus.addActionListener(e -> loadOrders(getDbStatusFromSelected()));

        tblOrders.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    openOrderDetail();
                }
            }
        });

        btnViewDetail.addActionListener(e -> openOrderDetail());
        btnClose.addActionListener(e -> dispose());

        pack();
        setLocationRelativeTo(null);
    }

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        java.awt.EventQueue.invokeLater(() -> {
            LichSuMuaHangDialog dialog = new LichSuMuaHangDialog(new javax.swing.JFrame(), true);
            dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosing(java.awt.event.WindowEvent e) {
                    System.exit(0);
                }
            });
            dialog.setVisible(true);
        });
    }
}
