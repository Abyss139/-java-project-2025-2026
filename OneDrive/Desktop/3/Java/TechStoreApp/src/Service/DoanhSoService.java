package Service;

import DAO.DoanhSoDAO;
import java.sql.Date;
import java.util.List;
import java.util.Map;

/**
 * Service cho tab Thống kê Doanh Số
 */
public class DoanhSoService {

    private final DoanhSoDAO dao = new DoanhSoDAO();

    public double getGrossSales(Date from, Date to, String paymentMethod) {
        return dao.getGrossSales(from, to, paymentMethod);
    }

    public double getNetSales(Date from, Date to, String paymentMethod) {
        return dao.getNetSales(from, to, paymentMethod);
    }

    public double getAOV(Date from, Date to) {
        return dao.getAOV(from, to);
    }

    public double getCancelledValue(Date from, Date to) {
        return dao.getCancelledValue(from, to);
    }

    public Map<String, Double> getDailyRevenue(Date from, Date to) {
        return dao.getDailyRevenue(from, to);
    }

    public Map<String, Double> getCategoryRevenue(Date from, Date to) {
        return dao.getCategoryRevenue(from, to);
    }

    public List<Object[]> getProductSalesDetail(Date from, Date to) {
        return dao.getProductSalesDetail(from, to);
    }

    public int getOrderCount(Date from, Date to) {
        return dao.getOrderCount(from, to);
    }

    public double getRetentionRate(Date from, Date to) {
        return dao.getRetentionRate(from, to);
    }

    public List<String> getTop3Categories(Date from, Date to) {
        return dao.getTop3Categories(from, to);
    }

    public Map<String, Double> getDailyOrderVolume(Date from, Date to) {
        return dao.getDailyOrderVolume(from, to);
    }

    public Map<String, Double> getCustomerSegment(Date from, Date to) {
        return dao.getCustomerSegment(from, to);
    }

    public List<Object[]> getHotProducts(Date from, Date to) {
        return dao.getHotProducts(from, to);
    }

    public List<Object[]> getDeadProducts(Date from, Date to) {
        return dao.getDeadProducts(from, to);
    }

    public double getCouponCost(Date from, Date to, String paymentMethod) {
        return dao.getCouponCost(from, to, paymentMethod);
    }

    public Map<String, Double> getPaymentMethodShare(Date from, Date to) {
        return dao.getPaymentMethodShare(from, to);
    }
}
