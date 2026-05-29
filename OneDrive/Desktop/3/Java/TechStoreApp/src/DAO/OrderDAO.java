package DAO;

import config.ConnectionUtils;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Types;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {

    public synchronized double[] placeOrderTransaction(int userId, String receiverName, String receiverPhone,
            String address, String paymentMethod, String couponCode, int useLoyaltyFlag) {

        double[] result = new double[]{-1, 0}; // result[0] = orderId, result[1] = tongTien
        String sql = "{call sp_place_order(?, ?, ?, ?, ?, ?, ?, ?, ?)}";
        int maxRetries = 3;
        int attempt = 0;

        while (attempt < maxRetries) {
            attempt++;
            Connection conn = null;
            CallableStatement cstmt = null;
            try {
                conn = ConnectionUtils.getMyConnection();
                if (conn == null) {
                    return result;
                }
                conn.setAutoCommit(false);
                conn.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);

                cstmt = conn.prepareCall(sql);
                cstmt.setInt(1, userId);
                cstmt.setString(2, receiverName);
                cstmt.setString(3, receiverPhone);
                cstmt.setString(4, address);
                cstmt.setString(5, paymentMethod); // "COD" hoặc "QRCODE"

                if (couponCode == null || couponCode.trim().isEmpty()) {
                    cstmt.setNull(6, java.sql.Types.VARCHAR);
                } else {
                    cstmt.setString(6, couponCode);
                }

                cstmt.setInt(7, useLoyaltyFlag);
                cstmt.registerOutParameter(8, java.sql.Types.NUMERIC); // p_out_order_id
                cstmt.registerOutParameter(9, java.sql.Types.NUMERIC); // p_out_total

                cstmt.execute();
                result[0] = cstmt.getInt(8);
                result[1] = cstmt.getDouble(9);

                conn.commit();
                return result;

            } catch (SQLException e) {
                if (conn != null) {
                    try {
                        conn.rollback();
                    } catch (SQLException ex) {
                        ex.printStackTrace();
                    }
                }
                System.err.println("Lỗi SQL tại placeOrderTransaction (Lần thử " + attempt + "): " + e.getMessage());
                e.printStackTrace();

                // ORA-08177: cannot serialize access for this transaction
                if (e.getErrorCode() == 8177) {
                    if (attempt < maxRetries) {
                        try {
                            Thread.sleep(150); // Đợi 150ms trước khi thử lại
                        } catch (InterruptedException ie) {
                            Thread.currentThread().interrupt();
                        }
                        continue; // Thử lại
                    }
                }
                break; // Gặp lỗi khác hoặc đã hết lượt thử
            } catch (Exception e) {
                System.err.println("Lỗi không mong muốn tại placeOrderTransaction: " + e.getMessage());
                e.printStackTrace();
                break;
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
        return result;
    }

    public synchronized boolean updateOrderStatus(int orderId, String status) {
        String sql = "UPDATE ORDERS SET STATUS = ? WHERE ORDER_ID = ?";

        try (Connection conn = ConnectionUtils.getMyConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setInt(2, orderId);
            return pstmt.executeUpdate() > 0;

        } catch (Exception e) {
            System.err.println("Lỗi khi cập nhật trạng thái đơn hàng tại updateOrderStatus:");
            e.printStackTrace();
            return false;
        }
    }

    public boolean updatePaymentToPaid(int orderId) {
        String sql = "UPDATE PAYMENT SET PAYMENT_STATUS = 'PAID', PAID_AT = SYSDATE, UPDATED_AT = SYSDATE WHERE ORDER_ID = ?";
        try (Connection conn = ConnectionUtils.getMyConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Model.OrderCardModel> getOrderCardsByUserId(int userId, String statusFilter) {
        List<Model.OrderCardModel> list = new ArrayList<>();
        String sql = "SELECT o.ORDER_ID, o.CREATED_AT, o.STATUS, o.TOTAL, p.IMAGE_NAME, " // Đã sửa
                + "        (SELECT COUNT(*) FROM ORDER_DETAIL od2 WHERE od2.ORDER_ID = o.ORDER_ID) - 1 AS EXTRA_COUNT, "
                + "        od.PRICE, od.QUANTITY, p.NAME AS PRODUCT_NAME "
                + "FROM ORDERS o "
                + "JOIN ORDER_DETAIL od ON o.ORDER_ID = od.ORDER_ID "
                + "JOIN PRODUCT p ON od.PRODUCT_ID = p.PRODUCT_ID "
                + "WHERE o.USER_ID = ? "
                + "  AND od.ROWID = (SELECT MIN(od3.ROWID) FROM ORDER_DETAIL od3 WHERE od3.ORDER_ID = o.ORDER_ID) ";

        if (statusFilter != null && !statusFilter.equals("ALL")) {
            sql += " AND o.STATUS = '" + statusFilter + "' ";
        }

        sql += " ORDER BY o.CREATED_AT DESC";

        try (Connection conn = ConnectionUtils.getMyConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Model.OrderCardModel model = new Model.OrderCardModel();
                    model.setOrderId(rs.getInt("ORDER_ID"));
                    model.setCreatedAt(rs.getTimestamp("CREATED_AT"));
                    model.setStatus(rs.getString("STATUS"));
                    model.setTotalAmount(rs.getDouble("TOTAL"));
                    model.setExtraItemsCount(rs.getInt("EXTRA_COUNT"));
                    model.setPrice(rs.getDouble("PRICE"));
                    model.setQuantity(rs.getInt("QUANTITY"));
                    model.setFirstProductName(rs.getString("PRODUCT_NAME"));

                    // SỬA TẠI ĐÂY: Đổi "IMAGE" thành "IMAGE_NAME" cho đúng nhãn SELECT phía trên
                    model.setProductImage(rs.getString("IMAGE_NAME")); // Đã sửa

                    list.add(model);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public int getFirstProductIdByOrderId(int orderId) {
        String sql = "SELECT PRODUCT_ID FROM ORDER_DETAIL WHERE ORDER_ID = ? AND ROWNUM = 1";
        try (Connection conn = ConnectionUtils.getMyConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("PRODUCT_ID");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return -1; // Trả về -1 nếu không tìm thấy hoặc lỗi
    }

    // Hàm lấy thông tin chung của đơn hàng
    public Model.OrderModel getOrderById(int orderId) {
        String sql = "SELECT ORDER_ID, USER_ID, SUBTOTAL, TOTAL, "
                + "       RECEIVER_NAME, RECEIVER_PHONE, SHIPPING_ADDRESS "
                + "FROM ORDERS WHERE ORDER_ID = ? AND IS_DELETED = 0";
        try (Connection conn = ConnectionUtils.getMyConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Model.OrderModel order = new Model.OrderModel();
                    order.setOrderId(rs.getInt("ORDER_ID"));
                    order.setUserId(rs.getInt("USER_ID"));
                    order.setSubTotal(rs.getDouble("SUBTOTAL"));
                    order.setTotal(rs.getDouble("TOTAL"));

                    // Sử dụng chính xác các Setter trong file Model bạn vừa gửi
                    order.setReceiverName(rs.getString("RECEIVER_NAME"));
                    order.setReceiverPhone(rs.getString("RECEIVER_PHONE"));
                    order.setShippingAddress(rs.getString("SHIPPING_ADDRESS"));
                    return order;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

// Hàm lấy danh sách sản phẩm đổ vào bảng JTable
    public List<Model.OrderDetailModel> getOrderDetails(int orderId) { // Dùng kiểu độc lập
        List<Model.OrderDetailModel> list = new ArrayList<>();
        String sql = "SELECT od.PRODUCT_ID, p.NAME AS PRODUCT_NAME, od.PRICE, od.QUANTITY "
                + "FROM ORDER_DETAIL od "
                + "JOIN PRODUCT p ON od.PRODUCT_ID = p.PRODUCT_ID "
                + "WHERE od.ORDER_ID = ?";
        try (Connection conn = ConnectionUtils.getMyConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Model.OrderDetailModel detail = new Model.OrderDetailModel(); // Sửa ở đây
                    detail.setProductId(rs.getInt("PRODUCT_ID"));
                    detail.setProductName(rs.getString("PRODUCT_NAME"));
                    detail.setPrice(rs.getDouble("PRICE"));
                    detail.setQuantity(rs.getInt("QUANTITY"));
                    list.add(detail);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    //review
    public boolean insertReview(Model.ReviewModel review) {
        String sql = "INSERT INTO REVIEW (USER_ID, PRODUCT_ID, ORDER_ID, RATING, CONTENT, CREATED_AT, UPDATED_AT) "
                + "VALUES (?, ?, ?, ?, ?, SYSDATE, SYSDATE)";

        try (Connection conn = ConnectionUtils.getMyConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, review.getUserId());
            ps.setInt(2, review.getProductId());
            ps.setInt(3, review.getOrderId());
            ps.setInt(4, review.getRating());
            ps.setString(5, review.getComment());

            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    //kiểm tra tồn tại đánh giá
    public boolean checkReviewExists(int userId, int productId, int orderId) {
        String sql = "SELECT COUNT(*) FROM REVIEW WHERE USER_ID = ? AND PRODUCT_ID = ? AND ORDER_ID = ? AND IS_DELETED = 0";
        try (Connection conn = ConnectionUtils.getMyConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, productId);
            ps.setInt(3, orderId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    //Hàm cập nhật lại đánh giá cũ (Thay đổi số sao và nội dung bình luận)
    public boolean updateReview(Model.ReviewModel review) {
        String sql = "UPDATE REVIEW SET RATING = ?, CONTENT = ?, UPDATED_AT = SYSDATE "
                + "WHERE USER_ID = ? AND PRODUCT_ID = ? AND ORDER_ID = ? AND IS_DELETED = 0";
        try (Connection conn = ConnectionUtils.getMyConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, review.getRating());
            ps.setString(2, review.getComment());
            ps.setInt(3, review.getUserId());
            ps.setInt(4, review.getProductId());
            ps.setInt(5, review.getOrderId());

            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            System.out.println(">>> LỖI KHI CẬP NHẬT ĐÁNH GIÁ:");
            e.printStackTrace();
            return false;
        }
    }

    //point
    public String getUserLoyaltyTier(int userId) {
        // Cấu trúc gọi Function trong Oracle: { ? = call TÊN_FUNCTION(?) }
        String sql = "{ ? = call fn_get_user_loyalty_tier(?) }";

        try (Connection conn = ConnectionUtils.getMyConnection(); java.sql.CallableStatement cs = conn.prepareCall(sql)) {

            // 1. Đăng ký tham số đầu ra (Tham số số 1 chính là dấu hỏi chấm đầu tiên - kết quả của Function)
            // Vì Function trả về chuỗi thông báo nên ta chọn kiểu VARCHAR
            cs.registerOutParameter(1, java.sql.Types.VARCHAR);

            // 2. Truyền tham số đầu vào (Tham số số 2 chính là USER_ID cần kiểm tra)
            cs.setInt(2, userId);

            // 3. Thực thi gọi xuống Database
            cs.execute();

            // 4. Bốc chuỗi kết quả trả về
            return cs.getString(1);

        } catch (Exception e) {
            System.out.println(">>> LỖI KHI GỌI FUNCTION HẠNG THÀNH VIÊN:");
            e.printStackTrace();
            // Trả về chuỗi mặc định đúng cấu trúc 4 phần để Java không bị lỗi sập app khi cắt chuỗi
            return "ĐỒNG | 0 | 1000 | Chưa có thông tin tiến trình";
        }
    }

    public int getUserTotalPoints(int userId) {
        String sql = "SELECT TOTAL_POINTS FROM LOYALTY_POINT WHERE USER_ID = ?";

        try (Connection conn = ConnectionUtils.getMyConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            // Truyền tham số USER_ID vào dấu hỏi chấm
            ps.setInt(1, userId);

            try (java.sql.ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    // Nếu tìm thấy khách hàng này, trả về số điểm của họ
                    return rs.getInt("TOTAL_POINTS");
                }
            }
        } catch (Exception e) {
            System.out.println(">>> LỖI KHI LẤY TỔNG ĐIỂM TÍCH LŨY:");
            e.printStackTrace();
        }

        // Nếu chưa có điểm (hoặc bị lỗi kết nối), mặc định trả về 0 điểm
        return 0;
    }
}
