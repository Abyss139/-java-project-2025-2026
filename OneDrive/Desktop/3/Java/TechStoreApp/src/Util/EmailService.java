package Util;

import java.io.File;
import java.util.Properties;
import java.util.Random;
import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;
import javax.activation.DataHandler;
import javax.activation.DataSource;
import javax.activation.FileDataSource;

public class EmailService {

    // Cấu hình tài khoản gửi 
    private static final String FROM_EMAIL = "24520684@gm.uit.edu.vn";
    private static final String APP_PASSWORD = "nmrf orll qwla tnar"; // 16 ký tự viết liền không dấu cách

    // Sử dụng lớp tĩnh có tên thay thế cho lớp ẩn danh để an toàn cho trình biên dịch
    private static class MailAuthenticator extends javax.mail.Authenticator {
        @Override
        protected PasswordAuthentication getPasswordAuthentication() {
            return new PasswordAuthentication(FROM_EMAIL, APP_PASSWORD);
        }
    }

    // Hàm sinh mã OTP 6 chữ số ngẫu nhiên
    public static String generateOTP() {
        Random random = new Random();
        int number = random.nextInt(900000) + 100000; // Sinh số từ 100000 đến 999999
        return String.valueOf(number);
    }

    // Hàm gửi email chứa mã OTP
    public static boolean sendOTPEmail(String toEmail, String otpCode) {
        // 1. Cấu hình các thuộc tính kết nối với SMTP Server của Google
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

        // 2. Đăng nhập hệ thống gửi mail
        Session session = Session.getInstance(props, new MailAuthenticator());

        try {
            // 3. Tạo nội dung Email
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(FROM_EMAIL));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));

            // Tiêu đề email
            message.setSubject("[SMARTHUB] - MÃ XÁC THỰC TÀI KHOẢN ĐĂNG KÝ");

            // Nội dung email dạng HTML để hiển thị đẹp mắt
            String htmlContent = "<div style='font-family: Arial, sans-serif; padding: 20px; border: 1px solid #ddd; border-radius: 8px; max-width: 500px;'>"
                    + "<h2 style='color: #FF6600;'>Chào mừng bạn đến với SmartHub!</h2>"
                    + "<p>Bạn đang thực hiện thao tác xác thực Email để đăng ký tài khoản hệ thống.</p>"
                    + "<p>Mã OTP xác thực của bạn là: <strong style='font-size: 24px; color: #333; letter-spacing: 2px;'>" + otpCode + "</strong></p>"
                    + "<p style='color: red; font-size: 13px;'>* Mã này có hiệu lực trong vòng 5 phút và tuyệt đối không chia sẻ cho bất kỳ ai.</p>"
                    + "<hr style='border: none; border-top: 1px solid #eee;'>"
                    + "<p style='font-size: 11px; color: #888;'>Đây là email tự động, vui lòng không phản hồi lại email này.</p>"
                    + "</div>";

            message.setContent(htmlContent, "text/html; charset=utf-8");

            // 4. Thực hiện gửi
            Transport.send(message);
            return true;

        } catch (MessagingException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Hàm gửi email chứa mã OTP khôi phục mật khẩu
    public static boolean sendForgotPassEmail(String toEmail, String otpCode) {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

        Session session = Session.getInstance(props, new MailAuthenticator());

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(FROM_EMAIL));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));

            message.setSubject("[SMARTHUB] - MÃ OTP KHÔI PHỤC MẬT KHẨU");

            String htmlContent = "<div style='font-family: Arial, sans-serif; padding: 20px; border: 1px solid #ddd; border-radius: 8px; max-width: 500px;'>"
                    + "<h2 style='color: #FF6600;'>Yêu cầu khôi phục mật khẩu</h2>"
                    + "<p>Bạn đã gửi yêu cầu khôi phục mật khẩu tài khoản trên hệ thống SmartHub.</p>"
                    + "<p>Mã OTP xác thực của bạn là: <strong style='font-size: 24px; color: #333; letter-spacing: 2px;'>" + otpCode + "</strong></p>"
                    + "<p style='color: red; font-size: 13px;'>* Mã này có hiệu lực trong vòng 5 phút và tuyệt đối không chia sẻ cho bất kỳ ai.</p>"
                    + "<hr style='border: none; border-top: 1px solid #eee;'>"
                    + "<p style='font-size: 11px; color: #888;'>Đây là email tự động, vui lòng không phản hồi lại email này.</p>"
                    + "</div>";

            message.setContent(htmlContent, "text/html; charset=utf-8");

            Transport.send(message);
            return true;

        } catch (MessagingException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Hàm gửi email nhắc nhở giỏ hàng bị bỏ quên
    public static boolean sendAbandonedCartEmail(String toEmail, String customerName, String cartDetailsUrl) {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

        Session session = Session.getInstance(props, new MailAuthenticator());

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(FROM_EMAIL));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));

            // Tiêu đề kích thích khách hàng bấm vào mở xem
            message.setSubject("[SMARTHUB] - 🛒 Hình như bạn đã quên điều gì đó trong giỏ hàng?");

            // Nội dung HTML Giao diện Cam-Trắng chuẩn SmartHub
            String htmlContent = "<div style='font-family: Arial, sans-serif; padding: 25px; border: 1px solid #e0e0e0; border-radius: 12px; max-width: 500px; background-color: #fcfcfc;'>"
                    + "<h2 style='color: #FF6600; margin-bottom: 5px;'>Chờ chút, " + customerName + " ơi!</h2>"
                    + "<p style='font-size: 15px; color: #444; line-height: 1.6;'>Chúng tôi nhận thấy bạn đã để lại một số sản phẩm tuyệt vời trong giỏ hàng mà chưa hoàn tất thanh toán.</p>"
                    + "<div style='background-color: #fff3cd; border-left: 4px solid #ffc107; padding: 12px; margin: 15px 0; border-radius: 4px;'>"
                    + "  <span style='color: #856404; font-weight: bold;'>🎁 Ưu đãi đặc biệt:</span> Hoàn tất đơn hàng ngay bây giờ để nhận ưu đãi tích lũy điểm thưởng thành viên gấp đôi!"
                    + "</div>"
                    + "<p style='text-align: center; margin: 25px 0;'>"
                    + "  <a href='" + cartDetailsUrl + "' style='background-color: #FF6600; color: white; padding: 12px 25px; text-decoration: none; font-weight: bold; border-radius: 6px; display: inline-block; box-shadow: 0 3px 6px rgba(255,102,0,0.3);'>Quay lại giỏ hàng của tôi</a>"
                    + "</p>"
                    + "<hr style='border: none; border-top: 1px solid #eee; margin-top: 20px;'>"
                    + "<p style='font-size: 11px; color: #999; text-align: center;'>Đây là email tự động từ hệ thống SmartHub, vui lòng không phản hồi lại email này.</p>"
                    + "</div>";

            message.setContent(htmlContent, "text/html; charset=utf-8");

            Transport.send(message);
            return true;

        } catch (MessagingException e) {
            System.out.println(">>> LỖI GỬI EMAIL ABANDONED CART: " + e.getMessage());
            return false;
        }
    }

    // Hàm gửi email báo đặt hàng thành công kèm tệp đính kèm hóa đơn PDF
    public static boolean sendOrderSuccessEmail(String toEmail, String customerName, int orderId, File pdfFile) {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

        Session session = Session.getInstance(props, new MailAuthenticator());

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(FROM_EMAIL));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));

            // Tiêu đề email
            message.setSubject("[SMARTHUB] - 🛍️ XÁC NHẬN ĐẶT HÀNG THÀNH CÔNG - ĐƠN HÀNG #" + orderId);

            // 1. Tạo phần thân email chứa nội dung HTML đẹp mắt
            MimeBodyPart messageBodyPart = new MimeBodyPart();
            String htmlContent = "<div style='font-family: Arial, sans-serif; padding: 25px; border: 1px solid #e0e0e0; border-radius: 12px; max-width: 600px; background-color: #fcfcfc;'>"
                    + "<h2 style='color: #FF6600; margin-bottom: 5px;'>Đặt hàng thành công!</h2>"
                    + "<p style='font-size: 15px; color: #444; line-height: 1.6;'>Cảm ơn bạn <b>" + customerName + "</b> đã tin tưởng và chọn mua sắm tại SmartHub.</p>"
                    + "<p style='font-size: 14px; color: #555;'>Đơn hàng mang mã số <b>#" + orderId + "</b> của bạn đã được tiếp nhận thành công trên hệ thống và đang được nhân viên chuẩn bị đóng gói gửi đi.</p>"
                    + "<p style='font-size: 14px; color: #555;'>Chi tiết biên lai mua hàng và phiếu giao nhận điện tử được **đính kèm trực tiếp** dưới email này dưới dạng file PDF.</p>"
                    + "<div style='background-color: #f1f5f9; padding: 15px; border-radius: 8px; margin: 20px 0; font-size: 13px; line-height: 1.5; color: #334155;'>"
                    + "  <h3 style='margin-top:0; color: #1e293b; font-size:14px;'>Thông tin hỗ trợ khách hàng:</h3>"
                    + "  • Hotline hỗ trợ 24/7: 1900 8888<br/>"
                    + "  • Email chăm sóc khách hàng: contact@smarthub.com<br/>"
                    + "  • Website cửa hàng: www.smarthub.com"
                    + "</div>"
                    + "<hr style='border: none; border-top: 1px solid #eee; margin-top: 20px;'>"
                    + "<p style='font-size: 11px; color: #999; text-align: center;'>Đây là email tự động từ hệ thống SmartHub, vui lòng không phản hồi trực tiếp lại email này.</p>"
                    + "</div>";
            messageBodyPart.setContent(htmlContent, "text/html; charset=utf-8");

            // 2. Tạo MimeMultipart chứa toàn bộ các thành phần của email
            Multipart multipart = new MimeMultipart();
            multipart.addBodyPart(messageBodyPart);

            // 3. Đính kèm tệp hóa đơn PDF
            if (pdfFile != null && pdfFile.exists()) {
                MimeBodyPart attachPart = new MimeBodyPart();
                DataSource source = new FileDataSource(pdfFile);
                attachPart.setDataHandler(new DataHandler(source));
                attachPart.setFileName(pdfFile.getName());
                multipart.addBodyPart(attachPart);
            }

            // 4. Thiết lập nội dung cho mail
            message.setContent(multipart);

            // 5. Thực hiện gửi mail qua SMTP
            Transport.send(message);
            return true;

        } catch (Exception e) {
            System.out.println(">>> LỖI GỬI EMAIL XÁC NHẬN HÓA ĐƠN ĐƠN HÀNG: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}
