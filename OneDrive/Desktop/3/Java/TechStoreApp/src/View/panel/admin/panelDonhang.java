package View.panel.admin;

import Controller.DonHangController;

public class panelDonhang extends javax.swing.JPanel {

    private DonHangController controller;
    private javax.swing.table.TableRowSorter<javax.swing.table.TableModel> rowSorter;
    public java.util.List<Object[]> allData = new java.util.ArrayList<>();
    public int currentPage = 1;
    public int rowsPerPage = 10; // Muốn 1 trang có bao nhiêu dòng thì đổi ở đây
    public int totalPages = 1;
    private boolean isRendering = false;

    public panelDonhang() {
        initComponents();
        this.setBackground(java.awt.Color.WHITE);
        tblDonhang.getTableHeader().setBorder(javax.swing.BorderFactory.createEmptyBorder());
// 2. Tùy chỉnh Bảng (Table) giống hệt Web
        tblDonhang.setBackground(java.awt.Color.WHITE);
        tblDonhang.setRowHeight(50); // Cực kỳ quan trọng: Kéo giãn khoảng cách các hàng cho thoáng
        tblDonhang.setShowVerticalLines(false); // Ẩn đường kẻ dọc
        tblDonhang.setShowHorizontalLines(true); // Hiện đường kẻ ngang
        tblDonhang.setGridColor(new java.awt.Color(235, 235, 235)); // Đường kẻ ngang màu xám rất nhạt

// 3. Tùy chỉnh Tiêu đề của Bảng (Header)
        tblDonhang.getTableHeader().setBackground(java.awt.Color.WHITE);
        tblDonhang.getTableHeader().setForeground(new java.awt.Color(100, 100, 100)); // Chữ màu xám
        tblDonhang.getTableHeader().setFont(new java.awt.Font("Sansserif", java.awt.Font.BOLD, 15));
        tblDonhang.getTableHeader().setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(235, 235, 235))); // Chỉ để lại 1 viền mỏng ở dưới header

