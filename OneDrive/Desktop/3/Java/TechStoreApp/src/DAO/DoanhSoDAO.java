package DAO;

import config.ConnectionOracle;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * DAO cho tab Thống kê Doanh Số
 */
public class DoanhSoDAO {

    /**
     * Tổng doanh thu gộp (chưa trừ giảm giá, chỉ tính đơn DELIVERED)
     */
    public double getGrossSales(java.sql.Date from, java.sql.Date to, String paymentMethod) {
        double total = 0;
        StringBuilder sql = new StringBuilder(
            "SELECT NVL(SUM(o.SUBTOTAL), 0) FROM ORDERS o " +
            "LEFT JOIN PAYMENT p ON o.ORDER_ID = p.ORDER_ID " +
            "WHERE o.IS_DELETED = 0 AND o.STATUS = 'DELIVERED' " +
            "AND TRUNC(o.CREATED_AT) BETWEEN ? AND ? ");
        if (paymentMethod != null && !paymentMethod.equals("All")) {
            sql.append("AND p.PAYMENT_METHOD = ? ");
        }
        try (Connection conn = ConnectionOracle.getOracleConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            ps.setDate(1, from);
            ps.setDate(2, to);
            if (paymentMethod != null && !paymentMethod.equals("All")) {
                ps.setString(3, paymentMethod);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) total = rs.getDouble(1);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return total;
    }

    /**
     * Doanh thu thuần = TOTAL (đã trừ giảm giá + phí ship)
     */
    public double getNetSales(java.sql.Date from, java.sql.Date to, String paymentMethod) {
        double total = 0;
        StringBuilder sql = new StringBuilder(
            "SELECT NVL(SUM(o.TOTAL), 0) FROM ORDERS o " +
            "LEFT JOIN PAYMENT p ON o.ORDER_ID = p.ORDER_ID " +
            "WHERE o.IS_DELETED = 0 AND o.STATUS = 'DELIVERED' " +
            "AND TRUNC(o.CREATED_AT) BETWEEN ? AND ? ");
        if (paymentMethod != null && !paymentMethod.equals("All")) {
            sql.append("AND p.PAYMENT_METHOD = ? ");
        }
        try (Connection conn = ConnectionOracle.getOracleConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            ps.setDate(1, from);
            ps.setDate(2, to);
            if (paymentMethod != null && !paymentMethod.equals("All")) {
                ps.setString(3, paymentMethod);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) total = rs.getDouble(1);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return total;
    }

    /**
     * Giá trị trung bình đơn hàng (AOV = Average Order Value)
     */
    public double getAOV(java.sql.Date from, java.sql.Date to) {
        double aov = 0;
        String sql = "SELECT NVL(AVG(TOTAL), 0) FROM ORDERS " +
                     "WHERE IS_DELETED = 0 AND STATUS = 'DELIVERED' " +
                     "AND TRUNC(CREATED_AT) BETWEEN ? AND ?";
        try (Connection conn = ConnectionOracle.getOracleConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, from);
            ps.setDate(2, to);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) aov = rs.getDouble(1);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return aov;
    }

    /**
     * Giá trị đơn hàng đã hủy
     */
    public double getCancelledValue(java.sql.Date from, java.sql.Date to) {
        double total = 0;
        String sql = "SELECT NVL(SUM(TOTAL), 0) FROM ORDERS " +
                     "WHERE IS_DELETED = 0 AND STATUS = 'CANCELLED' " +
                     "AND TRUNC(CREATED_AT) BETWEEN ? AND ?";
        try (Connection conn = ConnectionOracle.getOracleConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, from);
            ps.setDate(2, to);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) total = rs.getDouble(1);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return total;
    }

