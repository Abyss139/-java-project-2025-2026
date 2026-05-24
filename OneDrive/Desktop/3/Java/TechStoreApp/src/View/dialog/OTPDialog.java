/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package View.dialog;

import java.awt.*;
import java.awt.event.ActionListener;
import javax.swing.*;

public class OTPDialog extends JDialog {

    private JTextField txtOTP;
    private JLabel lblTimer;
    private JButton btnConfirm;
    private boolean isSuccess = false;
    private String correctOTP;
    private int timeRemaining = 300; // 5 phút = 300 giây
    private Timer timer;

    public OTPDialog(Frame parent, String otp) {
        super(parent, "Xác thực OTP", true); // true để làm nổi bật bắt buộc nhập
        this.correctOTP = otp;
        initComponents();
        startCountdown();
        Util.ModernUIStyler.styleDialog(this);
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setSize(350, 180);
        setLocationRelativeTo(getParent());
        setResizable(false);

        // Phần nội dung
        JPanel panelContent = new JPanel(new GridLayout(3, 1, 5, 5));
        panelContent.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel lblTitle = new JLabel("Nhập mã OTP đã gửi đến Email của bạn:", JLabel.CENTER);

        txtOTP = new JTextField(10);
        txtOTP.setFont(new Font("Arial", Font.BOLD, 16));
        txtOTP.setHorizontalAlignment(JTextField.CENTER);

        // Nhãn đếm ngược thời gian màu đỏ hiển thị cho khách xem
        lblTimer = new JLabel("Thời gian còn lại: 05:00", JLabel.CENTER);
        lblTimer.setForeground(Color.RED);
        lblTimer.setFont(new Font("Arial", Font.BOLD, 13));

        panelContent.add(lblTitle);
        panelContent.add(txtOTP);
        panelContent.add(lblTimer);

        // Nút xác nhận dưới cùng
        btnConfirm = new JButton("Xác nhận");
        btnConfirm.setBackground(new Color(255, 102, 0)); // Màu cam đồng bộ SmartHub
        btnConfirm.setForeground(Color.WHITE);
        btnConfirm.setFont(new Font("Arial", Font.BOLD, 13));

        btnConfirm.addActionListener(e -> checkOTP());

        add(panelContent, BorderLayout.CENTER);
        add(btnConfirm, BorderLayout.SOUTH);
    }

    // Cơ chế đếm ngược thời gian thực
    private void startCountdown() {
        timer = new Timer(1000, new ActionListener() { // Cứ 1000ms (1 giây) gọi hàm này
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                timeRemaining--;
                if (timeRemaining <= 0) {
                    timer.stop();
                    lblTimer.setText("Mã OTP đã hết hạn!");
                    txtOTP.setEditable(false);
                    btnConfirm.setEnabled(false);
                    JOptionPane.showMessageDialog(OTPDialog.this, "Hết thời gian 5 phút, mã OTP đã tự hủy!");
                    dispose(); // Đóng cửa sổ luôn
                } else {
                    // Định dạng số giây thành dạng mm:ss để hiển thị lên giao diện
                    int minutes = timeRemaining / 60;
                    int seconds = timeRemaining % 60;
                    lblTimer.setText(String.format("Thời gian còn lại: %02d:%02d", minutes, seconds));
                }
            }
        });
        timer.start(); // Kích hoạt bộ đếm
    }

    private void checkOTP() {
        String userOTP = txtOTP.getText().trim();
        if (userOTP.equals(correctOTP)) {
            isSuccess = true;
            timer.stop(); // Tắt bộ đếm để giải phóng RAM
            dispose();    // Đóng giao diện
        } else {
            JOptionPane.showMessageDialog(this, "Mã OTP không chính xác! Vui lòng nhập lại.");
        }
    }

    public boolean isVerified() {
        return isSuccess;
    }
}
