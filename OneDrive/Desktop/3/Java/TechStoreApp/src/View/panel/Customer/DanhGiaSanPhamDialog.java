/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package View.panel.Customer;

import javax.swing.JOptionPane;

/**
 *
 * @author HUY0406
 */
public class DanhGiaSanPhamDialog extends javax.swing.JDialog {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(DanhGiaSanPhamDialog.class.getName());
    private int orderId;
    private int productId;
    private int selectedRating = 5;

    /**
     * Creates new form DanhGiaSanPhamDialog
     */
    public DanhGiaSanPhamDialog(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        Util.ModernUIStyler.styleDialog(this);
    }

    public DanhGiaSanPhamDialog(java.awt.Dialog parent, boolean modal, int orderId, int productId) {
        super(parent, modal);
        initComponents();
        this.orderId = orderId;
        this.productId = productId;

        // Gọi hàm gán sự kiện click cho 5 ngôi sao
        initStarEvents();

        this.setLocationRelativeTo(parent);
        Util.ModernUIStyler.styleDialog(this);
    }

    private void renderStars(int rating) {
        this.selectedRating = rating;
        javax.swing.JLabel[] stars = {lblStar1, lblStar2, lblStar3, lblStar4, lblStar5};

        for (int i = 0; i < stars.length; i++) {
            if (i < rating) {
                // Những sao nhỏ hơn hoặc bằng số sao chọn -> hiện màu vàng
                stars[i].setIcon(new javax.swing.ImageIcon(getClass().getResource("/Resource/star_filled_72.png")));
            } else {
                // Những sao vượt quá -> hiện màu xám rỗng
                stars[i].setIcon(new javax.swing.ImageIcon(getClass().getResource("/Resource/star_empty_72.png")));
            }
        }
    }