    /**
     * Doanh thu theo ngày (cho biểu đồ đường)
     */
    public Map<String, Double> getDailyRevenue(java.sql.Date from, java.sql.Date to) {
        Map<String, Double> result = new LinkedHashMap<>();
        // Khởi tạo tất cả các ngày trong khoảng với 0.0
        java.time.LocalDate start = from.toLocalDate();
        java.time.LocalDate end = to.toLocalDate();
        java.time.format.DateTimeFormatter dtf = java.time.format.DateTimeFormatter.ofPattern("dd/MM");
        java.time.LocalDate cur = start;
        while (!cur.isAfter(end)) {
            result.put(cur.format(dtf), 0.0);
            cur = cur.plusDays(1);
        }

        String sql = "SELECT TRUNC(CREATED_AT) AS D, NVL(SUM(TOTAL), 0) AS T " +
                     "FROM ORDERS WHERE IS_DELETED = 0 AND STATUS = 'DELIVERED' " +
                     "AND TRUNC(CREATED_AT) BETWEEN ? AND ? " +
                     "GROUP BY TRUNC(CREATED_AT) ORDER BY TRUNC(CREATED_AT) ASC";
        try (Connection conn = ConnectionOracle.getOracleConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, from);
            ps.setDate(2, to);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    java.sql.Date d = rs.getDate("D");
                    if (d != null) {
                        String key = d.toLocalDate().format(dtf);
                        if (result.containsKey(key)) {
                            result.put(key, rs.getDouble("T"));
                        }
                    }
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return result;
    }

    /**
     * Doanh thu theo danh mục sản phẩm (cho biểu đồ donut)
     */
    public Map<String, Double> getCategoryRevenue(java.sql.Date from, java.sql.Date to) {
        Map<String, Double> result = new LinkedHashMap<>();
        String sql = "SELECT c.NAME AS CAT, NVL(SUM(od.LINE_TOTAL), 0) AS REVENUE " +
                     "FROM ORDER_DETAIL od " +
                     "JOIN ORDERS o ON od.ORDER_ID = o.ORDER_ID " +
                     "JOIN PRODUCT p ON od.PRODUCT_ID = p.PRODUCT_ID " +
                     "JOIN CATEGORY c ON p.CATEGORY_ID = c.CATEGORY_ID " +
                     "WHERE o.IS_DELETED = 0 AND o.STATUS = 'DELIVERED' " +
                     "AND TRUNC(o.CREATED_AT) BETWEEN ? AND ? " +
                     "GROUP BY c.NAME ORDER BY REVENUE DESC";
        try (Connection conn = ConnectionOracle.getOracleConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, from);
            ps.setDate(2, to);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.put(rs.getString("CAT"), rs.getDouble("REVENUE"));
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return result;
    }

