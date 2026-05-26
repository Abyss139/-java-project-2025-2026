--Trigger 1
CREATE OR REPLACE TRIGGER TRG_SMART_LOYALTY_POINT_WITH_TIER
AFTER UPDATE OF STATUS ON ORDERS
FOR EACH ROW
DECLARE
    v_current_points  NUMBER(10) := 0;
    v_base_points     NUMBER(10);
    v_multiplier      NUMBER(5,2);
    v_final_points    NUMBER(10);
    v_new_total       NUMBER(10);
    v_tier_info       VARCHAR2(200);
BEGIN
    -- Chỉ kích hoạt khi đơn hàng chính thức chuyển sang trạng thái DELIVERED
    IF :NEW.STATUS = 'DELIVERED' AND :OLD.STATUS <> 'DELIVERED' THEN

        -- Lấy tổng điểm tích lũy hiện tại của khách hàng
        BEGIN
            SELECT TOTAL_POINTS
            INTO   v_current_points
            FROM   LOYALTY_POINT
            WHERE  USER_ID = :NEW.USER_ID;
        EXCEPTION
            WHEN NO_DATA_FOUND THEN
                v_current_points := 0;
        END;

        -- Tính điểm cơ bản (100,000 VND = 1 điểm cơ bản)
        v_base_points := FLOOR(:NEW.TOTAL / 100000);

        -- Gọi Function của bạn để lấy chuỗi thông tin phân hạng hiện tại
        v_tier_info := fn_get_user_loyalty_tier(:NEW.USER_ID);

        -- Xác định hệ số nhân dựa trên từ khóa hạng chứa trong chuỗi kết quả trả về
        v_multiplier := CASE
                    WHEN v_tier_info LIKE 'KIM CƯƠNG%' THEN 3.0
                    WHEN v_tier_info LIKE 'VÀNG%'      THEN 2.0
                    WHEN v_tier_info LIKE 'BẠC%'       THEN 1.5
                    ELSE                                    1.0
                END;

        -- Tính toán số điểm thực tế nhận được sau khi nhân hệ số và tổng điểm mới
        v_final_points := FLOOR(v_base_points * v_multiplier);
        v_new_total    := v_current_points + v_final_points;

        -- Thực hiện cập nhật cộng dồn hoặc khởi tạo mới bản ghi điểm thưởng
        UPDATE LOYALTY_POINT
        SET    TOTAL_POINTS = v_new_total,
               UPDATED_AT   = SYSDATE
        WHERE  USER_ID = :NEW.USER_ID;

        IF SQL%ROWCOUNT = 0 THEN
            INSERT INTO LOYALTY_POINT (USER_ID, TOTAL_POINTS, UPDATED_AT)
            VALUES (:NEW.USER_ID, v_final_points, SYSDATE);
        END IF;

    END IF;
END;
/

--trigger 2
CREATE OR REPLACE TRIGGER TRG_SYNC_CART_PRICE_ON_PROMOTION_CHANGE
AFTER UPDATE OF IS_ACTIVE ON PROMOTION
FOR EACH ROW
DECLARE
    v_new_price NUMBER(18,2);
    -- Cursor 1 — duyệt qua tất cả sản phẩm thuộc chương trình KM
    CURSOR c_promo_products IS
        SELECT PRODUCT_ID
        FROM   PROMOTION_PRODUCT
        WHERE  PROMOTION_ID = :NEW.PROMOTION_ID;
    -- Cursor 2 — duyệt qua các cart item đang active chứa sản phẩm đó
    CURSOR c_cart_items(p_product_id NUMBER) IS
        SELECT ci.CART_ITEM_ID,
               ci.QUANTITY
        FROM   CART_ITEM ci
        JOIN   CART     c  ON ci.CART_ID = c.CART_ID
        WHERE  ci.PRODUCT_ID = p_product_id
          AND  c.STATUS      = 'ACTIVE'
          AND  c.IS_DELETED  = 0;
