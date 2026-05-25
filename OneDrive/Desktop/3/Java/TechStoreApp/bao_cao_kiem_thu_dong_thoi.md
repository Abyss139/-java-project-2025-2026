# BÁO CÁO KIỂM THỬ ĐỒNG THỜI & AN TOÀN LUỒNG (CONCURRENCY TEST REPORT)
**Dự án:** Hệ thống Quản lý Cửa hàng Công nghệ (TechStoreApp - SmartHub)
**Vai trò:** Chuyên viên Kiểm thử Hiệu năng & Đồng thời (Senior Concurrency QA & Security Auditor)
**Ngày thực hiện:** 25/05/2026

---

## 1. TỔNG QUAN & PHƯƠNG PHÁP KIỂM THỬ
Báo cáo này được thực hiện thông qua phương pháp **Static Code Analysis (Phân tích mã nguồn tĩnh)** chuyên sâu, kết hợp **Concurrency Modeling (Mô hình hóa kịch bản chạy đồng thời)** nhằm phát hiện các lỗ hổng nghiêm trọng liên quan đến xung đột tài nguyên, an toàn luồng (Thread-safety), quản lý kết nối cơ sở dữ liệu (DBMS Oracle), và quy tắc đơn luồng giao diện người dùng (Swing EDT Rules).

---

## 2. CÁC ĐIỂM YẾU KIẾN TRÚC HỆ THỐNG (ARCHITECTURAL VULNERABILITIES)

### 🚨 Vấn đề 1: Rò rỉ và Cạn kiệt kết nối Oracle (No Connection Pooling)
* **Vị trí phát hiện:** `src/config/ConnectionUtils.java` và `ConnectionOracle.java`
* **Mô tả kỹ thuật:** Mỗi khi DAO thực hiện truy vấn, hệ thống gọi `ConnectionUtils.getMyConnection()` để mở một kết nối vật lý mới bằng `DriverManager.getConnection()`. Hệ thống không sử dụng thư viện quản lý Connection Pool (như HikariCP hay Apache DBCP).
* **Rủi ro đồng thời:** Khi có nhiều luồng chạy song song (ví dụ: nhiều khách hàng cùng mở chat, cùng đặt hàng, cùng quét mã vạch), Oracle sẽ nhanh chóng báo lỗi `ORA-00018: maximum number of sessions exceeded` hoặc `ORA-00020: maximum number of processes exceeded`, khiến toàn bộ ứng dụng bị tê liệt (Database Crash).

### 🚨 Vấn đề 2: Vi phạm quy tắc Swing Single-Threaded Rule (Swing EDT Violation)
* **Vị trí phát hiện:** `src/View/panel/admin/panelBanhang.java` (Luồng `Webcam-Live-Scanner`)
* **Mô tả kỹ thuật:** Luồng chạy nền giải mã mã vạch quét từ Webcam (`Webcam-Live-Scanner`) gọi trực tiếp hàm `xuLyQuetBarcodeBanHang()` và cập nhật trực tiếp dữ liệu lên các Swing component (`txtMaVach.setText`, `loadCartToTable()`, JTable) mà không đẩy luồng cập nhật này về Event Dispatch Thread (EDT).
* **Rủi ro đồng thời:** Làm đơ (freeze) giao diện đột ngột, gây ra các ngoại lệ `ConcurrentModificationException` hoặc `ArrayIndexOutOfBoundsException` trong luồng vẽ giao diện của Swing.

---

## 3. CHI TIẾT CÁC KỊCH BẢN KIỂM THỬ ĐỒNG THỜI (CONCURRENT TEST CASES)

### Kịch bản 1: Quét mã vạch Webcam đồng thời với cập nhật giỏ hàng trực tiếp
* **Mô tả:** Nhân viên quét mã sản phẩm qua camera liên tiếp cực nhanh trong khi đang thao tác bấm nút "Tăng số lượng (+)" hoặc "Giảm số lượng (-)" trên giỏ hàng của cùng một khách hàng.
* **Luồng thực thi song song:**
  * **Luồng A (Webcam-Live-Scanner):** Gọi `cartDAO.themSanPhamVaoGioHangBangBarcode(barcode, userId)` -> Load lại JTable (`loadCartToTable()`).
  * **Luồng B (EDT - Bấm nút):** Gọi `cartDAO.updateCartItemQuantity(userId, productId, 1)` -> Load lại JTable (`loadCartToTable()`).
* **Hiện tượng lỗi xảy ra (Bug):** Gây xung đột dữ liệu trên bảng JTable. Do cả hai luồng cùng gọi `DefaultTableModel.setRowCount(0)` và đẩy dòng mới vào JTable một cách bất đồng bộ, bảng hiển thị có thể bị lỗi trùng lặp dữ liệu, mất hàng, hoặc ứng dụng bị crash do JTable bị vẽ lỗi (`NullPointerException` / `IndexOutOfBoundsException`).
* **Mức độ nghiêm trọng:** **HIGH (Cao)**.

