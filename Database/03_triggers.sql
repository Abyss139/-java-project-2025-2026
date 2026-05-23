--Trigger 1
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
--Trigger 2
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

--Trigger 3
CREATE OR REPLACE TRIGGER TRG_CART_QUANTITY_LIMIT
BEFORE INSERT OR UPDATE ON CART_ITEM
FOR EACH ROW
DECLARE
    v_current_stock NUMBER;
BEGIN
    SELECT STOCK_QUANTITY INTO v_current_stock
    FROM PRODUCT
    WHERE PRODUCT_ID = :NEW.PRODUCT_ID;

    IF :NEW.QUANTITY > NVL(v_current_stock, 0) THEN
        RAISE_APPLICATION_ERROR(-20007, 'Sản phẩm này hiện tại trong kho không đủ số lượng bạn yêu cầu!');
    END IF;
END;
/

--Trigger 4
CREATE OR REPLACE TRIGGER TRG_PREVENT_DUP_PROMO_PRODUCT
BEFORE INSERT ON PROMOTION_PRODUCT
FOR EACH ROW
DECLARE
    v_count NUMBER;
BEGIN
    SELECT COUNT(*) INTO v_count
    FROM PROMOTION_PRODUCT
    WHERE PRODUCT_ID = :NEW.PRODUCT_ID;

    IF v_count > 0 THEN
        RAISE_APPLICATION_ERROR(-20003, 'Thao tác thất bại: Sản phẩm này đã được áp dụng ở một chương trình khuyến mãi khác!');
    END IF;
END;
/

--Trigger 5
CREATE OR REPLACE TRIGGER TRG_CHECK_ORDER_AFTER_BIRTH
BEFORE INSERT OR UPDATE ON ORDERS
FOR EACH ROW
DECLARE
    v_birth_date DATE;
BEGIN
    -- 1. Lấy ngày sinh (BIRTH) của User từ bảng APP_USER
    SELECT BIRTH INTO v_birth_date
    FROM APP_USER
    WHERE USER_ID = :NEW.USER_ID;

    -- 2. Kiểm tra điều kiện logic: Sinh ra rồi mới được đặt hàng!
    -- Chặn khi: Ngày đặt hàng (CREATED_AT) NHỎ HƠN HOẶC BẰNG Ngày sinh (BIRTH)
    IF v_birth_date IS NOT NULL THEN
        IF TRUNC(NVL(:NEW.CREATED_AT, SYSDATE)) <= TRUNC(v_birth_date) THEN
            RAISE_APPLICATION_ERROR(-20015, 'Lỗi nghiệp vụ: Ngày đặt hàng không thể diễn ra trước hoặc cùng ngày sinh của khách hàng!');
        END IF;
    END IF;

EXCEPTION
    WHEN NO_DATA_FOUND THEN
        NULL;
END;
/


--Trigger 6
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
--Trigger 7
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


--Trigger 8
CREATE OR REPLACE TRIGGER TRG_BLOCK_SUSPICIOUS_ORDER_SPIKE
BEFORE INSERT ON ORDERS
FOR EACH ROW
DECLARE
    v_order_count_10min NUMBER;
BEGIN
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

--trigger 9
CREATE OR REPLACE TRIGGER TRG_DEDUCT_STOCK_ON_ORDER
AFTER INSERT ON ORDER_DETAIL
FOR EACH ROW
BEGIN
    -- Cứ mỗi dòng sản phẩm được chèn vào hóa đơn, lập tức trừ số lượng tồn kho của sản phẩm đó
    UPDATE PRODUCT
    SET STOCK_QUANTITY = STOCK_QUANTITY - :NEW.QUANTITY
    WHERE PRODUCT_ID = :NEW.PRODUCT_ID;
END;
/

--trigger 10
CREATE OR REPLACE TRIGGER TRG_RESTORE_STOCK_ON_CANCEL
AFTER UPDATE OF STATUS ON ORDERS
FOR EACH ROW
BEGIN
    -- Nếu đơn hàng bị chuyển trạng thái thành CANCELLED
    IF :NEW.STATUS = 'CANCELLED' AND :OLD.STATUS <> 'CANCELLED' THEN

        -- Duyệt qua các món trong đơn và cộng trả lại kho
        UPDATE PRODUCT p
        SET p.STOCK_QUANTITY = p.STOCK_QUANTITY + (
            SELECT od.QUANTITY
            FROM ORDER_DETAIL od
            WHERE od.PRODUCT_ID = p.PRODUCT_ID AND od.ORDER_ID = :NEW.ORDER_ID
        )
        WHERE p.PRODUCT_ID IN (
            SELECT od.PRODUCT_ID FROM ORDER_DETAIL od WHERE od.ORDER_ID = :NEW.ORDER_ID
        );

    END IF;
END;
/
--trigger 11
CREATE OR REPLACE TRIGGER TRG_CHECK_STOCK_BEFORE_ORDER
BEFORE INSERT ON ORDER_DETAIL
FOR EACH ROW
DECLARE
    v_stock_quantity NUMBER;
    v_product_name   VARCHAR2(100);
BEGIN
    -- Lấy số lượng tồn kho và tên sản phẩm hiện tại
    SELECT STOCK_QUANTITY, NAME
    INTO v_stock_quantity, v_product_name
    FROM PRODUCT
    WHERE PRODUCT_ID = :NEW.PRODUCT_ID;

    -- Nếu số lượng khách mua lớn hơn số lượng còn lại trong kho
    IF :NEW.QUANTITY > NVL(v_stock_quantity, 0) THEN
        RAISE_APPLICATION_ERROR(-20040,
            'Thao tác thất bại: Sản phẩm "' || v_product_name || '" hiện tại trong kho đã hết hoặc không đủ số lượng bạn yêu cầu!');
    END IF;
