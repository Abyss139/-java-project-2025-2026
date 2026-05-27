package DAO;

import config.ConnectionOracle;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class DonHangDAO {

    public List<Object[]> selectAll() {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT o.ORDER_ID, u.FULL_NAME, o.CREATED_AT, o.TOTAL, o.STATUS, "
                + "NVL(p.PAYMENT_STATUS, 'PENDING'), NVL(p.PAYMENT_METHOD, '-') "
                + "FROM ORDERS o "
                + "JOIN APP_USER u ON o.USER_ID = u.USER_ID "
                + "LEFT JOIN PAYMENT p ON o.ORDER_ID = p.ORDER_ID "
                + "WHERE o.IS_DELETED = 0 ORDER BY o.CREATED_AT DESC";

        try (Connection conn = ConnectionOracle.getOracleConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                // Áp dụng ép format trực tiếp tại đây
                String tongTienStr = String.format("%,.0f VNĐ", rs.getDouble(4));
                
                list.add(new Object[]{
                    "ORD" + rs.getString(1),
                    rs.getString(2),
                    rs.getDate(3),
                    tongTienStr, // Cột Tổng tiền đã gắn VNĐ
                    rs.getString(5), 
                    rs.getString(6), // PAYMENT_STATUS
                    rs.getString(7)  // PAYMENT_METHOD
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Object[]> selectByCondition(String keyword, String status, String payment) {
        List<Object[]> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT o.ORDER_ID, u.FULL_NAME, o.CREATED_AT, o.TOTAL, o.STATUS, "
                + "NVL(p.PAYMENT_STATUS, 'PENDING'), NVL(p.PAYMENT_METHOD, '-') "
                + "FROM ORDERS o "
                + "JOIN APP_USER u ON o.USER_ID = u.USER_ID "
                + "LEFT JOIN PAYMENT p ON o.ORDER_ID = p.ORDER_ID "
                + "WHERE o.IS_DELETED = 0 ");

        if (keyword != null && !keyword.isEmpty()) {
            sql.append("AND (LOWER(u.FULL_NAME) LIKE LOWER(?) OR TO_CHAR(o.ORDER_ID) LIKE ?) ");
        }
        if (!status.equals("All")) {
            sql.append("AND o.STATUS = ? ");
        }
        if (!payment.equals("All")) {
            if ("PAID_OR_SUCCESS".equals(payment)) {
                sql.append("AND NVL(p.PAYMENT_STATUS, 'PENDING') IN ('PAID', 'SUCCESS') ");
            } else {
                sql.append("AND NVL(p.PAYMENT_STATUS, 'PENDING') = ? ");
            }
        }

        sql.append("ORDER BY o.CREATED_AT DESC");

        try (Connection conn = ConnectionOracle.getOracleConnection(); 
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            
            int idx = 1;
            if (keyword != null && !keyword.isEmpty()) {
                ps.setString(idx++, "%" + keyword + "%");
                ps.setString(idx++, "%" + keyword + "%");
            }
            if (!status.equals("All")) {
                ps.setString(idx++, status);
            }
            if (!payment.equals("All") && !"PAID_OR_SUCCESS".equals(payment)) {
                ps.setString(idx++, payment);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String tongTienStr = String.format("%,.0f VNĐ", rs.getDouble(4));
                    
                    list.add(new Object[]{
                        "ORD" + rs.getString(1),
                        rs.getString(2),
                        rs.getDate(3),
                        tongTienStr,
                        rs.getString(5),
                        rs.getString(6), // PAYMENT_STATUS
                        rs.getString(7)  // PAYMENT_METHOD
                    });
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean updateStatus(int orderId, String newStatus) {
        Connection conn = null;
        try {
            conn = ConnectionOracle.getOracleConnection();
            conn.setAutoCommit(false);

            String sqlOrder = "UPDATE ORDERS SET STATUS = ? WHERE ORDER_ID = ?";
            try (PreparedStatement ps1 = conn.prepareStatement(sqlOrder)) {
                ps1.setString(1, newStatus);
                ps1.setInt(2, orderId);
                ps1.executeUpdate();
            }

            if ("CANCELLED".equals(newStatus)) {
                String sqlRefund = "UPDATE PAYMENT SET PAYMENT_STATUS = 'REFUNDED' WHERE ORDER_ID = ? AND PAYMENT_STATUS = 'SUCCESS'";
                try (PreparedStatement ps2 = conn.prepareStatement(sqlRefund)) {
                    ps2.setInt(1, orderId);
                    ps2.executeUpdate();
                }

                String sqlFail = "UPDATE PAYMENT SET PAYMENT_STATUS = 'FAILED' WHERE ORDER_ID = ? AND PAYMENT_STATUS = 'PENDING'";
                try (PreparedStatement ps3 = conn.prepareStatement(sqlFail)) {
                    ps3.setInt(1, orderId);
                    ps3.executeUpdate();
                }
            }

            conn.commit();
            return true;

        } catch (Exception e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        }
    }

    // Lấy thông tin khách hàng và tổng tiền của 1 đơn hàng cụ thể
    public Object[] getOrderInfoForDialog(int orderId) {
        Object[] info = null;
        String sql = "SELECT o.RECEIVER_NAME, u.EMAIL, o.RECEIVER_PHONE, o.SHIPPING_ADDRESS, o.TOTAL, p.PAYMENT_METHOD " +
                     "FROM ORDERS o JOIN APP_USER u ON o.USER_ID = u.USER_ID " +
                     "LEFT JOIN PAYMENT p ON o.ORDER_ID = p.ORDER_ID " +
                     "WHERE o.ORDER_ID = ?";
                      
        try (Connection conn = ConnectionOracle.getOracleConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                info = new Object[]{
                    rs.getString(1), // RECEIVER_NAME
                    rs.getString(2), // EMAIL
                    rs.getString(3), // RECEIVER_PHONE
                    rs.getString(4), // SHIPPING_ADDRESS
                    String.format("%,.0f VNĐ", rs.getDouble(5)), // TOTAL đã format
                    rs.getString(6)  // PAYMENT_METHOD
                };
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return info;
    }

    // Lấy danh sách các sản phẩm thuộc về đơn hàng đó
    public List<Object[]> getOrderDetailProducts(int orderId) {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT p.NAME, od.PRICE, od.QUANTITY, od.LINE_TOTAL " +
                     "FROM ORDER_DETAIL od JOIN PRODUCT p ON od.PRODUCT_ID = p.PRODUCT_ID " +
                     "WHERE od.ORDER_ID = ?";
                     
        try (Connection conn = ConnectionOracle.getOracleConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Object[]{
                    rs.getString(1), // Tên sản phẩm
                    String.format("%,.0f", rs.getDouble(2)), // Đơn giá
                    rs.getInt(3),    // Số lượng
                    String.format("%,.0f", rs.getDouble(4))  // Thành tiền
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // Lấy danh sách đơn hàng theo USER_ID (lịch sử mua hàng của 1 khách hàng)
    public List<Object[]> getOrdersByUserId(int userId) {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT o.ORDER_ID, o.CREATED_AT, o.TOTAL, o.STATUS, "
                + "NVL(p.PAYMENT_STATUS, 'PENDING'), NVL(p.PAYMENT_METHOD, '-'), o.SHIPPING_ADDRESS "
                + "FROM ORDERS o "
                + "LEFT JOIN PAYMENT p ON o.ORDER_ID = p.ORDER_ID "
                + "WHERE o.USER_ID = ? AND o.IS_DELETED = 0 "
                + "ORDER BY o.CREATED_AT DESC";

        try (Connection conn = ConnectionOracle.getOracleConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String tongTienStr = String.format("%,.0f VNĐ", rs.getDouble(3));
                    list.add(new Object[]{
                        "ORD" + rs.getString(1),      // Mã đơn hàng
                        rs.getTimestamp(2),            // Ngày đặt
                        tongTienStr,                   // Tổng tiền
                        rs.getString(4),               // Trạng thái đơn hàng
                        rs.getString(5),               // Trạng thái thanh toán
                        rs.getString(6),               // Phương thức thanh toán
                        rs.getString(7),               // Địa chỉ giao hàng
                        rs.getInt(1)                   // ORDER_ID (số nguyên, để mở chi tiết)
                    });
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Object[]> getDetailedOrdersForExport(String keyword, String status, String payment) {
        List<Object[]> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT o.ORDER_ID, u.FULL_NAME, o.RECEIVER_NAME, o.RECEIVER_PHONE, o.SHIPPING_ADDRESS, "
                + "o.CREATED_AT, o.TOTAL, o.STATUS, NVL(p.PAYMENT_STATUS, 'PENDING'), NVL(p.PAYMENT_METHOD, '-'), "
                + "pr.NAME, od.PRICE, od.QUANTITY, od.LINE_TOTAL "
                + "FROM ORDERS o "
                + "JOIN APP_USER u ON o.USER_ID = u.USER_ID "
                + "LEFT JOIN PAYMENT p ON o.ORDER_ID = p.ORDER_ID "
                + "LEFT JOIN ORDER_DETAIL od ON o.ORDER_ID = od.ORDER_ID "
                + "LEFT JOIN PRODUCT pr ON od.PRODUCT_ID = pr.PRODUCT_ID "
                + "WHERE o.IS_DELETED = 0 ");

        if (keyword != null && !keyword.isEmpty()) {
            sql.append("AND (LOWER(u.FULL_NAME) LIKE LOWER(?) OR TO_CHAR(o.ORDER_ID) LIKE ?) ");
        }
        if (!status.equals("All")) {
            sql.append("AND o.STATUS = ? ");
        }
        if (!payment.equals("All")) {
            if ("PAID_OR_SUCCESS".equals(payment)) {
                sql.append("AND NVL(p.PAYMENT_STATUS, 'PENDING') IN ('PAID', 'SUCCESS') ");
            } else {
                sql.append("AND NVL(p.PAYMENT_STATUS, 'PENDING') = ? ");
            }
        }

        sql.append("ORDER BY o.CREATED_AT DESC, o.ORDER_ID DESC");

        try (Connection conn = ConnectionOracle.getOracleConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            int idx = 1;
            if (keyword != null && !keyword.isEmpty()) {
                ps.setString(idx++, "%" + keyword + "%");
                ps.setString(idx++, "%" + keyword + "%");
            }
            if (!status.equals("All")) {
                ps.setString(idx++, status);
            }
            if (!payment.equals("All") && !"PAID_OR_SUCCESS".equals(payment)) {
                ps.setString(idx++, payment);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{
                        "ORD" + rs.getString(1),    // Mã đơn hàng (ORD123)
                        rs.getString(2),            // Khách hàng
                        rs.getString(3),            // Người nhận
                        rs.getString(4),            // Số điện thoại
                        rs.getString(5),            // Địa chỉ giao hàng
                        rs.getTimestamp(6),         // Ngày đặt
                        rs.getDouble(7),            // Tổng tiền đơn hàng
                        rs.getString(8),            // Trạng thái đơn hàng
                        rs.getString(9),            // Trạng thái thanh toán
                        rs.getString(10),           // Phương thức thanh toán
                        rs.getString(11),           // Tên sản phẩm
                        rs.getDouble(12),           // Đơn giá
                        rs.getInt(13),              // Số lượng
                        rs.getDouble(14)            // Thành tiền
                    });
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}