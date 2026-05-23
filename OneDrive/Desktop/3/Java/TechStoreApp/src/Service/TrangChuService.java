/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Service;

import DAO.TrangChuDAO;
import java.util.List;
import java.util.Map;

/**
 *
 * @author phamd
 */
public class TrangChuService {
    private final TrangChuDAO trangChuDAO = new TrangChuDAO();

    public double getTodayRevenue() {
        return trangChuDAO.getTodayRevenue();
    }

    public double getThisMonthRevenue() {
        return trangChuDAO.getThisMonthRevenue();
    }

    public int getTodayNewOrders() {
        return trangChuDAO.getTodayNewOrders();
    }

    public int getPendingOrders() {
        return trangChuDAO.getPendingOrders();
    }

    public Map<String, Double> getWeeklyRevenue() {
        return trangChuDAO.getWeeklyRevenue();
    }

    public List<Object[]> getLowStockProducts(int threshold) {
        return trangChuDAO.getLowStockProducts(threshold);
    }
}
