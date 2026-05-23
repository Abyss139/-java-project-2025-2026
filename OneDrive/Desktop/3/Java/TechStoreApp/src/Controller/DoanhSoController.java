package Controller;

import Service.DoanhSoService;
import View.panel.admin.panelThongke;
import java.sql.Date;
import java.util.List;
import java.util.Map;

/**
 * Controller cho tab Thống kê Doanh Số (Insights & Strategy)
 */
public class DoanhSoController {

    private final panelThongke view;
    private final DoanhSoService service = new DoanhSoService();

    public DoanhSoController(panelThongke view) {
        this.view = view;
    }

    /**
     * Tải toàn bộ dữ liệu thống kê theo khoảng thời gian
     */
    public void loadData(Date from, Date to) {
        // 1. Tính toán Tỷ lệ tăng trưởng đơn hàng
        int currentCount = service.getOrderCount(from, to);
        
        java.time.LocalDate localFrom = from.toLocalDate();
        java.time.LocalDate localTo = to.toLocalDate();
        long daysDiff = java.time.temporal.ChronoUnit.DAYS.between(localFrom, localTo);
        java.time.LocalDate localPrevTo = localFrom.minusDays(1);
        java.time.LocalDate localPrevFrom = localPrevTo.minusDays(daysDiff);
        Date prevFrom = Date.valueOf(localPrevFrom);
        Date prevTo = Date.valueOf(localPrevTo);
        int prevCount = service.getOrderCount(prevFrom, prevTo);
        
        double growthRate = 0.0;
        if (prevCount > 0) {
            growthRate = ((currentCount - prevCount) / (double) prevCount) * 100.0;
        } else if (currentCount > 0) {
            growthRate = 100.0;
        }

        // 2. Tỷ lệ khách hàng quay lại (Retention Rate)
        double retentionRate = service.getRetentionRate(from, to);

        // 3. Top 3 danh mục phổ biến nhất
        List<String> topCategories = service.getTop3Categories(from, to);

        view.updateMetricCards(growthRate, retentionRate, topCategories);

        // 4. Xu hướng số lượng đơn hàng (Volume) theo ngày
        Map<String, Double> dailyVolume = service.getDailyOrderVolume(from, to);
        view.updateTrendChart(dailyVolume);

        // 5. Phân khúc khách hàng (Khách cũ vs Khách mới)
        Map<String, Double> segmentData = service.getCustomerSegment(from, to);
        view.updateDonutChart(segmentData);

        // 6. Bảng sản phẩm Hot và Dead
        List<Object[]> hotProducts = service.getHotProducts(from, to);
        List<Object[]> deadProducts = service.getDeadProducts(from, to);
        view.updateTables(hotProducts, deadProducts);
    }
}
