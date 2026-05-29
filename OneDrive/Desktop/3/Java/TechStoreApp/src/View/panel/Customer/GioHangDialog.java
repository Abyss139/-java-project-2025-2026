/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package View.panel.Customer;

/**
 *
 * @author HUY0406
 */
import DAO.OrderDAO;
import DAO.ProductDAO;
import DAO.UserDAO;
import Model.UserModel;
import Util.UserSession;
import View.User.CustomerForm;
import java.text.DecimalFormat;
import java.util.Map;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class GioHangDialog extends javax.swing.JDialog {

    private ProductDAO dao = new ProductDAO();
    private OrderDAO orderDAO = new OrderDAO();
    private UserDAO userDAO = new DAO.UserDAO();
    private UserModel currentUser = new UserModel();
    private int userId = 0;
    private CustomerForm parentForm;
    private double tongTienHang = 0;
    private double tienGiamGia = 0;
    private double tongThanhToan = 0;
    private double tienGiamGia_Diem = 0;
    private double tienGiamGia_Voucher = 0;

    public GioHangDialog(CustomerForm parent, boolean modal) {
        super(parent, modal);
        this.parentForm = parent; // Ghi nhớ Form cha để cần thì gọi ngược lại dữ liệu
        initComponents();
        loadThongTin();
        loadCartToTable();
        lblTrangThaiVoucher.setText("");
//        Util.ModernUIStyler.styleDialog(this);
    }

    public void loadCartToTable() {
        DefaultTableModel model = (DefaultTableModel) tblCart.getModel();
        model.setRowCount(0);

        int currentUserId = Util.UserSession.currentUserId;
        if (currentUserId == -1) {
            return;
        }

        DAO.CartDAO cartDAO = new DAO.CartDAO();
        java.util.List<Model.CartItemModel> listItems = cartDAO.getCartItems(currentUserId);

        // --- BỔ SUNG: Kiểm tra sản phẩm hết hàng và tự động xóa khỏi giỏ ---
        boolean hasOutOfStock = false;
        java.util.List<String> outOfStockNames = new java.util.ArrayList<>();

        for (Model.CartItemModel item : listItems) {
            if (item.getProduct().getStockQuantity() <= 0) {
                cartDAO.deleteCartItem(currentUserId, item.getProductId());
                outOfStockNames.add(item.getProduct().getName());
                hasOutOfStock = true;
            }
        }

        if (hasOutOfStock) {
            // Gom danh sách các sản phẩm đã hết hàng và thông báo cho người dùng
            StringBuilder msg = new StringBuilder("Các sản phẩm sau đây trong giỏ hàng đã hết hàng và hệ thống tự động loại bỏ:\n");
            for (String name : outOfStockNames) {
                msg.append("- ").append(name).append("\n");
            }
            JOptionPane.showMessageDialog(this, msg.toString(), "Thông báo hết hàng", JOptionPane.WARNING_MESSAGE);

            // Lấy lại danh sách giỏ hàng mới sau khi đã xóa các sản phẩm hết hàng
            listItems = cartDAO.getCartItems(currentUserId);

            // Cập nhật Badge số lượng giỏ hàng trên menu chính
            if (parentForm != null) {
                parentForm.updateCartBadge();
            }
        }
        // ------------------------------------------------------------------

        tongTienHang = 0;
        DecimalFormat formatter = new java.text.DecimalFormat("###,###,###");

        for (Model.CartItemModel item : listItems) {
            // donGia lúc này đã là giá KHUYẾN MÃI (ví dụ: iPhone 15 Pro là 26,000,000đ thay vì 28,000,000đ)
            double donGia = item.getProduct().getPrice();

            // TÍNH LẠI THÀNH TIỀN THỜI GIAN THỰC ĐỂ TRÁNH LỆCH DỮ LIỆU CŨ TRONG DB
            double thanhTienThucTe = donGia * item.getQuantity();

            Object[] row = {
                item.getProductId(),
                item.getProduct().getName(),
                formatter.format(donGia) + "đ",
                item.getQuantity(),
                formatter.format(thanhTienThucTe) + "đ" // Hiển thị thành tiền đã giảm giá theo Promotion
            };
            model.addRow(row);

            // CỘNG DỒN THEO THÀNH TIỀN THỰC TẾ ĐÃ KHUYẾN MÃI
            tongTienHang += thanhTienThucTe;
        }

        DAO.UserDAO userDAO = new DAO.UserDAO();
        int currentPoints = userDAO.getUserPoints(currentUserId);
        lblDiemThuong.setText(currentPoints + " điểm");

        // Hiển thị tổng tiền hàng (Lúc này con số hiển thị sẽ tự động tụt xuống đúng bằng tổng giá khuyến mãi)
        lblTongTienHang.setText(formatter.format(tongTienHang) + " đ");

        tinhToanLaiTongTien();
    }

    private void tinhToanLaiTongTien() {
        java.text.DecimalFormat formatter = new java.text.DecimalFormat("###,###,###");

        // Tổng số tiền giảm trừ bằng cả 2 cộng lại
        tienGiamGia = tienGiamGia_Diem + tienGiamGia_Voucher;

        // Khóa chặn bảo vệ không cho giảm vượt quá tổng tiền hóa đơn gốc
        if (tienGiamGia > tongTienHang) {
            tienGiamGia = tongTienHang;
        }

        // Tính tiền cuối cùng khách phải trả
        tongThanhToan = tongTienHang - tienGiamGia;
        if (tongThanhToan < 0) {
            tongThanhToan = 0;
        }

        // Đẩy text sạch lên giao diện ổn định qua mọi vòng lặp refresh
        lblGiamGia.setText(formatter.format(tienGiamGia) + " đ");
        lblTongThanhToan.setText(formatter.format(tongThanhToan) + " đ");
    }

    private void loadThongTin() {
        userId = UserSession.currentUserId;
        if (userId == -1) {
            JOptionPane.showMessageDialog(this, "Phiên đăng nhập không hợp lệ!");
            return;
        }
        currentUser = userDAO.getUserById(userId);
        if (currentUser != null) {
            txtHoVaTen.setText(currentUser.getFullName() != null ? currentUser.getFullName().trim() : "");
            txtSoDienThoai.setText(currentUser.getSDT() != null ? currentUser.getSDT().trim() : "");
            txtDiaChi.setText(currentUser.getAddress() != null ? currentUser.getAddress().trim() : "");
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        buttonGroup1 = new javax.swing.ButtonGroup();
        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        roundPanel1 = new Custom_Component.RoundPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblCart = new javax.swing.JTable();
        jLabel10 = new javax.swing.JLabel();
        btnXoa = new Custom_Component.MyButton();
        roundPanel2 = new Custom_Component.RoundPanel();
        jLabel2 = new javax.swing.JLabel();
        txtMaGiamGia = new Custom_Component.MyTextField();
        btnApDungVoucher = new Custom_Component.MyButton();
        jLabel3 = new javax.swing.JLabel();
        lblTienHang = new javax.swing.JLabel();
        lblTongTienHang = new javax.swing.JLabel();
        lbltenGG = new javax.swing.JLabel();
        lblGiamGia = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        lblTongThanhToan = new javax.swing.JLabel();
        btnXacNhanDon = new Custom_Component.MyButton();
        jLabel11 = new javax.swing.JLabel();
        lblDiemThuong = new javax.swing.JLabel();
        chkSuDungDiem = new javax.swing.JCheckBox();
        lblTrangThaiVoucher = new javax.swing.JLabel();
        roundPanel3 = new Custom_Component.RoundPanel();
        jLabel4 = new javax.swing.JLabel();
        txtHoVaTen = new Custom_Component.MyTextField();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        rdoCOD = new javax.swing.JRadioButton();
        rdoChuyenKhoan = new javax.swing.JRadioButton();
        btnSuaThongTin = new Custom_Component.MyButton();
        jLabel12 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        txtSoDienThoai = new Custom_Component.MyTextField();
        txtDiaChi = new Custom_Component.MyTextField();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        jPanel2.setBackground(new java.awt.Color(23, 37, 84));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 32)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Resource/icons8-cart-32.png"))); // NOI18N
        jLabel1.setText("Giỏ hàng của bạn");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap(11, Short.MAX_VALUE)
                .addComponent(jLabel1)
                .addGap(13, 13, 13))
        );

        roundPanel1.setBackground(new java.awt.Color(255, 255, 255));

        tblCart.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Mã SP", "Tên sản phẩm", "Đơn giá", "Số lượng", "Thành tiền"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(tblCart);

        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel10.setText("Danh sách các sản phẩm trong giỏ hàng");

        btnXoa.setBackground(new java.awt.Color(231, 76, 60));
        btnXoa.setForeground(new java.awt.Color(255, 255, 255));
        btnXoa.setText("Xóa sản phẩm");
        btnXoa.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnXoa.addActionListener(this::btnXoaActionPerformed);

        javax.swing.GroupLayout roundPanel1Layout = new javax.swing.GroupLayout(roundPanel1);
        roundPanel1.setLayout(roundPanel1Layout);
        roundPanel1Layout.setHorizontalGroup(
            roundPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(roundPanel1Layout.createSequentialGroup()
                .addGroup(roundPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(roundPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(roundPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 501, Short.MAX_VALUE)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, roundPanel1Layout.createSequentialGroup()
                                .addGap(0, 0, Short.MAX_VALUE)
                                .addComponent(btnXoa, javax.swing.GroupLayout.PREFERRED_SIZE, 143, javax.swing.GroupLayout.PREFERRED_SIZE))))
                    .addGroup(roundPanel1Layout.createSequentialGroup()
                        .addGap(16, 16, 16)
                        .addComponent(jLabel10)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        roundPanel1Layout.setVerticalGroup(
            roundPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(roundPanel1Layout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(jLabel10)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 292, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnXoa, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(8, Short.MAX_VALUE))
        );

        roundPanel2.setBackground(new java.awt.Color(255, 255, 255));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel2.setText("Nhập voucher của bạn:");

        btnApDungVoucher.setBackground(new java.awt.Color(255, 102, 0));
        btnApDungVoucher.setForeground(new java.awt.Color(255, 255, 255));
        btnApDungVoucher.setText("Áp dụng");
        btnApDungVoucher.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnApDungVoucher.addActionListener(this::btnApDungVoucherActionPerformed);

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel3.setText("Thông tin đơn hàng");

        lblTienHang.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblTienHang.setText("Tổng tiền hàng: ");

        lblTongTienHang.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblTongTienHang.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblTongTienHang.setText("99999999999999999 đ");

        lbltenGG.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lbltenGG.setText("Giảm giá:");

        lblGiamGia.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblGiamGia.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblGiamGia.setText("99999999999999999 đ");

        jLabel8.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel8.setText("Tổng thanh toán:");

        lblTongThanhToan.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        lblTongThanhToan.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblTongThanhToan.setText("99999999999 đ");

        btnXacNhanDon.setBackground(new java.awt.Color(255, 102, 0));
        btnXacNhanDon.setForeground(new java.awt.Color(255, 255, 255));
        btnXacNhanDon.setText("ĐẶT HÀNG");
        btnXacNhanDon.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        btnXacNhanDon.addActionListener(this::btnXacNhanDonActionPerformed);

        jLabel11.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel11.setText("Điểm thưởng hiện tại:");

        lblDiemThuong.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblDiemThuong.setText("xxx điểm");

        chkSuDungDiem.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        chkSuDungDiem.setText("Sử dụng điểm?");
        chkSuDungDiem.addItemListener(this::chkSuDungDiemItemStateChanged);
        chkSuDungDiem.addChangeListener(this::chkSuDungDiemStateChanged);
        chkSuDungDiem.addActionListener(this::chkSuDungDiemActionPerformed);

        lblTrangThaiVoucher.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblTrangThaiVoucher.setForeground(new java.awt.Color(0, 153, 0));
        lblTrangThaiVoucher.setText("Áp dụng mã thành công / Áp dụng mã thất bại");

        javax.swing.GroupLayout roundPanel2Layout = new javax.swing.GroupLayout(roundPanel2);
        roundPanel2.setLayout(roundPanel2Layout);
        roundPanel2Layout.setHorizontalGroup(
            roundPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(roundPanel2Layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addGroup(roundPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(roundPanel2Layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(lblTrangThaiVoucher)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(roundPanel2Layout.createSequentialGroup()
                        .addGroup(roundPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel3)
                            .addComponent(jLabel2)
                            .addGroup(roundPanel2Layout.createSequentialGroup()
                                .addComponent(txtMaGiamGia, javax.swing.GroupLayout.PREFERRED_SIZE, 222, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnApDungVoucher, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, roundPanel2Layout.createSequentialGroup()
                        .addGroup(roundPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(roundPanel2Layout.createSequentialGroup()
                                .addComponent(lbltenGG, javax.swing.GroupLayout.PREFERRED_SIZE, 82, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(lblGiamGia))
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, roundPanel2Layout.createSequentialGroup()
                                .addComponent(lblTienHang, javax.swing.GroupLayout.PREFERRED_SIZE, 118, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(lblTongTienHang))
                            .addGroup(roundPanel2Layout.createSequentialGroup()
                                .addComponent(jLabel11)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(lblDiemThuong)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(chkSuDungDiem))
                            .addGroup(roundPanel2Layout.createSequentialGroup()
                                .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 169, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(lblTongThanhToan, javax.swing.GroupLayout.PREFERRED_SIZE, 186, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(btnXacNhanDon, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(18, 18, 18))))
        );
        roundPanel2Layout.setVerticalGroup(
            roundPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(roundPanel2Layout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(roundPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtMaGiamGia, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnApDungVoucher, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblTrangThaiVoucher)
                .addGap(10, 10, 10)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(roundPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTienHang, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(lblTongTienHang, javax.swing.GroupLayout.Alignment.TRAILING))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(roundPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel11)
                    .addComponent(lblDiemThuong)
                    .addComponent(chkSuDungDiem))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(roundPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lbltenGG)
                    .addComponent(lblGiamGia))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(roundPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel8)
                    .addComponent(lblTongThanhToan))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnXacNhanDon, javax.swing.GroupLayout.PREFERRED_SIZE, 63, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        roundPanel3.setBackground(new java.awt.Color(255, 255, 255));

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel4.setText("Thông tin đặt hàng: ");

        txtHoVaTen.setBackground(new java.awt.Color(204, 204, 204));
        txtHoVaTen.addActionListener(this::txtHoVaTenActionPerformed);

        jLabel5.setText("Tên người nhận: ");

        jLabel6.setText("Số điện thoại:");

        jLabel7.setText("Địa chỉ nhận hàng: ");

        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel9.setText("Phương thức thanh toán:");

        buttonGroup1.add(rdoCOD);
        rdoCOD.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        rdoCOD.setText("Thanh toán khi nhận hàng (COD)");

        buttonGroup1.add(rdoChuyenKhoan);
        rdoChuyenKhoan.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        rdoChuyenKhoan.setText("Chuyển khoản ngân hàng (QR Code)");

        btnSuaThongTin.setBackground(new java.awt.Color(255, 102, 0));
        btnSuaThongTin.setForeground(new java.awt.Color(255, 255, 255));
        btnSuaThongTin.setText("Thay đổi thông tin ");
        btnSuaThongTin.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnSuaThongTin.addActionListener(this::btnSuaThongTinActionPerformed);

        jLabel12.setBackground(new java.awt.Color(153, 153, 153));
        jLabel12.setForeground(new java.awt.Color(153, 153, 153));
        jLabel12.setText("*Các thông tin được cập nhật tự động");

        jLabel14.setBackground(new java.awt.Color(153, 153, 153));
        jLabel14.setForeground(new java.awt.Color(153, 153, 153));
        jLabel14.setText("từ thông tin đăng ký của khách hàng ");

        jLabel13.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel13.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Resource/icons8-money-32.png"))); // NOI18N

        jLabel15.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel15.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Resource/icons8-qr-32.png"))); // NOI18N

        txtSoDienThoai.setBackground(new java.awt.Color(204, 204, 204));
        txtSoDienThoai.addActionListener(this::txtSoDienThoaiActionPerformed);

        txtDiaChi.setBackground(new java.awt.Color(204, 204, 204));
        txtDiaChi.addActionListener(this::txtDiaChiActionPerformed);

        javax.swing.GroupLayout roundPanel3Layout = new javax.swing.GroupLayout(roundPanel3);
        roundPanel3.setLayout(roundPanel3Layout);
        roundPanel3Layout.setHorizontalGroup(
            roundPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(roundPanel3Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(roundPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(roundPanel3Layout.createSequentialGroup()
                        .addGroup(roundPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel4)
                            .addGroup(roundPanel3Layout.createSequentialGroup()
                                .addGroup(roundPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel6)
                                    .addComponent(jLabel5))
                                .addGap(30, 30, 30)
                                .addGroup(roundPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txtHoVaTen, javax.swing.GroupLayout.PREFERRED_SIZE, 289, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtSoDienThoai, javax.swing.GroupLayout.PREFERRED_SIZE, 289, javax.swing.GroupLayout.PREFERRED_SIZE))))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 126, Short.MAX_VALUE)
                        .addGroup(roundPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, roundPanel3Layout.createSequentialGroup()
                                .addComponent(rdoChuyenKhoan)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel15)
                                .addGap(39, 39, 39))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, roundPanel3Layout.createSequentialGroup()
                                .addComponent(jLabel9)
                                .addGap(224, 224, 224))
                            .addGroup(roundPanel3Layout.createSequentialGroup()
                                .addComponent(rdoCOD)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel13)
                                .addContainerGap())))
                    .addGroup(roundPanel3Layout.createSequentialGroup()
                        .addGroup(roundPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(roundPanel3Layout.createSequentialGroup()
                                .addComponent(jLabel7)
                                .addGap(18, 18, 18)
                                .addComponent(txtDiaChi, javax.swing.GroupLayout.PREFERRED_SIZE, 289, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(roundPanel3Layout.createSequentialGroup()
                                .addGroup(roundPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel12)
                                    .addComponent(jLabel14, javax.swing.GroupLayout.PREFERRED_SIZE, 221, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(18, 18, 18)
                                .addComponent(btnSuaThongTin, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(0, 0, Short.MAX_VALUE))))
        );
        roundPanel3Layout.setVerticalGroup(
            roundPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(roundPanel3Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(roundPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(jLabel9))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(roundPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel13)
                    .addGroup(roundPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(txtHoVaTen, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel5)
                        .addComponent(rdoCOD)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(roundPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel15)
                    .addGroup(roundPanel3Layout.createSequentialGroup()
                        .addGroup(roundPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(rdoChuyenKhoan)
                            .addGroup(roundPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(txtSoDienThoai, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jLabel6)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(roundPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtDiaChi, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel7))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(roundPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(roundPanel3Layout.createSequentialGroup()
                                .addComponent(jLabel12)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel14))
                            .addComponent(btnSuaThongTin, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(19, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(roundPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(roundPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(roundPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(22, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(roundPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(roundPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addComponent(roundPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 987, Short.MAX_VALUE)
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 768, Short.MAX_VALUE)
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 26, Short.MAX_VALUE)))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnXoaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXoaActionPerformed
        int selectedRow = tblCart.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một sản phẩm trong bảng để xóa!");
            return;
        }

        // Lấy Mã SP nằm ở cột đầu tiên (Cột số 0)
        int productId = (int) tblCart.getValueAt(selectedRow, 0);
        int currentUserId = Util.UserSession.currentUserId;

        // Gọi CartDAO xử lý xóa (Bạn có thể viết thêm hàm deleteCartItem(userId, productId) trong CartDAO)
        DAO.CartDAO cartDAO = new DAO.CartDAO();
        boolean bietXoa = cartDAO.deleteCartItem(currentUserId, productId);

        if (bietXoa) {
            loadCartToTable(); // Nạp lại bảng dữ liệu mới sau khi xóa thành công
            // Gọi form cha nhảy lại số Badge màu cam trên thanh Menu luôn
            if (this.getParent() instanceof View.User.CustomerForm) {
                ((View.User.CustomerForm) this.getParent()).updateCartBadge();
            }
        }
    }//GEN-LAST:event_btnXoaActionPerformed

    private void btnApDungVoucherActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnApDungVoucherActionPerformed
        String voucherCode = txtMaGiamGia.getText().trim();
        java.text.DecimalFormat formatter = new java.text.DecimalFormat("###,###,###");

        if (voucherCode.isEmpty()) {
            lblTrangThaiVoucher.setText("Vui lòng nhập mã voucher!");
            lblTrangThaiVoucher.setForeground(java.awt.Color.RED);
            return;
        }

        DAO.CouponDAO couponDAO = new DAO.CouponDAO();
        double tienGiam = couponDAO.getVoucherDiscount(voucherCode, tongTienHang);

        if (tienGiam <= 0) {
            lblTrangThaiVoucher.setText("Mã không hợp lệ hoặc đơn chưa đủ điều kiện!");
            lblTrangThaiVoucher.setForeground(java.awt.Color.RED);
            tienGiamGia_Voucher = 0;
        } else {
            // Áp dụng số tiền tính toán được từ Oracle Function thành công
            tienGiamGia_Voucher = tienGiam;
            lblTrangThaiVoucher.setText("Áp dụng thành công! Bạn được giảm " + formatter.format(tienGiamGia_Voucher) + " đ");
            lblTrangThaiVoucher.setForeground(new java.awt.Color(0, 153, 51)); // Màu xanh lá
        }

        // Tính toán lại tổng tiền tổng thanh toán hiển thị công khai lên giao diện
        tinhToanLaiTongTien();
    }//GEN-LAST:event_btnApDungVoucherActionPerformed

    private void btnXacNhanDonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXacNhanDonActionPerformed

        // 1. Lấy dữ liệu từ các ô nhập liệu
        String name = txtHoVaTen.getText().trim();
        String phone = txtSoDienThoai.getText().trim();
        String address = txtDiaChi.getText().trim();
        String coupon = txtMaGiamGia.getText().trim();

        if (name.isEmpty() || phone.isEmpty() || address.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin giao hàng!");
            return;
        }

        // Xác định hình thức thanh toán được chọn từ giao diện
        if (!rdoChuyenKhoan.isSelected() && !rdoCOD.isSelected()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn phương thức thanh toán!");
            return;
        }
        String paymentMethod = rdoChuyenKhoan.isSelected() ? "QRCODE" : "COD";

        // --- THÊM MỚI: Xác định xem khách hàng có tích chọn "Sử dụng điểm tích lũy" hay không ---
        // Bạn hãy thay "chkSuDungDiem" bằng đúng tên linh kiện JCheckBox/JRadioButton tính điểm trên giao diện của bạn nhé
        int useLoyaltyFlag = chkSuDungDiem.isSelected() ? 1 : 0;

        // --- BỔ SUNG: Kiểm tra sản phẩm hết/hủy khuyến mãi trước khi đặt hàng ---
        DAO.CartDAO cartDAOInstance = new DAO.CartDAO();
        int currentUserId = UserSession.getCurrentUserId();
        java.util.List<Object[]> expiredPromos = cartDAOInstance.getExpiredPromotionItems(currentUserId);
        
        if (!expiredPromos.isEmpty()) {
            StringBuilder sb = new StringBuilder("Một số sản phẩm trong giỏ hàng đã hết chương trình khuyến mãi và quay lại giá gốc:\n\n");
            java.text.DecimalFormat df = new java.text.DecimalFormat("###,###,###");
            for (Object[] item : expiredPromos) {
                String prodName = (String) item[1];
                double giaOld = (double) item[2];
                double giaNew = (double) item[3];
                sb.append("- ").append(prodName)
                  .append(": Giá KM cũ: ").append(df.format(giaOld)).append("đ")
                  .append(" -> Giá gốc hiện tại: ").append(df.format(giaNew)).append("đ\n");
            }
            sb.append("\nQuý khách có muốn tiếp tục mua hàng với giá gốc mới không?");
            
            int confirm = JOptionPane.showConfirmDialog(
                    this, 
                    sb.toString(), 
                    "Thông báo hết khuyến mãi", 
                    JOptionPane.YES_NO_OPTION, 
                    JOptionPane.WARNING_MESSAGE
            );
            
            if (confirm == JOptionPane.YES_OPTION) {
                // Người dùng đồng ý mua tiếp với giá gốc -> Cập nhật giỏ hàng sang giá mới và nạp lại bảng
                cartDAOInstance.updateCartPricesToCurrent(currentUserId);
                loadCartToTable();
                JOptionPane.showMessageDialog(this, "Đã cập nhật giá gốc thành công. Vui lòng kiểm tra lại tổng tiền mới trước khi bấm ĐẶT HÀNG lần nữa.");
                return; // Dừng đặt hàng để khách hàng nhìn lại giỏ hàng và tổng tiền mới
            } else {
                // Người dùng từ chối -> Hủy bỏ luồng đặt hàng
                return;
            }
        }
        // ----------------------------------------------------------------------

        // 2. Gọi procedure thông qua hàm DAO mới (Đã bổ sung thêm tham số flag tính điểm)
        double[] checkoutData = orderDAO.placeOrderTransaction(
                UserSession.getCurrentUserId(), name, phone, address, paymentMethod, coupon, useLoyaltyFlag
        );

        int orderId = (int) checkoutData[0];
        double tongTien = checkoutData[1];

        if (orderId != -1) {

            // Tính tổng tiền khuyến mãi từ các biến giao diện sẵn có của bạn để truyền sang màn hình QR
            double tongKhuyenMai = this.tienGiamGia_Diem + this.tienGiamGia_Voucher;

            if (paymentMethod.equals("QRCODE")) {
                // LUỒNG XỬ LÝ QRCODE
                ThanhToanDialog ttDialog = new ThanhToanDialog(parentForm, true);
                ttDialog.setOrderData(orderId, tongTien, tongKhuyenMai);
                this.dispose();

                // Hiển thị dialog thanh toán QR
                ttDialog.setVisible(true);

            } else {
                // LUỒNG XỬ LÝ SHIP COD
                JOptionPane.showMessageDialog(this, "Đặt hàng thành công! Đơn hàng sẽ được thanh toán khi giao hàng (COD).");

                // Xuất hóa đơn PDF cục bộ
                reports.InvoiceReportGenerator.generateInvoice(this, orderId);

                // Gửi email xác nhận đặt hàng thành công kèm tệp PDF hóa đơn trong luồng nền (Background Thread)
                int ordId = orderId;
                new Thread(() -> {
                    try {
                        java.sql.Connection conn = config.ConnectionOracle.getOracleConnection();
                        String sql = "SELECT u.EMAIL, u.FULL_NAME FROM ORDERS o "
                                   + "JOIN APP_USER u ON o.USER_ID = u.USER_ID WHERE o.ORDER_ID = ?";
                        java.sql.PreparedStatement ps = conn.prepareStatement(sql);
                        ps.setInt(1, ordId);
                        java.sql.ResultSet rs = ps.executeQuery();
                        if (rs.next()) {
                            String email = rs.getString("EMAIL");
                            String fullName = rs.getString("FULL_NAME");
                            if (email != null && !email.trim().isEmpty()) {
                                java.io.File pdfFile = new java.io.File("reports/HoaDon_" + ordId + ".pdf");
                                Util.EmailService.sendOrderSuccessEmail(email, fullName, ordId, pdfFile);
                            }
                        }
                        rs.close();
                        ps.close();
                        conn.close();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }).start();

                parentForm.updateCartBadge();
                this.dispose();
            }

        } else {
            JOptionPane.showMessageDialog(this, "Đặt hàng thất bại! Vui lòng thử lại hoặc kiểm tra số dư điểm/kho hàng.");
        }
    }//GEN-LAST:event_btnXacNhanDonActionPerformed

    private void chkSuDungDiemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkSuDungDiemActionPerformed

    }//GEN-LAST:event_chkSuDungDiemActionPerformed

    private void chkSuDungDiemStateChanged(javax.swing.event.ChangeEvent evt) {//GEN-FIRST:event_chkSuDungDiemStateChanged

    }//GEN-LAST:event_chkSuDungDiemStateChanged

    private void txtHoVaTenActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtHoVaTenActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtHoVaTenActionPerformed

    private void btnSuaThongTinActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSuaThongTinActionPerformed
        ThongTinKhDialog dialog = new ThongTinKhDialog(parentForm, true);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
        loadThongTin();

    }//GEN-LAST:event_btnSuaThongTinActionPerformed

    private void txtSoDienThoaiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSoDienThoaiActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtSoDienThoaiActionPerformed

    private void txtDiaChiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtDiaChiActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtDiaChiActionPerformed

    private void chkSuDungDiemItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_chkSuDungDiemItemStateChanged
        if (chkSuDungDiem.isSelected()) {
            DAO.UserDAO userDAO = new DAO.UserDAO();
            int currentPoints = userDAO.getUserPoints(Util.UserSession.currentUserId);

            // 1. Quy đổi điểm ra tiền mặt tạm tính
            tienGiamGia_Diem = currentPoints * 1000;

            // 2. Tính số tiền còn lại sau khi đã áp mã giảm giá voucher
            double soTienConLai = tongTienHang - this.tienGiamGia_Voucher;
            if (soTienConLai < 0) {
                soTienConLai = 0;
            }

            // 3. Khống chế: Tiền giảm từ điểm không được vượt quá số tiền còn lại phải trả
            if (tienGiamGia_Diem > soTienConLai) {
                tienGiamGia_Diem = soTienConLai;
            }
        } else {
            tienGiamGia_Diem = 0;
        }

        // 4. Gọi hàm cập nhật lại các ô Label hiển thị trên màn hình
        tinhToanLaiTongTien();
    }//GEN-LAST:event_chkSuDungDiemItemStateChanged

    /**
     * @param args the command line arguments
     */
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private Custom_Component.MyButton btnApDungVoucher;
    private Custom_Component.MyButton btnSuaThongTin;
    private Custom_Component.MyButton btnXacNhanDon;
    private Custom_Component.MyButton btnXoa;
    private javax.swing.ButtonGroup buttonGroup1;
    private javax.swing.JCheckBox chkSuDungDiem;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblDiemThuong;
    private javax.swing.JLabel lblGiamGia;
    private javax.swing.JLabel lblTienHang;
    private javax.swing.JLabel lblTongThanhToan;
    private javax.swing.JLabel lblTongTienHang;
    private javax.swing.JLabel lblTrangThaiVoucher;
    private javax.swing.JLabel lbltenGG;
    private javax.swing.JRadioButton rdoCOD;
    private javax.swing.JRadioButton rdoChuyenKhoan;
    private Custom_Component.RoundPanel roundPanel1;
    private Custom_Component.RoundPanel roundPanel2;
    private Custom_Component.RoundPanel roundPanel3;
    private javax.swing.JTable tblCart;
    private Custom_Component.MyTextField txtDiaChi;
    private Custom_Component.MyTextField txtHoVaTen;
    private Custom_Component.MyTextField txtMaGiamGia;
    private Custom_Component.MyTextField txtSoDienThoai;
    // End of variables declaration//GEN-END:variables
}
