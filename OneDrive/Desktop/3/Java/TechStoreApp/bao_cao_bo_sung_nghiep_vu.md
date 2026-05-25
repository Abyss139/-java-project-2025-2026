# BÁO CÁO BỔ SUNG: KIỂM THỬ PHÂN TÍCH LOGIC NGHIỆP VỤ (BUSINESS LOGIC AUDIT REPORT)
**Dự án:** Hệ thống Quản lý Cửa hàng Công nghệ (TechStoreApp - SmartHub)
**Vai trò:** Chuyên viên Kiểm thử Nghiệp vụ & Kiến trúc Hệ thống (Senior Business Logic Auditor)
**Ngày thực hiện:** 25/05/2026

---

## 1. TỔNG QUAN
Báo cáo này tập trung phân tích sâu vào **quy trình nghiệp vụ lõi (Core Business Logic Flows)** liên quan đến mua bán hàng, tính điểm thành viên, áp dụng chương trình khuyến mãi, và các quy tắc ràng buộc (Triggers) trong cơ sở dữ liệu. Báo cáo không tính các lỗi kết nối vật lý, chỉ tập trung vào các lỗi xử lý nghiệp vụ sai và điểm nghẽn hệ thống (Logic Bottlenecks).

---

## 2. CHI TIẾT 4 LỖI NGHIỆP VỤ & ĐIỂM NGHẼN LOGIC NGIÊM TRỌNG

### Lỗi 1: Hệ thống tích điểm bị "liệt" hệ số nhân cho thành viên VIP (Trigger 8)
* **Trigger phát hiện:** `TRG_SMART_LOYALTY_POINT_WITH_TIER`
* **Mô tả kỹ thuật:**
  Trigger sử dụng biến `v_tier_info := fn_get_user_loyalty_tier(:NEW.USER_ID);` để lấy hạng của người dùng. Sau đó, nó thực hiện so khớp:
  ```sql
  v_multiplier := CASE v_tier_info
                      WHEN 'KIM CƯƠNG' THEN 3.0
                      WHEN 'VÀNG'      THEN 2.0
                      WHEN 'BẠC'       THEN 1.5
                      ELSE                  1.0
                  END;
  ```
* **Lỗ hổng logic (Bug):**
  Hàm `fn_get_user_loyalty_tier` thực chất trả về một chuỗi liên kết phân tách bởi dấu gạch đứng chứa thông tin tiến trình của khách hàng, ví dụ: `"KIM CƯƠNG | 5200 | 10000 | Đã đạt mốc"`.
  Do đó, `v_tier_info` sẽ **không bao giờ khớp chính xác** với chuỗi `'KIM CƯƠNG'`, `'VÀNG'` hay `'BẠC'`. Mọi khách hàng VIP dù hạng cao đến đâu cũng luôn bị rơi vào nhánh `ELSE` và chỉ nhận hệ số nhân mặc định là **1.0x** (bằng khách thường).
* **Hướng xử lý:** Thay đổi cách so khớp bằng `LIKE` hoặc hàm cắt chuỗi để lấy ra tên hạng ở đầu chuỗi:
  ```sql
  v_multiplier := CASE 
                      WHEN v_tier_info LIKE 'KIM CƯƠNG%' THEN 3.0
                      WHEN v_tier_info LIKE 'VÀNG%'      THEN 2.0
                      WHEN v_tier_info LIKE 'BẠC%'       THEN 1.5
                      ELSE                                    1.0
                  END;
  ```

---

### Lỗi 2: Chặn thanh toán tại quầy (POS) do quy tắc Spam đơn hàng (Trigger 9)
* **Trigger phát hiện:** `TRG_BLOCK_SUSPICIOUS_ORDER_SPIKE`
* **Mô tả kỹ thuật:**
  Để ngăn chặn spam đơn hàng online, trigger giới hạn mỗi người dùng chỉ được tạo tối đa 3 đơn hàng trong vòng 10 phút:
  ```sql
  SELECT COUNT(*) INTO v_order_count_10min FROM ORDERS
  WHERE USER_ID = :NEW.USER_ID AND CREATED_AT >= SYSDATE - INTERVAL '10' MINUTE;
  
  IF v_order_count_10min >= 4 THEN
      RAISE_APPLICATION_ERROR(-20030, 'Đặt hàng quá nhanh!...');
  END IF;
  ```
