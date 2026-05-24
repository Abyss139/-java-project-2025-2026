/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package View.dialog;

import DAO.ProductDAO;
import Util.ImageHelper;
import java.awt.Image;
import java.util.List;
import java.text.DecimalFormat;
import javax.swing.ImageIcon;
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
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import config.ConnectionOracle;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 *
 * @author HUY0406
 */
public class ChiTietDonHangDialog extends javax.swing.JDialog {

    private int idSP;
    private int orderId;
    private ProductDAO productDAO = new ProductDAO();
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(ChiTietDonHangDialog.class.getName());

    private javax.swing.JLabel lblPaymentMethod;
    private Custom_Component.MyTextField txtPaymentMethod;

    /**
     * Creates new form ChiTietSanPhamDialog
     */
    public ChiTietDonHangDialog(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        rebuildCustomerPanel();
        setupTableColumns();
        Util.ModernUIStyler.styleDialog(this);
    }

    private void rebuildCustomerPanel() {
        pnlCustomer.removeAll();
        pnlCustomer.setLayout(new java.awt.GridBagLayout());
        
        java.awt.GridBagConstraints gbc = new java.awt.GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        
        // Title: THÔNG TIN KHÁCH HÀNG
        gbc.gridy = 0;
        gbc.insets = new java.awt.Insets(10, 10, 10, 10);
        pnlCustomer.add(jLabel2, gbc);
        
        // Name label
        gbc.gridy = 1;
        gbc.insets = new java.awt.Insets(5, 10, 2, 10);
        pnlCustomer.add(lblName, gbc);
        
        // Name field
        gbc.gridy = 2;
        gbc.insets = new java.awt.Insets(0, 10, 10, 10);
        txtName.setPreferredSize(new java.awt.Dimension(280, 35));
        pnlCustomer.add(txtName, gbc);
        
        // Mail label
        gbc.gridy = 3;
        gbc.insets = new java.awt.Insets(5, 10, 2, 10);
        pnlCustomer.add(lblMail, gbc);
        
        // Mail field
        gbc.gridy = 4;
        gbc.insets = new java.awt.Insets(0, 10, 10, 10);
        txtMail.setPreferredSize(new java.awt.Dimension(280, 35));
        pnlCustomer.add(txtMail, gbc);
        
        // Phone label
        gbc.gridy = 5;
        gbc.insets = new java.awt.Insets(5, 10, 2, 10);
        pnlCustomer.add(lblPhone, gbc);
        
        // Phone field
        gbc.gridy = 6;
        gbc.insets = new java.awt.Insets(0, 10, 10, 10);
        txtPhone.setPreferredSize(new java.awt.Dimension(280, 35));
        pnlCustomer.add(txtPhone, gbc);
        
        // Address label
        gbc.gridy = 7;
        gbc.insets = new java.awt.Insets(5, 10, 2, 10);
        pnlCustomer.add(lblAddress, gbc);
        
        // Address field
        gbc.gridy = 8;
        gbc.insets = new java.awt.Insets(0, 10, 10, 10);
        txtAddress.setPreferredSize(new java.awt.Dimension(280, 35));
        pnlCustomer.add(txtAddress, gbc);
        
        // Payment method label
        lblPaymentMethod = new javax.swing.JLabel("Phương thức thanh toán");
        lblPaymentMethod.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 18));
        gbc.gridy = 9;
        gbc.insets = new java.awt.Insets(5, 10, 2, 10);
        pnlCustomer.add(lblPaymentMethod, gbc);
        
        // Payment method field
        txtPaymentMethod = new Custom_Component.MyTextField();
        txtPaymentMethod.setBackground(new java.awt.Color(204, 204, 204));
        txtPaymentMethod.setDisabledTextColor(new java.awt.Color(0, 0, 0));
        txtPaymentMethod.setEnabled(false);
        txtPaymentMethod.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
        txtPaymentMethod.setPreferredSize(new java.awt.Dimension(280, 35));
        gbc.gridy = 10;
        gbc.insets = new java.awt.Insets(0, 10, 10, 10);
        pnlCustomer.add(txtPaymentMethod, gbc);
        
        pnlCustomer.revalidate();
        pnlCustomer.repaint();
    }

    public void fillData(int orderId, String tenKhachHang, String email, String soDienThoai, String diaChi, String tongTien, String phuongThucTT, List<Object[]> chiTietSanPham) {
        this.orderId = orderId;
        // Đổ dữ liệu thông tin khách hàng và tổng tiền vào các TextField đã được đổi tên
        txtName.setText(tenKhachHang);
        txtMail.setText(email);
        txtPhone.setText(soDienThoai);
        txtAddress.setText(diaChi);
        if (txtPaymentMethod != null) {
            txtPaymentMethod.setText(translatePaymentMethod(phuongThucTT));
        }
        myTextField5.setText(tongTien);

        // Đổ dữ liệu danh sách sản phẩm vào bảng tblDetail
        DefaultTableModel model = (DefaultTableModel) tblDetail.getModel();
        model.setRowCount(0); // Xóa sạch dữ liệu cũ trên bảng
        
        if (chiTietSanPham != null) {
            for (Object[] row : chiTietSanPham) {
                model.addRow(row);
            }
        }
    }
    private void setupTableColumns() {
        // 1. Dùng Controller chung của bạn để set format cơ bản (Font, RowHeight, Căn giữa toàn bộ)
        Controller.adminPageController adminCtrl = new Controller.adminPageController();
        adminCtrl.setUpTable(tblDetail, 0); // Gọi hàm từ package của bạn

        // 2. Chỉnh lại độ rộng cột theo ý muốn
        javax.swing.table.TableColumnModel columnModel = tblDetail.getColumnModel();
        columnModel.getColumn(0).setPreferredWidth(250); 
        columnModel.getColumn(1).setPreferredWidth(100); 
        columnModel.getColumn(2).setPreferredWidth(50);  
        columnModel.getColumn(3).setPreferredWidth(120); 

        // 3. GHI ĐÈ căn phải cho 2 cột Tiền tệ (Bóp chết lệnh căn giữa của setUpTable tại 2 cột này)
        javax.swing.table.DefaultTableCellRenderer rightRenderer = new javax.swing.table.DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(javax.swing.JLabel.RIGHT);
        
        columnModel.getColumn(1).setCellRenderer(rightRenderer); // Cột Đơn giá
        columnModel.getColumn(3).setCellRenderer(rightRenderer); // Cột Thành tiền
        
        tblDetail.getTableHeader().setReorderingAllowed(false);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlCustomer = new javax.swing.JPanel();
        lblName = new javax.swing.JLabel();
        txtName = new Custom_Component.MyTextField();
        lblMail = new javax.swing.JLabel();
        txtMail = new Custom_Component.MyTextField();
        txtPhone = new Custom_Component.MyTextField();
        lblPhone = new javax.swing.JLabel();
        txtAddress = new Custom_Component.MyTextField();
        lblAddress = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        pnlInfo = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblDetail = new javax.swing.JTable();
        pnlHeader = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        btnThoat = new Custom_Component.MyButton();
        btnInHoaDon = new Custom_Component.MyButton();
        jLabel3 = new javax.swing.JLabel();
        myTextField5 = new Custom_Component.MyTextField();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Thông tin chi tiết sản phẩm");
        setBackground(new java.awt.Color(255, 255, 255));
        setModal(true);

        pnlCustomer.setPreferredSize(new java.awt.Dimension(300, 400));

        lblName.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblName.setText("Tên khách hàng");

        txtName.setBackground(new java.awt.Color(204, 204, 204));
        txtName.setDisabledTextColor(new java.awt.Color(0, 0, 0));
        txtName.setEnabled(false);
        txtName.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N

        lblMail.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblMail.setText("Email");

        txtMail.setBackground(new java.awt.Color(204, 204, 204));
        txtMail.setDisabledTextColor(new java.awt.Color(0, 0, 0));
        txtMail.setEnabled(false);
        txtMail.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N

        txtPhone.setBackground(new java.awt.Color(204, 204, 204));
        txtPhone.setDisabledTextColor(new java.awt.Color(0, 0, 0));
        txtPhone.setEnabled(false);
        txtPhone.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N

        lblPhone.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblPhone.setText("Số điện thoại");

        txtAddress.setBackground(new java.awt.Color(204, 204, 204));
        txtAddress.setDisabledTextColor(new java.awt.Color(0, 0, 0));
        txtAddress.setEnabled(false);
        txtAddress.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N

        lblAddress.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblAddress.setText("Địa chỉ giao hàng");

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 102, 0));
        jLabel2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel2.setText("THÔNG TIN KHÁCH HÀNG");

        javax.swing.GroupLayout pnlCustomerLayout = new javax.swing.GroupLayout(pnlCustomer);
        pnlCustomer.setLayout(pnlCustomerLayout);
        pnlCustomerLayout.setHorizontalGroup(
            pnlCustomerLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCustomerLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlCustomerLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlCustomerLayout.createSequentialGroup()
                        .addGroup(pnlCustomerLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblName)
                            .addComponent(lblMail)
                            .addComponent(lblPhone)
                            .addComponent(lblAddress))
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(pnlCustomerLayout.createSequentialGroup()
                        .addGroup(pnlCustomerLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtAddress, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtPhone, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtMail, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtName, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addContainerGap())))
        );
        pnlCustomerLayout.setVerticalGroup(
            pnlCustomerLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlCustomerLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(18, 18, 18)
                .addComponent(lblName)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtName, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(26, 26, 26)
                .addComponent(lblMail)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtMail, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(26, 26, 26)
                .addComponent(lblPhone)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtPhone, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(26, 26, 26)
                .addComponent(lblAddress)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtAddress, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        pnlInfo.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        pnlInfo.setPreferredSize(new java.awt.Dimension(500, 400));

        jScrollPane1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N

        tblDetail.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Tên sản phẩm", "Đơn giá", "Số lượng", "Thành tiền"
            }
        ));
        tblDetail.setEnabled(false);
        jScrollPane1.setViewportView(tblDetail);

        javax.swing.GroupLayout pnlInfoLayout = new javax.swing.GroupLayout(pnlInfo);
        pnlInfo.setLayout(pnlInfoLayout);
        pnlInfoLayout.setHorizontalGroup(
            pnlInfoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane1)
        );
        pnlInfoLayout.setVerticalGroup(
            pnlInfoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 428, Short.MAX_VALUE)
        );

        pnlHeader.setBackground(new java.awt.Color(255, 102, 0));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("THÔNG TIN CHI TIẾT ĐƠN HÀNG");

        javax.swing.GroupLayout pnlHeaderLayout = new javax.swing.GroupLayout(pnlHeader);
        pnlHeader.setLayout(pnlHeaderLayout);
        pnlHeaderLayout.setHorizontalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlHeaderLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, 914, Short.MAX_VALUE)
                .addContainerGap())
        );
        pnlHeaderLayout.setVerticalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        btnInHoaDon.setBackground(new java.awt.Color(255, 102, 0));
        btnInHoaDon.setForeground(new java.awt.Color(255, 255, 255));
        btnInHoaDon.setText("Xuất hóa đơn điện tử");
        btnInHoaDon.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnInHoaDon.setColorHover(new java.awt.Color(255, 122, 33));
        btnInHoaDon.setColorClick(new java.awt.Color(230, 92, 0));
        btnInHoaDon.setRound(12);
        btnInHoaDon.addActionListener(this::btnInHoaDonActionPerformed);

        btnThoat.setBackground(new java.awt.Color(204, 204, 204));
        btnThoat.setForeground(new java.awt.Color(255, 255, 255));
        btnThoat.setText("Thoát");
        btnThoat.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnThoat.setColorHover(new java.awt.Color(220, 220, 220));
        btnThoat.setColorClick(new java.awt.Color(180, 180, 180));
        btnThoat.setRound(12);
        btnThoat.addActionListener(this::btnThoatActionPerformed);

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel3.setText("TỔNG TIỀN ĐƠN HÀNG");

        myTextField5.setBackground(new java.awt.Color(204, 204, 204));
        myTextField5.setDisabledTextColor(new java.awt.Color(0, 0, 0));
        myTextField5.setEnabled(false);
        myTextField5.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(btnInHoaDon, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnThoat, javax.swing.GroupLayout.PREFERRED_SIZE, 118, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(pnlCustomer, javax.swing.GroupLayout.PREFERRED_SIZE, 306, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, 0)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(pnlInfo, javax.swing.GroupLayout.DEFAULT_SIZE, 620, Short.MAX_VALUE)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel3)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(myTextField5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(pnlHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(pnlInfo, javax.swing.GroupLayout.DEFAULT_SIZE, 430, Short.MAX_VALUE)
                    .addComponent(pnlCustomer, javax.swing.GroupLayout.DEFAULT_SIZE, 430, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel3)
                    .addComponent(myTextField5, javax.swing.GroupLayout.DEFAULT_SIZE, 44, Short.MAX_VALUE))
                .addGap(36, 36, 36)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnThoat, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnInHoaDon, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnThoatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThoatActionPerformed
        this.dispose();
    }//GEN-LAST:event_btnThoatActionPerformed

    private void btnInHoaDonActionPerformed(java.awt.event.ActionEvent evt) {
        exportInvoicePDF();
    }

    private void exportInvoicePDF() {
        Connection conn = null;
        PreparedStatement psOrder = null;
        PreparedStatement psDetail = null;
        ResultSet rsOrder = null;
        ResultSet rsDetail = null;

        try {
            conn = ConnectionOracle.getOracleConnection();
            String sqlOrder = "SELECT o.SUBTOTAL, o.DISCOUNT_AMOUNT, o.TOTAL, o.CREATED_AT, " +
                              "o.RECEIVER_NAME, o.RECEIVER_PHONE, o.SHIPPING_ADDRESS, " +
                              "p.PAYMENT_METHOD, u.EMAIL, u.FULL_NAME " +
                              "FROM ORDERS o " +
                              "JOIN APP_USER u ON o.USER_ID = u.USER_ID " +
                              "LEFT JOIN PAYMENT p ON o.ORDER_ID = p.ORDER_ID " +
                              "WHERE o.ORDER_ID = ?";
            psOrder = conn.prepareStatement(sqlOrder);
            psOrder.setInt(1, orderId);
            rsOrder = psOrder.executeQuery();
            if (!rsOrder.next()) {
                javax.swing.JOptionPane.showMessageDialog(this, "Không tìm thấy dữ liệu đơn hàng!", "Lỗi", javax.swing.JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            double subtotal = rsOrder.getDouble("SUBTOTAL");
            double discount = rsOrder.getDouble("DISCOUNT_AMOUNT");
            double total = rsOrder.getDouble("TOTAL");
            java.sql.Timestamp createdAt = rsOrder.getTimestamp("CREATED_AT");
            String receiverName = rsOrder.getString("RECEIVER_NAME");
            String receiverPhone = rsOrder.getString("RECEIVER_PHONE");
            String shippingAddress = rsOrder.getString("SHIPPING_ADDRESS");
            String paymentMethod = rsOrder.getString("PAYMENT_METHOD");
            String email = rsOrder.getString("EMAIL");
            String fullName = rsOrder.getString("FULL_NAME");

            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
            String dateFormatted = createdAt != null ? sdf.format(createdAt) : "";

            Util.PdfReportHelper.initReportsDir();
            File outFile = new File("reports/HoaDon_" + orderId + ".pdf");

            String fontPath = "C:/Windows/Fonts/arial.ttf";
            String fontBoldPath = "C:/Windows/Fonts/arialbd.ttf";
            BaseFont bfBase = BaseFont.createFont(fontPath, BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
            BaseFont bfBold = BaseFont.createFont(fontBoldPath, BaseFont.IDENTITY_H, BaseFont.EMBEDDED);

            BaseColor BRAND_ORANGE = new BaseColor(255, 102, 0); 
            BaseColor HEADER_BG    = new BaseColor(241, 245, 249); 
            BaseColor TOTAL_BG     = new BaseColor(254, 243, 199); 
            BaseColor BORDER_C     = new BaseColor(203, 213, 225); 
            BaseColor TEXT_GRAY    = new BaseColor(100, 116, 139); 
            BaseColor ALT_ROW      = new BaseColor(248, 250, 252); 

            com.itextpdf.text.Font fontTitle    = new com.itextpdf.text.Font(bfBold, 18, com.itextpdf.text.Font.BOLD, BRAND_ORANGE);
            com.itextpdf.text.Font fontCompany  = new com.itextpdf.text.Font(bfBold, 14, com.itextpdf.text.Font.BOLD, BaseColor.BLACK);
            com.itextpdf.text.Font fontAddress  = new com.itextpdf.text.Font(bfBase, 9, com.itextpdf.text.Font.NORMAL, TEXT_GRAY);
            com.itextpdf.text.Font fontDate     = new com.itextpdf.text.Font(bfBase, 9, com.itextpdf.text.Font.ITALIC, TEXT_GRAY);
            com.itextpdf.text.Font fontValue    = new com.itextpdf.text.Font(bfBase, 10, com.itextpdf.text.Font.NORMAL, BaseColor.BLACK);
            com.itextpdf.text.Font fontTblHead  = new com.itextpdf.text.Font(bfBold, 10, com.itextpdf.text.Font.BOLD, BaseColor.BLACK);
            com.itextpdf.text.Font fontTblBody  = new com.itextpdf.text.Font(bfBase, 10, com.itextpdf.text.Font.NORMAL, BaseColor.BLACK);
            com.itextpdf.text.Font fontTotal    = new com.itextpdf.text.Font(bfBold, 10, com.itextpdf.text.Font.BOLD, BRAND_ORANGE);
            com.itextpdf.text.Font fontSig      = new com.itextpdf.text.Font(bfBold, 10, com.itextpdf.text.Font.BOLD, BaseColor.BLACK);
            com.itextpdf.text.Font fontSigSub   = new com.itextpdf.text.Font(bfBase, 9,  com.itextpdf.text.Font.ITALIC, TEXT_GRAY);

            Document doc = new Document(PageSize.A4, 36, 36, 36, 36);
            PdfWriter writer = PdfWriter.getInstance(doc, new FileOutputStream(outFile));
            writer.setPageEvent(new Util.PdfReportHelper.PageNumberEvent());
            doc.open();

            // Header Section: Logo + Company Info
            java.net.URL logoUrl = getClass().getResource("/Resource/logo.png");
            com.itextpdf.text.Image imgLogo = null;
            if (logoUrl != null) {
                imgLogo = com.itextpdf.text.Image.getInstance(logoUrl);
            } else {
                File logoFile = new File("src/Resource/logo.png");
                if (logoFile.exists()) {
                    imgLogo = com.itextpdf.text.Image.getInstance(logoFile.getAbsolutePath());
                }
            }

            PdfPTable headerTable = new PdfPTable(2);
            headerTable.setWidthPercentage(100);
            headerTable.setWidths(new float[]{1f, 4.5f});
            headerTable.setSpacingAfter(10);

            PdfPCell logoCell = new PdfPCell();
            logoCell.setBorder(com.itextpdf.text.Rectangle.NO_BORDER);
            logoCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            if (imgLogo != null) {
                imgLogo.scaleToFit(60, 60);
                logoCell.addElement(imgLogo);
            }
            headerTable.addCell(logoCell);

            PdfPCell infoCell = new PdfPCell();
            infoCell.setBorder(com.itextpdf.text.Rectangle.NO_BORDER);
            infoCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            Paragraph compName = new Paragraph("SMARTHUB TECHSTORE", fontCompany);
            Paragraph compAddr = new Paragraph("Địa chỉ: Khu phố 6, Phường Linh Trung, Thành phố Thủ Đức, TP. Hồ Chí Minh\n" +
                                               "Hotline: 1900 8888 | Email: contact@smarthub.com | Web: www.smarthub.com", fontAddress);
            infoCell.addElement(compName);
            infoCell.addElement(compAddr);
            headerTable.addCell(infoCell);
            
            doc.add(headerTable);

            // Separator Line
            doc.add(new Chunk(new com.itextpdf.text.pdf.draw.LineSeparator(
                1f, 100f, BORDER_C, Element.ALIGN_CENTER, -2
            )));
            doc.add(Chunk.NEWLINE);

            // Invoice Title
            Paragraph title = new Paragraph("HÓA ĐƠN BÁN HÀNG KIÊM PHIẾU GIAO NHẬN", fontTitle);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingBefore(5);
            title.setSpacingAfter(2);
            doc.add(title);

            Paragraph orderCode = new Paragraph("Mã hóa đơn: ORD" + orderId + "   |   Ngày lập: " + dateFormatted, fontDate);
            orderCode.setAlignment(Element.ALIGN_CENTER);
            orderCode.setSpacingAfter(15);
            doc.add(orderCode);

            // Customer and Order info blocks
            PdfPTable detailsTable = new PdfPTable(2);
            detailsTable.setWidthPercentage(100);
            detailsTable.setWidths(new float[]{1f, 1f});
            detailsTable.setSpacingAfter(15);

            // Left Block: Customer Details
            PdfPCell customerCell = new PdfPCell();
            customerCell.setBorder(com.itextpdf.text.Rectangle.BOX);
            customerCell.setBorderColor(BORDER_C);
            customerCell.setPadding(10);
            customerCell.setBackgroundColor(ALT_ROW);
            
            Paragraph cTitle = new Paragraph("THÔNG TIN KHÁCH HÀNG / BUYER", fontTblHead);
            cTitle.setSpacingAfter(5);
            customerCell.addElement(cTitle);
            customerCell.addElement(new Paragraph("Họ tên KH: " + fullName, fontValue));
            customerCell.addElement(new Paragraph("Email: " + (email != null ? email : "-"), fontValue));
            customerCell.addElement(new Paragraph("SĐT liên hệ: " + receiverPhone, fontValue));
            detailsTable.addCell(customerCell);

            // Right Block: Shipping & Payment Details
            PdfPCell deliveryCell = new PdfPCell();
            deliveryCell.setBorder(com.itextpdf.text.Rectangle.BOX);
            deliveryCell.setBorderColor(BORDER_C);
            deliveryCell.setPadding(10);
            deliveryCell.setBackgroundColor(ALT_ROW);

            Paragraph dTitle = new Paragraph("THÔNG TIN GIAO NHẬN & THANH TOÁN", fontTblHead);
            dTitle.setSpacingAfter(5);
            deliveryCell.addElement(dTitle);
            deliveryCell.addElement(new Paragraph("Người nhận: " + receiverName, fontValue));
            deliveryCell.addElement(new Paragraph("Hình thức TT: " + translatePaymentMethod(paymentMethod), fontValue));
            deliveryCell.addElement(new Paragraph("Địa chỉ nhận hàng: " + shippingAddress, fontValue));
            detailsTable.addCell(deliveryCell);

            doc.add(detailsTable);

            // Products Table Header
            Paragraph pHeader = new Paragraph("DANH SÁCH SẢN PHẨM THANH TOÁN", fontSig);
            pHeader.setSpacingAfter(8);
            doc.add(pHeader);

            PdfPTable itemsTable = new PdfPTable(5);
            itemsTable.setWidthPercentage(100);
            itemsTable.setWidths(new float[]{0.6f, 3.2f, 1.2f, 1.0f, 1.5f});
            itemsTable.setSpacingAfter(15);
            itemsTable.setHeaderRows(1);

            String[] colHeaders = {"STT", "Tên sản phẩm / Description", "Đơn giá / Price", "SL / Qty", "Thành tiền / Total"};
            for (String h : colHeaders) {
                PdfPCell hCell = new PdfPCell(new Phrase(h, fontTblHead));
                hCell.setBackgroundColor(HEADER_BG);
                hCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                hCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                hCell.setPadding(6);
                hCell.setBorderColor(BORDER_C);
                hCell.setBorderWidth(0.5f);
                itemsTable.addCell(hCell);
            }

            // Products list query
            String sqlDetail = "SELECT p.NAME, od.PRICE, od.QUANTITY, od.LINE_TOTAL " +
                               "FROM ORDER_DETAIL od " +
                               "JOIN PRODUCT p ON od.PRODUCT_ID = p.PRODUCT_ID " +
                               "WHERE od.ORDER_ID = ?";
            psDetail = conn.prepareStatement(sqlDetail);
            psDetail.setInt(1, orderId);
            rsDetail = psDetail.executeQuery();
            
            int stt = 1;
            DecimalFormat dfmt = new DecimalFormat("#,###");
            while (rsDetail.next()) {
                String prodName = rsDetail.getString("NAME");
                double price = rsDetail.getDouble("PRICE");
                int qty = rsDetail.getInt("QUANTITY");
                double lineTotal = rsDetail.getDouble("LINE_TOTAL");
                
                BaseColor rowBg = (stt % 2 == 0) ? ALT_ROW : BaseColor.WHITE;
                
                // STT
                PdfPCell cellStt = new PdfPCell(new Phrase(String.valueOf(stt), fontTblBody));
                cellStt.setHorizontalAlignment(Element.ALIGN_CENTER);
                cellStt.setBackgroundColor(rowBg);
                cellStt.setPadding(6); cellStt.setBorderColor(BORDER_C); cellStt.setBorderWidth(0.5f);
                itemsTable.addCell(cellStt);
                
                // Tên SP
                PdfPCell cellName = new PdfPCell(new Phrase(prodName, fontTblBody));
                cellName.setHorizontalAlignment(Element.ALIGN_LEFT);
                cellName.setBackgroundColor(rowBg);
                cellName.setPadding(6); cellName.setBorderColor(BORDER_C); cellName.setBorderWidth(0.5f);
                itemsTable.addCell(cellName);
                
                // Đơn giá
                PdfPCell cellPrice = new PdfPCell(new Phrase(dfmt.format(price) + " đ", fontTblBody));
                cellPrice.setHorizontalAlignment(Element.ALIGN_RIGHT);
                cellPrice.setBackgroundColor(rowBg);
                cellPrice.setPadding(6); cellPrice.setBorderColor(BORDER_C); cellPrice.setBorderWidth(0.5f);
                itemsTable.addCell(cellPrice);
                
                // Số lượng
                PdfPCell cellQty = new PdfPCell(new Phrase(String.valueOf(qty), fontTblBody));
                cellQty.setHorizontalAlignment(Element.ALIGN_CENTER);
                cellQty.setBackgroundColor(rowBg);
                cellQty.setPadding(6); cellQty.setBorderColor(BORDER_C); cellQty.setBorderWidth(0.5f);
                itemsTable.addCell(cellQty);
                
                // Thành tiền
                PdfPCell cellTotal = new PdfPCell(new Phrase(dfmt.format(lineTotal) + " đ", fontTblBody));
                cellTotal.setHorizontalAlignment(Element.ALIGN_RIGHT);
                cellTotal.setBackgroundColor(rowBg);
                cellTotal.setPadding(6); cellTotal.setBorderColor(BORDER_C); cellTotal.setBorderWidth(0.5f);
                itemsTable.addCell(cellTotal);
                
                stt++;
            }

            // Summary Rows
            PdfPCell cSubLabel = new PdfPCell(new Phrase("Tạm tính / Subtotal:", fontTblBody));
            cSubLabel.setColspan(4);
            cSubLabel.setHorizontalAlignment(Element.ALIGN_RIGHT);
            cSubLabel.setPadding(6); cSubLabel.setBorderColor(BORDER_C); cSubLabel.setBorderWidth(0.5f);
            itemsTable.addCell(cSubLabel);
            
            PdfPCell cSubVal = new PdfPCell(new Phrase(dfmt.format(subtotal) + " đ", fontTblBody));
            cSubVal.setHorizontalAlignment(Element.ALIGN_RIGHT);
            cSubVal.setPadding(6); cSubVal.setBorderColor(BORDER_C); cSubVal.setBorderWidth(0.5f);
            itemsTable.addCell(cSubVal);

            PdfPCell cDiscLabel = new PdfPCell(new Phrase("Giảm giá / Discount:", fontTblBody));
            cDiscLabel.setColspan(4);
            cDiscLabel.setHorizontalAlignment(Element.ALIGN_RIGHT);
            cDiscLabel.setPadding(6); cDiscLabel.setBorderColor(BORDER_C); cDiscLabel.setBorderWidth(0.5f);
            itemsTable.addCell(cDiscLabel);
            
            PdfPCell cDiscVal = new PdfPCell(new Phrase("-" + dfmt.format(discount) + " đ", fontTblBody));
            cDiscVal.setHorizontalAlignment(Element.ALIGN_RIGHT);
            cDiscVal.setPadding(6); cDiscVal.setBorderColor(BORDER_C); cDiscVal.setBorderWidth(0.5f);
            itemsTable.addCell(cDiscVal);

            PdfPCell cTotalLabel = new PdfPCell(new Phrase("TỔNG THANH TOÁN / TOTAL PAYMENT:", fontTotal));
            cTotalLabel.setColspan(4);
            cTotalLabel.setHorizontalAlignment(Element.ALIGN_RIGHT);
            cTotalLabel.setBackgroundColor(TOTAL_BG);
            cTotalLabel.setPadding(8); cTotalLabel.setBorderColor(BORDER_C); cTotalLabel.setBorderWidth(0.8f);
            itemsTable.addCell(cTotalLabel);
            
            PdfPCell cTotalVal = new PdfPCell(new Phrase(dfmt.format(total) + " VNĐ", fontTotal));
            cTotalVal.setHorizontalAlignment(Element.ALIGN_RIGHT);
            cTotalVal.setBackgroundColor(TOTAL_BG);
            cTotalVal.setPadding(8); cTotalVal.setBorderColor(BORDER_C); cTotalVal.setBorderWidth(0.8f);
            itemsTable.addCell(cTotalVal);

            doc.add(itemsTable);

            // Signatures block
            PdfPTable sigTable = new PdfPTable(2);
            sigTable.setWidthPercentage(100);
            sigTable.setSpacingBefore(20);

            PdfPCell scBuyer = new PdfPCell();
            scBuyer.setBorder(com.itextpdf.text.Rectangle.NO_BORDER);
            scBuyer.setHorizontalAlignment(Element.ALIGN_CENTER);
            scBuyer.addElement(new Paragraph("KHÁCH HÀNG / BUYER", fontSig));
            Paragraph bSub = new Paragraph("(Ký, ghi rõ họ tên / Signed)", fontSigSub);
            bSub.setAlignment(Element.ALIGN_CENTER);
            scBuyer.addElement(bSub);
            scBuyer.addElement(new Paragraph("\n\n\n", fontSigSub));
            sigTable.addCell(scBuyer);

            PdfPCell scSeller = new PdfPCell();
            scSeller.setBorder(com.itextpdf.text.Rectangle.NO_BORDER);
            scSeller.setHorizontalAlignment(Element.ALIGN_CENTER);
            scSeller.addElement(new Paragraph("ĐẠI DIỆN CỬA HÀNG / SELLER", fontSig));
            Paragraph sSub = new Paragraph("(Ký, đóng dấu / Signed & Stamped)", fontSigSub);
            sSub.setAlignment(Element.ALIGN_CENTER);
            scSeller.addElement(sSub);
            scSeller.addElement(new Paragraph("\n\n\n", fontSigSub));
            sigTable.addCell(scSeller);

            doc.add(sigTable);
            doc.close();

            if (java.awt.Desktop.isDesktopSupported()) {
                java.awt.Desktop.getDesktop().open(outFile);
            } else {
                javax.swing.JOptionPane.showMessageDialog(this, "Xuất hóa đơn điện tử thành công tại:\n" + outFile.getAbsolutePath(), "Thành công", javax.swing.JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(this, "Có lỗi khi xuất hóa đơn PDF: " + ex.getMessage(), "Lỗi", javax.swing.JOptionPane.ERROR_MESSAGE);
        } finally {
            try {
                if (rsOrder != null) rsOrder.close();
                if (psOrder != null) psOrder.close();
                if (rsDetail != null) rsDetail.close();
                if (psDetail != null) psDetail.close();
                if (conn != null) conn.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private String translatePaymentMethod(String method) {
        if (method == null || "-".equals(method)) return "";
        switch (method.toUpperCase()) {
            case "CASH": return "Tiền mặt";
            case "BANKING": return "Chuyển khoản";
            case "MOMO": return "Ví Momo";
            default: return method;
        }
    }

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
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
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                ChiTietDonHangDialog dialog = new ChiTietDonHangDialog(new javax.swing.JFrame(), true);
                dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                    @Override
                    public void windowClosing(java.awt.event.WindowEvent e) {
                        System.exit(0);
                    }
                });
                dialog.setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private Custom_Component.MyButton btnInHoaDon;
    private Custom_Component.MyButton btnThoat;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblAddress;
    private javax.swing.JLabel lblMail;
    private javax.swing.JLabel lblName;
    private javax.swing.JLabel lblPhone;
    private Custom_Component.MyTextField myTextField5;
    private javax.swing.JPanel pnlCustomer;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlInfo;
    private javax.swing.JTable tblDetail;
    private Custom_Component.MyTextField txtAddress;
    private Custom_Component.MyTextField txtMail;
    private Custom_Component.MyTextField txtName;
    private Custom_Component.MyTextField txtPhone;
    // End of variables declaration//GEN-END:variables
}
