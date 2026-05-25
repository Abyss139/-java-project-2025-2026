package config;

/**
 * Lớp cấu hình cho dịch vụ Google Gemini AI.
 *
 * HƯỚNG DẪN LẤY API KEY MIỄN PHÍ TRONG 1 PHÚT: 1. Truy cập trang web:
 * https://aistudio.google.com/ 2. Đăng nhập bằng tài khoản Gmail/Google của
 * bạn. 3. Nhấp vào nút "Get API Key" ở góc trên bên trái. 4. Nhấp tiếp vào
 * "Create API Key" -> Chọn dự án mặc định và tạo key. 5. Copy chuỗi khóa vừa
 * tạo và dán thay thế cho chuỗi "YOUR_GEMINI_API_KEY" bên dưới.
 *
 * @author HUY0406
 */
public class GeminiConfig {
//AIzaSyBoxIls2TYyPNP23eu21KED5Bjy8EqhPfQ
    // ĐẶT API KEY CỦA BẠN TẠI ĐÂY ĐỂ CHẠY CHATBOT

    public static final String GEMINI_API_KEY = "";

    // Model Gemini tối ưu nhất cho chatbot hội thoại nhanh và thông minh
    public static final String GEMINI_MODEL = "gemini-2.5-flash";

    // Endpoint API Google Gemini
    public static final String GEMINI_API_URL = "https://generativelanguage.googleapis.com/v1beta/models/"
            + GEMINI_MODEL + ":generateContent?key=" + GEMINI_API_KEY;
}