* **Lỗ hổng logic (Bug):**
  Tại quầy bán hàng trực tiếp (POS) của cửa hàng, khi có lượng lớn khách vãng lai mua hàng lẻ, nhân viên thu ngân thường chọn chung tài khoản mặc định là **"Khách Vãng Lai"** (thường có một `USER_ID` cố định trong hệ thống) để tạo hóa đơn bán nhanh.
  Khi cửa hàng đông khách, việc thu ngân thanh toán liên tiếp quá 3 hóa đơn cho "Khách Vãng Lai" trong 10 phút sẽ lập tức kích hoạt trigger này và **khóa chặt toàn bộ hệ thống bán hàng tại quầy**, khiến cửa hàng không thể tiếp tục bán lẻ.
* **Hướng xử lý:** Bỏ qua quy tắc chặn spam đối với tài khoản Khách Vãng Lai đặc biệt (ví dụ: `USER_ID = 1` hoặc ID cụ thể của Khách Vãng Lai), hoặc chỉ áp dụng quy tắc này đối với đơn hàng Online (`SHIPPING_ADDRESS` khác địa chỉ tại quầy).
  ```sql
  -- Loại trừ tài khoản Khách Vãng Lai (ví dụ ID là 1) khỏi bộ lọc chặn spam
  IF :NEW.USER_ID <> 1 THEN
      -- Thực hiện đếm và chặn spam đơn hàng online
  END IF;
  ```

---

### Lỗi 3: Điểm nghẽn không thể cập nhật giá sản phẩm gốc (Trigger 7)
* **Trigger phát hiện:** `TRG_PREVENT_PRICE_CHANGE_ON_ACTIVE_ORDER`
* **Mô tả kỹ thuật:**
  Trigger chặn hoàn toàn việc quản trị viên cập nhật thay đổi giá bán gốc của sản phẩm (`PRODUCT.PRICE`) nếu sản phẩm đó đang tồn tại trong bất kỳ đơn hàng nào có trạng thái xử lý (`PENDING`, `CONFIRMED`, `PROCESSING`, `SHIPPING`).
* **Lỗ hổng logic (Bug):**
  Trong nghiệp vụ bán hàng thực tế, giá của sản phẩm tại thời điểm mua của khách hàng đã được lưu trữ độc lập và cố định ở trường `PRICE` của bảng `ORDER_DETAIL`. Việc thay đổi giá gốc trên bảng `PRODUCT` hoàn toàn không ảnh hưởng tới giá trị của các hóa đơn cũ đang xử lý.
  Nếu sản phẩm đó là sản phẩm bán chạy (hot-trend) và luôn có đơn hàng phát sinh liên tục trong trạng thái chờ giao, quản trị viên sẽ **không bao giờ có thể điều chỉnh giá bán gốc** của sản phẩm đó để chạy chương trình tăng/giảm giá mới. Đây là một điểm nghẽn nghiệp vụ cực kỳ vô lý.
* **Hướng xử lý:** **Vô hiệu hóa (DISABLE) hoặc XÓA hoàn toàn Trigger 7**, vì giá mua lịch sử đã được bảo vệ an toàn tại bảng `ORDER_DETAIL` chứ không tham chiếu trực tiếp đến bảng `PRODUCT` sau khi đặt hàng.

---

### Lỗi 4: Lên lịch Khuyến mãi chồng chéo trong tương lai (Trigger 5)
* **Trigger phát hiện:** `TRG_PREVENT_DUP_PROMO_PRODUCT`
* **Mô tả kỹ thuật:**
  Trigger dùng để chặn một sản phẩm không được áp dụng đồng thời hai chương trình khuyến mãi đang chạy:
  ```sql
  SELECT COUNT(*) INTO v_count FROM PROMOTION_PRODUCT pp
  JOIN PROMOTION p ON pp.PROMOTION_ID = p.PROMOTION_ID
  WHERE pp.PRODUCT_ID = :NEW.PRODUCT_ID
    AND p.IS_ACTIVE = 1
    AND SYSDATE BETWEEN p.START_AT AND p.END_AT;
  ```