BEGIN
    -- Bỏ qua nếu trạng thái không thay đổi
    IF :NEW.IS_ACTIVE = :OLD.IS_ACTIVE THEN
        RETURN;
    END IF;
    -- Vòng lặp ngoài — duyệt từng sản phẩm trong chương trình KM
    FOR r_prod IN c_promo_products LOOP
        -- Gọi Function lấy giá hiệu lực mới (đã tính/bỏ KM tùy IS_ACTIVE)
        v_new_price := fn_get_product_effective_price(r_prod.PRODUCT_ID);
        --  Vòng lặp trong — cập nhật lại giỏ hàng của từng khách
        FOR r_item IN c_cart_items(r_prod.PRODUCT_ID) LOOP
            BEGIN
                UPDATE CART_ITEM
                SET    TOTAL = r_item.QUANTITY * v_new_price
                WHERE  CART_ITEM_ID = r_item.CART_ITEM_ID;
            EXCEPTION
                WHEN OTHERS THEN NULL;
            END;
        END LOOP;
    END LOOP;
END;
/

-- Trigger 3: Tự động cập nhật trạng thái sản phẩm khi hết hàng --> tránh hiển thị sản phẩm
CREATE OR REPLACE TRIGGER TRG_AUTO_DISABLE_OUT_OF_STOCK_PRODUCT
BEFORE UPDATE OF STOCK_QUANTITY ON PRODUCT
FOR EACH ROW
BEGIN
    -- Khi tồn kho về 0 → tự động ẩn sản phẩm
    IF :NEW.STOCK_QUANTITY = 0 AND :OLD.STOCK_QUANTITY > 0 THEN
        :NEW.STATUS     := 0;
        :NEW.UPDATED_AT := SYSDATE;

    -- Khi nhập kho trở lại (từ 0 lên > 0) → tự động mở bán lại
    ELSIF :NEW.STOCK_QUANTITY > 0 AND :OLD.STOCK_QUANTITY = 0 THEN
        :NEW.STATUS     := 1;
        :NEW.UPDATED_AT := SYSDATE;
    END IF;
END;
/

--Trigger 4
CREATE OR REPLACE TRIGGER TRG_PAYMENT_SUCCESS_UPDATE_ORDER
AFTER UPDATE OF PAYMENT_STATUS ON PAYMENT
FOR EACH ROW
BEGIN
    -- Khi trạng thái thanh toán chuyển sang 'PAID'
    IF :NEW.PAYMENT_STATUS = 'PAID' AND :OLD.PAYMENT_STATUS <> 'PAID' THEN

        -- KIỂM TRA: Nếu là thanh toán Online (Banking, Ví điện tử,... không phải COD)
        -- thì mới chuyển đơn hàng sang CONFIRMED.
        IF UPPER(:NEW.PAYMENT_METHOD) <> 'COD' THEN
            UPDATE ORDERS
            SET STATUS = 'CONFIRMED',
                UPDATED_AT = SYSDATE
            WHERE ORDER_ID = :NEW.ORDER_ID;
        END IF;

    END IF;
END;
/
-- trigger 5
CREATE OR REPLACE TRIGGER TRG_ORDER_DELIVERED_UPDATE_COD_PAYMENT
AFTER UPDATE OF STATUS ON ORDERS
FOR EACH ROW
BEGIN

    IF :NEW.STATUS = 'DELIVERED' AND :OLD.STATUS <> 'DELIVERED' THEN

        -- Cập nhật trạng thái thanh toán đối với các đơn hàng sử dụng phương thức COD
        UPDATE PAYMENT
        SET PAYMENT_STATUS = 'PAID',
            PAID_AT        = SYSDATE,
            UPDATED_AT     = SYSDATE
        WHERE ORDER_ID       = :NEW.ORDER_ID
          AND UPPER(PAYMENT_METHOD) = 'COD'
          AND PAYMENT_STATUS = 'PENDING';

    END IF;
