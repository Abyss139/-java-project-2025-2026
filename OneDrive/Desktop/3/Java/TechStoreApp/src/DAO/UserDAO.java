/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAO;

import Model.UserModel;
import config.ConnectionUtils;
import java.sql.*;

/**
 *
 * @author HUY0406
 */
public class UserDAO {

    public int getUserPoints(int userId) {
        // KHỚP CẤU TRÚC SQL: Truy vấn sang bảng LOYALTY_POINT lấy cột TOTAL_POINTS
        String sql = "SELECT TOTAL_POINTS FROM LOYALTY_POINT WHERE USER_ID = ?";

        try (Connection conn = ConnectionUtils.getMyConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("TOTAL_POINTS"); // Trả về số điểm tích lũy thực tế
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0; // Nếu user mới mua chưa có dòng trong bảng LOYALTY_POINT thì mặc định trả về 0 điểm
    }

    public UserModel getUserById(int userId) {
        String sql = "SELECT FULL_NAME, PHONE_NUMBER, EMAIL, BIRTH, GENDER, ADDRESS, USER_TYPE "
                + "FROM APP_USER "
                + "WHERE USER_ID = ? AND IS_DELETED = 0";

        try (Connection conn = ConnectionUtils.getMyConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    UserModel user = new UserModel();
                    user.setUserId(userId);

                    user.setFullName(rs.getString("FULL_NAME"));
                    user.setSDT(rs.getString("PHONE_NUMBER"));
                    user.setEmail(rs.getString("EMAIL"));
                    user.setNgaySinh(rs.getDate("BIRTH"));
                    user.setGioiTinh(rs.getString("GENDER"));
                    user.setAddress(rs.getString("ADDRESS"));
                    user.setUserType(rs.getString("USER_TYPE"));

                    return user;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean updateUserInfo(UserModel user) {
        String sql = "UPDATE APP_USER SET FULL_NAME = ?, PHONE_NUMBER = ?, BIRTH = ?, GENDER = ?, ADDRESS = ?, UPDATED_AT = SYSDATE "
                + "WHERE USER_ID = ? AND IS_DELETED = 0";

        try (Connection conn = ConnectionUtils.getMyConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, user.getFullName());
            ps.setString(2, user.getSDT());
            ps.setDate(3, new Date(user.getNgaySinh().getTime())); //DATE để oracle hiểu
            ps.setString(4, user.getGioiTinh());
            ps.setString(5, user.getAddress());
            ps.setInt(6, user.getUserId());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