* **Lỗ hổng logic (Bug):**
  Trigger chỉ kiểm tra điều kiện tại thời điểm hôm nay (`SYSDATE`). 
  Nếu quản trị viên lên lịch tạo trước 2 chiến dịch khuyến mãi khác nhau cho tuần sau (ví dụ: Chiến dịch A chạy từ ngày 01/06 đến 05/06 và Chiến dịch B chạy từ 03/06 đến 08/06 cho cùng sản phẩm X), trigger sẽ **hoàn toàn bỏ qua** (vì `SYSDATE` hôm nay là 25/05, chưa thuộc khung thời gian nào).
  Khi đến tuần sau, cả hai chiến dịch cùng kích hoạt đồng thời, sản phẩm X sẽ bị áp dụng chồng chéo 2 loại khuyến mãi, dẫn đến xung đột tính giá hoặc thất thoát doanh thu của cửa hàng.
* **Hướng xử lý:** Kiểm tra sự chồng chéo khoảng thời gian thực tế giữa chiến dịch mới và các chiến dịch cũ được lên lịch, thay vì chỉ kiểm tra ngày hiện tại (`SYSDATE`):
  ```sql
  -- Lấy ngày bắt đầu và kết thúc của khuyến mãi mới đang chèn
  SELECT START_AT, END_AT INTO v_new_start, v_new_end 
  FROM PROMOTION WHERE PROMOTION_ID = :NEW.PROMOTION_ID;

  -- Kiểm tra sự giao thoa khoảng thời gian chéo
  SELECT COUNT(*) INTO v_count
  FROM PROMOTION_PRODUCT pp
  JOIN PROMOTION p ON pp.PROMOTION_ID = p.PROMOTION_ID
  WHERE pp.PRODUCT_ID = :NEW.PRODUCT_ID
    AND p.IS_DELETED = 0
    AND p.IS_ACTIVE = 1
    AND (
        (v_new_start BETWEEN p.START_AT AND p.END_AT) OR 
        (v_new_end BETWEEN p.START_AT AND p.END_AT) OR
        (p.START_AT BETWEEN v_new_start AND v_new_end)
    );
  ```

---

## 3. BẢNG TỔNG HỢP LỖI NGHIỆP VỤ & HỆ QUẢ THỰC TẾ

| ID | Trigger liên quan | Nghiệp vụ ảnh hưởng | Hệ quả thực tế | Mức độ nghiêm trọng |
|---|---|---|---|---|
| **BUG-01** | `TRG_SMART_LOYALTY_POINT_WITH_TIER` | Tích điểm thành viên | Khách hàng VIP bị tính hệ số tích điểm 1.0x bằng khách thường | **HIGH (Cao)** |
| **BUG-02** | `TRG_BLOCK_SUSPICIOUS_ORDER_SPIKE` | Bán lẻ tại quầy (POS) | Thu ngân bị khóa thanh toán sau đơn thứ 4 cho khách vãng lai | **CRITICAL (Nghiêm trọng)** |
| **BUG-03** | `TRG_PREVENT_PRICE_CHANGE_ON_ACTIVE_ORDER` | Quản lý kho sản phẩm | Admin bị giam chân, không thể đổi giá bán sản phẩm hot-trend | **HIGH (Cao)** |
| **BUG-04** | `TRG_PREVENT_DUP_PROMO_PRODUCT` | Lên lịch khuyến mãi | Xảy ra lỗi chồng chéo nhiều loại giá giảm cùng lúc trong tương lai | **HIGH (Cao)** |

---
*Báo cáo bổ sung này tập trung hoàn toàn vào tính đúng đắn của logic phần mềm và các kịch bản sử dụng thực tế của cửa hàng. Bạn có thể sử dụng các chỉ dẫn trên để tiến hành chỉnh sửa mã nguồn Trigger tối ưu nhất.*