END;
/
--Trigger 6
CREATE OR REPLACE TRIGGER TRG_PREVENT_PAYMENT_BEFORE_ORDER_DETAIL
BEFORE INSERT ON PAYMENT
FOR EACH ROW
DECLARE
    v_count NUMBER;
BEGIN
    SELECT COUNT(*) INTO v_count
    FROM ORDER_DETAIL
    WHERE ORDER_ID = :NEW.ORDER_ID;

    IF v_count = 0 THEN
        RAISE_APPLICATION_ERROR(-20011, 'Lỗi hệ thống: Không thể thanh toán cho đơn hàng trống (chưa có sản phẩm)!');
    END IF;
END;
/

--Trigger 7
CREATE OR REPLACE TRIGGER TRG_CART_QUANTITY_LIMIT
BEFORE INSERT OR UPDATE ON CART_ITEM
FOR EACH ROW
DECLARE
    v_current_stock NUMBER;
BEGIN

    BEGIN
        SELECT STOCK_QUANTITY INTO v_current_stock
        FROM PRODUCT
        WHERE PRODUCT_ID = :NEW.PRODUCT_ID;
    EXCEPTION
        WHEN NO_DATA_FOUND THEN
            v_current_stock := 0;
    END;

    IF :NEW.QUANTITY > NVL(v_current_stock, 0) THEN
        RAISE_APPLICATION_ERROR(-20007, 'Sản phẩm này hiện tại trong kho không đủ số lượng bạn yêu cầu! (Hiện còn: ' || NVL(v_current_stock, 0) || ')');
    END IF;
END;
/

--Trigger 8
CREATE OR REPLACE TRIGGER TRG_PREVENT_DUP_PROMO_PRODUCT
BEFORE INSERT ON PROMOTION_PRODUCT
FOR EACH ROW
DECLARE
    v_count NUMBER;
BEGIN
    -- Chỉ chặn khi sản phẩm đang nằm trong 1 chương trình KM khác đang có hiệu lực
    SELECT COUNT(*) INTO v_count
    FROM PROMOTION_PRODUCT pp
    JOIN PROMOTION p ON pp.PROMOTION_ID = p.PROMOTION_ID
    WHERE pp.PRODUCT_ID = :NEW.PRODUCT_ID
      AND p.IS_ACTIVE = 1
      AND p.IS_DELETED = 0
      AND SYSDATE BETWEEN p.START_AT AND p.END_AT;

    IF v_count > 0 THEN
        RAISE_APPLICATION_ERROR(-20003, 'Thao tác thất bại: Sản phẩm này đang được áp dụng ở một chương trình khuyến mãi active khác!');
    END IF;
END;
/

--Trigger 9
CREATE OR REPLACE TRIGGER TRG_CHECK_ORDER_AFTER_BIRTH
BEFORE INSERT OR UPDATE ON ORDERS
FOR EACH ROW
DECLARE
    v_birth_date DATE;
BEGIN
    SELECT BIRTH INTO v_birth_date
    FROM APP_USER
    WHERE USER_ID = :NEW.USER_ID;

    -- Đổi <= sang < để cho phép đặt hàng vào đúng ngày sinh nhật
    IF v_birth_date IS NOT NULL THEN
        IF TRUNC(NVL(:NEW.CREATED_AT, SYSDATE)) < TRUNC(v_birth_date) THEN
            RAISE_APPLICATION_ERROR(-20015, 'Lỗi nghiệp vụ: Ngày đặt hàng không thể diễn ra trước ngày sinh của khách hàng!');
        END IF;
    END IF;

EXCEPTION
    WHEN NO_DATA_FOUND THEN
        NULL;
END;
/


--Trigger 10
CREATE OR REPLACE TRIGGER TRG_PREVENT_PRICE_CHANGE_ON_ACTIVE_ORDER
BEFORE UPDATE OF PRICE ON PRODUCT
FOR EACH ROW
DECLARE
    v_active_order_count NUMBER;