---

### Kịch bản 2: Đăng ký giỏ hàng mới cho người dùng đồng thời (Race Condition: Duplicate Active Cart)
* **Mô tả:** Một khách hàng đăng nhập đồng thời trên hai thiết bị (hoặc kích hoạt giao dịch song song cực nhanh) lúc giỏ hàng của họ chưa tồn tại trong hệ thống.
* **Luồng thực thi song song:**
  * **Luồng A & Luồng B** cùng gọi `CartDAO.getCartIdAndActivate(userId)`.
  * **Bước 1:** Cả hai luồng cùng chạy câu lệnh SQL kiểm tra:
    ```sql
    SELECT CART_ID, STATUS FROM CART WHERE USER_ID = ? AND IS_DELETED = 0
    ```
    Vì là giỏ hàng mới, cả hai luồng đều nhận kết quả là rỗng (`rs.next() == false`).
  * **Bước 2:** Cả hai luồng đều chuyển sang bước chèn mới:
    ```sql
    INSERT INTO CART (USER_ID, STATUS, UPDATED_AT) VALUES (?, 'ACTIVE', SYSDATE)
    ```
* **Hiện tượng lỗi xảy ra (Bug):** Bảng `CART` sẽ có **2 bản ghi có trạng thái 'ACTIVE' cho cùng 1 USER_ID**. Khi khách hàng thêm đồ hoặc thanh toán, các truy vấn sau (vốn dùng `ROWNUM = 1` hoặc `SELECT MIN`) sẽ chỉ tương tác với 1 trong 2 giỏ hàng, khiến giỏ hàng còn lại bị "mồ côi", thất thoát dữ liệu và gây sai lệch nghiêm trọng về tiền bạc.
* **Mức độ nghiêm trọng:** **CRITICAL (Nghiêm trọng)**.

---

### Kịch bản 3: Đặt hàng đồng thời khi sản phẩm sắp hết hàng (Over-Selling / Race Condition)
* **Mô tả:** Sản phẩm X chỉ còn đúng 1 sản phẩm tồn kho (`STOCK_QUANTITY = 1`). Khách hàng A và khách hàng B cùng ấn nút xác nhận thanh toán đặt mua sản phẩm X tại cùng một thời điểm micro giây.
* **Luồng thực thi song song:**
  * **Luồng A (Kết nối A - sp_place_order):** Đọc số lượng tồn kho của sản phẩm X -> Kết quả là 1 -> Hợp lệ -> Tiếp tục tạo đơn hàng và trừ kho.
  * **Luồng B (Kết nối B - sp_place_order):** Đọc số lượng tồn kho của sản phẩm X gần như cùng lúc -> Kết quả vẫn đọc ra là 1 -> Hợp lệ -> Tiếp tục tạo đơn hàng và trừ kho.
* **Hiện tượng lỗi xảy ra (Bug):** Cả hai đơn hàng đều được phê duyệt thành công. Số lượng tồn kho sản phẩm X bị trừ thành **-1** (nếu Database không khóa ràng buộc kiểm tra số âm) hoặc hệ thống báo lỗi SQL từ chối ở kết nối B nhưng lúc đó giao diện người dùng có thể đã báo thành công, gây mất đồng nhất dữ liệu và thất thoát lòng tin khách hàng.
* **Mức độ nghiêm trọng:** **CRITICAL (Nghiêm trọng)**.

---

### Kịch bản 4: Trợ lý Gemini AI phản hồi chậm khi mạng yếu kết hợp thao tác liên tục
* **Mô tả:** Khách hàng spam nút "Gửi" tin nhắn chat liên tục trong tình trạng kết nối mạng Internet bị chập chờn hoặc phản hồi từ Google Gemini API bị trễ (> 5 giây).
* **Luồng thực thi song song:**
  * **Luồng A (SwingWorker 1):** Đang chạy ngầm hàm `geminiService.getChatResponse()` và chờ phản hồi HTTP.
  * **Luồng B (SwingWorker 2):** Khách hàng bằng cách nào đó gửi tiếp tin nhắn mới khi nút gửi chưa kịp disable hết hoặc phím Enter được gõ liên tục.
* **Hiện tượng lỗi xảy ra (Bug):** `chatHistory` (một cấu trúc `ArrayList` không an toàn luồng) bị chỉnh sửa đồng thời bởi nhiều luồng nền của `SwingWorker`. Gây lỗi `ConcurrentModificationException` làm treo hộp thoại Chatbot hoặc phản hồi từ AI bị đảo lộn thứ tự (tin nhắn gửi sau lại nhận được câu trả lời trước).
* **Mức độ nghiêm trọng:** **MEDIUM (Trung bình)**.

