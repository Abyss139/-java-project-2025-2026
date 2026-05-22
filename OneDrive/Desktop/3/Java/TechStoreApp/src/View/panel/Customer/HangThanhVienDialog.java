/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package View.panel.Customer;

import java.awt.Color;

/**
 *
 * @author HUY0406
 */
public class HangThanhVienDialog extends javax.swing.JDialog {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(HangThanhVienDialog.class.getName());

    /**
     * Creates new form HangThanhVienDialog
     */
    public HangThanhVienDialog(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        loadTierData();
        this.setLocationRelativeTo(parent);

    }

    private void loadTierData() {
        int currentUserId = Util.UserSession.currentUserId;
        DAO.OrderDAO orderDAO = new DAO.OrderDAO();

        // 1. Lấy tên hạng từ Function mới sửa (Ví dụ: "BẠC")
        String tierName = orderDAO.getUserLoyaltyTier(currentUserId).trim().toUpperCase();

        // 2. Lấy số điểm thực tế hiện tại của User từ Database
        // (Bạn thay bằng hàm lấy điểm thực tế trong dự án của bạn, ví dụ lấy từ bảng LOYALTY_POINT)
        int currentPoints = orderDAO.getUserTotalPoints(currentUserId);

        try {
            int maxPoints = 0;
            String notification = "";

            // Tự động tính toán mốc trần và câu thông báo dựa trên Tên Hạng và Điểm số bằng Java
            switch (tierName) {
                case "KIM CƯƠNG":
                    maxPoints = 5000;
                    notification = "Bạn đã đạt cấp độ tối đa!";
                    break;

                case "VÀNG":
                    maxPoints = 5000; // Trần tiếp theo để lên Kim Cương
                    int missingGold = maxPoints - currentPoints;
                    notification = "Cần thêm " + missingGold + " điểm để đạt KIM CƯƠNG";
                    break;

                case "BẠC":
                    maxPoints = 2000; // Trần tiếp theo để lên Vàng
                    int missingSilver = maxPoints - currentPoints;
                    notification = "Cần thêm " + missingSilver + " điểm để đạt VÀNG";
                    break;

                default: // Hạng ĐỒNG
                    maxPoints = 500; // Trần tiếp theo để lên Bạc
                    int missingBronze = maxPoints - currentPoints;
                    notification = "Cần thêm " + missingBronze + " điểm để đạt BẠC";
                    tierName = "ĐỒNG";
                    break;
            }

            // =========================================================================
            // GÁN CHỮ LÊN GIAO DIỆN (Định dạng chuẩn 1577 / 2000 điểm)
            // =========================================================================
            lblTierName.setText("Cấp độ " + tierName);
            lblProgressLeft.setText("<html>Tiến trình lên hạng tiếp theo:<br><b>" + currentPoints + " / " + maxPoints + " điểm</b></html>");
            lblProgressRight.setText("<html>" + notification + "</html>");

            // Cài đặt thanh tiến trình chạy vạch màu
            prgTier.setMinimum(0);
            prgTier.setMaximum(maxPoints);
            prgTier.setValue(currentPoints);

            // =========================================================================
            // ĐỔI MÀU BACKGROUND THẺ VÀ ĐỔI ICON
            // =========================================================================
            javax.swing.ImageIcon icon;
            this.setBackground(new Color(24, 34, 54)); // Nền Dialog xanh đen

            if (tierName.contains("KIM CƯƠNG")) {
                pnlGoldCard.setBackground(new Color(26, 82, 118));
                lblTierName.setForeground(new Color(130, 224, 170));
                lblProgressLeft.setForeground(Color.WHITE);
                lblProgressRight.setForeground(new Color(200, 255, 200));
                icon = new javax.swing.ImageIcon(getClass().getResource("/Resource/icons8-diamond-72.png"));

            } else if (tierName.contains("VÀNG")) {
                pnlGoldCard.setBackground(new Color(255, 204, 51));
                lblTierName.setForeground(new Color(80, 50, 0));
                lblProgressLeft.setForeground(new Color(102, 71, 11));
                lblProgressRight.setForeground(new Color(102, 71, 11));
                icon = new javax.swing.ImageIcon(getClass().getResource("/Resource/Crown.png"));

            } else if (tierName.contains("BẠC")) {
                pnlGoldCard.setBackground(new Color(140, 150, 160));
                lblTierName.setForeground(new Color(40, 40, 40));
                lblProgressLeft.setForeground(new Color(245, 245, 245));
                lblProgressRight.setForeground(new Color(245, 245, 245));
                icon = new javax.swing.ImageIcon(getClass().getResource("/Resource/icons8-shield-72.png"));

            } else {
                pnlGoldCard.setBackground(new Color(150, 85, 30));
                lblTierName.setForeground(new Color(255, 240, 220));
                lblProgressLeft.setForeground(Color.WHITE);
                lblProgressRight.setForeground(new Color(240, 240, 240));
                icon = new javax.swing.ImageIcon(getClass().getResource("/Resource/bronze.png"));
            }

            if (icon != null && icon.getImage() != null) {
                lblStarIcon.setIcon(icon);
            }

            this.revalidate();
            this.repaint();

        } catch (Exception e) {
            e.printStackTrace();
            pnlGoldCard.setBackground(new Color(180, 180, 180));
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jTabbedPane1 = new javax.swing.JTabbedPane();
        pnlMain = new Custom_Component.RoundPanel();
        jLabel4 = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        pnlGoldCard = new Custom_Component.RoundPanel();
        lblStarIcon = new javax.swing.JLabel();
        lblTierName = new javax.swing.JLabel();
        lblProgressLeft = new javax.swing.JLabel();
        lblProgressRight = new javax.swing.JLabel();
        prgTier = new javax.swing.JProgressBar();
        prgTier.putClientProperty("com.formdev.flatlaf.FlatClientProperties.STYLE", "arc: 99");
        roundPanel1 = new Custom_Component.RoundPanel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        roundPanel3 = new Custom_Component.RoundPanel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        roundPanel4 = new Custom_Component.RoundPanel();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        pnlMain.setBackground(new java.awt.Color(24, 34, 54));

        jLabel4.setFont(new java.awt.Font("Segoe UI", 0, 24)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(255, 255, 255));
        jLabel4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel4.setText("Hạng thành viên của tôi");

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Resource/icons8-coin-16.png"))); // NOI18N
        jLabel1.setText("Khám phá ưu đãi!");

        pnlGoldCard.setBackground(new java.awt.Color(255, 204, 51));

        lblStarIcon.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblStarIcon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Resource/Crown.png"))); // NOI18N

        lblTierName.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblTierName.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTierName.setText("CẤP ĐỘ VÀNG");

        lblProgressLeft.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblProgressLeft.setText("Tiến trình lên hạng tiếp theo:");

        lblProgressRight.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblProgressRight.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblProgressRight.setText("Cần thêm xxx điểm để lên hạng");

        prgTier.setBackground(new java.awt.Color(255, 255, 255));

        javax.swing.GroupLayout pnlGoldCardLayout = new javax.swing.GroupLayout(pnlGoldCard);
        pnlGoldCard.setLayout(pnlGoldCardLayout);
        pnlGoldCardLayout.setHorizontalGroup(
            pnlGoldCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblTierName, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlGoldCardLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlGoldCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlGoldCardLayout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(lblStarIcon, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(pnlGoldCardLayout.createSequentialGroup()
                        .addComponent(lblProgressLeft, javax.swing.GroupLayout.DEFAULT_SIZE, 320, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblProgressRight, javax.swing.GroupLayout.PREFERRED_SIZE, 253, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(prgTier, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        pnlGoldCardLayout.setVerticalGroup(
            pnlGoldCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlGoldCardLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblStarIcon, javax.swing.GroupLayout.PREFERRED_SIZE, 84, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblTierName)
                .addGap(28, 28, 28)
                .addGroup(pnlGoldCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblProgressLeft)
                    .addComponent(lblProgressRight))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(prgTier, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(30, Short.MAX_VALUE))
        );

        roundPanel1.setBackground(new java.awt.Color(240, 242, 245));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel2.setText("Bạc");

        jLabel3.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel3.setText("Tích điểm nhanh");

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel5.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel5.setText("x1.5");

        javax.swing.GroupLayout roundPanel1Layout = new javax.swing.GroupLayout(roundPanel1);
        roundPanel1.setLayout(roundPanel1Layout);
        roundPanel1Layout.setHorizontalGroup(
            roundPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(roundPanel1Layout.createSequentialGroup()
                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 111, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jLabel2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        roundPanel1Layout.setVerticalGroup(
            roundPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(roundPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel5)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        roundPanel3.setBackground(new java.awt.Color(255, 204, 51));

        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel9.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel9.setText("Vàng");

        jLabel10.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel10.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel10.setText("Tích điểm nhanh");

        jLabel11.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel11.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel11.setText("x2");

        javax.swing.GroupLayout roundPanel3Layout = new javax.swing.GroupLayout(roundPanel3);
        roundPanel3.setLayout(roundPanel3Layout);
        roundPanel3Layout.setHorizontalGroup(
            roundPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(roundPanel3Layout.createSequentialGroup()
                .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 111, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addComponent(jLabel11, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jLabel9, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        roundPanel3Layout.setVerticalGroup(
            roundPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(roundPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel9)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel10)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel11)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        roundPanel4.setBackground(new java.awt.Color(51, 204, 255));

        jLabel13.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel13.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel13.setText("Tích điểm nhanh");

        jLabel14.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel14.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel14.setText("x3");

        jLabel12.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel12.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel12.setText("Kim cương");

        javax.swing.GroupLayout roundPanel4Layout = new javax.swing.GroupLayout(roundPanel4);
        roundPanel4.setLayout(roundPanel4Layout);
        roundPanel4Layout.setHorizontalGroup(
            roundPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(roundPanel4Layout.createSequentialGroup()
                .addComponent(jLabel13, javax.swing.GroupLayout.PREFERRED_SIZE, 111, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addComponent(jLabel14, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(roundPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel12, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        roundPanel4Layout.setVerticalGroup(
            roundPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(roundPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel12)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel13)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel14)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout pnlMainLayout = new javax.swing.GroupLayout(pnlMain);
        pnlMain.setLayout(pnlMainLayout);
        pnlMainLayout.setHorizontalGroup(
            pnlMainLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlMainLayout.createSequentialGroup()
                .addGroup(pnlMainLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlMainLayout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(pnlMainLayout.createSequentialGroup()
                        .addGap(12, 12, 12)
                        .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(pnlMainLayout.createSequentialGroup()
                        .addGroup(pnlMainLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(pnlMainLayout.createSequentialGroup()
                                .addGap(22, 22, 22)
                                .addComponent(pnlGoldCard, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(pnlMainLayout.createSequentialGroup()
                                .addGap(103, 103, 103)
                                .addComponent(roundPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(33, 33, 33)
                                .addComponent(roundPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(29, 29, 29)
                                .addComponent(roundPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(0, 10, Short.MAX_VALUE)))
                .addContainerGap())
        );
        pnlMainLayout.setVerticalGroup(
            pnlMainLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlMainLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel1)
                .addGap(18, 18, 18)
                .addComponent(pnlGoldCard, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(pnlMainLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(roundPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(roundPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(roundPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(34, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(pnlMain, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(14, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(pnlMain, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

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
                HangThanhVienDialog dialog = new HangThanhVienDialog(new javax.swing.JFrame(), true);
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
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JLabel lblProgressLeft;
    private javax.swing.JLabel lblProgressRight;
    private javax.swing.JLabel lblStarIcon;
    private javax.swing.JLabel lblTierName;
    private Custom_Component.RoundPanel pnlGoldCard;
    private Custom_Component.RoundPanel pnlMain;
    private javax.swing.JProgressBar prgTier;
    private Custom_Component.RoundPanel roundPanel1;
    private Custom_Component.RoundPanel roundPanel3;
    private Custom_Component.RoundPanel roundPanel4;
    // End of variables declaration//GEN-END:variables
}
