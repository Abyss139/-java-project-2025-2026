import java.sql.*;
import java.util.concurrent.CountDownLatch;

public class ConcurrencyTester {
    private static final String URL = "jdbc:oracle:thin:@localhost:1521:orcl";
    private static final String USER = "USER_MNG2";
    private static final String PASSWORD = "Admin123";

    private static Connection getConnection() throws Exception {
        Class.forName("oracle.jdbc.driver.OracleDriver");
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void main(String[] args) {
        System.out.println("==================================================================");
        System.out.println("   HE THONG KIEM THU GIAO DICH DONG THOI (CONCURRENCY TESTER)    ");
        System.out.println("==================================================================");
        try {
            setupTestData();
            
            runLostUpdateTest();
            System.out.println();
            
            runNonRepeatableReadTest();
            System.out.println();
            
            runPhantomReadTest();
            System.out.println();
            
            runDeadlockTest();
            System.out.println();
            
            cleanupTestData();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void setupTestData() throws Exception {
        System.out.println("[SETUP] Khoi tao du lieu kiem thu...");
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(true);
            
            // Chen Product 2 neu chua co
            try (PreparedStatement ps = conn.prepareStatement(
                    "MERGE INTO PRODUCT p USING (SELECT 2 as id FROM dual) d " +
                    "ON (p.PRODUCT_ID = d.id) " +
                    "WHEN NOT MATCHED THEN " +
                    "INSERT (PRODUCT_ID, NAME, IMAGE_NAME, DESCRIPTION, PRICE, STOCK_QUANTITY, STATUS, WARRANTY_MONTH, BARCODE, CATEGORY_ID, BRAND_ID, IS_DELETED) " +
                    "VALUES (2, 'Asus ROG Strix G15', 'asus_rog.jpg', 'Gaming Laptop', 35000000, 100, 1, 24, 'ASUS123', 1, 1, 0)")) {
                ps.executeUpdate();
            }

            // Reset gia va ton kho cua Product 1 va 2
            try (PreparedStatement ps = conn.prepareStatement("UPDATE PRODUCT SET PRICE = 30000000, STOCK_QUANTITY = 500 WHERE PRODUCT_ID = 1")) {
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement("UPDATE PRODUCT SET PRICE = 35000000, STOCK_QUANTITY = 100 WHERE PRODUCT_ID = 2")) {
                ps.executeUpdate();
            }

            // Reset gio hang
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM CART_ITEM WHERE CART_ID = 1")) {
                ps.executeUpdate();
            }
            System.out.println("[SETUP] Khoi tao du lieu hoan tat.");
        }
    }

    private static void runLostUpdateTest() throws Exception {
        System.out.println("------------------------------------------------------------------");
        System.out.println("[TEST 1] Kiem thu Lost Update (Cap nhat bi ghi de / mat mat)");
        System.out.println("------------------------------------------------------------------");
        
        // Buoc 1: Chen san pham vao gio hang voi quantity = 5
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(true);
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO CART_ITEM (CART_ID, PRODUCT_ID, QUANTITY, TOTAL) VALUES (1, 1, 5, 150000000)")) {
                ps.executeUpdate();
            }
        }

        CountDownLatch latchBRead = new CountDownLatch(1);
        CountDownLatch latchAWrite = new CountDownLatch(1);
        CountDownLatch latchBWrite = new CountDownLatch(1);
        CountDownLatch latchFinish = new CountDownLatch(2);

        final int[] qtyA = new int[1];
        final int[] qtyB = new int[1];