// 4. Phủ trắng vùng trống bên dưới bảng
        tblDonhang.setFillsViewportHeight(true);
        if (tblDonhang.getParent() instanceof javax.swing.JViewport) {
            tblDonhang.getParent().setBackground(java.awt.Color.WHITE);
        }
        // Khởi tạo bộ lọc và gắn nó vào bảng
        rowSorter = new javax.swing.table.TableRowSorter<>(tblDonhang.getModel());
        for (int i = 0; i < tblDonhang.getModel().getColumnCount(); i++) {
            rowSorter.setSortable(i, false);
        }
        tblDonhang.setRowSorter(rowSorter);

        // Style btnExcel programmatically
        btnExcel.putClientProperty("JButton.arc", 15);
        btnExcel.setBackground(new java.awt.Color(34, 197, 94)); // Modern Green
        btnExcel.setForeground(java.awt.Color.WHITE);
        btnExcel.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 12));

        // Add "Xem chi tiết" button in the top-right corner of the page header
        javax.swing.JButton btnDetail = new javax.swing.JButton("Xem chi tiết");
        btnDetail.putClientProperty("JButton.arc", 15);
        btnDetail.setBackground(new java.awt.Color(59, 130, 246)); // Modern Blue
        btnDetail.setForeground(java.awt.Color.WHITE);
        btnDetail.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 12));

        btnDetail.addActionListener(evt -> {
            int row = tblDonhang.getSelectedRow();
            if (row == -1) {
                javax.swing.JOptionPane.showMessageDialog(this,
                        "Vui lòng chọn một đơn hàng từ danh sách để xem chi tiết!",
                        "Thông báo",
                        javax.swing.JOptionPane.WARNING_MESSAGE);
                return;
            }
            String orderIdStr = tblDonhang.getValueAt(row, 0).toString().replace("ORD", "");
            if (controller != null) {
                controller.handleDoubleClick(Integer.parseInt(orderIdStr));
            }
        });

        this.add(btnDetail);

        // Custom Layout Manager Wrapper to place btnDetail next to btnExcel programmatically
        java.awt.LayoutManager2 originalLayout = (java.awt.LayoutManager2) this.getLayout();
        this.setLayout(new java.awt.LayoutManager2() {
            @Override
            public void addLayoutComponent(String name, java.awt.Component comp) {
                originalLayout.addLayoutComponent(name, comp);
            }

            @Override
            public void removeLayoutComponent(java.awt.Component comp) {
                originalLayout.removeLayoutComponent(comp);
            }

            @Override
            public java.awt.Dimension preferredLayoutSize(java.awt.Container parent) {
                return originalLayout.preferredLayoutSize(parent);
            }

            @Override
            public java.awt.Dimension minimumLayoutSize(java.awt.Container parent) {
                return originalLayout.minimumLayoutSize(parent);
            }

            @Override
            public void layoutContainer(java.awt.Container parent) {
                // Run the original GroupLayout calculation
                originalLayout.layoutContainer(parent);

                // Adjust bounds to insert btnDetail to the right of btnExcel
                int gap = 8;
                int btnWidth = 120;
                int btnHeight = btnExcel.getHeight() > 0 ? btnExcel.getHeight() : 35;
                int shift = btnWidth + gap; // 128

                if (myTextField1.getWidth() - shift > 0) {
                    myTextField1.setBounds(myTextField1.getX(), myTextField1.getY(), myTextField1.getWidth() - shift, myTextField1.getHeight());

                    jLabel6.setBounds(jLabel6.getX() - shift, jLabel6.getY(), jLabel6.getWidth(), jLabel6.getHeight());
                    cbxDonhang.setBounds(cbxDonhang.getX() - shift, cbxDonhang.getY(), cbxDonhang.getWidth(), cbxDonhang.getHeight());

                    jLabel7.setBounds(jLabel7.getX() - shift, jLabel7.getY(), jLabel7.getWidth(), jLabel7.getHeight());
                    cbxThanhtoan.setBounds(cbxThanhtoan.getX() - shift, cbxThanhtoan.getY(), cbxThanhtoan.getWidth(), cbxThanhtoan.getHeight());

                    btnExcel.setBounds(btnExcel.getX() - shift, btnExcel.getY(), btnExcel.getWidth(), btnExcel.getHeight());
                }

                // Position btnDetail to the right of the shifted btnExcel
                btnDetail.setBounds(btnExcel.getX() + btnExcel.getWidth() + gap, btnExcel.getY(), btnWidth, btnHeight);
            }

            @Override
            public void addLayoutComponent(java.awt.Component comp, Object constraints) {
                originalLayout.addLayoutComponent(comp, constraints);
            }

            @Override
            public java.awt.Dimension maximumLayoutSize(java.awt.Container target) {
                return originalLayout.maximumLayoutSize(target);
            }

            @Override
            public float getLayoutAlignmentX(java.awt.Container target) {
                return originalLayout.getLayoutAlignmentX(target);
            }

            @Override
            public float getLayoutAlignmentY(java.awt.Container target) {
                return originalLayout.getLayoutAlignmentY(target);
            }

            @Override
            public void invalidateLayout(java.awt.Container target) {
                originalLayout.invalidateLayout(target);
            }
        });

        // Set cell renderers for Status (Col 4) and Payment (Col 5)
        tblDonhang.getColumnModel().getColumn(4).setCellRenderer(new BadgeRenderer());
        tblDonhang.getColumnModel().getColumn(5).setCellRenderer(new BadgeRenderer());

        controller = new DonHangController(this);
        setupTableEvents();
        setupStatusCellEditor();
        controller.loadData();
        checkPermission();
    }

    public void checkPermission() {
        String feature = Util.AppConst.QL_DON_HANG;
        if (Util.UserSession.canDo(feature, Util.AppConst.ACTION_VIEW) == 0) {
            this.setVisible(false);
            return;
        }
        btnExcel.setVisible(Util.UserSession.canDo(feature, Util.AppConst.ACTION_DOWNLOAD) == 1);
    }
    private javax.swing.Timer searchTimer;

    private void setupTableEvents() {
        tblDonhang.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = tblDonhang.rowAtPoint(e.getPoint());
                    int col = tblDonhang.columnAtPoint(e.getPoint());

                    // Chỉ bỏ qua nếu click đúp vào cột 4 (Trạng thái) vì cột này dùng để sửa trạng thái
                    if (row != -1 && col != 4) {
                        Object cellValue = tblDonhang.getValueAt(row, 0);
                        if (cellValue != null) {
                            // Tách lấy phần số từ mã đơn hàng (Ví dụ: "ORD1" -> "1")
                            String orderIdStr = cellValue.toString().trim().replaceAll("\\D+", "");
                            if (controller != null && !orderIdStr.isEmpty()) {
                                controller.handleDoubleClick(Integer.parseInt(orderIdStr));
                            }
                        }
                    }
                }
            }
        });
    }

    public void renderPage() {
        isRendering = true;
        if (tblDonhang.isEditing()) {
            tblDonhang.getCellEditor().cancelCellEditing();
        }
        javax.swing.table.DefaultTableModel model = (javax.swing.table.DefaultTableModel) tblDonhang.getModel();
        model.setRowCount(0); // Xóa trắng bảng

        // Tính toán vị trí bắt đầu và kết thúc để cắt dữ liệu
        int start = (currentPage - 1) * rowsPerPage;
        int end = Math.min(start + rowsPerPage, allData.size());

        // Đổ dữ liệu đã cắt lên bảng
        for (int i = start; i < end; i++) {
            model.addRow(allData.get(i));
        }

        // Cập nhật con số trên Label
        lblPage.setText("Trang " + currentPage + " / " + totalPages);
        isRendering = false;
    }

    private void setupStatusCellEditor() {
        // 1. Tạo ComboBox chứa các trạng thái chuẩn bằng tiếng Việt
        javax.swing.JComboBox<String> cbxStatusEditor = new javax.swing.JComboBox<>(
                new String[]{"Chờ xử lý", "Đã xác nhận", "Đang chuẩn bị", "Đang giao hàng", "Đã giao", "Đã hủy"}
        );
        cbxStatusEditor.setFont(tblDonhang.getFont());

        // 2. Gắn ComboBox này vào cột số 4 (Cột Trạng thái)
        javax.swing.table.TableColumn statusColumn = tblDonhang.getColumnModel().getColumn(4);
        statusColumn.setCellEditor(new javax.swing.DefaultCellEditor(cbxStatusEditor));

        // 3. Lắng nghe sự thay đổi dữ liệu trên bảng
        tblDonhang.getModel().addTableModelListener(e -> {
            // Chỉ chạy lệnh Update nếu không phải do hàm renderPage đang đổ dữ liệu
            if (!isRendering && e.getType() == javax.swing.event.TableModelEvent.UPDATE && e.getColumn() == 4) {
                int row = e.getFirstRow();
                javax.swing.table.TableModel model = (javax.swing.table.TableModel) e.getSource();

                // Lấy ID và Trạng thái MỚI (Vừa chọn trên ComboBox)
                String orderIdStr = model.getValueAt(row, 0).toString().replace("ORD", "");
                String newStatus = model.getValueAt(row, 4).toString();

                // Ánh xạ ngược trạng thái tiếng Việt về mã tiếng Anh để cập nhật vào Database
                String newStatusEn = newStatus;
                switch (newStatus) {
                    case "Chờ xử lý":
                        newStatusEn = "PENDING";
                        break;
                    case "Đã xác nhận":
                        newStatusEn = "CONFIRMED";
                        break;
                    case "Đang chuẩn bị":
                        newStatusEn = "PROCESSING";
                        break;
                    case "Đang giao hàng":
                        newStatusEn = "SHIPPING";
                        break;
                    case "Đã giao":
                        newStatusEn = "DELIVERED";
                        break;
                    case "Đã hủy":
                        newStatusEn = "CANCELLED";
                        break;
                }

                // Lấy Trạng thái CŨ (Trạng thái gốc lưu trong biến allData trước khi bị sửa)
                int start = (currentPage - 1) * rowsPerPage;
                String oldStatus = allData.get(start + row)[4].toString();

                // Gửi qua Controller gồm: ID, Trạng thái Mới (English), và Trạng thái Cũ (English)
                if (controller != null) {
                    controller.updateOrderStatus(Integer.parseInt(orderIdStr), newStatusEn, oldStatus);
                }
            }
        });
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        ChuyenPageSp = new javax.swing.JPanel();
        btnPrev = new javax.swing.JButton();
        lblPage = new javax.swing.JLabel();
        btnNext = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        myTextField1 = new Custom_Component.MyTextField();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblDonhang = new javax.swing.JTable();
        cbxDonhang = new javax.swing.JComboBox<>();
        cbxThanhtoan = new javax.swing.JComboBox<>();
        btnExcel = new javax.swing.JButton();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();

        setBackground(new java.awt.Color(255, 255, 255));
        setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        ChuyenPageSp.setBackground(new java.awt.Color(255, 255, 255));

        btnPrev.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N
        btnPrev.setText("<");
        btnPrev.addActionListener(this::btnPrevActionPerformed);

        lblPage.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N
        lblPage.setText("Trang 1 / 1");

        btnNext.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N
        btnNext.setText(">");
        btnNext.addActionListener(this::btnNextActionPerformed);

        javax.swing.GroupLayout ChuyenPageSpLayout = new javax.swing.GroupLayout(ChuyenPageSp);
        ChuyenPageSp.setLayout(ChuyenPageSpLayout);
        ChuyenPageSpLayout.setHorizontalGroup(
            ChuyenPageSpLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(ChuyenPageSpLayout.createSequentialGroup()
                .addComponent(btnPrev)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblPage, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnNext))
        );
        ChuyenPageSpLayout.setVerticalGroup(
            ChuyenPageSpLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(ChuyenPageSpLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(ChuyenPageSpLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnPrev)
                    .addComponent(lblPage)
                    .addComponent(btnNext))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 32)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 102, 0));
        jLabel1.setText("QUẢN LÝ ĐƠN HÀNG");

        myTextField1.addActionListener(this::myTextField1ActionPerformed);

        jLabel2.setFont(new java.awt.Font("SansSerif", 0, 12)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(153, 153, 153));
        jLabel2.setText("Theo dõi và xử lý trạng thái đơn đặt hàng");

        jLabel3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Resource/search.png"))); // NOI18N

        jScrollPane1.setBorder(null);

        tblDonhang.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        tblDonhang.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "Mã đơn hàng", "Tên khách hàng", "Ngày đặt", "Tổng tiền", "Trạng thái", "Thanh toán"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, true, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(tblDonhang);
        if (tblDonhang.getColumnModel().getColumnCount() > 0) {
            tblDonhang.getColumnModel().getColumn(0).setResizable(false);
            tblDonhang.getColumnModel().getColumn(1).setResizable(false);
            tblDonhang.getColumnModel().getColumn(2).setResizable(false);
            tblDonhang.getColumnModel().getColumn(3).setResizable(false);
            tblDonhang.getColumnModel().getColumn(4).setResizable(false);
            tblDonhang.getColumnModel().getColumn(5).setResizable(false);
        }

        cbxDonhang.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        cbxDonhang.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All", "Chờ xử lý", "Đã xác nhận", "Đang chuẩn bị", "Đang giao hàng", "Đã giao", "Đã hủy" }));
        cbxDonhang.addActionListener(this::cbxDonhangActionPerformed);

        cbxThanhtoan.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        cbxThanhtoan.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All", "Thành công", "Thất bại", "Chờ thanh toán", "Đã hoàn tiền" }));
        cbxThanhtoan.addActionListener(this::cbxThanhtoanActionPerformed);

        btnExcel.setBackground(new java.awt.Color(0, 204, 51));
        btnExcel.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnExcel.setForeground(new java.awt.Color(255, 255, 255));
        btnExcel.setText("Xuất Excel");
        btnExcel.addActionListener(this::btnExcelActionPerformed);

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel6.setText("Trạng thái đơn hàng");

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel7.setText("Trạng thái thanh toán");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane1)
            .addGroup(layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addComponent(jLabel1)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(myTextField1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(cbxDonhang, javax.swing.GroupLayout.PREFERRED_SIZE, 107, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel6))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(cbxThanhtoan, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(18, 18, 18)
                        .addComponent(btnExcel)
                        .addGap(8, 8, 8))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel2)
                        .addGap(0, 0, Short.MAX_VALUE))))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(591, Short.MAX_VALUE)
                .addComponent(ChuyenPageSp, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18))
        );

        layout.linkSize(javax.swing.SwingConstants.HORIZONTAL, new java.awt.Component[] {cbxDonhang, cbxThanhtoan});

        layout.linkSize(javax.swing.SwingConstants.HORIZONTAL, new java.awt.Component[] {jLabel6, jLabel7});

        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addGap(0, 0, 0)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(jLabel7))
                .addGap(2, 2, 2)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel3)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(myTextField1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(cbxDonhang, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(cbxThanhtoan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnExcel)))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 218, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(ChuyenPageSp, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnPrevActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPrevActionPerformed
        if (currentPage > 1) { // Nếu chưa phải trang đầu tiên
            currentPage--;     // Giảm số trang
            renderPage();      // Vẽ lại bảng
        }
    }//GEN-LAST:event_btnPrevActionPerformed

    private void btnNextActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNextActionPerformed
        if (currentPage < totalPages) { // Nếu chưa tới trang cuối cùng
            currentPage++;              // Tăng số trang
            renderPage();               // Vẽ lại bảng
        }
    }//GEN-LAST:event_btnNextActionPerformed

    private void cbxDonhangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbxDonhangActionPerformed
        if (controller != null) {
            controller.handleSearch();
        }
    }//GEN-LAST:event_cbxDonhangActionPerformed

    private void cbxThanhtoanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbxThanhtoanActionPerformed
        if (controller != null) {
            controller.handleSearch();
        }
    }//GEN-LAST:event_cbxThanhtoanActionPerformed

    private void btnExcelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExcelActionPerformed
        if (controller != null) {
            controller.handleExportExcel();
        }
    }//GEN-LAST:event_btnExcelActionPerformed

    private void myTextField1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_myTextField1ActionPerformed
        if (controller != null) {
            controller.handleSearch();
        }
    }//GEN-LAST:event_myTextField1ActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel ChuyenPageSp;
    private javax.swing.JButton btnExcel;
    private javax.swing.JButton btnNext;
    private javax.swing.JButton btnPrev;
    public javax.swing.JComboBox<String> cbxDonhang;
    public javax.swing.JComboBox<String> cbxThanhtoan;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblPage;
    public Custom_Component.MyTextField myTextField1;
    private javax.swing.JTable tblDonhang;
    // End of variables declaration//GEN-END:variables

    public static class BadgeRenderer extends javax.swing.table.DefaultTableCellRenderer {

        @Override
        public java.awt.Component getTableCellRendererComponent(javax.swing.JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            java.awt.Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            if (value == null) {
                return c;
            }

            String text = value.toString().trim();
            java.awt.Color bg = java.awt.Color.WHITE;
            java.awt.Color fg = java.awt.Color.BLACK;

            String labelText = text;
            String textUpper = text.toUpperCase();

            // Việt hóa text dựa vào cột hiển thị
            if (column == 4) { // Cột Trạng thái Đơn hàng
                switch (textUpper) {
                    case "PENDING":
                        labelText = "Chờ xử lý";
                        break;
                    case "CONFIRMED":
                        labelText = "Đã xác nhận";
                        break;
                    case "PROCESSING":
                        labelText = "Đang chuẩn bị";
                        break;
                    case "SHIPPING":
                        labelText = "Đang giao hàng";
                        break;
                    case "DELIVERED":
                        labelText = "Đã giao";
                        break;
                    case "CANCELLED":
                        labelText = "Đã hủy";
                        break;
                }
            } else if (column == 5) { // Cột Trạng thái Thanh toán
                switch (textUpper) {
                    case "PENDING":
                        labelText = "Chờ thanh toán";
                        break;
                    case "SUCCESS":
                    case "PAID":
                        labelText = "Thành công";
                        break;
                    case "FAILED":
                        labelText = "Thất bại";
                        break;
                    case "REFUNDED":
                        labelText = "Đã hoàn tiền";
                        break;
                }
            }

            // Thiết lập màu sắc dựa trên văn bản tiếng Việt
            switch (labelText) {
                case "Đã giao":
                case "Thành công":
                case "Đang hoạt động":
                    bg = new java.awt.Color(220, 252, 231); // Light Green
                    fg = new java.awt.Color(21, 128, 61);    // Dark Green
                    break;
                case "Đã hủy":
                case "Thất bại":
                case "Đã hết hạn":
                    bg = new java.awt.Color(254, 226, 226); // Light Red
                    fg = new java.awt.Color(185, 28, 28);    // Dark Red
                    break;
                case "Chờ xử lý":
                case "Chờ thanh toán":
                    bg = new java.awt.Color(239, 246, 255); // Light Blue
                    fg = new java.awt.Color(29, 78, 216);    // Dark Blue
                    break;
                case "Đã xác nhận":
                    bg = new java.awt.Color(237, 233, 254); // Light Purple/Indigo
                    fg = new java.awt.Color(109, 40, 217);   // Dark Purple/Indigo
                    break;
                case "Đang chuẩn bị":
                    bg = new java.awt.Color(255, 237, 213); // Light Orange
                    fg = new java.awt.Color(194, 65, 12);    // Dark Orange
                    break;
                case "Đang giao hàng":
                    bg = new java.awt.Color(254, 249, 195); // Light Yellow
                    fg = new java.awt.Color(133, 77, 14);    // Dark Yellow
                    break;
                case "Đã hoàn tiền":
                    bg = new java.awt.Color(243, 232, 255); // Light Purple
                    fg = new java.awt.Color(109, 40, 217);   // Dark Purple
                    break;
                case "Sắp diễn ra":
                    bg = new java.awt.Color(204, 251, 241); // Light Teal
                    fg = new java.awt.Color(15, 118, 110);   // Dark Teal
                    break;
                default:
                    bg = new java.awt.Color(243, 244, 246); // Light Grey
                    fg = new java.awt.Color(75, 85, 99);     // Dark Grey
                    break;
            }

            final boolean isSel = isSelected;
            final javax.swing.JTable tbl = table;
            final String finalLabelText = labelText;

            javax.swing.JLabel lbl = new javax.swing.JLabel(finalLabelText) {
                @Override
                protected void paintComponent(java.awt.Graphics g) {
                    java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
                    g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);

                    // Fill cell background
                    if (isSel) {
                        g2.setColor(tbl.getSelectionBackground());
                    } else {
                        g2.setColor(tbl.getBackground());
                    }
                    g2.fillRect(0, 0, getWidth(), getHeight());

                    // Draw badge background
                    g2.setColor(getBackground());
                    g2.fillRoundRect(8, 10, getWidth() - 16, getHeight() - 20, 12, 12);

                    g2.dispose();
                    super.paintComponent(g);
                }
            };

            lbl.setHorizontalAlignment(javax.swing.JLabel.CENTER);
            lbl.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 12));
            lbl.setForeground(fg);
            lbl.setBackground(bg);
            lbl.setOpaque(false);
            return lbl;
        }
    }
}