BEGIN
    -- Chỉ kiểm tra khi giá thực sự thay đổi
    IF :NEW.PRICE <> :OLD.PRICE THEN

        -- Đếm số đơn hàng đang hoạt động có chứa sản phẩm này
        SELECT COUNT(*)
        INTO   v_active_order_count
        FROM   ORDER_DETAIL od
        JOIN   ORDERS o ON od.ORDER_ID = o.ORDER_ID
        WHERE  od.PRODUCT_ID = :NEW.PRODUCT_ID
          AND  o.STATUS IN (
                   'PENDING', 'CONFIRMED', 'PROCESSING', 'SHIPPING'
               )
          AND  o.IS_DELETED = 0;

        IF v_active_order_count > 0 THEN
            RAISE_APPLICATION_ERROR(
                -20020,
                'Không thể thay đổi giá sản phẩm "' || :OLD.NAME || '"! ' ||
                'Hiện có ' || v_active_order_count || ' đơn hàng đang xử lý ' ||
                'chứa sản phẩm này. Vui lòng chờ đơn hàng hoàn tất hoặc hủy ' ||
                'trước khi điều chỉnh giá.'
            );
        END IF;

    END IF;
END;
/

--Trigger 11
CREATE OR REPLACE TRIGGER TRG_BLOCK_SUSPICIOUS_ORDER_SPIKE
BEFORE INSERT ON ORDERS
FOR EACH ROW
DECLARE
    v_order_count_10min NUMBER;
    v_user_name         VARCHAR2(255);
BEGIN
    BEGIN
        SELECT FULL_NAME
        INTO   v_user_name
        FROM   APP_USER
        WHERE  USER_ID = :NEW.USER_ID;
    EXCEPTION
        WHEN NO_DATA_FOUND THEN
            v_user_name := 'UNKNOWN';
    END;

    IF (:NEW.SHIPPING_ADDRESS IS NOT NULL AND UPPER(:NEW.SHIPPING_ADDRESS) LIKE '%TẠI QUẦY%')
       OR UPPER(v_user_name) LIKE '%KHÁCH VÃNG LAI%'
       OR UPPER(v_user_name) LIKE '%KHÁCH LẺ%'
    THEN
        RETURN; -- Thoát trigger sớm, không chặn giao dịch tại quầy
    END IF;

    -- 3. Áp dụng cơ chế đếm số đơn hàng chống spam đối với khách mua online thông thường
    SELECT COUNT(*)
    INTO   v_order_count_10min
    FROM   ORDERS
    WHERE  USER_ID    = :NEW.USER_ID
      AND  IS_DELETED = 0
      AND  CREATED_AT >= SYSDATE - INTERVAL '10' MINUTE;

    IF v_order_count_10min >= 4 THEN
        RAISE_APPLICATION_ERROR(
            -20030,
            'Đặt hàng quá nhanh! Vui lòng thử lại sau 10 phút.'
        );
    END IF;
END;
/

--trigger 12
CREATE OR REPLACE TRIGGER TRG_RESTORE_STOCK_ON_CANCEL
AFTER UPDATE OF STATUS ON ORDERS
FOR EACH ROW
BEGIN
    -- Nếu đơn hàng bị chuyển trạng thái thành CANCELLED
    IF :NEW.STATUS = 'CANCELLED' AND :OLD.STATUS <> 'CANCELLED' THEN

        -- Duyệt qua các món trong đơn và cộng trả lại kho an toàn
        UPDATE PRODUCT p
        SET p.STOCK_QUANTITY = p.STOCK_QUANTITY + NVL((
            SELECT od.QUANTITY
            FROM ORDER_DETAIL od
            WHERE od.PRODUCT_ID = p.PRODUCT_ID AND od.ORDER_ID = :NEW.ORDER_ID
        ), 0)
        WHERE p.PRODUCT_ID IN (
            SELECT od.PRODUCT_ID FROM ORDER_DETAIL od WHERE od.ORDER_ID = :NEW.ORDER_ID
        );

    END IF;
