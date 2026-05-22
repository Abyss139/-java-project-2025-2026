package DAO;

import config.ConnectionUtils;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class CouponDAO {

    public double getVoucherDiscount(String voucherCode, double subtotal) {
        // SQL lồng: Tìm COUPON_ID theo CODE, rồi ném vào FUNCTION tính toán
        String sql = "SELECT fn_calculate_discount_amount(?, (SELECT COUPON_ID FROM COUPON WHERE CODE = ? AND IS_DELETED = 0)) AS TIEN_GIAM FROM DUAL";

        try (Connection conn = ConnectionUtils.getMyConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDouble(1, subtotal);
            ps.setString(2, voucherCode);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("TIEN_GIAM"); // Nhận số tiền trả về từ FUNCTION
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0; // Gặp bất kỳ lỗi gì mặc định không giảm giá
    }
}
