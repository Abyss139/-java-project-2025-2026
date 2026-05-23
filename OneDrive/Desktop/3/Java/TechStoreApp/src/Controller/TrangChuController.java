/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controller;

import Service.TrangChuService;
import View.panel.admin.panelTrangchu;
import java.util.List;
import java.util.Map;

/**
 *
 * @author phamd
 */
public class TrangChuController {
    private final panelTrangchu view;
    private final TrangChuService service = new TrangChuService();

    public TrangChuController(panelTrangchu view) {
        this.view = view;
    }

    public void loadDashboard() {
        try {
            double todayRevenue = service.getTodayRevenue();
            double thisMonthRevenue = service.getThisMonthRevenue();
            int newOrders = service.getTodayNewOrders();
            int pendingOrders = service.getPendingOrders();
            
            // 1. Update the stats cards
            view.updateCards(todayRevenue, thisMonthRevenue, newOrders, pendingOrders);
            
            // 2. Update weekly sales chart
            Map<String, Double> weeklyRevenue = service.getWeeklyRevenue();
            view.updateChart(weeklyRevenue);
            
            // 3. Update low stock warning table (threshold = 10)
            List<Object[]> lowStockProducts = service.getLowStockProducts(10);
            view.updateLowStockTable(lowStockProducts);
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