        // Thread A (Session 1): Doc 5, muon cap nhat len 6 (them 1)
        Thread threadA = new Thread(() -> {
            try (Connection conn = getConnection()) {
                conn.setAutoCommit(false);
                System.out.println(" [Thread A] Bat dau transaction.");
                
                // Doc quantity
                try (PreparedStatement ps = conn.prepareStatement("SELECT QUANTITY FROM CART_ITEM WHERE CART_ID = 1 AND PRODUCT_ID = 1")) {
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) qtyA[0] = rs.getInt("QUANTITY");
                    }
                }
                System.out.println(" [Thread A] Doc duoc Quantity = " + qtyA[0]);
                
                // Bao Thread B doc
                latchBRead.countDown();
                
                // Cho Thread B doc xong
                latchAWrite.await();
                
                // Thread A cap nhat quantity = 6
                int newQty = qtyA[0] + 1;
                System.out.println(" [Thread A] Dang cap nhat Quantity thanh " + newQty + " (5 + 1)...");
                try (PreparedStatement ps = conn.prepareStatement("UPDATE CART_ITEM SET QUANTITY = ? WHERE CART_ID = 1 AND PRODUCT_ID = 1")) {
                    ps.setInt(1, newQty);
                    ps.executeUpdate();
                }
                conn.commit();
                System.out.println(" [Thread A] Da COMMIT.");
                
                // Bao Thread B ghi
                latchBWrite.countDown();
                
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                latchFinish.countDown();
            }
        });

        // Thread B (Session 2): Doc 5, muon cap nhat len 7 (them 2)
        Thread threadB = new Thread(() -> {
            try (Connection conn = getConnection()) {
                conn.setAutoCommit(false);
                
                // Cho den khi Thread A doc xong
                latchBRead.await();
                System.out.println(" [Thread B] Bat dau transaction.");
                
                // Doc quantity
                try (PreparedStatement ps = conn.prepareStatement("SELECT QUANTITY FROM CART_ITEM WHERE CART_ID = 1 AND PRODUCT_ID = 1")) {
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) qtyB[0] = rs.getInt("QUANTITY");
                    }
                }
                System.out.println(" [Thread B] Doc duoc Quantity = " + qtyB[0]);
                
                // Cho Thread A update xong
                latchAWrite.countDown();
                
                // Cho den khi Thread A commit xong
                latchBWrite.await();
                
                // Thread B cap nhat quantity = 7
                int newQty = qtyB[0] + 2;
                System.out.println(" [Thread B] Dang cap nhat Quantity thanh " + newQty + " (5 + 2)...");
                try (PreparedStatement ps = conn.prepareStatement("UPDATE CART_ITEM SET QUANTITY = ? WHERE CART_ID = 1 AND PRODUCT_ID = 1")) {
                    ps.setInt(1, newQty);
                    ps.executeUpdate();
                }
                conn.commit();
                System.out.println(" [Thread B] Da COMMIT.");
                
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                latchFinish.countDown();
            }
        });

        threadA.start();
        threadB.start();
        latchFinish.await();

        // Kiem tra gia tri cuoi cung
        try (Connection conn = getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement("SELECT QUANTITY FROM CART_ITEM WHERE CART_ID = 1 AND PRODUCT_ID = 1")) {
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        int finalQty = rs.getInt("QUANTITY");
                        System.out.println(" => Ket qua cuoi cung trong DB: Quantity = " + finalQty);
                        if (finalQty == 7) {
                            System.out.println(" => THU NGHIEM THANH CONG: Phat hien loi Lost Update! Thay doi cua Thread A (+1) da bi ghi de boi Thread B (+2). Gia tri dung ra phai la 8.");
                        } else {
                            System.out.println(" => Khong xay ra Lost Update.");
                        }
                    }
                }
            }
        }
    }

    private static void runNonRepeatableReadTest() throws Exception {
        System.out.println("------------------------------------------------------------------");
        System.out.println("[TEST 2] Kiem thu Non-repeatable Read (Doc khong lap lai duoc)");
        System.out.println("------------------------------------------------------------------");

        CountDownLatch latchBUpdate = new CountDownLatch(1);
        CountDownLatch latchARead2 = new CountDownLatch(1);
        CountDownLatch latchFinish = new CountDownLatch(2);

        Thread threadA = new Thread(() -> {
            try (Connection conn = getConnection()) {
                conn.setAutoCommit(false);
                System.out.println(" [Thread A] Bat dau transaction.");
                
                // Doc gia lan 1
                double price1 = 0;
                try (PreparedStatement ps = conn.prepareStatement("SELECT PRICE FROM PRODUCT WHERE PRODUCT_ID = 1")) {
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) price1 = rs.getDouble("PRICE");
                    }
                }
                System.out.println(" [Thread A] Doc gia lan 1 cua Product 1: " + price1 + " VND");
                
                // Bao Thread B update va commit
                latchBUpdate.countDown();
                
                // Cho Thread B commit xong
                latchARead2.await();
                
                // Doc gia lan 2
                double price2 = 0;
                try (PreparedStatement ps = conn.prepareStatement("SELECT PRICE FROM PRODUCT WHERE PRODUCT_ID = 1")) {
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) price2 = rs.getDouble("PRICE");
                    }
                }
                System.out.println(" [Thread A] Doc gia lan 2 cua Product 1: " + price2 + " VND");
                
                conn.commit();
                System.out.println(" [Thread A] Da COMMIT.");
                
                if (price1 != price2) {
                    System.out.println(" => THU NGHIEM THANH CONG: Phat hien loi Non-repeatable Read! Gia cua san pham thay doi tu " + price1 + " sang " + price2 + " ngay trong cung mot giao dich.");
                } else {
                    System.out.println(" => Khong xay ra Non-repeatable Read.");
                }
                
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                latchFinish.countDown();
            }
        });

        Thread threadB = new Thread(() -> {
            try (Connection conn = getConnection()) {
                conn.setAutoCommit(false);
                
                latchBUpdate.await();
                System.out.println(" [Thread B] Dang cap nhat gia Product 1 sang 25,000,000 VND...");
                try (PreparedStatement ps = conn.prepareStatement("UPDATE PRODUCT SET PRICE = 25000000 WHERE PRODUCT_ID = 1")) {
                    ps.executeUpdate();
                }
                conn.commit();
                System.out.println(" [Thread B] Da UPDATE va COMMIT gia tri moi.");
                
                latchARead2.countDown();
                
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                latchFinish.countDown();
            }
        });

        threadA.start();
        threadB.start();
        latchFinish.await();
    }

    private static void runPhantomReadTest() throws Exception {
        System.out.println("------------------------------------------------------------------");
        System.out.println("[TEST 3] Kiem thu Phantom Read (Doc Bong Ma)");
        System.out.println("------------------------------------------------------------------");

        // Xoa het san pham trong gio truoc
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(true);
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM CART_ITEM WHERE CART_ID = 1")) {
                ps.executeUpdate();
            }
            // Them san pham 1 vao gio hang
            try (PreparedStatement ps = conn.prepareStatement("INSERT INTO CART_ITEM (CART_ID, PRODUCT_ID, QUANTITY, TOTAL) VALUES (1, 1, 1, 30000000)")) {
                ps.executeUpdate();
            }
        }

        CountDownLatch latchBInsert = new CountDownLatch(1);
        CountDownLatch latchARead2 = new CountDownLatch(1);
        CountDownLatch latchFinish = new CountDownLatch(2);

        Thread threadA = new Thread(() -> {
            try (Connection conn = getConnection()) {
                conn.setAutoCommit(false);
                System.out.println(" [Thread A] Bat dau transaction.");
                
                // Dem so dong lan 1
                int count1 = 0;
                try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM CART_ITEM WHERE CART_ID = 1")) {
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) count1 = rs.getInt(1);
                    }
                }
                System.out.println(" [Thread A] So luong mat hang trong gio hang lan 1: " + count1);
                
                latchBInsert.countDown();
                latchARead2.await();
                
                // Dem so dong lan 2
                int count2 = 0;
                try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM CART_ITEM WHERE CART_ID = 1")) {
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) count2 = rs.getInt(1);
                    }
                }
                System.out.println(" [Thread A] So luong mat hang trong gio hang lan 2: " + count2);
                
                conn.commit();
                
                if (count2 > count1) {
                    System.out.println(" => THU NGHIEM THANH CONG: Phat hien loi Phantom Read! So luong dong thay doi tu " + count1 + " len " + count2 + " do giao dich song song chen them dong.");
                } else {
                    System.out.println(" => Khong xay ra Phantom Read.");
                }
                
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                latchFinish.countDown();
            }
        });

        Thread threadB = new Thread(() -> {
            try (Connection conn = getConnection()) {
                conn.setAutoCommit(false);
                
                latchBInsert.await();
                System.out.println(" [Thread B] Dang chen them Product 2 vao gio hang...");
                try (PreparedStatement ps = conn.prepareStatement("INSERT INTO CART_ITEM (CART_ID, PRODUCT_ID, QUANTITY, TOTAL) VALUES (1, 2, 1, 35000000)")) {
                    ps.executeUpdate();
                }
                conn.commit();
                System.out.println(" [Thread B] Da CHEN va COMMIT.");
                
                latchARead2.countDown();
                
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                latchFinish.countDown();
            }
        });

        threadA.start();
        threadB.start();
        latchFinish.await();
    }

    private static void runDeadlockTest() throws Exception {
        System.out.println("------------------------------------------------------------------");
        System.out.println("[TEST 4] Kiem thu Deadlock (Tac nghen tuong ho)");
        System.out.println("------------------------------------------------------------------");

        CountDownLatch latchBlock = new CountDownLatch(1);
        CountDownLatch latchFinish = new CountDownLatch(2);

        Thread threadA = new Thread(() -> {
            try (Connection conn = getConnection()) {
                conn.setAutoCommit(false);
                System.out.println(" [Thread A] Bat dau lock Product 1...");
                try (PreparedStatement ps = conn.prepareStatement("UPDATE PRODUCT SET STOCK_QUANTITY = STOCK_QUANTITY - 1 WHERE PRODUCT_ID = 1")) {
                    ps.executeUpdate();
                }
                System.out.println(" [Thread A] Da khoa Product 1.");
                
                latchBlock.countDown(); // Cho Thread B khoa Product 2
                
                Thread.sleep(1000); // Cho Thread B bat dau cho
                
                System.out.println(" [Thread A] Co gang cap nhat Product 2 (Cho khoa Thread B)...");
                try (PreparedStatement ps = conn.prepareStatement("UPDATE PRODUCT SET STOCK_QUANTITY = STOCK_QUANTITY - 1 WHERE PRODUCT_ID = 2")) {
                    ps.executeUpdate();
                }
                conn.commit();
                System.out.println(" [Thread A] Hoan thanh va COMMIT.");
            } catch (SQLException e) {
                if (e.getErrorCode() == 60) {
                    System.out.println(" => [Thread A] PHAT HIEN DEADLOCK (ORA-00060)! Oracle da phat hien va rollback Thread A de giai phong deadlock.");
                } else {
                    System.out.println(" => [Thread A] Loi SQL khac: " + e.getMessage());
                }
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                latchFinish.countDown();
            }
        });

        Thread threadB = new Thread(() -> {
            try (Connection conn = getConnection()) {
                conn.setAutoCommit(false);
                
                latchBlock.await(); // Cho den khi Thread A lock Product 1
                
                System.out.println(" [Thread B] Bat dau lock Product 2...");
                try (PreparedStatement ps = conn.prepareStatement("UPDATE PRODUCT SET STOCK_QUANTITY = STOCK_QUANTITY - 1 WHERE PRODUCT_ID = 2")) {
                    ps.executeUpdate();
                }
                System.out.println(" [Thread B] Da khoa Product 2.");
                
                System.out.println(" [Thread B] Co gang cap nhat Product 1 (Cho khoa Thread A)...");
                try (PreparedStatement ps = conn.prepareStatement("UPDATE PRODUCT SET STOCK_QUANTITY = STOCK_QUANTITY - 1 WHERE PRODUCT_ID = 1")) {
                    ps.executeUpdate();
                }
                conn.commit();
                System.out.println(" [Thread B] Hoan thanh va COMMIT.");
            } catch (SQLException e) {
                if (e.getErrorCode() == 60) {
                    System.out.println(" => [Thread B] PHAT HIEN DEADLOCK (ORA-00060)! Oracle da phat hien va rollback Thread B de giai phong deadlock.");
                } else {
                    System.out.println(" => [Thread B] Loi SQL khac: " + e.getMessage());
                }
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                latchFinish.countDown();
            }
        });

        threadA.start();
        threadB.start();
        latchFinish.await();
    }

    private static void cleanupTestData() throws Exception {
        System.out.println("[CLEANUP] Don dep du lieu kiem thu...");
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(true);
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM CART_ITEM WHERE CART_ID = 1")) {
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement("UPDATE PRODUCT SET STOCK_QUANTITY = 502 WHERE PRODUCT_ID = 1")) {
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM PRODUCT WHERE PRODUCT_ID = 2")) {
                ps.executeUpdate();
            }
            System.out.println("[CLEANUP] Don dep du lieu hoan tat.");
        }
    }
}