    /**
     * Bảng chi tiết phân tích sản phẩm
     * Trả về: [Mã SP, Tên SP, SL bán, DT gộp, Giảm giá, DT thuần]
     */
    public List<Object[]> getProductSalesDetail(java.sql.Date from, java.sql.Date to) {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT p.PRODUCT_ID, p.NAME, " +
                     "SUM(od.QUANTITY) AS QTY, " +
                     "SUM(od.LINE_TOTAL) AS GROSS, " +
                     "NVL(SUM(o.DISCOUNT_AMOUNT * (od.LINE_TOTAL / DECODE(o.SUBTOTAL, 0, 1, o.SUBTOTAL))), 0) AS DISC, " +
                     "SUM(od.LINE_TOTAL) - NVL(SUM(o.DISCOUNT_AMOUNT * (od.LINE_TOTAL / DECODE(o.SUBTOTAL, 0, 1, o.SUBTOTAL))), 0) AS NET " +
                     "FROM ORDER_DETAIL od " +
                     "JOIN ORDERS o ON od.ORDER_ID = o.ORDER_ID " +
                     "JOIN PRODUCT p ON od.PRODUCT_ID = p.PRODUCT_ID " +
                     "WHERE o.IS_DELETED = 0 AND o.STATUS = 'DELIVERED' " +
                     "AND TRUNC(o.CREATED_AT) BETWEEN ? AND ? " +
                     "GROUP BY p.PRODUCT_ID, p.NAME ORDER BY GROSS DESC";
        try (Connection conn = ConnectionOracle.getOracleConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, from);
            ps.setDate(2, to);
            java.text.DecimalFormat fmt = new java.text.DecimalFormat("#,###");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{
                        "SP" + rs.getString(1),
                        rs.getString(2),
                        rs.getInt(3),
                        fmt.format(rs.getDouble(4)) + " VNĐ",
                        fmt.format(rs.getDouble(5)) + " VNĐ",
                        fmt.format(rs.getDouble(6)) + " VNĐ"
                    });
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    /**
     * Lấy tổng số lượng đơn hàng (status = 'DELIVERED')
     */
    public int getOrderCount(java.sql.Date from, java.sql.Date to) {
        int count = 0;
        String sql = "SELECT COUNT(*) FROM ORDERS WHERE IS_DELETED = 0 AND STATUS = 'DELIVERED' AND TRUNC(CREATED_AT) BETWEEN ? AND ?";
        try (Connection conn = ConnectionOracle.getOracleConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, from);
            ps.setDate(2, to);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) count = rs.getInt(1);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return count;
    }

    /**
     * Tỷ lệ khách hàng quay lại (Retention Rate)
     */
    public double getRetentionRate(java.sql.Date from, java.sql.Date to) {
        int totalCustInPeriod = 0;
        int returningCustInPeriod = 0;
        
        String sqlTotal = "SELECT COUNT(DISTINCT USER_ID) FROM ORDERS WHERE IS_DELETED = 0 AND STATUS = 'DELIVERED' AND TRUNC(CREATED_AT) BETWEEN ? AND ?";
        String sqlReturning = "SELECT COUNT(DISTINCT USER_ID) FROM ORDERS " +
                              "WHERE IS_DELETED = 0 AND STATUS = 'DELIVERED' " +
                              "AND USER_ID IN (SELECT USER_ID FROM ORDERS WHERE IS_DELETED = 0 AND STATUS = 'DELIVERED' GROUP BY USER_ID HAVING COUNT(ORDER_ID) >= 2) " +
                              "AND TRUNC(CREATED_AT) BETWEEN ? AND ?";
                              
        try (Connection conn = ConnectionOracle.getOracleConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(sqlTotal)) {
                ps.setDate(1, from);
                ps.setDate(2, to);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) totalCustInPeriod = rs.getInt(1);
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(sqlReturning)) {
                ps.setDate(1, from);
                ps.setDate(2, to);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) returningCustInPeriod = rs.getInt(1);
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        
        if (totalCustInPeriod == 0) return 0.0;
        return ((double) returningCustInPeriod / totalCustInPeriod) * 100.0;
    }

    /**
     * Top 3 danh mục phổ biến nhất (theo số lượng bán)
     */
    public List<String> getTop3Categories(java.sql.Date from, java.sql.Date to) {
        List<String> list = new ArrayList<>();
        String sql = "SELECT * FROM (" +
                     "  SELECT c.NAME AS CAT, SUM(od.QUANTITY) AS QTY " +
                     "  FROM ORDER_DETAIL od " +
                     "  JOIN ORDERS o ON od.ORDER_ID = o.ORDER_ID " +
                     "  JOIN PRODUCT p ON od.PRODUCT_ID = p.PRODUCT_ID " +
                     "  JOIN CATEGORY c ON p.CATEGORY_ID = c.CATEGORY_ID " +
                     "  WHERE o.IS_DELETED = 0 AND o.STATUS = 'DELIVERED' " +
                     "    AND TRUNC(o.CREATED_AT) BETWEEN ? AND ? " +
                     "  GROUP BY c.NAME " +
                     "  ORDER BY QTY DESC" +
                     ") WHERE ROWNUM <= 3";
        try (Connection conn = ConnectionOracle.getOracleConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, from);
            ps.setDate(2, to);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(rs.getString("CAT") + " (" + rs.getInt("QTY") + ")");
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    /**
     * Xu hướng số lượng đơn hàng (Volume) theo ngày
     */
    public Map<String, Double> getDailyOrderVolume(java.sql.Date from, java.sql.Date to) {
        Map<String, Double> result = new LinkedHashMap<>();
        java.time.LocalDate start = from.toLocalDate();
        java.time.LocalDate end = to.toLocalDate();
        java.time.format.DateTimeFormatter dtf = java.time.format.DateTimeFormatter.ofPattern("dd/MM");
        java.time.LocalDate cur = start;
        while (!cur.isAfter(end)) {
            result.put(cur.format(dtf), 0.0);
            cur = cur.plusDays(1);
        }
        String sql = "SELECT TRUNC(CREATED_AT) AS D, COUNT(ORDER_ID) AS C " +
                    "FROM ORDERS WHERE IS_DELETED = 0 AND STATUS = 'DELIVERED' " +
                    "AND TRUNC(CREATED_AT) BETWEEN ? AND ? " +
                    "GROUP BY TRUNC(CREATED_AT) ORDER BY TRUNC(CREATED_AT) ASC";
        try (Connection conn = ConnectionOracle.getOracleConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, from);
            ps.setDate(2, to);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    java.sql.Date d = rs.getDate("D");
                    if (d != null) {
                        String key = d.toLocalDate().format(dtf);
                        if (result.containsKey(key)) {
                            result.put(key, (double) rs.getInt("C"));
                        }
                    }
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return result;
    }

    /**
     * Phân khúc khách hàng (Khách cũ vs Khách mới)
     */
    public Map<String, Double> getCustomerSegment(java.sql.Date from, java.sql.Date to) {
        Map<String, Double> result = new LinkedHashMap<>();
        int newCust = 0;
        int oldCust = 0;
        
        String sqlNew = "SELECT COUNT(DISTINCT USER_ID) FROM ORDERS " +
                        "WHERE IS_DELETED = 0 AND STATUS = 'DELIVERED' " +
                        "AND TRUNC(CREATED_AT) BETWEEN ? AND ? " +
                        "AND USER_ID NOT IN (SELECT USER_ID FROM ORDERS WHERE IS_DELETED = 0 AND STATUS = 'DELIVERED' AND TRUNC(CREATED_AT) < ?)";
                        
        String sqlOld = "SELECT COUNT(DISTINCT USER_ID) FROM ORDERS " +
                        "WHERE IS_DELETED = 0 AND STATUS = 'DELIVERED' " +
                        "AND TRUNC(CREATED_AT) BETWEEN ? AND ? " +
                        "AND USER_ID IN (SELECT USER_ID FROM ORDERS WHERE IS_DELETED = 0 AND STATUS = 'DELIVERED' AND TRUNC(CREATED_AT) < ?)";
                        
        try (Connection conn = ConnectionOracle.getOracleConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(sqlNew)) {
                ps.setDate(1, from);
                ps.setDate(2, to);
                ps.setDate(3, from);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) newCust = rs.getInt(1);
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(sqlOld)) {
                ps.setDate(1, from);
                ps.setDate(2, to);
                ps.setDate(3, from);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) oldCust = rs.getInt(1);
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        
        result.put("Khách mới", (double) newCust);
        result.put("Khách cũ", (double) oldCust);
        return result;
    }

    /**
     * Bảng danh sách sản phẩm "Hot" (Top bán chạy)
     */
    public List<Object[]> getHotProducts(java.sql.Date from, java.sql.Date to) {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT * FROM (" +
                     "  SELECT p.PRODUCT_ID, p.NAME, SUM(od.QUANTITY) AS QTY_SOLD " +
                     "  FROM ORDER_DETAIL od " +
                     "  JOIN ORDERS o ON od.ORDER_ID = o.ORDER_ID " +
                     "  JOIN PRODUCT p ON od.PRODUCT_ID = p.PRODUCT_ID " +
                     "  WHERE o.IS_DELETED = 0 AND o.STATUS = 'DELIVERED' " +
                     "    AND TRUNC(o.CREATED_AT) BETWEEN ? AND ? " +
                     "  GROUP BY p.PRODUCT_ID, p.NAME " +
                     "  ORDER BY QTY_SOLD DESC" +
                     ") WHERE ROWNUM <= 10";
        try (Connection conn = ConnectionOracle.getOracleConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, from);
            ps.setDate(2, to);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{
                        "SP" + rs.getString(1),
                        rs.getString(2),
                        rs.getInt(3)
                    });
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    /**
     * Bảng danh sách sản phẩm "Đang chết" (Tồn kho lâu, không có lượt bán)
     */
    public List<Object[]> getDeadProducts(java.sql.Date from, java.sql.Date to) {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT * FROM (" +
                     "  SELECT PRODUCT_ID, NAME, STOCK_QUANTITY " +
                     "  FROM PRODUCT " +
                     "  WHERE IS_DELETED = 0 AND STOCK_QUANTITY > 0 " +
                     "    AND PRODUCT_ID NOT IN (" +
                     "      SELECT DISTINCT od.PRODUCT_ID " +
                     "      FROM ORDER_DETAIL od " +
                     "      JOIN ORDERS o ON od.ORDER_ID = o.ORDER_ID " +
                     "      WHERE o.IS_DELETED = 0 AND o.STATUS = 'DELIVERED' " +
                     "        AND TRUNC(o.CREATED_AT) BETWEEN ? AND ?" +
                     "    ) " +
                     "  ORDER BY STOCK_QUANTITY DESC" +
                     ") WHERE ROWNUM <= 10";
        try (Connection conn = ConnectionOracle.getOracleConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, from);
            ps.setDate(2, to);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{
                        "SP" + rs.getString(1),
                        rs.getString(2),
                        rs.getInt(3)
                    });
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    /**
     * Chi phí coupon/khuyến mãi (giảm giá)
     */
    public double getCouponCost(java.sql.Date from, java.sql.Date to, String paymentMethod) {
        double total = 0;
        StringBuilder sql = new StringBuilder(
            "SELECT NVL(SUM(o.DISCOUNT_AMOUNT), 0) FROM ORDERS o " +
            "LEFT JOIN PAYMENT p ON o.ORDER_ID = p.ORDER_ID " +
            "WHERE o.IS_DELETED = 0 AND o.STATUS = 'DELIVERED' " +
            "AND TRUNC(o.CREATED_AT) BETWEEN ? AND ? ");
        if (paymentMethod != null && !paymentMethod.equals("All")) {
            sql.append("AND p.PAYMENT_METHOD = ? ");
        }
        try (Connection conn = ConnectionOracle.getOracleConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            ps.setDate(1, from);
            ps.setDate(2, to);
            if (paymentMethod != null && !paymentMethod.equals("All")) {
                ps.setString(3, paymentMethod);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) total = rs.getDouble(1);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return total;
    }

    /**
     * Tỷ trọng doanh thu theo phương thức thanh toán
     */
    public Map<String, Double> getPaymentMethodShare(java.sql.Date from, java.sql.Date to) {
        Map<String, Double> result = new LinkedHashMap<>();
        String sql = "SELECT NVL(p.PAYMENT_METHOD, 'COD') AS PM, NVL(SUM(o.TOTAL), 0) AS REVENUE " +
                     "FROM ORDERS o " +
                     "LEFT JOIN PAYMENT p ON o.ORDER_ID = p.ORDER_ID " +
                     "WHERE o.IS_DELETED = 0 AND o.STATUS = 'DELIVERED' " +
                     "AND TRUNC(o.CREATED_AT) BETWEEN ? AND ? " +
                     "GROUP BY NVL(p.PAYMENT_METHOD, 'COD') ORDER BY REVENUE DESC";
        try (Connection conn = ConnectionOracle.getOracleConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, from);
            ps.setDate(2, to);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.put(rs.getString("PM"), rs.getDouble("REVENUE"));
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return result;
    }
}
