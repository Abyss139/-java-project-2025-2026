/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package View.User;

import DAO.TokenDAO;
import Util.AppConst;
import Util.TokenMonitorManager;
import Util.UserSession;
import View.auth.LoginForm;
import View.panel.admin.panelBanhang;
import View.panel.admin.panelKhachHang;
import View.panel.admin.panelGiaodich;
import View.panel.admin.panelDonhang;
import View.panel.admin.panelKho;
import View.panel.admin.panelKhuyenmai;
import View.panel.admin.panelRolePermission;
import View.panel.admin.panelSanpham;
import View.panel.admin.panelTaikhoan;
import View.panel.admin.panelThongke;
import View.panel.admin.panelTrangchu;
import java.awt.Color;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 *
 * @author phamd
 */
public class AdminForm extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(AdminForm.class.getName());
    private JLabel currentSelectedLabel = null;

    /**
     * Creates new form Main
     */
    public AdminForm() {
        initComponents();
        this.setExtendedState(javax.swing.JFrame.MAXIMIZED_BOTH);
        btnDoanhSo.setVisible(false);
        btnThongke.setVisible(false);

        // Cấu hình thanh Menu phong cách hiện đại với tông màu cam thương hiệu
        Menu.setBackground(Color.WHITE);
        title.setText("SMARTHUB"); // Đổi tên thành SMARTHUB theo ảnh tham khảo
        title.setForeground(new Color(255, 102, 0)); // Chữ SMARTHUB màu cam
        Title2.setForeground(new Color(15, 23, 42)); // Chữ Quản lý màu slate tối
        jPanel3.setBackground(new Color(241, 245, 249)); // Đường phân cách màu xám nhạt

        // Ẩn nút LOG OUT ở dưới cùng thanh Menu
        myButton1.setVisible(false);

        // Thiết lập cấu trúc Top Bar phía bên phải (trên panelView)
        Layout.remove(panelView);

        javax.swing.JPanel rightContainer = new javax.swing.JPanel(new java.awt.BorderLayout());
        rightContainer.setBackground(Color.WHITE);

        javax.swing.JPanel topBar = createTopBar();
        rightContainer.add(topBar, java.awt.BorderLayout.NORTH);
        rightContainer.add(panelView, java.awt.BorderLayout.CENTER);

        Layout.add(rightContainer, java.awt.BorderLayout.CENTER);

        applyMenuPermissions();

        if (UserSession.canDo(AppConst.DASHBOARD, AppConst.ACTION_VIEW) == 1) {
            showPanel(new panelTrangchu());
            resetMenuButtons(btnTrangchu);
        } else {
            if (UserSession.canDo(AppConst.BAN_HANG, AppConst.ACTION_VIEW) == 1) {
                showPanel(new panelBanhang());
                resetMenuButtons(btnBanhang);
            } else if (UserSession.canDo(AppConst.QL_SAN_PHAM, AppConst.ACTION_VIEW) == 1) {
                showPanel(new panelSanpham());
                resetMenuButtons(btnSanpham);
            } else if (UserSession.canDo(AppConst.QL_KHACH_HANG, AppConst.ACTION_VIEW) == 1) {
                showPanel(new panelKhachHang());
                resetMenuButtons(btnKhachHang);
            } else if (UserSession.canDo(AppConst.QL_DON_HANG, AppConst.ACTION_VIEW) == 1) {
                showPanel(new panelDonhang());
                resetMenuButtons(btnHoadon);
            } else if (UserSession.canDo(AppConst.QL_KHUYEN_MAI, AppConst.ACTION_VIEW) == 1) {
                showPanel(new panelKhuyenmai());
                resetMenuButtons(btnKhuyenmai);
            } else if (UserSession.canDo(AppConst.QL_NHAN_VIEN, AppConst.ACTION_VIEW) == 1) {
                showPanel(new panelTaikhoan());
                resetMenuButtons(btnTaikhoan);
            } else if (UserSession.canDo(AppConst.QL_PHAN_QUYEN, AppConst.ACTION_VIEW) == 1) {
                showPanel(new panelRolePermission());
                resetMenuButtons(btnRole);
            } else {
                showPanel(new panelTrangchu());
                resetMenuButtons(btnTrangchu);
            }
        }

    }

    private void showPanel(JPanel panel) {
        panelView.removeAll();
        panelView.setLayout(new java.awt.BorderLayout());
        panelView.add(panel, java.awt.BorderLayout.CENTER);

        panelView.revalidate();
        panelView.repaint();
    }

    private void resetMenuButtons(javax.swing.JLabel activeLabel) {
        currentSelectedLabel = activeLabel;
        btnArrowTrangchu.setOpaque(false);
        if (activeLabel == btnTrangchu) {
            btnArrowTrangchu.setForeground(new Color(255, 102, 0));
        } else {
            btnArrowTrangchu.setForeground(new Color(100, 116, 139));
        }
        javax.swing.JLabel[] labels = {btnTrangchu, btnDoanhSo, btnThongke, btnBanhang, btnSanpham, btnHoadon, btnKhuyenmai, btnTaikhoan, btnRole, btnKhachHang};

        for (javax.swing.JLabel lbl : labels) {
            if (lbl instanceof MenuLabel) {
                ((MenuLabel) lbl).setSelected(lbl == activeLabel);
            } else {
                lbl.setOpaque(false);
                if (lbl == activeLabel) {
                    lbl.setForeground(Color.WHITE);
                } else {
                    lbl.setForeground(new Color(51, 65, 85));
                }
            }
        }
        btnArrowTrangchu.repaint();
    }

    public void applyMenuPermissions() {
        boolean canViewTrangChu = (UserSession.canDo(AppConst.DASHBOARD, AppConst.ACTION_VIEW) == 1);
        btnTrangchu.setVisible(canViewTrangChu);

        boolean canViewThongKe = (UserSession.canDo(AppConst.THONG_KE, AppConst.ACTION_VIEW) == 1);
        boolean canViewDoanhSo = (UserSession.canDo(AppConst.DOANH_SO, AppConst.ACTION_VIEW) == 1);

        btnArrowTrangchu.setVisible(canViewTrangChu && (canViewThongKe || canViewDoanhSo));
        btnThongke.setVisible(isTrangChuExpanded && canViewThongKe);
        btnDoanhSo.setVisible(isTrangChuExpanded && canViewDoanhSo);

        btnBanhang.setVisible(UserSession.canDo(AppConst.BAN_HANG, AppConst.ACTION_VIEW) == 1);
        btnSanpham.setVisible(UserSession.canDo(AppConst.QL_SAN_PHAM, AppConst.ACTION_VIEW) == 1);
        btnKhachHang.setVisible(UserSession.canDo(AppConst.QL_KHACH_HANG, AppConst.ACTION_VIEW) == 1);
        btnHoadon.setVisible(UserSession.canDo(AppConst.QL_DON_HANG, AppConst.ACTION_VIEW) == 1);
        btnKhuyenmai.setVisible(UserSession.canDo(AppConst.QL_KHUYEN_MAI, AppConst.ACTION_VIEW) == 1);
        btnTaikhoan.setVisible(UserSession.canDo(AppConst.QL_NHAN_VIEN, AppConst.ACTION_VIEW) == 1);
        btnRole.setVisible(UserSession.canDo(AppConst.QL_PHAN_QUYEN, AppConst.ACTION_VIEW) == 1);

        this.revalidate();
        this.repaint();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        Layout = new javax.swing.JPanel();
        panelView = new javax.swing.JPanel();
        Menu = new javax.swing.JPanel();
        title = new LogoLabel();
        jPanel3 = new javax.swing.JPanel();
        Title2 = new javax.swing.JLabel();
        btnTrangchu = new MenuLabel();
        btnArrowTrangchu = new javax.swing.JLabel();
        btnBanhang = new MenuLabel();
        btnSanpham = new MenuLabel();
        btnHoadon = new MenuLabel();
        btnKhuyenmai = new MenuLabel();
        btnTaikhoan = new MenuLabel();
        btnDoanhSo = new MenuLabel();
        btnThongke = new MenuLabel();
        btnRole = new MenuLabel();
        btnKhachHang = new MenuLabel();
        myButton1 = new Custom_Component.MyButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBackground(new java.awt.Color(255, 255, 255));

        Layout.setBackground(new java.awt.Color(255, 255, 255));
        Layout.setLayout(new java.awt.BorderLayout());

        panelView.setPreferredSize(new java.awt.Dimension(1545, 916));
        panelView.setLayout(new java.awt.BorderLayout());
        Layout.add(panelView, java.awt.BorderLayout.CENTER);

        Menu.setBackground(new java.awt.Color(23, 37, 84));
        Menu.setPreferredSize(new java.awt.Dimension(300, 452));

        title.setFont(new java.awt.Font("SansSerif", 1, 24)); // NOI18N
        title.setForeground(new java.awt.Color(255, 102, 0));
        title.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        title.setText("ADMIN PORTAL");

        jPanel3.setBackground(new java.awt.Color(102, 102, 102));
        jPanel3.setPreferredSize(new java.awt.Dimension(0, 4));

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 4, Short.MAX_VALUE)
        );

        Title2.setFont(new java.awt.Font("SansSerif", 1, 18)); // NOI18N
        Title2.setForeground(new java.awt.Color(255, 255, 255));
        Title2.setText("   Quản lý");

        btnTrangchu.setBackground(new java.awt.Color(23, 37, 84));
        btnTrangchu.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N
        btnTrangchu.setForeground(new java.awt.Color(153, 153, 153));
        btnTrangchu.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Resource/1.png"))); // NOI18N
        btnTrangchu.setText("Trang chủ");
        btnTrangchu.setFocusable(false);
        btnTrangchu.setIconTextGap(15);
        btnTrangchu.setMaximumSize(new java.awt.Dimension(105, 40));
        btnTrangchu.setMinimumSize(new java.awt.Dimension(105, 40));
        btnTrangchu.setOpaque(true);
        btnTrangchu.setPreferredSize(new java.awt.Dimension(82, 50));
        btnTrangchu.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnTrangchuMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnTrangchuMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnTrangchuMouseExited(evt);
            }
        });

        btnArrowTrangchu.setForeground(new java.awt.Color(255, 255, 255));
        btnArrowTrangchu.setText("▼");
        btnArrowTrangchu.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnArrowTrangchuMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnArrowTrangchuMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnArrowTrangchuMouseExited(evt);
            }
        });

        btnBanhang.setBackground(new java.awt.Color(23, 37, 84));
        btnBanhang.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N
        btnBanhang.setForeground(new java.awt.Color(153, 153, 153));
        btnBanhang.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Resource/2.png"))); // NOI18N
        btnBanhang.setText("Bán hàng tại quầy");
        btnBanhang.setFocusable(false);
        btnBanhang.setIconTextGap(15);
        btnBanhang.setOpaque(true);
        btnBanhang.setPreferredSize(new java.awt.Dimension(82, 50));
        btnBanhang.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnBanhangMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnBanhangMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnBanhangMouseExited(evt);
            }
        });

        btnSanpham.setBackground(new java.awt.Color(23, 37, 84));
        btnSanpham.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N
        btnSanpham.setForeground(new java.awt.Color(153, 153, 153));
        btnSanpham.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Resource/5.png"))); // NOI18N
        btnSanpham.setText("Quản lý Sản phẩm");
        btnSanpham.setFocusable(false);
        btnSanpham.setIconTextGap(15);
        btnSanpham.setOpaque(true);
        btnSanpham.setPreferredSize(new java.awt.Dimension(82, 50));
        btnSanpham.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnSanphamMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnSanphamMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnSanphamMouseExited(evt);
            }
        });

        btnHoadon.setBackground(new java.awt.Color(23, 37, 84));
        btnHoadon.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N
        btnHoadon.setForeground(new java.awt.Color(153, 153, 153));
        btnHoadon.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Resource/7.png"))); // NOI18N
        btnHoadon.setText("Quản lý Đơn Hàng");
        btnHoadon.setFocusable(false);
        btnHoadon.setIconTextGap(15);
        btnHoadon.setOpaque(true);
        btnHoadon.setPreferredSize(new java.awt.Dimension(82, 50));
        btnHoadon.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnHoadonMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnHoadonMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnHoadonMouseExited(evt);
            }
        });

        btnKhuyenmai.setBackground(new java.awt.Color(23, 37, 84));
        btnKhuyenmai.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N
        btnKhuyenmai.setForeground(new java.awt.Color(153, 153, 153));
        btnKhuyenmai.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Resource/3.png"))); // NOI18N
        btnKhuyenmai.setText("Quản lý Khuyến Mãi");
        btnKhuyenmai.setFocusable(false);
        btnKhuyenmai.setIconTextGap(15);
        btnKhuyenmai.setOpaque(true);
        btnKhuyenmai.setPreferredSize(new java.awt.Dimension(82, 50));
        btnKhuyenmai.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnKhuyenmaiMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnKhuyenmaiMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnKhuyenmaiMouseExited(evt);
            }
        });

        btnTaikhoan.setBackground(new java.awt.Color(23, 37, 84));
        btnTaikhoan.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N
        btnTaikhoan.setForeground(new java.awt.Color(153, 153, 153));
        btnTaikhoan.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Resource/8.png"))); // NOI18N
        btnTaikhoan.setText("Quản lý Nhân viên");
        btnTaikhoan.setFocusable(false);
        btnTaikhoan.setIconTextGap(15);
        btnTaikhoan.setOpaque(true);
        btnTaikhoan.setPreferredSize(new java.awt.Dimension(82, 50));
        btnTaikhoan.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnTaikhoanMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnTaikhoanMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnTaikhoanMouseExited(evt);
            }
        });

        btnDoanhSo.setBackground(new java.awt.Color(23, 37, 84));
        btnDoanhSo.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N
        btnDoanhSo.setForeground(new java.awt.Color(153, 153, 153));
        btnDoanhSo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Resource/6.png"))); // NOI18N
        btnDoanhSo.setText("Doanh Số");
        btnDoanhSo.setFocusable(false);
        btnDoanhSo.setIconTextGap(15);
        btnDoanhSo.setOpaque(true);
        btnDoanhSo.setPreferredSize(new java.awt.Dimension(82, 50));
        btnDoanhSo.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnDoanhSoMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnDoanhSoMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnDoanhSoMouseExited(evt);
            }
        });

        btnThongke.setBackground(new java.awt.Color(255, 255, 255));
        btnThongke.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N
        btnThongke.setForeground(new java.awt.Color(153, 153, 153));
        btnThongke.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Resource/4.png"))); // NOI18N
        btnThongke.setText("Thống kê");
        btnThongke.setFocusable(false);
        btnThongke.setIconTextGap(15);
        btnThongke.setMaximumSize(new java.awt.Dimension(100, 40));
        btnThongke.setMinimumSize(new java.awt.Dimension(100, 40));
        btnThongke.setPreferredSize(new java.awt.Dimension(82, 50));
        btnThongke.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnThongkeMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnThongkeMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnThongkeMouseExited(evt);
            }
        });

        btnRole.setBackground(new java.awt.Color(23, 37, 84));
        btnRole.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N
        btnRole.setForeground(new java.awt.Color(153, 153, 153));
        btnRole.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Resource/8.png"))); // NOI18N
        btnRole.setText("Quản lý Phân quyền");
        btnRole.setFocusable(false);
        btnRole.setIconTextGap(15);
        btnRole.setOpaque(true);
        btnRole.setPreferredSize(new java.awt.Dimension(82, 50));
        btnRole.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnRoleMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnRoleMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnRoleMouseExited(evt);
            }
        });

        btnKhachHang.setBackground(new java.awt.Color(23, 37, 84));
        btnKhachHang.setFont(new java.awt.Font("SansSerif", 1, 14)); // NOI18N
        btnKhachHang.setForeground(new java.awt.Color(153, 153, 153));
        btnKhachHang.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Resource/6.png"))); // NOI18N
        btnKhachHang.setText("Quản lý Khách hàng");
        btnKhachHang.setFocusable(false);
        btnKhachHang.setIconTextGap(15);
        btnKhachHang.setOpaque(true);
        btnKhachHang.setPreferredSize(new java.awt.Dimension(82, 50));
        btnKhachHang.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnKhachHangMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnKhachHangMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnKhachHangMouseExited(evt);
            }
        });

        myButton1.setBackground(new java.awt.Color(23, 37, 84));
        myButton1.setForeground(new java.awt.Color(255, 0, 0));
        myButton1.setText("LOG OUT");
        myButton1.setToolTipText("");
        myButton1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        myButton1.addActionListener(this::myButton1ActionPerformed);

        javax.swing.GroupLayout MenuLayout = new javax.swing.GroupLayout(Menu);
        Menu.setLayout(MenuLayout);
        MenuLayout.setHorizontalGroup(
            MenuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(MenuLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(MenuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel3, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 294, Short.MAX_VALUE)
                    .addComponent(title, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(Title2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnTaikhoan, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnKhuyenmai, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnHoadon, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnBanhang, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnSanpham, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnRole, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(MenuLayout.createSequentialGroup()
                        .addGroup(MenuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btnDoanhSo, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(MenuLayout.createSequentialGroup()
                                .addComponent(btnTrangchu, javax.swing.GroupLayout.PREFERRED_SIZE, 236, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(0, 0, 0)
                                .addComponent(btnArrowTrangchu, javax.swing.GroupLayout.DEFAULT_SIZE, 52, Short.MAX_VALUE))
                            .addComponent(btnThongke, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addContainerGap())
                    .addComponent(btnKhachHang, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
        );
        MenuLayout.setVerticalGroup(
            MenuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(MenuLayout.createSequentialGroup()
                .addComponent(title)
                .addGap(10, 10, 10)
                .addGroup(MenuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(btnTrangchu, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnArrowTrangchu, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(4, 4, 4)
                .addComponent(btnThongke, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(4, 4, 4)
                .addComponent(btnDoanhSo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(4, 4, 4)
                .addComponent(btnBanhang, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(Title2, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(4, 4, 4)
                .addComponent(btnSanpham, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(4, 4, 4)
                .addComponent(btnKhachHang, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(4, 4, 4)
                .addComponent(btnHoadon, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(4, 4, 4)
                .addComponent(btnKhuyenmai, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(4, 4, 4)
                .addComponent(btnTaikhoan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(4, 4, 4)
                .addComponent(btnRole, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12))
        );


        Layout.add(Menu, java.awt.BorderLayout.WEST);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(Layout, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(Layout, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnTrangchuMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnTrangchuMouseEntered
        styleMenuButtonHover(btnTrangchu, true);
    }//GEN-LAST:event_btnTrangchuMouseEntered

    private void btnTrangchuMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnTrangchuMouseExited
        styleMenuButtonHover(btnTrangchu, false);
    }//GEN-LAST:event_btnTrangchuMouseExited

    private void btnBanhangMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnBanhangMouseEntered
        styleMenuButtonHover(btnBanhang, true);
    }//GEN-LAST:event_btnBanhangMouseEntered

    private void btnBanhangMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnBanhangMouseExited
        styleMenuButtonHover(btnBanhang, false);
    }//GEN-LAST:event_btnBanhangMouseExited

    private void btnSanphamMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnSanphamMouseEntered
        styleMenuButtonHover(btnSanpham, true);
    }//GEN-LAST:event_btnSanphamMouseEntered

    private void btnSanphamMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnSanphamMouseExited
        styleMenuButtonHover(btnSanpham, false);
    }//GEN-LAST:event_btnSanphamMouseExited

    private void btnHoadonMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnHoadonMouseEntered
        styleMenuButtonHover(btnHoadon, true);
    }//GEN-LAST:event_btnHoadonMouseEntered

    private void btnHoadonMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnHoadonMouseExited
        styleMenuButtonHover(btnHoadon, false);
    }//GEN-LAST:event_btnHoadonMouseExited

    private void btnKhuyenmaiMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnKhuyenmaiMouseEntered
        styleMenuButtonHover(btnKhuyenmai, true);
    }//GEN-LAST:event_btnKhuyenmaiMouseEntered

    private void btnKhuyenmaiMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnKhuyenmaiMouseExited
        styleMenuButtonHover(btnKhuyenmai, false);
    }//GEN-LAST:event_btnKhuyenmaiMouseExited

    private void btnTaikhoanMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnTaikhoanMouseEntered
        styleMenuButtonHover(btnTaikhoan, true);
    }//GEN-LAST:event_btnTaikhoanMouseEntered

    private void btnTaikhoanMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnTaikhoanMouseExited
        styleMenuButtonHover(btnTaikhoan, false);
    }//GEN-LAST:event_btnTaikhoanMouseExited

    private void btnDoanhSoMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnDoanhSoMouseEntered
        styleMenuButtonHover(btnDoanhSo, true);
    }//GEN-LAST:event_btnDoanhSoMouseEntered

    private void btnDoanhSoMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnDoanhSoMouseExited
        styleMenuButtonHover(btnDoanhSo, false);
    }//GEN-LAST:event_btnDoanhSoMouseExited

    private void btnThongkeMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnThongkeMouseEntered
        styleMenuButtonHover(btnThongke, true);
    }//GEN-LAST:event_btnThongkeMouseEntered

    private void btnThongkeMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnThongkeMouseExited
        styleMenuButtonHover(btnThongke, false);
    }//GEN-LAST:event_btnThongkeMouseExited

    private void btnTrangchuMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnTrangchuMouseClicked
        showPanel(new panelTrangchu());
        currentSelectedLabel = btnTrangchu;
        resetMenuButtons(btnTrangchu);
    }//GEN-LAST:event_btnTrangchuMouseClicked

    private void btnBanhangMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnBanhangMouseClicked
        showPanel(new panelBanhang()); // Đảm bảo tên class Panel này đúng
        currentSelectedLabel = btnBanhang;
        resetMenuButtons(btnBanhang);
    }//GEN-LAST:event_btnBanhangMouseClicked

    private void btnSanphamMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnSanphamMouseClicked
        showPanel(new panelSanpham());
        currentSelectedLabel = btnSanpham;
        resetMenuButtons(btnSanpham);
    }//GEN-LAST:event_btnSanphamMouseClicked

    private void btnHoadonMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnHoadonMouseClicked
        showPanel(new panelDonhang()); // Đảm bảo tên class Panel này đúng
        currentSelectedLabel = btnHoadon;
        resetMenuButtons(btnHoadon);
    }//GEN-LAST:event_btnHoadonMouseClicked

    private void btnKhuyenmaiMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnKhuyenmaiMouseClicked
        showPanel(new panelKhuyenmai()); // Đảm bảo tên class Panel này đúng
        currentSelectedLabel = btnKhuyenmai;
        resetMenuButtons(btnKhuyenmai);
    }//GEN-LAST:event_btnKhuyenmaiMouseClicked

    private void btnTaikhoanMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnTaikhoanMouseClicked
        showPanel(new panelTaikhoan());
        currentSelectedLabel = btnTaikhoan;
        resetMenuButtons(btnTaikhoan);
    }//GEN-LAST:event_btnTaikhoanMouseClicked

    private void btnDoanhSoMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnDoanhSoMouseClicked
        showPanel(new panelGiaodich());
        currentSelectedLabel = btnDoanhSo;
        resetMenuButtons(btnDoanhSo);
    }//GEN-LAST:event_btnDoanhSoMouseClicked

    private void btnThongkeMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnThongkeMouseClicked
        showPanel(new panelThongke());
        currentSelectedLabel = btnThongke;
        resetMenuButtons(btnThongke);
    }//GEN-LAST:event_btnThongkeMouseClicked

    private void btnRoleMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnRoleMouseClicked
        showPanel(new panelRolePermission());
        currentSelectedLabel = btnRole;
        resetMenuButtons(btnRole);
    }//GEN-LAST:event_btnRoleMouseClicked

    private void btnRoleMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnRoleMouseEntered
        styleMenuButtonHover(btnRole, true);
    }//GEN-LAST:event_btnRoleMouseEntered

    private void btnRoleMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnRoleMouseExited
        styleMenuButtonHover(btnRole, false);
    }//GEN-LAST:event_btnRoleMouseExited
    private boolean isTrangChuExpanded = false;
    private void btnKhachHangMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnKhachHangMouseClicked
        showPanel(new panelKhachHang()); // Đảm bảo tên class Panel này đúng
        currentSelectedLabel = btnKhachHang;
        resetMenuButtons(btnKhachHang);
    }//GEN-LAST:event_btnKhachHangMouseClicked

    private void btnKhachHangMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnKhachHangMouseEntered
        styleMenuButtonHover(btnKhachHang, true);
    }//GEN-LAST:event_btnKhachHangMouseEntered

    private void btnKhachHangMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnKhachHangMouseExited
        styleMenuButtonHover(btnKhachHang, false);
    }//GEN-LAST:event_btnKhachHangMouseExited

    private void myButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_myButton1ActionPerformed
        int confirm = javax.swing.JOptionPane.showConfirmDialog(
                null,
                "Bạn có chắc chắn muốn đăng xuất không?",
                "Xác nhận đăng xuất",
                javax.swing.JOptionPane.YES_NO_OPTION,
                javax.swing.JOptionPane.QUESTION_MESSAGE
        );

        if (confirm == javax.swing.JOptionPane.YES_OPTION) {
            TokenMonitorManager.stop();
            UserSession.clearSession();

            LoginForm login = new LoginForm();
            login.setVisible(true);
            this.dispose();
        }

    }//GEN-LAST:event_myButton1ActionPerformed

    private void btnArrowTrangchuMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnArrowTrangchuMouseExited
        btnTrangchuMouseExited(evt);
    }//GEN-LAST:event_btnArrowTrangchuMouseExited

    private void btnArrowTrangchuMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnArrowTrangchuMouseEntered
        btnTrangchuMouseEntered(evt);
    }//GEN-LAST:event_btnArrowTrangchuMouseEntered

    private void btnArrowTrangchuMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnArrowTrangchuMouseClicked
        isTrangChuExpanded = !isTrangChuExpanded; // Đảo trạng thái

        btnDoanhSo.setVisible(isTrangChuExpanded && UserSession.canDo(AppConst.DOANH_SO, AppConst.ACTION_VIEW) == 1);
        btnThongke.setVisible(isTrangChuExpanded && UserSession.canDo(AppConst.THONG_KE, AppConst.ACTION_VIEW) == 1);

        if (isTrangChuExpanded) {
            btnArrowTrangchu.setText("▼");
        } else {
            btnArrowTrangchu.setText("▲");
        }

        Menu.revalidate();
        Menu.repaint();
    }//GEN-LAST:event_btnArrowTrangchuMouseClicked

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
//        // 1. Bật khử răng cưa để chữ Segoe UI mượt, không bị đứt nét
//        System.setProperty("awt.useSystemAAFontSettings", "on");
//        System.setProperty("swing.aatext", "true");

        // 2. Khởi tạo FlatLaf (Giao diện phẳng hiện đại)
        try {
            com.formdev.flatlaf.FlatLightLaf.setup();
            javax.swing.UIManager.put("Table.alternateRowColor", new java.awt.Color(242, 242, 242));
        } catch (Exception ex) {
            System.err.println("Không thể khởi tạo FlatLaf, sẽ dùng giao diện mặc định");
        }

        // 3. Chạy giao diện ĐĂNG NHẬP đầu tiên
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                // Đổi AdminForm thành LoginForm ở đây nhé
                new LoginForm().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel Layout;
    private javax.swing.JPanel Menu;
    private javax.swing.JLabel Title2;
    private javax.swing.JLabel btnArrowTrangchu;
    private javax.swing.JLabel btnBanhang;
    private javax.swing.JLabel btnDoanhSo;
    private javax.swing.JLabel btnHoadon;
    private javax.swing.JLabel btnKhachHang;
    private javax.swing.JLabel btnKhuyenmai;
    private javax.swing.JLabel btnRole;
    private javax.swing.JLabel btnSanpham;
    private javax.swing.JLabel btnTaikhoan;
    private javax.swing.JLabel btnThongke;
    private javax.swing.JLabel btnTrangchu;
    private javax.swing.JPanel jPanel3;
    private Custom_Component.MyButton myButton1;
    private javax.swing.JPanel panelView;
    private javax.swing.JLabel title;
    // End of variables declaration//GEN-END:variables

    private javax.swing.JPanel createTopBar() {
        javax.swing.JPanel topBar = new javax.swing.JPanel(new java.awt.BorderLayout());
        topBar.setBackground(Color.WHITE);
        topBar.setPreferredSize(new java.awt.Dimension(0, 60));
        topBar.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(241, 245, 249)));

        // Left spacer or page title (optional)
        javax.swing.JLabel welcomeLabel = new javax.swing.JLabel("");
        welcomeLabel.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 20, 0, 0));
        topBar.add(welcomeLabel, java.awt.BorderLayout.WEST);

        // Right panel for User Info
        javax.swing.JPanel rightPanel = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 12, 10));
        rightPanel.setBackground(Color.WHITE);
        rightPanel.setOpaque(false);
        rightPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 50)); // Dịch nút đăng xuất qua trái 50px để tránh bị cắt lề phải

        // 1. Avatar Label
        javax.swing.JLabel avatarLabel = new javax.swing.JLabel();
        avatarLabel.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Resource/icons8-user-32.png")));
        avatarLabel.setPreferredSize(new java.awt.Dimension(32, 32));
        rightPanel.add(avatarLabel);

        // 2. User details panel (Name and Role)
        javax.swing.JPanel detailsPanel = new javax.swing.JPanel();
        detailsPanel.setLayout(new javax.swing.BoxLayout(detailsPanel, javax.swing.BoxLayout.Y_AXIS));
        detailsPanel.setBackground(Color.WHITE);
        detailsPanel.setOpaque(false);

        // Fetch session data safely
        String fullName = "Quản trị viên";
        String roleName = "Hệ thống - Admin";
        if (Util.UserSession.getCurrentAccount() != null) {
            if (Util.UserSession.getCurrentAccount().getUserInfo() != null) {
                fullName = Util.UserSession.getCurrentAccount().getUserInfo().getFullName();
            } else {
                fullName = Util.UserSession.getCurrentAccount().getUsername();
            }
            if (Util.UserSession.getCurrentAccount().getRoleGroup() != null) {
                roleName = Util.UserSession.getCurrentAccount().getRoleGroup().getRoleGroupName();
            }
        }

        javax.swing.JLabel nameLabel = new javax.swing.JLabel(fullName);
        nameLabel.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 14));
        nameLabel.setForeground(new Color(15, 23, 42)); // Slate 900
        nameLabel.setAlignmentX(java.awt.Component.RIGHT_ALIGNMENT);

        javax.swing.JLabel roleLabel = new javax.swing.JLabel(roleName);
        roleLabel.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 11));
        roleLabel.setForeground(new Color(100, 116, 139)); // Slate 400
        roleLabel.setAlignmentX(java.awt.Component.RIGHT_ALIGNMENT);

        detailsPanel.add(nameLabel);
        detailsPanel.add(roleLabel);
        rightPanel.add(detailsPanel);

        // 3. Separator line
        javax.swing.JPanel sep = new javax.swing.JPanel();
        sep.setBackground(new Color(226, 232, 240)); // Slate 200
        sep.setPreferredSize(new java.awt.Dimension(1, 28));
        rightPanel.add(sep);

        // 4. Logout button
        javax.swing.JLabel logoutBtn = new javax.swing.JLabel();
        javax.swing.ImageIcon originalLogoutIcon = new javax.swing.ImageIcon(getClass().getResource("/Resource/icons8-log-out-36.png"));
        java.awt.Image scaledImage = originalLogoutIcon.getImage().getScaledInstance(24, 24, java.awt.Image.SCALE_SMOOTH);
        javax.swing.ImageIcon scaledLogoutIcon = new javax.swing.ImageIcon(scaledImage);

        javax.swing.ImageIcon normalLogoutIcon = tintIcon(scaledLogoutIcon, new Color(148, 163, 184)); // Slate 400
        javax.swing.ImageIcon hoverLogoutIcon = tintIcon(scaledLogoutIcon, new Color(239, 68, 68)); // Slate Red 500 (premium logout)

        logoutBtn.setIcon(normalLogoutIcon);
        logoutBtn.setToolTipText("Đăng xuất");
        logoutBtn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        logoutBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                myButton1ActionPerformed(null);
            }

            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                logoutBtn.setIcon(hoverLogoutIcon);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                logoutBtn.setIcon(normalLogoutIcon);
            }
        });
        rightPanel.add(logoutBtn);

        topBar.add(rightPanel, java.awt.BorderLayout.EAST);

        return topBar;
    }

    private javax.swing.ImageIcon tintIcon(javax.swing.ImageIcon originalIcon, java.awt.Color color) {
        if (originalIcon == null) {
            return null;
        }
        java.awt.Image img = originalIcon.getImage();
        if (img.getWidth(null) < 0) {
            img = new javax.swing.ImageIcon(img).getImage();
        }
        int w = img.getWidth(null);
        int h = img.getHeight(null);
        if (w <= 0 || h <= 0) {
            return originalIcon;
        }

        java.awt.image.BufferedImage bufferedImage = new java.awt.image.BufferedImage(w, h, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        java.awt.Graphics2D g2 = bufferedImage.createGraphics();
        g2.drawImage(img, 0, 0, null);
        g2.setComposite(java.awt.AlphaComposite.SrcAtop);
        g2.setColor(color);
        g2.fillRect(0, 0, w, h);
        g2.dispose();

        return new javax.swing.ImageIcon(bufferedImage);
    }

    private void styleMenuButtonHover(JLabel lbl, boolean entered) {
        if (lbl instanceof MenuLabel) {
            ((MenuLabel) lbl).setHovered(entered);
        } else {
            if (lbl != currentSelectedLabel) {
                if (entered) {
                    lbl.setForeground(new Color(255, 102, 0));
                } else {
                    lbl.setForeground(new Color(100, 116, 139));
                }
            }
        }
    }
}
