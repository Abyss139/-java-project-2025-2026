package Model;

import java.util.Date;

public class OrderCardModel {

    private int orderId;
    private String productImage;
    private Date createdAt;
    private String status;
    private String firstProductName;  // Tên sản phẩm đầu tiên để hiện lên card
    private int quantity;              // Số lượng của sản phẩm đầu tiên
    private double price;              // Giá của sản phẩm đầu tiên
    private double totalAmount;        // Tổng tiền của cả đơn hàng
    private int extraItemsCount;       // Số lượng các sản phẩm khác còn lại (+2, +3 sản phẩm khác)

    // Khởi tạo không tham số
    public OrderCardModel() {
    }

    // Getter và Setter cho từng thuộc tính
    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getFirstProductName() {
        return firstProductName;
    }

    public void setFirstProductName(String firstProductName) {
        this.firstProductName = firstProductName;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public int getExtraItemsCount() {
        return extraItemsCount;
    }

    public void setExtraItemsCount(int extraItemsCount) {
        this.extraItemsCount = extraItemsCount;
    }

    public String getProductImage() {
        return productImage;
    }

    public void setProductImage(String productImage) {
        this.productImage = productImage;
    }
}
