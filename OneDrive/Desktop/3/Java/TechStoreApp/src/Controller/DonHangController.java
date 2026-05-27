package Controller;

import Service.DonHangService;
import View.panel.admin.panelDonhang;
import java.util.List;
import javax.swing.JOptionPane;

public class DonHangController {

    private final panelDonhang view;
    private final DonHangService service = new DonHangService();

    public DonHangController(panelDonhang view) {
        this.view = view;
    }

    public void loadData() {
        try {
            List<Object[]> dataList = service.getAllOrders();

            view.allData.clear();
            view.allData.addAll(dataList);

            view.totalPages = (int) Math.ceil((double) view.allData.size() / view.rowsPerPage);
            if (view.totalPages == 0) {
                view.totalPages = 1;
            }
            view.currentPage = 1;

            view.renderPage();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(view, "Lỗi tải dữ liệu đơn hàng: " + e.getMessage(), "Lỗi Database", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void handleSearch() {
        String keyword = view.myTextField1.getText();
        String trangThaiDon = translateOrderStatusViToEn(view.cbxDonhang.getSelectedItem().toString());
        String trangThaiThanhToan = translatePaymentStatusViToEn(view.cbxThanhtoan.getSelectedItem().toString());

        try {
            List<Object[]> filteredData = service.searchOrders(keyword, trangThaiDon, trangThaiThanhToan);

            view.allData.clear();
            view.allData.addAll(filteredData);

            view.totalPages = (int) Math.ceil((double) view.allData.size() / view.rowsPerPage);
            if (view.totalPages == 0) {
                view.totalPages = 1;
            }
            view.currentPage = 1;
            view.renderPage();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(view, "Lỗi tìm kiếm: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void handleExportExcel() {
        if (view.allData.isEmpty()) {
            JOptionPane.showMessageDialog(view, "Không có dữ liệu để xuất Excel!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String keyword = view.myTextField1.getText();
        String trangThaiDon = translateOrderStatusViToEn(view.cbxDonhang.getSelectedItem().toString());
        String trangThaiThanhToan = translatePaymentStatusViToEn(view.cbxThanhtoan.getSelectedItem().toString());

        try {
            List<Object[]> detailedData = service.getDetailedOrdersForExport(keyword, trangThaiDon, trangThaiThanhToan);
            if (detailedData.isEmpty()) {
                JOptionPane.showMessageDialog(view, "Không tìm thấy chi tiết đơn hàng nào để xuất!", "Thông báo", JOptionPane.WARNING_MESSAGE);
                return;
            }

            javax.swing.JFileChooser fileChooser = new javax.swing.JFileChooser();
            fileChooser.setDialogTitle("Lưu báo cáo chi tiết đơn hàng");
            fileChooser.setSelectedFile(new java.io.File("BaoCaoChiTietDonHang_" + java.time.LocalDate.now() + ".csv"));

            int userSelection = fileChooser.showSaveDialog(view);
            if (userSelection == javax.swing.JFileChooser.APPROVE_OPTION) {
                java.io.File fileToSave = fileChooser.getSelectedFile();
                try (java.io.BufferedWriter bw = new java.io.BufferedWriter(new java.io.OutputStreamWriter(new java.io.FileOutputStream(fileToSave), java.nio.charset.StandardCharsets.UTF_8))) {
                    // Ghi UTF-8 BOM để Excel hiển thị đúng tiếng Việt
                    bw.write('\ufeff');

                    // Header
                    bw.write("Mã đơn hàng,Khách hàng,Người nhận,Số điện thoại,Địa chỉ giao hàng,Ngày đặt,Tổng tiền đơn hàng,Trạng thái đơn hàng,Trạng thái thanh toán,Phương thức thanh toán,Tên sản phẩm,Đơn giá,Số lượng,Thành tiền\n");

                    // Rows
                    for (Object[] row : detailedData) {
                        StringBuilder line = new StringBuilder();
                        for (int i = 0; i < row.length; i++) {
                            Object val = row[i];
                            String cell = "";
                            if (val != null) {
                                if (i == 7) {
                                    // Trạng thái đơn hàng
                                    cell = translateOrderStatus(val.toString());
                                } else if (i == 8) {
                                    // Trạng thái thanh toán
                                    cell = translatePaymentStatus(val.toString());
                                } else if (i == 9) {
                                    // Phương thức thanh toán
                                    cell = translatePaymentMethod(val.toString());
                                } else if (val instanceof java.util.Date || val instanceof java.sql.Timestamp) {
                                    // Format Date/Timestamp
                                    java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                                    cell = sdf.format(val);
                                } else if (i == 6) {
                                    // Tổng tiền đơn hàng
                                    cell = String.format("%.0f", (Double) val);
                                } else if (i == 11) {
                                    // Đơn giá sản phẩm
                                    cell = String.format("%.0f", (Double) val);
                                } else if (i == 13) {
                                    // Thành tiền sản phẩm
                                    cell = String.format("%.0f", (Double) val);
                                } else {
                                    cell = val.toString();
                                }
                            }
                            
                            // Escape CSV special characters
                            cell = cell.replace("\"", "\"\"");
                            if (cell.contains(",") || cell.contains("\n") || cell.contains("\"")) {
                                cell = "\"" + cell + "\"";
                            }
                            line.append(cell);
                            if (i < row.length - 1) {
                                line.append(",");
                            }
                        }
                        bw.write(line.toString() + "\n");
                    }
                    JOptionPane.showMessageDialog(view, "Xuất báo cáo đơn hàng chi tiết thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(view, "Có lỗi khi xuất file: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String translateOrderStatus(String status) {
        if (status == null) return "";
        switch (status.toUpperCase()) {
            case "PENDING": return "Chờ xử lý";
            case "CONFIRMED": return "Đã xác nhận";
            case "PROCESSING": return "Đang chuẩn bị";
            case "SHIPPING": return "Đang giao hàng";
            case "DELIVERED": return "Đã giao hàng";
            case "CANCELLED": return "Đã hủy";
            default: return status;
        }
    }

    private String translatePaymentStatus(String status) {
        if (status == null) return "";
        switch (status.toUpperCase()) {
            case "PENDING":  return "Chờ thanh toán";
            case "PAID":     return "Đã thanh toán"; // Fix JAVA-013: DB lưu 'PAID', không phải 'SUCCESS'
            case "SUCCESS":  return "Thành công";
            case "FAILED":   return "Thất bại";
            case "REFUNDED": return "Đã hoàn tiền";
            default: return status;
        }
    }

    private String translatePaymentMethod(String method) {
        if (method == null || "-".equals(method)) return "";
        switch (method.toUpperCase()) {
            case "CASH": return "Tiền mặt";
            case "BANKING": return "Chuyển khoản";
            case "MOMO": return "Ví Momo";
            default: return method;
        }
    }
    public void updateOrderStatus(int orderId, String newStatus, String oldStatus) {
    // ---- LOGIC KIỂM TRA (HƯỚNG 1) NẰM Ở ĐÂY ----
    // Chặn nếu trạng thái CŨ là CANCELLED mà trạng thái MỚI lại khác CANCELLED
    if ("CANCELLED".equals(oldStatus) && !"CANCELLED".equals(newStatus)) {
        // Báo lỗi cho người dùng
        javax.swing.JOptionPane.showMessageDialog(view, 
            "Lỗi nghiệp vụ: Không thể phục hồi đơn hàng đã bị HỦY.\nKhách hàng vui lòng đặt đơn mới!", 
            "Từ chối thao tác", javax.swing.JOptionPane.WARNING_MESSAGE);
        
        // Load lại trang để JTable tự động quay về chữ CANCELLED như cũ
        refreshCurrentPage(); 
        return; // Dừng hàm ngay lập tức, KHÔNG chạy lệnh update xuống Database
    }
    // -------------------------------------------

    try {
        // Nếu hợp lệ (không dính lỗi ở trên) thì mới gọi Service để cập nhật DB
        boolean isSuccess = service.updateOrderStatus(orderId, newStatus);
        
        if (isSuccess) {
            System.out.println("Cập nhật thành công Đơn hàng " + orderId + " -> " + newStatus);
        } else {
            javax.swing.JOptionPane.showMessageDialog(view, 
                "Không thể cập nhật trạng thái đơn hàng!", "Lỗi", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    } catch (Exception e) {
        e.printStackTrace();
        javax.swing.JOptionPane.showMessageDialog(view, 
            "Lỗi hệ thống: " + e.getMessage(), "Lỗi", javax.swing.JOptionPane.ERROR_MESSAGE);
    } finally {
        // Cuối cùng luôn làm mới lại bảng để đồng bộ dữ liệu chuẩn xác nhất
        refreshCurrentPage();
    }
}
    public void refreshCurrentPage() {
        String keyword = view.myTextField1.getText();
        String trangThaiDon = translateOrderStatusViToEn(view.cbxDonhang.getSelectedItem().toString());
        String trangThaiThanhToan = translatePaymentStatusViToEn(view.cbxThanhtoan.getSelectedItem().toString());

        try {
            // 1. Lưu lại vị trí trang hiện tại trước khi load data
            int savedPage = view.currentPage; 

            // 2. Lấy lại dữ liệu mới nhất từ Database
            List<Object[]> filteredData = service.searchOrders(keyword, trangThaiDon, trangThaiThanhToan);
            view.allData.clear();
            view.allData.addAll(filteredData);

            // 3. Tính toán lại tổng số trang
            view.totalPages = (int) Math.ceil((double) view.allData.size() / view.rowsPerPage);
            if (view.totalPages == 0) {
                view.totalPages = 1;
            }

            // 4. Phục hồi lại trang cũ (Kiểm tra an toàn: nếu data bị xóa bớt làm thụt trang thì lùi về trang cuối)
            if (savedPage > view.totalPages) {
                view.currentPage = view.totalPages;
            } else {
                view.currentPage = savedPage; 
            }

            // 5. Vẽ lại bảng
            view.renderPage();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public void handleDoubleClick(int orderId) {
        try {
            // 1. Gọi Service lấy dữ liệu
            Object[] info = service.getOrderInfo(orderId);
            List<Object[]> details = service.getOrderDetails(orderId);

            if (info != null) {
                // 2. Tìm Frame cha để truyền vào Dialog (tránh lỗi null)
                java.awt.Window window = javax.swing.SwingUtilities.getWindowAncestor(view);
                java.awt.Frame parentFrame = (window instanceof java.awt.Frame) ? (java.awt.Frame) window : null;
                
                // 3. Khởi tạo Dialog
                View.dialog.ChiTietDonHangDialog dialog = new View.dialog.ChiTietDonHangDialog(parentFrame, true);

                // 4. Đổ dữ liệu vào Form
                dialog.fillData(
                    orderId,
                    info[0] != null ? info[0].toString() : "", // Tên khách hàng
                    info[1] != null ? info[1].toString() : "", // Email
                    info[2] != null ? info[2].toString() : "", // SĐT
                    info[3] != null ? info[3].toString() : "", // Địa chỉ
                    info[4] != null ? info[4].toString() : "", // Tổng tiền
                    info[5] != null ? info[5].toString() : "", // Phương thức thanh toán
                    details                                    // List danh sách sản phẩm
                );

                // 5. Hiển thị Dialog ở giữa màn hình
                dialog.setLocationRelativeTo(view);
                dialog.setVisible(true);
            } else {
                JOptionPane.showMessageDialog(view, "Không tìm thấy dữ liệu chi tiết trong CSDL!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(view, "Lỗi khi mở form chi tiết: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String translateOrderStatusViToEn(String statusVi) {
        if (statusVi == null) return "All";
        switch (statusVi) {
            case "Chờ xử lý": return "PENDING";
            case "Đã xác nhận": return "CONFIRMED";
            case "Đang chuẩn bị": return "PROCESSING";
            case "Đang giao hàng": return "SHIPPING";
            case "Đã giao": return "DELIVERED";
            case "Đã hủy": return "CANCELLED";
            default: return "All";
        }
    }

    private String translatePaymentStatusViToEn(String statusVi) {
        if (statusVi == null) return "All";
        switch (statusVi) {
            case "Thành công": return "PAID_OR_SUCCESS";
            case "Thất bại": return "FAILED";
            case "Chờ thanh toán": return "PENDING";
            case "Đã hoàn tiền": return "REFUNDED";
            default: return "All";
        }
    }
}
    