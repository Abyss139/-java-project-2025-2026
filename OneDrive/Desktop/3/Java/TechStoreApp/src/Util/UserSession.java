package Util;

import Model.AccountModel;
import Model.RoleModel;
import java.util.List;

public class UserSession {

    private static AccountModel currentAccount;
    private static String currentTokenValue;
    private static List<RoleModel> currentPermissions;
    public static int currentUserId = -1;
    public static String loggedInName = "";

    public static void startSession(AccountModel account, String tokenValue, List<RoleModel> perm) {
        currentAccount = account;
        currentTokenValue = tokenValue;
        currentPermissions = perm;

        // ĐỒNG BỘ: Tự động trích xuất ID người dùng khi đăng nhập thành công
        if (account != null) {
            currentUserId = account.getUserId();
            if (account.getUserInfo() != null) {
                loggedInName = account.getUserInfo().getFullName();
            }
        }
    }

    public static void clearSession() {
        currentAccount = null;
        currentTokenValue = null;
        currentPermissions = null;
        currentUserId = -1;
        loggedInName = "";
    }

    public static AccountModel getCurrentAccount() {
        return currentAccount;
    }

    public static int getCurrentUserId() {
        if (currentAccount != null) {
            return currentAccount.getUserId();
        }
        return -1;
    }

    public static String getCurrentTokenValue() {
        return currentTokenValue;
    }

    public static int getCurrentAccountId() {
        return currentAccount.getAccountId();
    }

    public static int canDo(String functionName, String action) {
        if (currentPermissions == null) {
            return 0;
        }
        for (RoleModel p : currentPermissions) {
            if (p.getFunctionName().equals(functionName)) {
                switch (action) {
                    case "ADD":
                        return p.getCanAdd();
                    case "EDIT":
                        return p.getCanEdit();
                    case "DELETE":
                        return p.getCanDelete();
                    case "VIEW":
                        return p.getCanView();
                    case "DOWNLOAD":
                        return p.getCanDownload();
                }
            }
        }
        return 0;
    }
}
