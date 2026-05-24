/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package View.panel.Customer;

import java.util.List;

/**
 *
 * @author HUY0406
 */
public class DonHangCuaToiDialog extends javax.swing.JDialog {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(DonHangCuaToiDialog.class.getName());

    /**
     * Creates new form DonHangCuaToiDialog
     */
    public DonHangCuaToiDialog(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        jScrollPane1.getVerticalScrollBar().setUnitIncrement(20);
        jScrollPane1.getHorizontalScrollBar().setUnitIncrement(20);
        loadOrderCards("ALL");
        Util.ModernUIStyler.styleDialog(this);
    }

    public void loadOrderCards(String statusFilter) {
        // 1. Khởi tạo biến Panel mục tiêu
        javax.swing.JPanel targetPanel = pnlContainer; // Mặc định trỏ vào Tab ALL (pnlContainer)

        // 2. Map chính xác theo cây cấu trúc Navigator thực tế của bạn
        switch (statusFilter) {
            case "ALL":
                targetPanel = pnlContainer;   // Tab Tất cả
                break;
            case "PENDING":
                targetPanel = pnlContainer1;  // Tab Chờ xử lý (Vừa thêm mới chuẩn đét)
                break;
            case "CONFIRMED":
                targetPanel = pnlContainer2;  // Tab Đã xác nhận
                break;
            case "PROCESSING":
                targetPanel = pnlContainer3;  // Tab Đang chuẩn bị
                break;
            case "SHIPPING":
                targetPanel = pnlContainer4;  // Tab Đang giao hàng
                break;
            case "DELIVERED":
                targetPanel = pnlContainer5;  // Tab Đã giao
                break;
            case "CANCELLED":
                targetPanel = pnlContainer6;  // Tab Đã hủy
                break;
        }

        // Bảo vệ hệ thống nếu có lỗi bất ngờ xảy ra với Panel
        if (targetPanel == null) {
            return;
        }

        // 3. Xóa sạch các thẻ Card cũ trên RIÊNG Panel của Tab đang chọn
        targetPanel.removeAll();

        // 4. Lấy ID người dùng và cào dữ liệu từ Database lên
        int currentUserId = Util.UserSession.currentUserId;
        DAO.OrderDAO orderDAO = new DAO.OrderDAO();
        List<Model.OrderCardModel> listCards = orderDAO.getOrderCardsByUserId(currentUserId, statusFilter);

        // 5. Đổ dữ liệu Card mới vào Panel tương ứng
        if (listCards.isEmpty()) {
            javax.swing.JLabel lblEmpty = new javax.swing.JLabel("Chưa có đơn hàng nào trong trạng thái này.");
            lblEmpty.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT);
            targetPanel.add(lblEmpty);
        } else {
            for (Model.OrderCardModel model : listCards) {
                OrderItemCard card = new OrderItemCard();
                card.setCardData(model);
                card.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT);

                targetPanel.add(card);
                targetPanel.add(javax.swing.Box.createVerticalStrut(15)); // Tạo khoảng cách 15px giữa các Card
            }
        }

        // 6. Làm mới và vẽ lại giao diện cho riêng cái Panel đó
        targetPanel.revalidate();
        targetPanel.repaint();

        // 7. Tự động đưa thanh cuộn của Tab hiện tại lên trên cùng khi vừa bấm chuyển sang
        // Đoạn này dùng switch-case để tìm đúng JScrollPane tương ứng và cuộn nó lên đầu
        switch (statusFilter) {
            case "ALL":
                jScrollPane1.getVerticalScrollBar().setValue(0);
                break;
            case "PENDING":
                jScrollPane2.getVerticalScrollBar().setValue(0);
                break;
            case "CONFIRMED":
                jScrollPane3.getVerticalScrollBar().setValue(0);
                break;
            case "PROCESSING":
                jScrollPane4.getVerticalScrollBar().setValue(0);
                break;
            case "SHIPPING":
                jScrollPane5.getVerticalScrollBar().setValue(0);
                break;
            case "DELIVERED":
                jScrollPane6.getVerticalScrollBar().setValue(0);
                break;
            case "CANCELLED":
                jScrollPane7.getVerticalScrollBar().setValue(0);
                break;
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jTabbedPane1 = new javax.swing.JTabbedPane();
        ALL = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        pnlContainer = new javax.swing.JPanel();
        PENDING = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        pnlContainer1 = new javax.swing.JPanel();
        CONFIRMED = new javax.swing.JPanel();
        jScrollPane3 = new javax.swing.JScrollPane();
        pnlContainer2 = new javax.swing.JPanel();
        PROCESSING = new javax.swing.JPanel();
        jScrollPane4 = new javax.swing.JScrollPane();
        pnlContainer3 = new javax.swing.JPanel();
        SHIPPING = new javax.swing.JPanel();
        jScrollPane5 = new javax.swing.JScrollPane();
        pnlContainer4 = new javax.swing.JPanel();
        DELIVERED = new javax.swing.JPanel();
        jScrollPane6 = new javax.swing.JScrollPane();
        pnlContainer5 = new javax.swing.JPanel();
        CANCELLED = new javax.swing.JPanel();
        jScrollPane7 = new javax.swing.JScrollPane();
        pnlContainer6 = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        jTabbedPane1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jTabbedPane1.addChangeListener(this::jTabbedPane1StateChanged);

        pnlContainer.setLayout(new javax.swing.BoxLayout(pnlContainer, javax.swing.BoxLayout.Y_AXIS));
        jScrollPane1.setViewportView(pnlContainer);

        javax.swing.GroupLayout ALLLayout = new javax.swing.GroupLayout(ALL);
        ALL.setLayout(ALLLayout);
        ALLLayout.setHorizontalGroup(
            ALLLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 987, Short.MAX_VALUE)
        );
        ALLLayout.setVerticalGroup(
            ALLLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 730, Short.MAX_VALUE)
        );

        jTabbedPane1.addTab("Tất cả", ALL);

        pnlContainer1.setLayout(new javax.swing.BoxLayout(pnlContainer1, javax.swing.BoxLayout.Y_AXIS));
        jScrollPane2.setViewportView(pnlContainer1);

        javax.swing.GroupLayout PENDINGLayout = new javax.swing.GroupLayout(PENDING);
        PENDING.setLayout(PENDINGLayout);
        PENDINGLayout.setHorizontalGroup(
            PENDINGLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 987, Short.MAX_VALUE)
        );
        PENDINGLayout.setVerticalGroup(
            PENDINGLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 730, Short.MAX_VALUE)
        );

        jTabbedPane1.addTab("Chờ xử lý", PENDING);

        pnlContainer2.setLayout(new javax.swing.BoxLayout(pnlContainer2, javax.swing.BoxLayout.Y_AXIS));
        jScrollPane3.setViewportView(pnlContainer2);

        javax.swing.GroupLayout CONFIRMEDLayout = new javax.swing.GroupLayout(CONFIRMED);
        CONFIRMED.setLayout(CONFIRMEDLayout);
        CONFIRMEDLayout.setHorizontalGroup(
            CONFIRMEDLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane3, javax.swing.GroupLayout.DEFAULT_SIZE, 987, Short.MAX_VALUE)
        );
        CONFIRMEDLayout.setVerticalGroup(
            CONFIRMEDLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane3, javax.swing.GroupLayout.DEFAULT_SIZE, 730, Short.MAX_VALUE)
        );

        jTabbedPane1.addTab("Đã xác nhận", CONFIRMED);

        pnlContainer3.setLayout(new javax.swing.BoxLayout(pnlContainer3, javax.swing.BoxLayout.Y_AXIS));
        jScrollPane4.setViewportView(pnlContainer3);

        javax.swing.GroupLayout PROCESSINGLayout = new javax.swing.GroupLayout(PROCESSING);
        PROCESSING.setLayout(PROCESSINGLayout);
        PROCESSINGLayout.setHorizontalGroup(
            PROCESSINGLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane4, javax.swing.GroupLayout.DEFAULT_SIZE, 987, Short.MAX_VALUE)
        );
        PROCESSINGLayout.setVerticalGroup(
            PROCESSINGLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane4, javax.swing.GroupLayout.DEFAULT_SIZE, 730, Short.MAX_VALUE)
        );

        jTabbedPane1.addTab("Đang chuẩn bị", PROCESSING);

        pnlContainer4.setLayout(new javax.swing.BoxLayout(pnlContainer4, javax.swing.BoxLayout.Y_AXIS));
        jScrollPane5.setViewportView(pnlContainer4);

        javax.swing.GroupLayout SHIPPINGLayout = new javax.swing.GroupLayout(SHIPPING);
        SHIPPING.setLayout(SHIPPINGLayout);
        SHIPPINGLayout.setHorizontalGroup(
            SHIPPINGLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane5, javax.swing.GroupLayout.DEFAULT_SIZE, 987, Short.MAX_VALUE)
        );
        SHIPPINGLayout.setVerticalGroup(
            SHIPPINGLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane5, javax.swing.GroupLayout.DEFAULT_SIZE, 730, Short.MAX_VALUE)
        );

        jTabbedPane1.addTab("Đang giao hàng", SHIPPING);

        pnlContainer5.setLayout(new javax.swing.BoxLayout(pnlContainer5, javax.swing.BoxLayout.Y_AXIS));
        jScrollPane6.setViewportView(pnlContainer5);

        javax.swing.GroupLayout DELIVEREDLayout = new javax.swing.GroupLayout(DELIVERED);
        DELIVERED.setLayout(DELIVEREDLayout);
        DELIVEREDLayout.setHorizontalGroup(
            DELIVEREDLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane6, javax.swing.GroupLayout.DEFAULT_SIZE, 987, Short.MAX_VALUE)
        );
        DELIVEREDLayout.setVerticalGroup(
            DELIVEREDLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane6, javax.swing.GroupLayout.DEFAULT_SIZE, 730, Short.MAX_VALUE)
        );

        jTabbedPane1.addTab("Đã giao", DELIVERED);

        pnlContainer6.setLayout(new javax.swing.BoxLayout(pnlContainer6, javax.swing.BoxLayout.Y_AXIS));
        jScrollPane7.setViewportView(pnlContainer6);

        javax.swing.GroupLayout CANCELLEDLayout = new javax.swing.GroupLayout(CANCELLED);
        CANCELLED.setLayout(CANCELLEDLayout);
        CANCELLEDLayout.setHorizontalGroup(
            CANCELLEDLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane7, javax.swing.GroupLayout.DEFAULT_SIZE, 987, Short.MAX_VALUE)
        );
        CANCELLEDLayout.setVerticalGroup(
            CANCELLEDLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane7, javax.swing.GroupLayout.DEFAULT_SIZE, 730, Short.MAX_VALUE)
        );

        jTabbedPane1.addTab("Đã hủy", CANCELLED);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jTabbedPane1)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jTabbedPane1)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jTabbedPane1StateChanged(javax.swing.event.ChangeEvent evt) {//GEN-FIRST:event_jTabbedPane1StateChanged
        int selectedIndex = jTabbedPane1.getSelectedIndex();

        switch (selectedIndex) {
            case 0:
                loadOrderCards("ALL");
                break;        // Tab 1: Tất cả
            case 1:
                loadOrderCards("PENDING");
                break;    // Tab 2: Chờ xử lý
            case 2:
                loadOrderCards("CONFIRMED");
                break;  // Tab 3: Đã xác nhận 
            case 3:
                loadOrderCards("PROCESSING");
                break; // Tab 4: Đang chuẩn bị
            case 4:
                loadOrderCards("SHIPPING");
                break;   // Tab 5: Đang giao
            case 5:
                loadOrderCards("DELIVERED");
                break;  // Tab 6: Đã giao
            case 6:
                loadOrderCards("CANCELLED");
                break;  // Tab 7: Đã hủy
        }
    }//GEN-LAST:event_jTabbedPane1StateChanged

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
                DonHangCuaToiDialog dialog = new DonHangCuaToiDialog(new javax.swing.JFrame(), true);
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
    private javax.swing.JPanel ALL;
    private javax.swing.JPanel CANCELLED;
    private javax.swing.JPanel CONFIRMED;
    private javax.swing.JPanel DELIVERED;
    private javax.swing.JPanel PENDING;
    private javax.swing.JPanel PROCESSING;
    private javax.swing.JPanel SHIPPING;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JScrollPane jScrollPane6;
    private javax.swing.JScrollPane jScrollPane7;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JPanel pnlContainer;
    private javax.swing.JPanel pnlContainer1;
    private javax.swing.JPanel pnlContainer2;
    private javax.swing.JPanel pnlContainer3;
    private javax.swing.JPanel pnlContainer4;
    private javax.swing.JPanel pnlContainer5;
    private javax.swing.JPanel pnlContainer6;
    // End of variables declaration//GEN-END:variables
}
