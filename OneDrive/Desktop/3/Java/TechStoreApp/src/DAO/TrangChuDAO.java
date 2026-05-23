/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAO;

import config.ConnectionUtils;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 *
 * @author phamd
 */
public class TrangChuDAO {

    public double getTodayRevenue() {
        double revenue = 0;
        String sql = "SELECT COALESCE(SUM(TOTAL), 0) FROM ORDERS "
                   + "WHERE TRUNC(CREATED_AT) = TRUNC(SYSDATE) "
                   + "AND IS_DELETED = 0 "
                   + "AND STATUS <> 'CANCELLED'";
        try (Connection conn = ConnectionUtils.getMyConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                revenue = rs.getDouble(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return revenue;
    }

    public double getThisMonthRevenue() {
        double revenue = 0;
        String sql = "SELECT COALESCE(SUM(TOTAL), 0) FROM ORDERS "
                   + "WHERE TRUNC(CREATED_AT, 'MM') = TRUNC(SYSDATE, 'MM') "
                   + "AND IS_DELETED = 0 "
                   + "AND STATUS <> 'CANCELLED'";
        try (Connection conn = ConnectionUtils.getMyConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                revenue = rs.getDouble(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return revenue;
    }

    public int getTodayNewOrders() {
        int count = 0;
        String sql = "SELECT COUNT(*) FROM ORDERS "
                   + "WHERE TRUNC(CREATED_AT) = TRUNC(SYSDATE) "
                   + "AND IS_DELETED = 0";
        try (Connection conn = ConnectionUtils.getMyConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                count = rs.getInt(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return count;
    }

    public int getPendingOrders() {
        int count = 0;
        String sql = "SELECT COUNT(*) FROM ORDERS "
                   + "WHERE STATUS = 'PENDING' "
                   + "AND IS_DELETED = 0";
        try (Connection conn = ConnectionUtils.getMyConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                count = rs.getInt(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return count;
    }

    public Map<String, Double> getWeeklyRevenue() {
        Map<String, Double> revenueMap = new LinkedHashMap<>();
        
        // 1. Initialize past 7 days with 0.0
        java.time.LocalDate today = java.time.LocalDate.now();
        java.time.format.DateTimeFormatter dtf = java.time.format.DateTimeFormatter.ofPattern("dd/MM");
        for (int i = 6; i >= 0; i--) {
            java.time.LocalDate date = today.minusDays(i);
            revenueMap.put(date.format(dtf), 0.0);
        }

        // 2. Query revenue grouping by date for last 7 days
        String sql = "SELECT TRUNC(CREATED_AT) AS ORDER_DATE, SUM(TOTAL) AS DAILY_TOTAL "
                   + "FROM ORDERS "
                   + "WHERE CREATED_AT >= TRUNC(SYSDATE) - 6 "
                   + "AND IS_DELETED = 0 "
                   + "AND STATUS <> 'CANCELLED' "
                   + "GROUP BY TRUNC(CREATED_AT) "
                   + "ORDER BY TRUNC(CREATED_AT) ASC";

        try (Connection conn = ConnectionUtils.getMyConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                java.sql.Date sqlDate = rs.getDate("ORDER_DATE");
                if (sqlDate != null) {
                    java.time.LocalDate date = sqlDate.toLocalDate();
                    String formattedDate = date.format(dtf);
                    double total = rs.getDouble("DAILY_TOTAL");
                    if (revenueMap.containsKey(formattedDate)) {
                        revenueMap.put(formattedDate, total);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return revenueMap;
    }

    public List<Object[]> getLowStockProducts(int threshold) {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT PRODUCT_ID, NAME, STOCK_QUANTITY FROM PRODUCT "
                   + "WHERE STOCK_QUANTITY <= ? "
                   + "AND STATUS = 1 " // Only active products
                   + "ORDER BY STOCK_QUANTITY ASC";
        try (Connection conn = ConnectionUtils.getMyConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, threshold);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{
                        "SP" + rs.getString("PRODUCT_ID"),
                        rs.getString("NAME"),
                        rs.getInt("STOCK_QUANTITY")
                    });
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}
