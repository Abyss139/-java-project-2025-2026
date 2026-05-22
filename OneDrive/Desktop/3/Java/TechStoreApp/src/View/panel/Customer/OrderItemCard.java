/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package View.panel.Customer;

import DAO.OrderDAO;

/**
 *
 * @author HUY0406
 */
public class OrderItemCard extends javax.swing.JPanel {

    private int currentOrderId;
    private OrderDAO orderDAO = new OrderDAO();

    public OrderItemCard() {
        initComponents();

    }

    public void setCardData(Model.OrderCardModel model) {
        this.currentOrderId = model.getOrderId(); // Lưu lại mã đơn để dùng khi click nút

        // Đổ hình ảnh sản phẩm đại diện
        Util.ImageHelper.setProductImage(lblHinhAnh, model.getProductImage());

        // 1. Đổ dữ liệu Header
        lblMaDon.setText("Mã đơn: ORD" + String.format("%03d", model.getOrderId()));

        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy");
        lblNgayDat.setText("Ngày đặt: " + sdf.format(model.getCreatedAt()));

        // 2. Đổ dữ liệu Body (Sản phẩm)
        lblTenSP.setText(model.getFirstProductName());
        lblSoLuong.setText("x" + model.getQuantity());
        lblGiaSP.setText(String.format("%,.0f VNĐ", model.getPrice()));

        // Xử lý nhãn "+X sản phẩm khác"
        if (model.getExtraItemsCount() > 0) {
            lblExtraItems.setText("+" + model.getExtraItemsCount() + " sản phẩm khác");
            lblExtraItems.setVisible(true);
        } else {
            lblExtraItems.setVisible(false); // Đơn chỉ có 1 món thì ẩn nhãn này đi
        }

        // 3. Đổ dữ liệu Footer (Tổng tiền)
        lblTongTien.setText("Tổng tiền thanh toán: " + String.format("%,.0f VNĐ", model.getTotalAmount()));

        // 4. Logic Ẩn/Hiện nút bấm và Việt hóa Trạng thái theo nghiệp vụ thực tế
        btnHuyDon.setVisible(false);
        btnDanhGia.setVisible(false);

        String status = model.getStatus();
        switch (status) {
            case "PENDING":
                lblTrangThai.setText("Trạng thái: [Chờ xử lý]");
                lblTrangThai.setForeground(new java.awt.Color(255, 153, 0)); // Màu cam
                btnHuyDon.setVisible(true); // Cho phép hủy đơn
                break;

            case "CONFIRMED":
                lblTrangThai.setText("Trạng thái: [Đã xác nhận]");
                lblTrangThai.setForeground(new java.awt.Color(0, 153, 153)); // Màu xanh lục bảo (Teal)
                break;

            case "PROCESSING":
                lblTrangThai.setText("Trạng thái: [Đang chuẩn bị]");
                lblTrangThai.setForeground(new java.awt.Color(204, 102, 0)); // Màu cam đậm
                break;

            case "SHIPPING":
                lblTrangThai.setText("Trạng thái: [Đang giao hàng]");
                lblTrangThai.setForeground(new java.awt.Color(0, 102, 204)); // Màu xanh dương
                break;

            case "DELIVERED":
                lblTrangThai.setText("Trạng thái: [Đã giao]");
                lblTrangThai.setForeground(new java.awt.Color(0, 153, 51)); // Màu xanh lá
                btnDanhGia.setVisible(true); // Cho phép đánh giá sản phẩm
                break;

            case "CANCELLED":
                lblTrangThai.setText("Trạng thái: [Đã hủy]");
                lblTrangThai.setForeground(java.awt.Color.RED); // Màu đỏ
                break;

            default:
                lblTrangThai.setText("Trạng thái: [" + status + "]");
                lblTrangThai.setForeground(java.awt.Color.BLACK);
                break;
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        roundPanel1 = new Custom_Component.RoundPanel();
        lblMaDon = new javax.swing.JLabel();
        lblNgayDat = new javax.swing.JLabel();
        lblTrangThai = new javax.swing.JLabel();
        jSeparator1 = new javax.swing.JSeparator();
        lblHinhAnh = new javax.swing.JLabel();
        lblTenSP = new javax.swing.JLabel();
        lblGiaSP = new javax.swing.JLabel();
        lblSoLuong = new javax.swing.JLabel();
        lblExtraItems = new javax.swing.JLabel();
        jSeparator2 = new javax.swing.JSeparator();
        btnXemChiTiet = new Custom_Component.MyButton();
        lblTongTien = new javax.swing.JLabel();
        btnHuyDon = new Custom_Component.MyButton();
        btnDanhGia = new Custom_Component.MyButton();

        setMaximumSize(new java.awt.Dimension(930, 277));
        setMinimumSize(new java.awt.Dimension(930, 277));
        setPreferredSize(new java.awt.Dimension(930, 277));

        roundPanel1.setBackground(new java.awt.Color(255, 255, 255));

        lblMaDon.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblMaDon.setText("Mã đơn: ORD001");

        lblNgayDat.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblNgayDat.setText("Ngày đặt: 20/05/2026");

        lblTrangThai.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblTrangThai.setText("Trạng thái: [ĐANG GIAO]");

        lblHinhAnh.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        lblHinhAnh.setMaximumSize(new java.awt.Dimension(120, 120));
        lblHinhAnh.setMinimumSize(new java.awt.Dimension(120, 120));
        lblHinhAnh.setPreferredSize(new java.awt.Dimension(120, 120));

        lblTenSP.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblTenSP.setText("Loa Bluetooth Xiaomi ");
        lblTenSP.setPreferredSize(new java.awt.Dimension(520, 40));

        lblGiaSP.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblGiaSP.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblGiaSP.setText("2.500000 VNĐ");
        lblGiaSP.setPreferredSize(new java.awt.Dimension(60, 30));

        lblSoLuong.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        lblSoLuong.setText("x2");
        lblSoLuong.setPreferredSize(new java.awt.Dimension(60, 30));

        lblExtraItems.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblExtraItems.setText("+2 sản phẩm khác");

        btnXemChiTiet.setBackground(new java.awt.Color(51, 51, 255));
        btnXemChiTiet.setForeground(new java.awt.Color(255, 255, 255));
        btnXemChiTiet.setText("Xem chi tiết");
        btnXemChiTiet.setColorClick(new java.awt.Color(204, 82, 0));
        btnXemChiTiet.setColorHover(new java.awt.Color(255, 128, 51));
        btnXemChiTiet.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        btnXemChiTiet.addActionListener(this::btnXemChiTietActionPerformed);

        lblTongTien.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblTongTien.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblTongTien.setText("Tổng tiền thanh toán: 2.500.000");
        lblTongTien.setPreferredSize(new java.awt.Dimension(60, 30));

        btnHuyDon.setBackground(new java.awt.Color(231, 76, 60));
        btnHuyDon.setForeground(new java.awt.Color(255, 255, 255));
        btnHuyDon.setText("Hủy đơn");
        btnHuyDon.setColorClick(new java.awt.Color(204, 82, 0));
        btnHuyDon.setColorHover(new java.awt.Color(255, 128, 51));
        btnHuyDon.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        btnHuyDon.addActionListener(this::btnHuyDonActionPerformed);

        btnDanhGia.setBackground(new java.awt.Color(255, 102, 0));
        btnDanhGia.setForeground(new java.awt.Color(255, 255, 255));
        btnDanhGia.setText("Đánh giá");
        btnDanhGia.setColorClick(new java.awt.Color(204, 82, 0));
        btnDanhGia.setColorHover(new java.awt.Color(255, 128, 51));
        btnDanhGia.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        btnDanhGia.addActionListener(this::btnDanhGiaActionPerformed);

        javax.swing.GroupLayout roundPanel1Layout = new javax.swing.GroupLayout(roundPanel1);
        roundPanel1.setLayout(roundPanel1Layout);
        roundPanel1Layout.setHorizontalGroup(
            roundPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(roundPanel1Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(lblMaDon, javax.swing.GroupLayout.PREFERRED_SIZE, 188, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(148, 148, 148)
                .addComponent(lblNgayDat)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 150, Short.MAX_VALUE)
                .addComponent(lblTrangThai)
                .addGap(17, 17, 17))
            .addComponent(jSeparator1)
            .addGroup(roundPanel1Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(lblHinhAnh, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(roundPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTenSP, javax.swing.GroupLayout.PREFERRED_SIZE, 278, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblExtraItems))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 299, Short.MAX_VALUE)
                .addComponent(lblSoLuong, javax.swing.GroupLayout.PREFERRED_SIZE, 18, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblGiaSP, javax.swing.GroupLayout.PREFERRED_SIZE, 163, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
            .addGroup(roundPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(btnXemChiTiet, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnDanhGia, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnHuyDon, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, roundPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblTongTien, javax.swing.GroupLayout.PREFERRED_SIZE, 369, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
            .addComponent(jSeparator2, javax.swing.GroupLayout.Alignment.TRAILING)
        );
        roundPanel1Layout.setVerticalGroup(
            roundPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(roundPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(roundPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblMaDon)
                    .addComponent(lblNgayDat)
                    .addComponent(lblTrangThai))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(roundPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(roundPanel1Layout.createSequentialGroup()
                        .addGap(25, 25, 25)
                        .addGroup(roundPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lblGiaSP, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblSoLuong, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(roundPanel1Layout.createSequentialGroup()
                        .addGap(16, 16, 16)
                        .addComponent(lblTenSP, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblExtraItems))
                    .addGroup(roundPanel1Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblHinhAnh, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 12, Short.MAX_VALUE)
                .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(lblTongTien, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(roundPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnXemChiTiet, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnHuyDon, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnDanhGia, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(roundPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(roundPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnHuyDonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHuyDonActionPerformed
        // 1. Hỏi lại người dùng cho chắc chắn trước khi hủy
        int confirm = javax.swing.JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc chắn muốn hủy đơn hàng ORD" + String.format("%03d", this.currentOrderId) + " này không?",
                "Xác nhận hủy đơn",
                javax.swing.JOptionPane.YES_NO_OPTION,
                javax.swing.JOptionPane.WARNING_MESSAGE
        );

        // 2. Nếu người dùng chọn YES
        if (confirm == javax.swing.JOptionPane.YES_OPTION) {
            DAO.OrderDAO orderDAO = new DAO.OrderDAO();

            // Gọi hàm update xuống database chuyển sang trạng thái CANCELLED
            boolean success = orderDAO.updateOrderStatus(this.currentOrderId, "CANCELLED");

            if (success) {
                javax.swing.JOptionPane.showMessageDialog(this, "Hủy đơn hàng thành công!");

                // 3. TỰ ĐỘNG LÀM MỚI GIAO DIỆN KHÔNG CẦN F5
                // Tìm ngược lại cái Form/Dialog cha đang chứa chiếc Card này
                java.awt.Window parentWindow = javax.swing.SwingUtilities.getWindowAncestor(this);

                // Nếu cái Form cha của bạn tên là DonHangCuiToiDialog 
                if (parentWindow instanceof DonHangCuaToiDialog) {
                    DonHangCuaToiDialog formChinh = (DonHangCuaToiDialog) parentWindow;
                    formChinh.loadOrderCards("PENDING");
                }
            } else {
                javax.swing.JOptionPane.showMessageDialog(this, "Hủy đơn thất bại, vui lòng thử lại!", "Lỗi", javax.swing.JOptionPane.ERROR_MESSAGE);
            }
        }
    }//GEN-LAST:event_btnHuyDonActionPerformed

    private void btnXemChiTietActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXemChiTietActionPerformed
        // 1. Tìm cửa sổ cha và ép thẳng nó về dạng java.awt.Dialog
        java.awt.Dialog parentDialog = (java.awt.Dialog) javax.swing.SwingUtilities.getWindowAncestor(this);

        // 2. Khởi tạo Dialog chi tiết với parent đã được định hình chuẩn
        ChiTietDonHangCustomerDialog detailDialog = new ChiTietDonHangCustomerDialog(parentDialog, true, this.currentOrderId);

        // 3. Bật màn hình chi tiết lên
        detailDialog.setVisible(true);
    }//GEN-LAST:event_btnXemChiTietActionPerformed

    private void btnDanhGiaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDanhGiaActionPerformed
        java.awt.Dialog parentDialog = (java.awt.Dialog) javax.swing.SwingUtilities.getWindowAncestor(this);

        int idDonHang = this.currentOrderId; // Biến này bạn đã có sẵn trên Card

        // Gọi DAO để tự lấy mã sản phẩm đầu tiên thuộc đơn hàng này
        int idSanPham = orderDAO.getFirstProductIdByOrderId(idDonHang);

        // Kiểm tra nếu lấy được sản phẩm hợp lệ thì mới mở Dialog
        if (idSanPham != -1) {
            DanhGiaSanPhamDialog dialog = new DanhGiaSanPhamDialog(parentDialog, true, idDonHang, idSanPham);
            dialog.setVisible(true);
        } else {
            javax.swing.JOptionPane.showMessageDialog(this, "Không tìm thấy sản phẩm nào trong đơn hàng để đánh giá!");
        }
    }//GEN-LAST:event_btnDanhGiaActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private Custom_Component.MyButton btnDanhGia;
    private Custom_Component.MyButton btnHuyDon;
    private Custom_Component.MyButton btnXemChiTiet;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator2;
    private javax.swing.JLabel lblExtraItems;
    private javax.swing.JLabel lblGiaSP;
    private javax.swing.JLabel lblHinhAnh;
    private javax.swing.JLabel lblMaDon;
    private javax.swing.JLabel lblNgayDat;
    private javax.swing.JLabel lblSoLuong;
    private javax.swing.JLabel lblTenSP;
    private javax.swing.JLabel lblTongTien;
    private javax.swing.JLabel lblTrangThai;
    private Custom_Component.RoundPanel roundPanel1;
    // End of variables declaration//GEN-END:variables
}
