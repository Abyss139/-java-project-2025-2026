package View.auth;

import DAO.AccountDAO;
import Util.EmailService;
import Util.HashUtil;
import javax.swing.*;
import java.awt.*;

public class ForgotPassDialog extends javax.swing.JDialog {

    private final AccountDAO accountDAO = new AccountDAO();
    private String generatedOTP = null;
    private String verifiedUsername = null;
    private String targetEmail = null;

    private Custom_Component.RoundPanel mainPanel;
    private JLabel lblTitle;
    private JLabel lblStep1;
    private Custom_Component.MyTextField txtUsername;
    private Custom_Component.MyButton btnSendOTP;
    
    private JLabel lblStep2;
    private Custom_Component.MyTextField txtOTP;
    private Custom_Component.MyButton btnVerifyOTP;
    
    private JLabel lblStep3;
    private Custom_Component.MyPasswordField txtNewPass;
    private Custom_Component.MyPasswordField txtConfirmPass;
    private Custom_Component.MyButton btnResetPass;

    public ForgotPassDialog(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        this.setSize(500, 600);
        this.setLocationRelativeTo(parent);
    }

    private void initComponents() {
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Khôi Phục Mật Khẩu");
        getContentPane().setLayout(new java.awt.BorderLayout());

        mainPanel = new Custom_Component.RoundPanel();
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setLayout(null);

        // Title
        lblTitle = new JLabel("KHÔI PHỤC MẬT KHẨU", SwingConstants.CENTER);
        lblTitle.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 22));
        lblTitle.setForeground(new Color(255, 102, 0));
        lblTitle.setBounds(20, 20, 444, 40);
        mainPanel.add(lblTitle);

        // Step 1: Nhập tên đăng nhập
        lblStep1 = new JLabel("Bước 1: Nhập tên đăng nhập để nhận OTP");
        lblStep1.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
        lblStep1.setBounds(40, 80, 400, 25);
        mainPanel.add(lblStep1);

        txtUsername = new Custom_Component.MyTextField();
        txtUsername.setBounds(40, 110, 270, 40);
        mainPanel.add(txtUsername);

        btnSendOTP = new Custom_Component.MyButton();
        btnSendOTP.setText("Gửi OTP");
        btnSendOTP.setBackground(new Color(255, 102, 0));
        btnSendOTP.setForeground(Color.WHITE);
        btnSendOTP.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 13));
        btnSendOTP.setBounds(320, 110, 120, 40);
        btnSendOTP.addActionListener(e -> btnSendOTPActionPerformed());
        mainPanel.add(btnSendOTP);

        // Step 2: Nhập mã OTP
        lblStep2 = new JLabel("Bước 2: Nhập mã OTP gửi tới Email của bạn");
        lblStep2.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
        lblStep2.setBounds(40, 180, 400, 25);
        lblStep2.setEnabled(false);
        mainPanel.add(lblStep2);

        txtOTP = new Custom_Component.MyTextField();
        txtOTP.setBounds(40, 210, 270, 40);
        txtOTP.setEnabled(false);
        mainPanel.add(txtOTP);

        btnVerifyOTP = new Custom_Component.MyButton();
        btnVerifyOTP.setText("Xác thực");
        btnVerifyOTP.setBackground(new Color(0, 153, 51));
        btnVerifyOTP.setForeground(Color.WHITE);
        btnVerifyOTP.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 13));
        btnVerifyOTP.setBounds(320, 210, 120, 40);
        btnVerifyOTP.setEnabled(false);
        btnVerifyOTP.addActionListener(e -> btnVerifyOTPActionPerformed());
        mainPanel.add(btnVerifyOTP);

        // Step 3: Đặt lại mật khẩu mới
        lblStep3 = new JLabel("Bước 3: Thiết lập mật khẩu mới");
        lblStep3.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
        lblStep3.setBounds(40, 280, 400, 25);
        lblStep3.setEnabled(false);
        mainPanel.add(lblStep3);

        txtNewPass = new Custom_Component.MyPasswordField();
        txtNewPass.setBounds(40, 310, 400, 40);
        txtNewPass.setEnabled(false);
        mainPanel.add(txtNewPass);

        txtConfirmPass = new Custom_Component.MyPasswordField();
        txtConfirmPass.setBounds(40, 360, 400, 40);
        txtConfirmPass.setEnabled(false);
        mainPanel.add(txtConfirmPass);

        btnResetPass = new Custom_Component.MyButton();
        btnResetPass.setText("ĐỔI MẬT KHẨU");
        btnResetPass.setBackground(new Color(255, 107, 53));
        btnResetPass.setForeground(Color.WHITE);
        btnResetPass.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 15));
        btnResetPass.setBounds(40, 430, 400, 45);
        btnResetPass.setEnabled(false);
        btnResetPass.addActionListener(e -> btnResetPassActionPerformed());
        mainPanel.add(btnResetPass);

        getContentPane().add(mainPanel, java.awt.BorderLayout.CENTER);
    }

    private void btnSendOTPActionPerformed() {
        String username = txtUsername.getText().trim();
        if (username.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập tên đăng nhập!");
            return;
        }

        String email = accountDAO.getEmailByUsername(username);
        if (email == null || email.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tên đăng nhập không tồn tại hoặc tài khoản chưa liên kết Email!");
            return;
        }

        targetEmail = email;
        generatedOTP = EmailService.generateOTP();
        
        // Hiển thị trạng thái đang gửi
        btnSendOTP.setEnabled(false);
        btnSendOTP.setText("Đang gửi...");

        new OTPSendWorker(username).execute();
    }

    private class OTPSendWorker extends SwingWorker<Boolean, Void> {
        private final String username;

        public OTPSendWorker(String username) {
            this.username = username;
        }

        @Override
        protected Boolean doInBackground() {
            return EmailService.sendForgotPassEmail(targetEmail, generatedOTP);
        }

        @Override
        protected void done() {
            try {
                boolean success = get();
                if (success) {
                    verifiedUsername = username;
                    
                    // Mask email để bảo mật (ví dụ: a***b@gmail.com)
                    String maskedEmail = maskEmail(targetEmail);
                    JOptionPane.showMessageDialog(ForgotPassDialog.this, 
                            "Mã OTP đã được gửi thành công đến Email: " + maskedEmail);
                    
                    // Kích hoạt bước 2
                    lblStep2.setEnabled(true);
                    txtOTP.setEnabled(true);
                    btnVerifyOTP.setEnabled(true);
                    
                    // Vô hiệu hóa bước 1 để tránh gửi trùng
                    lblStep1.setEnabled(false);
                    txtUsername.setEnabled(false);
                    btnSendOTP.setText("Đã gửi");
                } else {
                    JOptionPane.showMessageDialog(ForgotPassDialog.this, 
                            "Gửi mã OTP thất bại! Vui lòng kiểm tra lại kết nối mạng hoặc thử lại sau.");
                    btnSendOTP.setEnabled(true);
                    btnSendOTP.setText("Gửi OTP");
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                btnSendOTP.setEnabled(true);
                btnSendOTP.setText("Gửi OTP");
            }
        }
    }

    private void btnVerifyOTPActionPerformed() {
        String otpInput = txtOTP.getText().trim();
        if (otpInput.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập mã OTP!");
            return;
        }

        if (generatedOTP != null && generatedOTP.equals(otpInput)) {
            JOptionPane.showMessageDialog(this, "Xác thực OTP thành công! Vui lòng thiết lập mật khẩu mới.");
            
            // Kích hoạt bước 3
            lblStep3.setEnabled(true);
            txtNewPass.setEnabled(true);
            txtConfirmPass.setEnabled(true);
            btnResetPass.setEnabled(true);
            
            // Vô hiệu hóa bước 2
            lblStep2.setEnabled(false);
            txtOTP.setEnabled(false);
            btnVerifyOTP.setEnabled(false);
        } else {
            JOptionPane.showMessageDialog(this, "Mã OTP không chính xác. Vui lòng nhập lại!", "Lỗi Xác Thực", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btnResetPassActionPerformed() {
        String newPass = new String(txtNewPass.getPassword()).trim();
        String confirmPass = new String(txtConfirmPass.getPassword()).trim();

        if (newPass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập mật khẩu mới!");
            return;
        }

        if (newPass.length() < 6) {
            JOptionPane.showMessageDialog(this, "Mật khẩu mới phải có tối thiểu 6 ký tự!");
            return;
        }

        if (!newPass.equals(confirmPass)) {
            JOptionPane.showMessageDialog(this, "Mật khẩu xác nhận không trùng khớp!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String passwordHash = HashUtil.hashPassword(newPass);
        boolean success = accountDAO.updatePasswordByUsername(verifiedUsername, passwordHash);

        if (success) {
            JOptionPane.showMessageDialog(this, "Khôi phục mật khẩu thành công! Bạn có thể đăng nhập bằng mật khẩu mới.");
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Không thể cập nhật mật khẩu mới. Vui lòng thử lại sau!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String maskEmail(String email) {
        int atIndex = email.indexOf("@");
        if (atIndex <= 2) {
            return email; // Không mask nếu email quá ngắn
        }
        String first = email.substring(0, 2);
        String domain = email.substring(atIndex);
        return first + "****" + domain;
    }
}