    // Hàm gắn sự kiện chuột khi click vào từng ngôi sao
    private void initStarEvents() {
        lblStar1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                renderStars(1);
            }
        });
        lblStar2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                renderStars(2);
            }
        });
        lblStar3.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                renderStars(3);
            }
        });
        lblStar4.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                renderStars(4);
            }
        });
        lblStar5.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                renderStars(5);
            }
        });
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlHeader = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        lblStar1 = new javax.swing.JLabel();
        lblStar5 = new javax.swing.JLabel();
        lblStar2 = new javax.swing.JLabel();
        lblStar3 = new javax.swing.JLabel();
        lblStar4 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        txtBinhLuan = new javax.swing.JTextArea();
        jPanel2 = new javax.swing.JPanel();
        btnGuiDanhGia = new Custom_Component.MyButton();
        myButton5 = new Custom_Component.MyButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        pnlHeader.setBackground(new java.awt.Color(0, 204, 204));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Resource/star_filled.png"))); // NOI18N
        jLabel1.setText("Đánh giá sản phẩm");

        javax.swing.GroupLayout pnlHeaderLayout = new javax.swing.GroupLayout(pnlHeader);
        pnlHeader.setLayout(pnlHeaderLayout);
        pnlHeaderLayout.setHorizontalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 932, Short.MAX_VALUE)
        );
        pnlHeaderLayout.setVerticalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));

        lblStar1.setFont(new java.awt.Font("Segoe UI", 0, 36)); // NOI18N
        lblStar1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblStar1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Resource/star_filled_72.png"))); // NOI18N

        lblStar5.setFont(new java.awt.Font("Segoe UI", 0, 36)); // NOI18N
        lblStar5.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblStar5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Resource/star_filled_72.png"))); // NOI18N

        lblStar2.setFont(new java.awt.Font("Segoe UI", 0, 36)); // NOI18N
        lblStar2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblStar2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Resource/star_filled_72.png"))); // NOI18N

        lblStar3.setFont(new java.awt.Font("Segoe UI", 0, 36)); // NOI18N
        lblStar3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblStar3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Resource/star_filled_72.png"))); // NOI18N

        lblStar4.setFont(new java.awt.Font("Segoe UI", 0, 36)); // NOI18N
        lblStar4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblStar4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Resource/star_filled_72.png"))); // NOI18N

        jLabel10.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel10.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel10.setText("Vui lòng chọn số sao để đánh giá mức độ hài lòng của bạn về sản phẩm");

        jLabel11.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel11.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel11.setText("Bình luận (Tùy chọn)");

        txtBinhLuan.setColumns(20);
        txtBinhLuan.setRows(5);
        jScrollPane1.setViewportView(txtBinhLuan);

        jPanel2.setBackground(new java.awt.Color(0, 204, 204));

        btnGuiDanhGia.setBackground(new java.awt.Color(255, 102, 0));
        btnGuiDanhGia.setForeground(new java.awt.Color(255, 255, 255));
        btnGuiDanhGia.setText("Gửi đánh giá");
        btnGuiDanhGia.setColorClick(new java.awt.Color(204, 82, 0));
        btnGuiDanhGia.setColorHover(new java.awt.Color(255, 128, 51));
        btnGuiDanhGia.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        btnGuiDanhGia.addActionListener(this::btnGuiDanhGiaActionPerformed);

        myButton5.setBackground(new java.awt.Color(204, 204, 204));
        myButton5.setForeground(new java.awt.Color(255, 255, 255));
        myButton5.setText("Hủy");
        myButton5.setColorClick(new java.awt.Color(204, 82, 0));
        myButton5.setColorHover(new java.awt.Color(255, 128, 51));
        myButton5.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnGuiDanhGia, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(myButton5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap(21, Short.MAX_VALUE)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(myButton5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnGuiDanhGia, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(15, 15, 15))
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                .addComponent(lblStar1, javax.swing.GroupLayout.PREFERRED_SIZE, 136, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(20, 20, 20)
                                .addComponent(lblStar2, javax.swing.GroupLayout.PREFERRED_SIZE, 136, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(20, 20, 20)
                                .addComponent(lblStar3, javax.swing.GroupLayout.PREFERRED_SIZE, 136, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(20, 20, 20)
                                .addComponent(lblStar4, javax.swing.GroupLayout.PREFERRED_SIZE, 136, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(20, 20, 20)
                                .addComponent(lblStar5, javax.swing.GroupLayout.PREFERRED_SIZE, 136, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(72, 72, 72))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel11)
                                .addGap(733, 733, 733))
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 901, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap())
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblStar5, javax.swing.GroupLayout.PREFERRED_SIZE, 136, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblStar3, javax.swing.GroupLayout.PREFERRED_SIZE, 136, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblStar2, javax.swing.GroupLayout.PREFERRED_SIZE, 136, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblStar1, javax.swing.GroupLayout.PREFERRED_SIZE, 136, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblStar4, javax.swing.GroupLayout.PREFERRED_SIZE, 136, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel10)
                .addGap(18, 18, 18)
                .addComponent(jLabel11)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 193, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnGuiDanhGiaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuiDanhGiaActionPerformed
        String comment = txtBinhLuan.getText().trim();
        int currentUserId = Util.UserSession.currentUserId;

        // 1. Khởi tạo đối tượng Model chứa dữ liệu mới nhập
        Model.ReviewModel review = new Model.ReviewModel();
        review.setOrderId(this.orderId);
        review.setProductId(this.productId);
        review.setUserId(currentUserId);
        review.setRating(this.selectedRating);
        review.setComment(comment);

        DAO.OrderDAO orderDAO = new DAO.OrderDAO();

        // 2. Kiểm tra xem trong DB đã có đánh giá cho sản phẩm này thuộc đơn này chưa
        boolean isAlreadyReviewed = orderDAO.checkReviewExists(currentUserId, this.productId, this.orderId);

        if (isAlreadyReviewed) {
            // Hộp thoại hỏi ý kiến khách hàng (YES_NO_OPTION)
            int choice = javax.swing.JOptionPane.showConfirmDialog(
                    this,
                    "Bạn đã đánh giá sản phẩm này cho đơn hàng rồi! Bạn có muốn thay đổi/cập nhật lại đánh giá không?",
                    "Xác nhận thay đổi đánh giá",
                    javax.swing.JOptionPane.YES_NO_OPTION,
                    javax.swing.JOptionPane.QUESTION_MESSAGE
            );

            // Nếu khách chọn YES thì tiến hành UPDATE
            if (choice == javax.swing.JOptionPane.YES_OPTION) {
                if (orderDAO.updateReview(review)) {
                    javax.swing.JOptionPane.showMessageDialog(this, "Cập nhật đánh giá của bạn thành công!");
                    this.dispose();
                } else {
                    javax.swing.JOptionPane.showMessageDialog(this, "Lỗi: Không thể cập nhật đánh giá!");
                }
            }
            // Nếu khách chọn NO thì không làm gì cả, giữ nguyên giao diện để họ sửa lại hoặc chủ động đóng tab.

        } else {
            // 3. Nếu chưa từng đánh giá thì thực hiện lệnh INSERT như bình thường
            if (orderDAO.insertReview(review)) {
                javax.swing.JOptionPane.showMessageDialog(this, "Cảm ơn bạn đã đánh giá sản phẩm!");
                this.dispose();
            } else {
                javax.swing.JOptionPane.showMessageDialog(this, "Lỗi: Không thể gửi đánh giá!");
            }
        }
    }//GEN-LAST:event_btnGuiDanhGiaActionPerformed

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
                DanhGiaSanPhamDialog dialog = new DanhGiaSanPhamDialog(new javax.swing.JFrame(), true);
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
    private Custom_Component.MyButton btnGuiDanhGia;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblStar1;
    private javax.swing.JLabel lblStar2;
    private javax.swing.JLabel lblStar3;
    private javax.swing.JLabel lblStar4;
    private javax.swing.JLabel lblStar5;
    private Custom_Component.MyButton myButton5;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JTextArea txtBinhLuan;
    // End of variables declaration//GEN-END:variables
}
