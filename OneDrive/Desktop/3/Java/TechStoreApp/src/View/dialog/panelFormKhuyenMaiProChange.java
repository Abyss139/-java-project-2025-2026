/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package View.dialog;

import Controller.KhuyenMaiController;
import Controller.ProductController;
import DAO.ProductDAO;
import Model.ProductModel;
import java.awt.Font;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class panelFormKhuyenMaiProChange extends javax.swing.JPanel {

    private final KhuyenMaiController parentController;
    private final javax.swing.JDialog parentDialog;

    private ProductController productController = new ProductController();
    private ProductDAO productDAO = new ProductDAO();
    private List<ProductModel> currentList;

    // Map lưu [Mã SP] → [Tiền giảm thực tế] cho các SP đang được chọn
    private Map<Integer, Double> selectedProductsMap = new HashMap<>();

    private int editPromoId = -1;

    // Formatter hiển thị tiền (VND)
    private static final DecimalFormat VND_FMT;
    static {
        DecimalFormatSymbols sym = new DecimalFormatSymbols(Locale.getDefault());
        sym.setGroupingSeparator('.');
        VND_FMT = new DecimalFormat("#,###", sym);
    }

    public panelFormKhuyenMaiProChange(KhuyenMaiController controller, javax.swing.JDialog dialog) {
        initComponents();
        this.parentController = controller;
        this.parentDialog = dialog;

        lblMaKM.setText("Tên Chương trình:");
        productController.updateDataCategoryCbx(cbxCategory);
        currentList = productDAO.getAllProducts();

        setupTableListener();
        Util.ModernUIStyler.stylePanel(this);
    }

    /**
     * Nhận dữ liệu từ Controller bơm vào Form khi mở sửa.
     * currentProducts: Map[productId → discountAmount (tiền giảm thực tế)]
     */
    public void setEditData(int promoId, String name, java.util.Date start, java.util.Date end, Map<Integer, Double> currentProducts) {
        this.editPromoId = promoId;
        txtPromoCode.setText(name);
        dateStart.setDate(start);
        dateEnd.setDate(end);

        // Lọc bỏ sản phẩm đã thuộc chương trình KM KHÁC đang active (giữ SP của KM hiện tại)
        java.util.Set<Integer> assignedProductIds = new java.util.HashSet<>();
        try (java.sql.Connection conn = config.ConnectionOracle.getOracleConnection();
             java.sql.PreparedStatement ps = conn.prepareStatement(
                 "SELECT DISTINCT pp.PRODUCT_ID FROM PROMOTION_PRODUCT pp " +
                 "JOIN PROMOTION p ON pp.PROMOTION_ID = p.PROMOTION_ID " +
                 "WHERE p.IS_DELETED = 0 AND p.IS_ACTIVE = 1 AND SYSDATE <= p.END_AT " +
                 "AND pp.PROMOTION_ID <> ?"
             )) {
            ps.setInt(1, promoId);
            try (java.sql.ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    assignedProductIds.add(rs.getInt("PRODUCT_ID"));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (currentList != null) {
            currentList.removeIf(p -> assignedProductIds.contains(p.getProductId()));
        }

        if (currentProducts != null) {
            this.selectedProductsMap.putAll(currentProducts);

            // Tính ngược % giảm từ tiền giảm + giá gốc của SP đầu tiên tìm được
            double inferredPercent = inferPercentFromMap(currentProducts);
            if (inferredPercent > 0) {
                txtPercent.setText(String.format("%.0f", inferredPercent));
            }
        }

        // Sắp xếp các sản phẩm đã được chọn lên đầu danh sách để hiển thị ở đầu bảng
        if (currentList != null && !selectedProductsMap.isEmpty()) {
            currentList.sort((p1, p2) -> {
                boolean c1 = selectedProductsMap.containsKey(p1.getProductId());
                boolean c2 = selectedProductsMap.containsKey(p2.getProductId());
                if (c1 && !c2) return -1;
                if (!c1 && c2) return 1;
                return 0;
            });
        }

        executeFilter();
    }

    /**
     * Tính ngược % giảm từ map: lấy SP đầu tiên có giá gốc, tính discountAmount/price*100
     */
    private double inferPercentFromMap(Map<Integer, Double> map) {
        if (currentList == null || map == null) return 0;
        for (ProductModel p : currentList) {
            if (map.containsKey(p.getProductId()) && p.getPrice() > 0) {
                double discount = map.get(p.getProductId());
                return (discount / p.getPrice()) * 100.0;
            }
        }
        return 0;
    }

    /** Đọc % giảm từ ô txtPercent; trả về -1 nếu không hợp lệ */
    private double getDiscountPercent() {
        try {
            String text = txtPercent.getText().trim();
            if (text.isEmpty()) return -1;
            double val = Double.parseDouble(text);
            if (val <= 0 || val >= 100) return -1;
            return val;
        } catch (NumberFormatException ex) {
            return -1;
        }
    }

    /** Tính tiền giảm = giá * %/100 */
    private double calcDiscountAmount(double price, double percent) {
        return price * percent / 100.0;
    }

    /** Tìm giá gốc sản phẩm từ danh sách hiện tại */
    private double getPriceByProductId(int productId) {
        if (currentList == null) return 0;
        for (ProductModel p : currentList) {
            if (p.getProductId() == productId) return p.getPrice();
        }
        return 0;
    }

    private void closeForm() {
        if (parentDialog != null) {
            parentDialog.dispose();
        } else {
            SwingUtilities.getWindowAncestor(this).dispose();
        }
    }

    private void handleSave() {
        String promoName = txtPromoCode.getText().trim();

        if (promoName.isEmpty() || dateStart.getDate() == null || dateEnd.getDate() == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập Tên chương trình và Ngày tháng!", "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (dateEnd.getDate().before(dateStart.getDate()) || dateEnd.getDate().equals(dateStart.getDate())) {
            JOptionPane.showMessageDialog(this, "Ngày kết thúc phải lớn hơn Ngày bắt đầu!", "Lỗi ngày tháng", JOptionPane.ERROR_MESSAGE);
            return;
        }

        double percent = getDiscountPercent();
        if (percent <= 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập % giảm hợp lệ (0 < % < 100)!", "Lỗi nhập liệu", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (selectedProductsMap.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng tích chọn ít nhất 1 sản phẩm!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (parentController != null && editPromoId != -1) {
            boolean success = parentController.updatePromotionPro(editPromoId, promoName, dateStart.getDate(), dateEnd.getDate(), selectedProductsMap);
            if (success) {
                JOptionPane.showMessageDialog(this, "Cập nhật chương trình thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                closeForm();
            }
        }
    }

    private void executeFilter() {
        String search = txtSearch.getText().trim().toLowerCase();
        if (search.contains("tìm kiếm") || search.contains("search") || search.contains("...")) {
            search = "";
        }

        Object selectedCat = cbxCategory.getSelectedItem();
        String category = (selectedCat == null) ? "" : selectedCat.toString();

        if (currentList == null || currentList.isEmpty()) return;

        double percent = getDiscountPercent();

        DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
        model.setRowCount(0);

        final String finalSearch = search;
        for (ProductModel p : currentList) {
            if (p.getStatus() == 0 || p.getStockQuantity() <= 0) continue;

            boolean matchesSearch = finalSearch.isEmpty()
                    || (p.getName() != null && p.getName().toLowerCase().contains(finalSearch))
                    || String.valueOf(p.getProductId()).contains(finalSearch);

            boolean matchesCategory = category.isEmpty()
                    || category.contains("Chọn")
                    || category.contains("Lọc")
                    || (p.getCategory() != null && p.getCategory().getName().equals(category));

            if (matchesSearch && matchesCategory) {
                boolean isChecked = selectedProductsMap.containsKey(p.getProductId());

                // Tiền giảm hiển thị
                String discountDisplay;
                if (percent > 0) {
                    double amount = calcDiscountAmount(p.getPrice(), percent);
                    discountDisplay = VND_FMT.format(amount) + " ₫";
                    // Cập nhật lại map nếu SP đang được chọn
                    if (isChecked) {
                        selectedProductsMap.put(p.getProductId(), amount);
                    }
                } else if (isChecked && selectedProductsMap.get(p.getProductId()) != null) {
                    // Hiển thị tiền giảm cũ từ DB khi chưa đổi %
                    discountDisplay = VND_FMT.format(selectedProductsMap.get(p.getProductId())) + " ₫";
                } else {
                    discountDisplay = "--";
                }

                model.addRow(new Object[]{
                    p.getProductId(),
                    p.getName(),
                    VND_FMT.format(p.getPrice()) + " ₫",  // Giá gốc
                    discountDisplay,                         // Tiền giảm
                    isChecked                               // Checkbox chọn
                });
            }
        }
    }

    private void setupTableListener() {
        jTable1.getModel().addTableModelListener(e -> {
            int row = e.getFirstRow();
            int col = e.getColumn();

            // Chỉ bắt sự kiện ở cột 4 (Checkbox chọn)
            if (row >= 0 && col == 4 && e.getType() == javax.swing.event.TableModelEvent.UPDATE) {
                try {
                    double percent = getDiscountPercent();
                    if (percent <= 0) {
                        jTable1.getModel().setValueAt(false, row, 4);
                        JOptionPane.showMessageDialog(this,
                                "Vui lòng nhập % giảm trước khi chọn sản phẩm!",
                                "Chưa nhập % giảm", JOptionPane.WARNING_MESSAGE);
                        return;
                    }

                    int productId = Integer.parseInt(jTable1.getValueAt(row, 0).toString());
                    Object chkObj = jTable1.getValueAt(row, 4);
                    boolean isChecked = (chkObj != null && (boolean) chkObj);

                    if (isChecked) {
                        double price = getPriceByProductId(productId);
                        double discountAmount = calcDiscountAmount(price, percent);
                        selectedProductsMap.put(productId, discountAmount);
                    } else {
                        selectedProductsMap.remove(productId);
                    }
                } catch (Exception ex) {
                    // bỏ qua lỗi tạm thời
                }
            }
        });
    }

    /** Gọi khi % giảm thay đổi → cập nhật lại tiền giảm trong bảng (giữ nguyên các SP đang chọn) */
    private void onPercentChanged() {
        // Giữ nguyên danh sách SP đang chọn, nhưng tính lại tiền giảm theo % mới
        // executeFilter() sẽ tự cập nhật Map và bảng
        executeFilter();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        lblMaKM = new javax.swing.JLabel();
        lvlStartDate = new javax.swing.JLabel();
        txtPromoCode = new Custom_Component.MyTextField();
        lvlEndDate = new javax.swing.JLabel();
        dateEnd = new com.toedter.calendar.JDateChooser();
        dateStart = new com.toedter.calendar.JDateChooser();
        btnAdd = new javax.swing.JButton();
        btnHuy = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        txtSearch = new Custom_Component.MyTextField();
        jLabel12 = new javax.swing.JLabel();
        cbxCategory = new javax.swing.JComboBox<>();
        lblPercent = new javax.swing.JLabel();
        txtPercent = new javax.swing.JTextField();
        lblPercentSign = new javax.swing.JLabel();

        // ---- Header ----
        jPanel2.setBackground(new java.awt.Color(20, 40, 80));

        jLabel1.setFont(new java.awt.Font("SansSerif", Font.BOLD, 24));
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("SỬA MÃ CHƯƠNG TRÌNH");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, 48, Short.MAX_VALUE)
        );

        // ---- Body ----
        jPanel3.setBackground(new java.awt.Color(255, 255, 255));

        lblMaKM.setFont(new java.awt.Font("SansSerif", Font.BOLD, 12));
        lblMaKM.setText("Tên Chương trình:");
        lblMaKM.setPreferredSize(new java.awt.Dimension(130, 35));

        // Label % giảm
        lblPercent.setFont(new java.awt.Font("SansSerif", Font.BOLD, 12));
        lblPercent.setText("% Giảm giá:");
        lblPercent.setForeground(new java.awt.Color(220, 80, 0));

        // Ô nhập %
        txtPercent.setFont(new java.awt.Font("SansSerif", Font.BOLD, 14));
        txtPercent.setForeground(new java.awt.Color(220, 80, 0));
        txtPercent.setBorder(javax.swing.BorderFactory.createCompoundBorder(
            javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 80, 0), 2),
            javax.swing.BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        txtPercent.setPreferredSize(new java.awt.Dimension(80, 34));
        txtPercent.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txtPercent.addActionListener(evt -> onPercentChanged());
        txtPercent.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusLost(java.awt.event.FocusEvent evt) {
                onPercentChanged();
            }
        });

        lblPercentSign.setFont(new java.awt.Font("SansSerif", Font.BOLD, 16));
        lblPercentSign.setForeground(new java.awt.Color(220, 80, 0));
        lblPercentSign.setText("%");

        lvlStartDate.setFont(new java.awt.Font("SansSerif", Font.BOLD, 12));
        lvlStartDate.setText("Ngày Bắt đầu");
        lvlStartDate.setPreferredSize(new java.awt.Dimension(100, 35));

        lvlEndDate.setFont(new java.awt.Font("SansSerif", Font.BOLD, 12));
        lvlEndDate.setText("Ngày Kết thúc");
        lvlEndDate.setPreferredSize(new java.awt.Dimension(100, 35));

        dateStart.setDateFormatString("dd/MM/yyyy");
        dateStart.setFont(new java.awt.Font("SansSerif", Font.BOLD, 12));
        dateStart.setPreferredSize(new java.awt.Dimension(120, 30));

        dateEnd.setDateFormatString("dd/MM/yyyy");
        dateEnd.setFont(new java.awt.Font("SansSerif", Font.BOLD, 12));
        dateEnd.setPreferredSize(new java.awt.Dimension(120, 30));

        btnAdd.setBackground(new java.awt.Color(0, 51, 204));
        btnAdd.setFont(new java.awt.Font("SansSerif", Font.BOLD, 12));
        btnAdd.setForeground(new java.awt.Color(255, 255, 255));
        btnAdd.setText("Sửa");
        btnAdd.addActionListener(this::btnAddActionPerformed);

        btnHuy.setFont(new java.awt.Font("SansSerif", Font.BOLD, 12));
        btnHuy.setText("Huỷ");
        btnHuy.addActionListener(this::btnHuyActionPerformed);

        // Table: Mã SP | Tên SP | Giá gốc | Tiền giảm | Chọn
        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {
                "Mã SP", "Tên sản phẩm", "Giá gốc", "Tiền giảm", "Chọn"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class,
                java.lang.String.class,
                java.lang.String.class,
                java.lang.String.class,
                java.lang.Boolean.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, true
            };

            @Override
            public Class getColumnClass(int columnIndex) {
                return types[columnIndex];
            }

            @Override
            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit[columnIndex];
            }
        });

        jTable1.getColumnModel().getColumn(0).setPreferredWidth(60);
        jTable1.getColumnModel().getColumn(0).setMaxWidth(80);
        jTable1.getColumnModel().getColumn(1).setPreferredWidth(260);
        jTable1.getColumnModel().getColumn(2).setPreferredWidth(140);
        jTable1.getColumnModel().getColumn(3).setPreferredWidth(140);
        jTable1.getColumnModel().getColumn(4).setPreferredWidth(60);
        jTable1.getColumnModel().getColumn(4).setMaxWidth(70);
        jTable1.setRowHeight(28);
        jTable1.getTableHeader().setFont(new java.awt.Font("SansSerif", Font.BOLD, 12));
        jTable1.getTableHeader().setBackground(new java.awt.Color(240, 240, 245));

        // Renderer cột Tiền giảm (màu đỏ cam, căn phải)
        jTable1.getColumnModel().getColumn(3).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(
                    javax.swing.JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    setForeground(new java.awt.Color(200, 60, 0));
                    setFont(new java.awt.Font("SansSerif", Font.BOLD, 12));
                }
                setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
                return this;
            }
        });

        // Renderer cột Giá gốc (căn phải)
        jTable1.getColumnModel().getColumn(2).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(
                    javax.swing.JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
                return this;
            }
        });

        jScrollPane1.setViewportView(jTable1);

        txtSearch.addActionListener(this::txtSearchActionPerformed);
        jLabel12.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Resource/search.png")));
        cbxCategory.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "--Chọn danh mục SP--" }));
        cbxCategory.addActionListener(this::cbxCategoryActionPerformed);

        // ---- Layout jPanel3 ----
        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);

        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane1)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblMaKM, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtPromoCode, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(lblPercent)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtPercent, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(lblPercentSign)
                        .addGap(30)
                        .addComponent(lvlStartDate, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(dateStart, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(20)
                        .addComponent(lvlEndDate, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(dateEnd, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                        .addComponent(jLabel12)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtSearch, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(18)
                        .addComponent(cbxCategory, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnAdd)
                .addGap(18)
                .addComponent(btnHuy)
                .addGap(22))
        );

        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(16)
                .addComponent(lblMaKM, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtPromoCode, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblPercent)
                    .addComponent(txtPercent, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblPercentSign)
                    .addComponent(lvlStartDate, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(dateStart, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lvlEndDate, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(dateEnd, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel12)
                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(txtSearch, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(cbxCategory, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnAdd)
                    .addComponent(btnHuy))
                .addContainerGap())
        );

        // ---- jPanel1 ----
        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        // ---- Root layout ----
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnHuyActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHuyActionPerformed
        closeForm();
    }//GEN-LAST:event_btnHuyActionPerformed

    private void btnAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddActionPerformed
        handleSave();
    }//GEN-LAST:event_btnAddActionPerformed

    private void txtSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSearchActionPerformed
        executeFilter();
    }//GEN-LAST:event_txtSearchActionPerformed

    private void cbxCategoryActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbxCategoryActionPerformed
        executeFilter();
    }//GEN-LAST:event_cbxCategoryActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnHuy;
    private javax.swing.JComboBox<String> cbxCategory;
    private com.toedter.calendar.JDateChooser dateEnd;
    private com.toedter.calendar.JDateChooser dateStart;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JLabel lblMaKM;
    private javax.swing.JLabel lblPercent;
    private javax.swing.JLabel lblPercentSign;
    private javax.swing.JLabel lvlEndDate;
    private javax.swing.JLabel lvlStartDate;
    private Custom_Component.MyTextField txtPromoCode;
    public Custom_Component.MyTextField txtSearch;
    private javax.swing.JTextField txtPercent;
    // End of variables declaration//GEN-END:variables
}
