package Util;

import config.ConnectionUtils;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class AbandonedCartScheduler {

    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

    public void startAutoReminder() {
        // Cu 5 giay bo quet tu dong kiem tra DB mot lan
        scheduler.scheduleAtFixedRate(() -> {
            System.out.println(">>> [SmartHub] Bo dem thoi gian dang ra soat gio hang bo quen...");
            checkAndProcessCarts();
        }, 0, 20, TimeUnit.SECONDS); //5s nên spam liên tục =)))
    }

    private void checkAndProcessCarts() {
        // Sử dụng Timestamp của Java (Lấy chính xác theo giờ máy tính của bạn)
        java.sql.Timestamp ngayHienTaiCuaJava = new java.sql.Timestamp(System.currentTimeMillis());

        // LỆNH SQL 1: Dùng dấu chấm hỏi (?) để nhận thời gian chuẩn từ Java truyền vào
        String updateToAbandonedSql = "UPDATE CART c "
                + "SET c.STATUS = 'ABANDONED', c.UPDATED_AT = ? "
                + "WHERE c.STATUS = 'ACTIVE' "
                + "AND c.UPDATED_AT <= ? - INTERVAL '1' MINUTE " // Ép tính lùi 1 phút theo giờ Java
                + "AND EXISTS (SELECT 1 FROM CART_ITEM ci WHERE ci.CART_ID = c.CART_ID)";

        String selectSql = "SELECT c.CART_ID, u.EMAIL, u.FULL_NAME "
                + "FROM CART c JOIN APP_USER u ON c.USER_ID = u.USER_ID "
                + "WHERE c.STATUS = 'ABANDONED'";

        String updateToRemindedSql = "UPDATE CART SET STATUS = 'REMINDED', UPDATED_AT = ? WHERE CART_ID = ?";

        try (Connection conn = ConnectionUtils.getMyConnection()) {
            conn.setAutoCommit(true); // Đảm bảo ghi đè trực tiếp xuống DB công khai

            // 1. Thực hiện lệnh quét đổi chữ từ ACTIVE sang ABANDONED
            try (PreparedStatement psUpdate = conn.prepareStatement(updateToAbandonedSql)) {
                psUpdate.setTimestamp(1, ngayHienTaiCuaJava); // Set cho c.UPDATED_AT = SYSDATE cũ
                psUpdate.setTimestamp(2, ngayHienTaiCuaJava); // Set cho mốc thời gian so sánh

                int rows = psUpdate.executeUpdate();
                if (rows > 0) {
                    System.out.println("-> Phat hien " + rows + " gio hang bo quen thoa man dieu kien thoi gian. Chuyen sang trang thai: ABANDONED.");
                }
            }

            // 2. Tiến hành quét danh sách gửi email
            try (PreparedStatement psSelect = conn.prepareStatement(selectSql); ResultSet rs = psSelect.executeQuery()) {

                while (rs.next()) {
                    int cartId = rs.getInt("CART_ID");
                    String email = rs.getString("EMAIL");
                    String fullName = rs.getString("FULL_NAME");
                    String cartUrl = "smarthub://open-cart?id=" + cartId;

                    System.out.println("   + Tim thay email: " + email + " de tien hanh gui mail nhac nho.");

                    // Gọi hàm gửi mail từ EmailService của bạn
                    boolean isSent = EmailService.sendAbandonedCartEmail(email, fullName, cartUrl);

                    if (isSent) {
                        // 3. Gửi thành công -> Cập nhật sang REMINDED luôn
                        try (PreparedStatement psReminded = conn.prepareStatement(updateToRemindedSql)) {
                            psReminded.setTimestamp(1, new java.sql.Timestamp(System.currentTimeMillis()));
                            psReminded.setInt(2, cartId);
                            psReminded.executeUpdate();
                        }
                        System.out.println("   + Da gui mail thanh cong & khoa trang thai REMINDED cho khach: " + email);
                    } else {
                        System.out.println("   Gui mail THAT BAI cho: " + email);
                    }
                }
            }

        } catch (Exception e) {
            System.out.println(">>> LOI TRONG QUA TRINH CHAY SCHEDULER ABANDONED CART:");
            e.printStackTrace();
        }
    }
}