END;
/
--trigger 13
CREATE OR REPLACE TRIGGER TRG_CHECK_STOCK_BEFORE_ORDER
BEFORE INSERT ON ORDER_DETAIL
FOR EACH ROW
DECLARE
    v_stock NUMBER;
BEGIN
    -- 1. Khóa dòng và lấy số lượng tồn kho mới nhất
    SELECT STOCK_QUANTITY INTO v_stock
    FROM PRODUCT
    WHERE PRODUCT_ID = :NEW.PRODUCT_ID
    FOR UPDATE;

    -- 2. Kiểm tra tồn kho
    IF v_stock < :NEW.QUANTITY THEN
        RAISE_APPLICATION_ERROR(-20011,
            'Lỗi: Sản phẩm ID ' || :NEW.PRODUCT_ID ||
            ' không đủ tồn kho (Yêu cầu: ' || :NEW.QUANTITY ||
            ', Hiện có: ' || v_stock || ').');
    END IF;

    -- 3. Trực tiếp cập nhật trừ kho ngay tại đây
    UPDATE PRODUCT
    SET STOCK_QUANTITY = STOCK_QUANTITY - :NEW.QUANTITY
    WHERE PRODUCT_ID = :NEW.PRODUCT_ID;
END;
/

--trigger 14
CREATE OR REPLACE TRIGGER TRG_PREVENT_DUPLICATE_REVIEW
BEFORE INSERT ON REVIEW
FOR EACH ROW
DECLARE
    v_count NUMBER;
    v_status VARCHAR2(30);
BEGIN
    -- 1. Kiểm tra trạng thái đơn hàng
    SELECT STATUS INTO v_status
    FROM ORDERS
    WHERE ORDER_ID = :NEW.ORDER_ID;

    IF v_status <> 'DELIVERED' THEN
        RAISE_APPLICATION_ERROR(-20056, 'Thao tác thất bại: Bạn chỉ có thể đánh giá sản phẩm sau khi đơn hàng đã được giao thành công!');
    END IF;

    -- 2. Kiểm tra trùng lặp đánh giá
    SELECT COUNT(*) INTO v_count
    FROM REVIEW
    WHERE USER_ID   = :NEW.USER_ID
      AND PRODUCT_ID = :NEW.PRODUCT_ID
      AND ORDER_ID   = :NEW.ORDER_ID
      AND IS_DELETED = 0;

    IF v_count > 0 THEN
        RAISE_APPLICATION_ERROR(-20055,
            'Bạn đã đánh giá sản phẩm này cho đơn hàng #' || :NEW.ORDER_ID ||
            ' rồi! Mỗi sản phẩm trong một đơn hàng chỉ được đánh giá một lần.');
    END IF;
END;
/
--trigger 16
CREATE OR REPLACE TRIGGER TRG_AUTO_DEACTIVATE_EXPIRED_COUPON
BEFORE INSERT OR UPDATE ON COUPON
FOR EACH ROW
BEGIN
    -- 1. Ngăn kích hoạt lại coupon đã hết hạn (Báo lỗi cho admin biết)
    IF :NEW.IS_ACTIVE = 1 AND :NEW.END_AT < SYSDATE THEN
        RAISE_APPLICATION_ERROR(-20070,
            'Không thể kích hoạt mã giảm giá "' || :NEW.CODE ||
            '"! Mã này đã hết hạn từ ngày ' ||
            TO_CHAR(:NEW.END_AT, 'DD/MM/YYYY') || '.');
    END IF;

    -- 2. Tự động tắt kích hoạt nếu coupon hết hạn tự nhiên
    IF :NEW.END_AT < SYSDATE THEN
        :NEW.IS_ACTIVE := 0;
    END IF;
END;
/




