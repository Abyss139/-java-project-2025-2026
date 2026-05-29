package config;

/**
 *
 *
 * @author HUY0406
 */
public class GeminiConfig {

    // ĐẶT API KEY CỦA BẠN TẠI ĐÂY ĐỂ CHẠY CHATBOT
    public static final String GEMINI_API_KEY = "AIzaSyBV30yAz7XEchHxJ4A2jt6LBvIhFB75lPA";

    // Model Gemini tối ưu nhất cho chatbot hội thoại nhanh và thông minh
    public static final String GEMINI_MODEL = "gemini-2.5-flash";

    // Endpoint API Google Gemini
    public static final String GEMINI_API_URL = "https://generativelanguage.googleapis.com/v1beta/models/"
            + GEMINI_MODEL + ":generateContent?key=" + GEMINI_API_KEY;
}