END;
/
--trigger 12
CREATE OR REPLACE TRIGGER TRG_PREVENT_DUPLICATE_REVIEW
BEFORE INSERT ON REVIEW
FOR EACH ROW
DECLARE
    v_count NUMBER;
BEGIN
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
--trigger 13
CREATE OR REPLACE TRIGGER TRG_AUTO_DEACTIVATE_EXPIRED_COUPON
BEFORE INSERT OR UPDATE ON COUPON
FOR EACH ROW
BEGIN
    -- Nếu coupon đã hết hạn, tự động tắt IS_ACTIVE dù admin quên không set
    IF :NEW.END_AT < SYSDATE THEN
        :NEW.IS_ACTIVE := 0;
    END IF;

    -- Ngăn kích hoạt lại coupon đã hết hạn
    IF :NEW.IS_ACTIVE = 1 AND :NEW.END_AT < SYSDATE THEN
        RAISE_APPLICATION_ERROR(-20070,
            'Không thể kích hoạt mã giảm giá "' || :NEW.CODE ||
            '"! Mã này đã hết hạn từ ngày ' ||
            TO_CHAR(:NEW.END_AT, 'DD/MM/YYYY') || '.');
    END IF;
END;
/
--trigger 14
CREATE OR REPLACE TRIGGER TRG_LOCK_ACCOUNT_ON_CANCEL_ABUSE
AFTER UPDATE OF STATUS ON ORDERS
FOR EACH ROW
DECLARE
    v_cancel_count   NUMBER;
    v_account_id     NUMBER(10);
    v_username       VARCHAR2(50);
BEGIN
    -- Chỉ xử lý khi đơn vừa bị hủy (không phải từ DELIVERED, vì đó là hoàn trả hàng)
    IF :NEW.STATUS = 'CANCELLED'
       AND :OLD.STATUS NOT IN ('DELIVERED', 'CANCELLED') THEN

        -- 1. Đếm số đơn bị hủy trong 5 ngày gần nhất của user này
        SELECT COUNT(*)
        INTO   v_cancel_count
        FROM   ORDERS
        WHERE  USER_ID    = :NEW.USER_ID
          AND  IS_DELETED = 0
          AND  STATUS     = 'CANCELLED'
          AND  UPDATED_AT >= SYSDATE - 5;

        -- 2. Nếu vượt ngưỡng 5 đơn hủy → khóa tài khoản
        IF v_cancel_count >= 5 THEN

            -- Lấy thông tin tài khoản để khóa
            BEGIN
                SELECT ACCOUNT_ID, USERNAME
                INTO   v_account_id, v_username
                FROM   ACCOUNT
                WHERE  USER_ID    = :NEW.USER_ID
                  AND  IS_DELETED = 0
                  AND  ROWNUM     = 1;
            EXCEPTION
                WHEN NO_DATA_FOUND THEN RETURN; -- Không có account thì bỏ qua
            END;

            -- Khóa tài khoản (STATUS = 0)
            UPDATE ACCOUNT
            SET    STATUS     = 0,
                   UPDATED_AT = SYSDATE
            WHERE  ACCOUNT_ID = v_account_id;

            -- Ghi log vào bảng token: thu hồi toàn bộ phiên đăng nhập hiện tại
            UPDATE ACCOUNT_TOKEN
            SET    IS_REVOKED = 'Y'
            WHERE  ACCOUNT_ID  = v_account_id
              AND  IS_REVOKED  = 'N'
              AND  EXPIRES_AT  >= SYSDATE;

            -- Raise thông báo để hệ thống backend bắt được
            RAISE_APPLICATION_ERROR(-20100,
                'Tài khoản "' || v_username || '" đã bị khóa tạm thời do hủy ' ||
                v_cancel_count || ' đơn hàng trong thời gian ngắn. ' ||
                'Vui lòng liên hệ hỗ trợ để được mở khóa.');
        END IF;

    END IF;
END;
/

-- Trigger 16: Tự động cập nhật trạng thái sản phẩm khi hết hàng --> tránh hiển thị sản phẩm
CREATE OR REPLACE TRIGGER TRG_AUTO_DISABLE_OUT_OF_STOCK_PRODUCT
AFTER UPDATE OF STOCK_QUANTITY ON PRODUCT
FOR EACH ROW
BEGIN
    -- Khi tồn kho về 0 → tự động ẩn sản phẩm khỏi gian hàng
    IF :NEW.STOCK_QUANTITY = 0 AND :OLD.STOCK_QUANTITY > 0 THEN
        UPDATE PRODUCT
        SET    STATUS     = 0,
               UPDATED_AT = SYSDATE
        WHERE  PRODUCT_ID = :NEW.PRODUCT_ID;

    -- Khi nhập kho trở lại (từ 0 lên > 0) → tự động mở bán lại
    ELSIF :NEW.STOCK_QUANTITY > 0 AND :OLD.STOCK_QUANTITY = 0 THEN
        UPDATE PRODUCT
        SET    STATUS     = 1,
               UPDATED_AT = SYSDATE
        WHERE  PRODUCT_ID = :NEW.PRODUCT_ID;
    END IF;
END;
/