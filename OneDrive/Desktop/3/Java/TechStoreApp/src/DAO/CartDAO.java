package DAO;

import Model.CartItemModel;
import Model.ProductModel;
import config.ConnectionUtils; // Thay bằng class kết nối DB thực tế của bạn
import java.sql.*;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class CartDAO {

    public int getCartIdAndActivate(int userId) {
        String selectSql = "SELECT CART_ID, STATUS FROM CART WHERE USER_ID = ? AND IS_DELETED = 0";
        String insertSql = "INSERT INTO CART (USER_ID, STATUS, UPDATED_AT) VALUES (?, 'ACTIVE', SYSDATE)";

        try (Connection conn = ConnectionUtils.getMyConnection()) {
            // TÌM GIỎ HÀNG CÓ SẴN
            try (PreparedStatement ps = conn.prepareStatement(selectSql)) {
                ps.setInt(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        int cartId = rs.getInt("CART_ID");
                        String status = rs.getString("STATUS");

                        // Nếu giỏ hàng đang bị bỏ quên (ABANDONED/REMINDED) -> Tự động kích hoạt lại 
                        if ("ABANDONED".equals(status) || "REMINDED".equals(status)) {
                            String updateSql = "UPDATE CART SET STATUS = 'ACTIVE', UPDATED_AT = SYSDATE WHERE CART_ID = ?";
                            try (PreparedStatement psUpdate = conn.prepareStatement(updateSql)) {
                                psUpdate.setInt(1, cartId);
                                psUpdate.executeUpdate();
                            }
                        }
                        return cartId;
                    }
                }
            }

            // TẠO MỚI TINH NẾU CHƯA CÓ 
            try (PreparedStatement psInsert = conn.prepareStatement(insertSql, new String[]{"CART_ID"})) {
                psInsert.setInt(1, userId);
                psInsert.executeUpdate();
                try (ResultSet rsKeys = psInsert.getGeneratedKeys()) {
                    if (rsKeys.next()) {
                        return rsKeys.getInt(1);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return -1;
    }

    public synchronized String addToCart(int userId, int productId, int quantity) {
        String sql = "{call sp_add_to_cart(?, ?, ?)}";
        int maxRetries = 3;
        int attempt = 0;

        while (attempt < maxRetries) {
            attempt++;
            Connection conn = null;
            CallableStatement cstmt = null;
            try {
                conn = ConnectionUtils.getMyConnection();
                if (conn == null) {
                    return "Lỗi: Không thể kết nối cơ sở dữ liệu";
                }
                conn.setAutoCommit(false);
                conn.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);

                cstmt = conn.prepareCall(sql);
                cstmt.setInt(1, userId);
                cstmt.setInt(2, productId);
                cstmt.setInt(3, quantity);

                cstmt.execute();
                conn.commit();
                return "SUCCESS";

            } catch (SQLException e) {
                if (conn != null) {
                    try {
                        conn.rollback();
                    } catch (SQLException ex) {
                        ex.printStackTrace();
                    }
                }
                e.printStackTrace();

                // ORA-08177: cannot serialize access for this transaction
                if (e.getErrorCode() == 8177) {
                    if (attempt < maxRetries) {
                        try {
                            Thread.sleep(100); // Đợi 100ms trước khi thử lại
                        } catch (InterruptedException ie) {
                            Thread.currentThread().interrupt();
                        }
                        continue; // Thực hiện thử lại vòng lặp
                    }
                    return "Lỗi: Xung đột giao dịch đồng thời (hệ thống bận), vui lòng thử lại!";
                }

                if (e.getErrorCode() == 20007) {
                    String msg = e.getMessage();
                    String remaining = "";
                    if (msg != null && msg.contains(":") && msg.endsWith(")")) {
                        try {
                            remaining = msg.substring(msg.lastIndexOf(":") + 1, msg.lastIndexOf(")")).trim();
                        } catch (Exception ex) {}
                    }
                    if (!remaining.isEmpty()) {
                        return "Sản phẩm này hiện tại trong kho không đủ số lượng! (Hiện còn: " + remaining + ")";
                    }
                    return "Sản phẩm này hiện tại trong kho không đủ số lượng!";
                }
                return "Lỗi: " + e.getMessage();
            } catch (Exception e) {
                e.printStackTrace();
                return "Lỗi: " + e.getMessage();
            } finally {
                if (cstmt != null) {
                    try {
                        cstmt.close();
                    } catch (SQLException ex) {
                        ex.printStackTrace();
                    }
                }
                if (conn != null) {
                    try {
                        conn.close();
                    } catch (SQLException ex) {
                        ex.printStackTrace();
                    }
                }
            }
        }
        return "Lỗi: Hệ thống bận, vui lòng thử lại sau!";
    }

    public int countItemsInCart(int userId) {
        String sql = "SELECT SUM(ci.QUANTITY) FROM CART_ITEM ci JOIN CART c ON ci.CART_ID = c.CART_ID WHERE c.USER_ID = ? AND c.IS_DELETED = 0";
        try (Connection conn = ConnectionUtils.getMyConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    public List<Model.CartItemModel> getCartItems(int userId) {
        List<Model.CartItemModel> list = new java.util.ArrayList<>();

        // SQL : Gọi thẳng Function tính giá, bỏ hết các lệnh JOIN bảng Promotion
        String sql = "SELECT ci.CART_ITEM_ID, ci.CART_ID, ci.PRODUCT_ID, ci.QUANTITY, "
                + "       p.NAME, p.IMAGE_NAME, p.STOCK_QUANTITY, "
                + "       fn_get_product_effective_price(p.PRODUCT_ID) AS GIA_AP_DUNG "
                + "FROM CART c "
                + "JOIN CART_ITEM ci ON ci.CART_ID = c.CART_ID "
                + "JOIN PRODUCT p ON ci.PRODUCT_ID = p.PRODUCT_ID "
                + "WHERE c.USER_ID = ? "
                + "AND c.IS_DELETED = 0 "
                + "AND p.IS_DELETED = 0";

        try (Connection conn = ConnectionUtils.getMyConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Model.CartItemModel item = new Model.CartItemModel();
                    item.setCartItemId(rs.getInt("CART_ITEM_ID"));
                    item.setProductId(rs.getInt("PRODUCT_ID"));
                    item.setQuantity(rs.getInt("QUANTITY"));

                    // Đổ thông tin sản phẩm vào Model con
                    Model.ProductModel prod = new Model.ProductModel();
                    prod.setProductId(rs.getInt("PRODUCT_ID"));
                    prod.setName(rs.getString("NAME"));
                    prod.setImage(rs.getString("IMAGE_NAME"));
                    prod.setStockQuantity(rs.getInt("STOCK_QUANTITY"));

                    // Lấy giá đã giảm trực tiếp từ Function
                    double donGiaApDung = rs.getDouble("GIA_AP_DUNG");
                    prod.setPrice(donGiaApDung);

                    item.setProduct(prod);

                    // Tính lại thành tiền
                    item.setTotal(item.getQuantity() * donGiaApDung);

                    list.add(item);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean deleteCartItem(int userId, int productId) {
        // Câu lệnh SQL tìm đúng giỏ hàng của User và xóa sản phẩm tương ứng
        String sql = "DELETE FROM CART_ITEM WHERE PRODUCT_ID = ? AND CART_ID = "
                + "(SELECT CART_ID FROM CART WHERE USER_ID = ? AND IS_DELETED = 0)";

        try (Connection conn = ConnectionUtils.getMyConnection(); // Dùng class kết nối DB của bạn
                 PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, productId);
            ps.setInt(2, userId);

            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0; // Trả về true nếu xóa thành công ít nhất 1 dòng

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean clearCart(int userId) {
        // Câu lệnh SQL dọn sạch toàn bộ sản phẩm nằm trong giỏ hàng đang kích hoạt của User
        String sql = "DELETE FROM CART_ITEM WHERE CART_ID = "
                + "(SELECT CART_ID FROM CART WHERE USER_ID = ? AND IS_DELETED = 0)";

        try (Connection conn = ConnectionUtils.getMyConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);

            int rowsAffected = ps.executeUpdate();
            // Trả về true nếu giỏ hàng có đồ và đã được dọn sạch (hoặc true nếu không có lỗi hệ thống)
            return rowsAffected >= 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateCartStatus(int cartId, String newStatus) {
        // Cập nhật trạng thái và làm mới thời gian tương tác bằng SYSDATE
        String sql = "UPDATE CART SET STATUS = ?, UPDATED_AT = SYSDATE WHERE CART_ID = ?";

        try (Connection conn = ConnectionUtils.getMyConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, newStatus.toUpperCase().trim());
            ps.setInt(2, cartId);

            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;

        } catch (Exception e) {
            System.out.println(">>> LỖI UPDATE STATUS GIỎ HÀNG: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    //quét webcam
    public boolean themSanPhamVaoGioHangBangBarcode(String barcode, int userId) {
        String sqlFindId = "SELECT PRODUCT_ID FROM PRODUCT WHERE BARCODE = ? AND IS_DELETED = 0";
        String sqlProcedure = "{call sp_add_to_cart(?, ?, ?)}";

        try (Connection conn = config.ConnectionUtils.getMyConnection()) {
            int productId = -1;

            //  Đổi từ Barcode quét được sang PRODUCT_ID dưới DB
            try (PreparedStatement ps = conn.prepareStatement(sqlFindId)) {
                ps.setString(1, barcode);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        productId = rs.getInt("PRODUCT_ID");
                    }
                }
            }

            // Nếu không tìm thấy mã vạch này trong bảng PRODUCT thì dừng luôn
            if (productId == -1) {
                return false;
            }

            // Gọi Procedure  truyền tham số và để Database tự xử lý
            try (CallableStatement cstmt = conn.prepareCall(sqlProcedure)) {
                cstmt.setInt(1, userId);       // p_user_id
                cstmt.setInt(2, productId);    // p_product_id
                cstmt.setInt(3, 1);            // p_quantity (mỗi lần quét camera tính là thêm 1 món)

                cstmt.execute();
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Model.ProductModel> getListProductInCart(int userId) {
        List<Model.ProductModel> list = new java.util.ArrayList<>();
        // Fix JAVA-009: Dùng fn_get_product_effective_price để lấy giá đã giảm đúng với thực tế
        String sql = "SELECT p.PRODUCT_ID, p.NAME, b.NAME AS BRAND_NAME, ci.QUANTITY, "
                + "fn_get_product_effective_price(p.PRODUCT_ID) AS GIA_HIEN_TAI, ci.TOTAL "
                + "FROM CART c "
                + "JOIN CART_ITEM ci ON c.CART_ID = ci.CART_ID "
                + "JOIN PRODUCT p ON ci.PRODUCT_ID = p.PRODUCT_ID "
                + "LEFT JOIN BRAND b ON p.BRAND_ID = b.BRAND_ID "
                + "WHERE c.USER_ID = ? AND c.STATUS = 'ACTIVE' AND c.IS_DELETED = 0";

        try (Connection conn = ConnectionUtils.getMyConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Model.ProductModel prod = new Model.ProductModel();
                    prod.setProductId(rs.getInt("PRODUCT_ID"));
                    prod.setName(rs.getString("NAME"));
                    prod.setPrice(rs.getDouble("GIA_HIEN_TAI")); // Fix JAVA-009: giá đã áp KM
                    prod.setSoldQuantity(rs.getInt("QUANTITY"));
                    prod.setDiscountAmount(rs.getDouble("TOTAL"));

                    Model.BrandModel brand = new Model.BrandModel();
                    brand.setName(rs.getString("BRAND_NAME"));
                    prod.setBrand(brand);

                    list.add(prod);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Fix JAVA-011: Thêm tham số userId để chỉ xóa sản phẩm trong đúng giỏ hàng của user đó,
     * không xóa nhầm giỏ hàng của user khác.
     */
    public boolean deleteCartItemByProduct(int userId, int productId) {
        String sql = "DELETE FROM CART_ITEM WHERE PRODUCT_ID = ? "
                + "AND CART_ID = (SELECT CART_ID FROM CART WHERE USER_ID = ? AND IS_DELETED = 0 AND ROWNUM = 1)";
        try (Connection con = ConnectionUtils.getMyConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, productId);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Fix JAVA-010: Thêm tham số userId để chỉ cập nhật số lượng trong đúng giỏ hàng của user đó.
     * Sử dụng fn_get_product_effective_price để tính TOTAL theo giá đã giảm.
     */
    public boolean updateCartItemQuantity(int userId, int productId, int thayDoiSoLuong) {
        String sql = "UPDATE CART_ITEM c "
                + "SET c.QUANTITY = c.QUANTITY + ?, "
                + "    c.TOTAL = (c.QUANTITY + ?) * fn_get_product_effective_price(c.PRODUCT_ID) "
                + "WHERE c.PRODUCT_ID = ? "
                + "AND c.CART_ID = (SELECT CART_ID FROM CART WHERE USER_ID = ? AND IS_DELETED = 0 AND ROWNUM = 1)";

        try (Connection con = ConnectionUtils.getMyConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, thayDoiSoLuong);
            ps.setInt(2, thayDoiSoLuong);
            ps.setInt(3, productId);
            ps.setInt(4, userId);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Lấy danh sách các sản phẩm trong giỏ hàng đã bị hết/hủy khuyến mãi và tăng giá so với lúc thêm vào giỏ
     */
    public List<Object[]> getExpiredPromotionItems(int userId) {
        List<Object[]> expiredList = new ArrayList<>();
        String sql = "SELECT p.PRODUCT_ID, p.NAME, p.PRICE AS GIA_GOC, ci.TOTAL, ci.QUANTITY, "
                + "       fn_get_product_effective_price(p.PRODUCT_ID) AS GIA_HIEN_TAI "
                + "FROM CART c "
                + "JOIN CART_ITEM ci ON c.CART_ID = ci.CART_ID "
                + "JOIN PRODUCT p ON ci.PRODUCT_ID = p.PRODUCT_ID "
                + "WHERE c.USER_ID = ? "
                + "  AND c.STATUS = 'ACTIVE' "
                + "  AND c.IS_DELETED = 0 "
                + "  AND p.IS_DELETED = 0";

        try (Connection conn = ConnectionUtils.getMyConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int qty = rs.getInt("QUANTITY");
                    double total = rs.getDouble("TOTAL");
                    double giaGoc = rs.getDouble("GIA_GOC");
                    double giaHienTai = rs.getDouble("GIA_HIEN_TAI");
                    
                    double giaLucThem = qty > 0 ? (total / qty) : giaGoc;

                    // Nếu lúc thêm có khuyến mãi (giá lúc thêm nhỏ hơn giá gốc)
                    // và hiện tại giá đã tăng lên (do hết khuyến mãi/admin tắt khuyến mãi)
                    if (giaLucThem < giaGoc && giaHienTai > giaLucThem) {
                        expiredList.add(new Object[]{
                            rs.getInt("PRODUCT_ID"),
                            rs.getString("NAME"),
                            giaLucThem,
                            giaHienTai,
                            giaGoc
                        });
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return expiredList;
    }

    /**
     * Cập nhật lại giá tiền trong giỏ hàng (cột TOTAL) theo giá thực tế hiện tại
     */
    public boolean updateCartPricesToCurrent(int userId) {
        String sql = "UPDATE CART_ITEM ci "
                + "SET ci.TOTAL = ci.QUANTITY * fn_get_product_effective_price(ci.PRODUCT_ID) "
                + "WHERE ci.CART_ID = (SELECT CART_ID FROM CART WHERE USER_ID = ? AND IS_DELETED = 0 AND STATUS = 'ACTIVE')";

        try (Connection conn = ConnectionUtils.getMyConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            return ps.executeUpdate() >= 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}

