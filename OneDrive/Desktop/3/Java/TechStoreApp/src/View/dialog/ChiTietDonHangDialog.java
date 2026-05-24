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
        btnInHoaDon.setIcon(Util.ModernUIStyler.createEmojiIcon("🖨", 22));
        btnInHoaDon.setIconTextGap(8);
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
        reports.InvoiceReportGenerator.generateInvoice(this, orderId);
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
