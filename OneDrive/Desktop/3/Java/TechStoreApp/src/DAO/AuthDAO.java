/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAO;

import Model.AccountModel;
import Model.UserModel;
import config.ConnectionUtils;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.*;

/**
 *
 * @author HUY0406
 */
public class AuthDAO {

    //xử lý đăng nhập
    public AccountModel checkLogin(String user, String pass) {
        String SQL = "SELECT a.ACCOUNT_ID, a.USER_ID, a.USERNAME, a.STATUS, "
                + "u.FULL_NAME, u.USER_TYPE, rg.ROLE_GROUP_ID, rg.NAME_ROLE_GROUP "
                + "FROM ACCOUNT a "
                + "JOIN APP_USER u ON a.USER_ID = u.USER_ID "
                + "LEFT JOIN ACCOUNT_ASSIGN_ROLE_GROUP aarg ON a.ACCOUNT_ID = aarg.ACCOUNT_ID AND aarg.IS_DELETED = 0 "
                + "LEFT JOIN ROLE_GROUP rg ON aarg.ROLE_GROUP_ID = rg.ROLE_GROUP_ID AND rg.IS_DELETED = 0 "
                + "WHERE a.USERNAME = ? AND a.PASSWORD_HASH = ? AND a.IS_DELETED = 0 AND a.STATUS = 1";

        try (Connection con = ConnectionUtils.getMyConnection(); PreparedStatement ps = con.prepareStatement(SQL)) {

            ps.setString(1, user);
            ps.setString(2, pass);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                AccountModel acc = new AccountModel(
                        rs.getInt("ACCOUNT_ID"),
                        rs.getInt("USER_ID"),
                        rs.getString("USERNAME"),
                        rs.getInt("STATUS")
                );

                UserModel userInfo = new UserModel();
                userInfo.setFullName(rs.getString("FULL_NAME"));
                userInfo.setUserType(rs.getString("USER_TYPE"));
                acc.setUserInfo(userInfo);

                int roleGroupId = rs.getInt("ROLE_GROUP_ID");
                String roleGroupName = rs.getString("NAME_ROLE_GROUP");
                if (roleGroupName != null) {
                    Model.RoleGroupModel rg = new Model.RoleGroupModel();
                    rg.setRoleGroupId(roleGroupId);
                    rg.setRoleGroupName(roleGroupName);
                    acc.setRoleGroup(rg);
                }

                return acc;
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return null;
    }

    // xử lý đăng ký
    public boolean register(AccountModel acc) throws Exception {

        Connection con = null;

        try {
            con = ConnectionUtils.getMyConnection();
            con.setAutoCommit(false);

            // INSERT USER
            String sqlUser
                    = "INSERT INTO APP_USER (FULL_NAME, PHONE_NUMBER, EMAIL, BIRTH, GENDER) "
                    + "VALUES (?, ?, ?, ?, ?)";

            int userId = -1;

            try (PreparedStatement ps1 = con.prepareStatement(sqlUser, new String[]{"USER_ID"})) {

                ps1.setString(1, acc.getUserInfo().getFullName());
                ps1.setString(2, acc.getUserInfo().getSDT());
                ps1.setString(3, acc.getUserInfo().getEmail());

                if (acc.getUserInfo().getNgaySinh() != null) {
                    ps1.setDate(4, acc.getUserInfo().getNgaySinh());
                } else {
                    ps1.setNull(4, Types.DATE);
                }

                ps1.setString(5, acc.getUserInfo().getGioiTinh());

                ps1.executeUpdate();

                try (ResultSet rs = ps1.getGeneratedKeys()) {
                    if (rs.next()) {
                        userId = rs.getInt(1);
                    }
                }
            }

            // INSERT ACCOUNT
            String sqlAcc
                    = "INSERT INTO ACCOUNT "
                    + "(USER_ID, USERNAME, PASSWORD_HASH, STATUS) "
                    + "VALUES (?, ?, ?, 1)";

            try (PreparedStatement ps2 = con.prepareStatement(sqlAcc)) {

                ps2.setInt(1, userId);
                ps2.setString(2, acc.getUsername());
                ps2.setString(3, acc.getPassword());

                ps2.executeUpdate();
            }

            con.commit();
            return true;

        } catch (Exception e) {

            if (con != null) {
                con.rollback();
            }
            throw e;

        } finally {

            if (con != null) {
                con.close();
            }
        }
    }
}
