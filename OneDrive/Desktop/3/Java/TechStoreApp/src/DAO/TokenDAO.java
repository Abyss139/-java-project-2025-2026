/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAO;

import config.ConnectionUtils;
import java.sql.*;

/**
 *
 * @author HUY0406
 */
public class TokenDAO {

    public void createToken(int accountId, String token) {
        String sql = "INSERT INTO ACCOUNT_TOKEN (ACCOUNT_ID, TOKEN_VALUE, EXPIRES_AT, IS_REVOKED) "
                + "VALUES (?, ?, ADD_MONTHS(SYSDATE, 2), 'N')";
        try (Connection con = ConnectionUtils.getMyConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            ps.setString(2, token);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public String checkStatus(String token) {
        // Fix JAVA-012: Kiểm tra cả IS_REVOKED và EXPIRES_AT để token hết hạn không vượt qua
        String sql = "SELECT IS_REVOKED FROM ACCOUNT_TOKEN WHERE TOKEN_VALUE = ? AND EXPIRES_AT >= SYSDATE";
        try (Connection con = ConnectionUtils.getMyConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, token);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getString("IS_REVOKED");
            }
            // Không tìm thấy = token không tồn tại hoặc đã hết hạn -> coi là revoked
            return "Y";
        } catch (Exception e) {
            // Fix JAVA-018: Log lỗi nhưng trả "N" để tránh kick toàn bộ user khi DB flicker
            System.err.println("[TokenDAO] Cảnh báo: Không thể kiểm tra token do lỗi kết nối DB: " + e.getMessage());
            return "N"; // Giữ phiên an toàn, không đuổi user khi DB tạm thời lỗi
        }
    }

    // Hàm này dùng khi User chủ động bấm Đăng xuất (Khóa token lại luôn)
    public void revokeToken(String tokenValue) {
        String sql = "UPDATE ACCOUNT_TOKEN SET IS_REVOKED = 'Y' WHERE TOKEN_VALUE = ?";
        try (Connection con = ConnectionUtils.getMyConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, tokenValue);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Thu hồi toàn bộ token của các tài khoản thuộc một nhóm quyền nhất định
    public void revokeTokensByRoleGroup(int roleGroupId, Connection con) throws SQLException {
        String sql = "UPDATE ACCOUNT_TOKEN SET IS_REVOKED = 'Y' WHERE ACCOUNT_ID IN ("
                + "SELECT ACCOUNT_ID FROM ACCOUNT_ASSIGN_ROLE_GROUP WHERE ROLE_GROUP_ID = ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, roleGroupId);
            ps.executeUpdate();
        }
    }

}