---

## 4. BẢNG TỔNG HỢP ĐÁNH GIÁ RỦI RO (RISK ASSESSMENT MATRIX)

| ID | Kịch bản kiểm thử | Tần suất xuất hiện | Mức độ ảnh hưởng | Xếp loại rủi ro |
|---|---|---|---|---|
| **TC-01** | Tranh chấp luồng Webcam và UI (Swing EDT) | Rất cao | Gây đơ app, sập giao diện | **Nghiêm trọng (High)** |
| **TC-02** | Trùng lặp tạo Active Cart | Trung bình | Sai lệch cấu trúc giỏ hàng | **Cực kỳ nguy hiểm (Critical)** |
| **TC-03** | Mua hàng đồng thời quá lượng tồn kho | Thấp | Bán quá số lượng thực tế | **Cực kỳ nguy hiểm (Critical)** |
| **TC-04** | Cạn kiệt Oracle Connection Session | Cao | Sập toàn bộ hệ thống cơ sở dữ liệu | **Cực kỳ nguy hiểm (Critical)** |
| **TC-05** | Spam tin nhắn Chatbot AI | Trung bình | Lỗi bộ nhớ chat, treo khung tư vấn | **Trung bình (Medium)** |

---

## 5. HƯỚNG DẪN XỬ LÝ LỖI AN TOÀN LUỒNG (MITIGATION BLUEPRINTS)

### 🛠️ Giải pháp cho TC-01 (Lỗi Swing EDT của Webcam)
Bao bọc toàn bộ các lệnh cập nhật giao diện Swing trong `xuLyQuetBarcodeBanHang()` vào phương thức `SwingUtilities.invokeLater()` để chuyển tác vụ vẽ đồ họa về đúng luồng EDT:
```java
// Sửa đổi trong run() hoặc xuLyQuetBarcodeBanHang()
SwingUtilities.invokeLater(() -> {
    txtMaVach.setText(barcode);
    txtTenSP.setText(prod.getName());
    // ... Cập nhật các component khác ...
    loadCartToTable(); 
});
```

### 🛠️ Giải pháp cho TC-02 (Lỗi Trùng lặp Active Cart)
Áp dụng cơ chế **Khóa phân tán mức dòng (Row-Level Locking)** hoặc sử dụng tính năng đồng bộ hóa của Java (**Synchronized**) ở tầng Service/DAO, tốt nhất là đặt ràng buộc duy nhất (Unique Constraint) trong Oracle DB cho cặp `(USER_ID, STATUS)` khi status là `'ACTIVE'`.
Hoặc viết câu lệnh kiểm tra giỏ hàng và chèn mới gộp chung vào 1 Transaction duy nhất với mức cô lập cao (Serializable) hoặc sử dụng câu lệnh `MERGE INTO` trong Oracle.

### 🛠️ Giải pháp cho TC-03 (Lỗi Over-Selling tồn kho)
Trong Procedure `sp_place_order` trên Oracle Database, bắt buộc phải dùng mệnh đề **`FOR UPDATE`** khi kiểm tra hàng tồn kho để khóa dòng dữ liệu của sản phẩm đó lại, ép các giao dịch đồng thời khác phải xếp hàng chờ:
```sql
-- Thêm FOR UPDATE để khóa dòng sản phẩm đang mua
SELECT STOCK_QUANTITY INTO v_stock 
FROM PRODUCT 
WHERE PRODUCT_ID = p_product_id 
FOR UPDATE;
```

### 🛠️ Giải pháp cho TC-04 (Cạn kiệt Connection)
Tích hợp thư viện **HikariCP** vào dự án để quản lý Connection Pool. Thay vì tạo mới kết nối liên tục, hãy cấu hình lại `ConnectionUtils.java` để mượn và trả kết nối từ Pool:
```java
// Sử dụng HikariDataSource để tối ưu hóa kết nối đồng thời
private static HikariDataSource ds;
static {
    HikariConfig config = new HikariConfig();
    config.setJdbcUrl("jdbc:oracle:thin:@localhost:1521:orcl");
    config.setUsername("ADMINMARATHON");
    config.setPassword("Admin123");
    config.setMaximumPoolSize(20); // Giới hạn tối đa 20 kết nối đồng thời chia sẻ nhau
    ds = new HikariDataSource(config);
}
public static Connection getMyConnection() throws SQLException {
    return ds.getConnection();
}
```

---
*Báo cáo được biên soạn chi tiết nhằm phục vụ công tác nâng cấp và tối ưu hóa hệ thống. Bạn có thể sử dụng báo cáo này làm tài liệu tham khảo chính xác để tiến hành chỉnh sửa mã nguồn sau này.*
