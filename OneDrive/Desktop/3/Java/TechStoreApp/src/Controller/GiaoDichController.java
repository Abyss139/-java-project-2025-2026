package Controller;

import Service.DoanhSoService;
import View.panel.admin.panelGiaodich;
import java.sql.Date;
import java.util.List;
import java.util.Map;

/**
 * Controller cho tab Doanh số (Financials & Performance)
 */
public class GiaoDichController {

    private final panelGiaodich view;
    private final DoanhSoService service = new DoanhSoService();

    public GiaoDichController(panelGiaodich view) {
        this.view = view;
    }

    /**
     * Tải toàn bộ dữ liệu doanh số theo khoảng thời gian và phương thức thanh toán
     */
    public void loadData(Date from, Date to, String paymentMethod) {
        // 1. Tính toán metric tiền tệ
        double gross = service.getGrossSales(from, to, paymentMethod);
        double discount = service.getCouponCost(from, to, paymentMethod);
        double net = service.getNetSales(from, to, paymentMethod);
        double profit = net * 0.35; // 35% ước tính lợi nhuận

        view.updateMetricCards(gross, discount, net, profit);

        // 2. Biểu đồ cột (Bar Chart): Doanh thu thực nhận theo ngày
        Map<String, Double> dailyRevenue = service.getDailyRevenue(from, to);
        view.updateBarChart(dailyRevenue);

        // 3. Biểu đồ tròn/Donut (Donut Chart): Tỷ trọng doanh thu theo phương thức thanh toán
        Map<String, Double> paymentShare = service.getPaymentMethodShare(from, to);
        view.updateDonutChart(paymentShare);

        // 4. Bảng chi tiết doanh thu theo sản phẩm
        List<Object[]> detail = service.getProductSalesDetail(from, to);
        view.updateDetailTable(detail);
    }
}
