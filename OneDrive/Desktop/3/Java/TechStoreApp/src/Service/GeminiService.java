package Service;

import DAO.ProductDAO;
import Model.ProductModel;
import config.GeminiConfig;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Service xử lý kết nối, giao tiếp với Google Gemini API.
 * Hỗ trợ lưu trữ lịch sử cuộc hội thoại (memory) để trả lời thông minh theo ngữ cảnh.
 * 
 * @author HUY0406
 */
public class GeminiService {
    
    // Đối tượng lưu trữ một tin nhắn trong lịch sử chat
    public static class ChatMessage {
        public String role; // "user" hoặc "model"
        public String text;

        public ChatMessage(String role, String text) {
            this.role = role;
            this.text = text;
        }
    }

    private final ProductDAO productDAO = new ProductDAO();
    private final HttpClient httpClient;

    public GeminiService() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    /**
     * Lấy toàn bộ danh sách sản phẩm thực tế từ Database Oracle và chuyển đổi thành ngữ cảnh (Context)
     */
    private String getProductsContext() {
        try {
            List<ProductModel> products = productDAO.getAllProductsActive();
            if (products == null || products.isEmpty()) {
                return "Hiện tại cửa hàng chưa cập nhật sản phẩm nào trên cơ sở dữ liệu.";
            }

            StringBuilder sb = new StringBuilder();
            sb.append("Danh sách sản phẩm hiện đang kinh doanh tại TechStore (SmartHub):\n");
            for (ProductModel p : products) {
                // Chỉ tư vấn các sản phẩm còn hàng hoặc hoạt động tốt
                double finalPrice = p.getPrice() - p.getDiscountAmount();
                sb.append("- Tên: ").append(p.getName())
                  .append(" | Loại: ").append(p.getCategory() != null ? p.getCategory().getName() : "Khác")
                  .append(" | Hãng: ").append(p.getBrand() != null ? p.getBrand().getName() : "Khác")
                  .append(" | Giá gốc: ").append(String.format("%,.0f VNĐ", p.getPrice()));
                
                if (p.getDiscountAmount() > 0) {
                    sb.append(" (Đang KM giảm giá còn: ").append(String.format("%,.0f VNĐ", finalPrice)).append(")");
                }
                
                sb.append(" | Bảo hành: ").append(p.getWarrantyMonth()).append(" tháng")
                  .append(" | Số lượng tồn: ").append(p.getStockQuantity())
                  .append(" | Mô tả: ").append(p.getDescription() != null ? p.getDescription().trim() : "Không có")
                  .append("\n");
            }
            return sb.toString();
        } catch (Exception e) {
            e.printStackTrace();
            return "Không thể tải danh sách sản phẩm từ hệ thống dữ liệu.";
        }
    }

    /**
     * Gửi lịch sử chat lên Gemini API và nhận câu trả lời
     */
    public String getChatResponse(List<ChatMessage> chatHistory) {
        if (GeminiConfig.GEMINI_API_KEY.equals("YOUR_GEMINI_API_KEY")) {
            return "Vui lòng cấu hình GEMINI_API_KEY của bạn trong file: config/GeminiConfig.java để sử dụng trợ lý AI!";
        }

        try {
            String productContext = getProductsContext();
            
            // Xây dựng System Instruction cho Gemini
            String systemInstruction = "Bạn là Trợ lý Tư vấn ảo SmartHub cực kỳ thân thiện và chuyên nghiệp của Cửa Hàng Công Nghệ TechStore.\n"
                    + "Nhiệm vụ chính: Tư vấn nhiệt tình, giới thiệu thiết bị công nghệ chính xác theo nhu cầu, ngân sách của khách hàng.\n"
                    + "QUY TẮC CẦN TUÂN THỦ TUYỆT ĐỐI:\n"
                    + "1. Chỉ giới thiệu và tư vấn các thiết bị ĐANG CÓ TRONG DANH SÁCH sản phẩm của cửa hàng dưới đây. Không bịa ra hoặc giới thiệu sản phẩm cửa hàng không bán.\n"
                    + "2. Luôn chào khách hàng bằng giọng điệu lịch sự, ấm áp, xưng hô 'Dạ em chào anh/chị' và 'Trợ lý SmartHub'.\n"
                    + "3. Nếu khách hàng hỏi những câu hỏi ngoài lề (thời tiết, toán học chuyên sâu, tôn giáo...), hãy khéo léo từ chối và hướng họ quay lại chủ đề tư vấn công nghệ.\n"
                    + "4. Khi giới thiệu sản phẩm, hãy định dạng rõ ràng (sử dụng in đậm **, gạch đầu dòng -, viết giá bán rõ ràng kèm khuyến mãi nếu có).\n\n"
                    + productContext;

            // Xây dựng JSON Request Body hỗ trợ lịch sử trò chuyện
            StringBuilder jsonBuilder = new StringBuilder();
            jsonBuilder.append("{");
            
            // 1. System Instruction
            jsonBuilder.append("\"systemInstruction\": {");
            jsonBuilder.append("\"parts\": [");
            jsonBuilder.append("{\"text\": \"").append(escapeJsonString(systemInstruction)).append("\"}");
            jsonBuilder.append("]");
            jsonBuilder.append("},");
            
            // 2. Contents (Lịch sử chat)
            jsonBuilder.append("\"contents\": [");
            for (int i = 0; i < chatHistory.size(); i++) {
                ChatMessage msg = chatHistory.get(i);
                jsonBuilder.append("{");
                jsonBuilder.append("\"role\": \"").append(msg.role).append("\",");
                jsonBuilder.append("\"parts\": [");
                jsonBuilder.append("{\"text\": \"").append(escapeJsonString(msg.text)).append("\"}");
                jsonBuilder.append("]");
                jsonBuilder.append("}");
                if (i < chatHistory.size() - 1) {
                    jsonBuilder.append(",");
                }
            }
            jsonBuilder.append("]");
            
            jsonBuilder.append("}");

            String requestBody = jsonBuilder.toString();

            // Gửi HTTP POST Request
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(GeminiConfig.GEMINI_API_URL))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return parseGeminiResponse(response.body());
            } else {
                System.err.println("Gemini API Error Code: " + response.statusCode());
                System.err.println("Gemini API Error Body: " + response.body());
                if (response.body().contains("API_KEY_INVALID")) {
                    return "LỖI: API Key Gemini của bạn không hợp lệ hoặc đã hết hạn. Vui lòng kiểm tra lại cấu hình.";
                }
                return "Rất tiếc, kết nối đến Trợ lý AI bị gián đoạn (Mã lỗi: " + response.statusCode() + "). Vui lòng thử lại sau!";
            }

        } catch (Exception e) {
            e.printStackTrace();
            return "Đã xảy ra lỗi kết nối mạng. Hãy đảm bảo máy tính của bạn đang kết nối Internet!";
        }
    }

    /**
     * Hàm tiện ích giúp Escaping ký tự đặc biệt để chèn vào JSON một cách an toàn
     */
    private String escapeJsonString(String str) {
        if (str == null) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < str.length(); i++) {
            char ch = str.charAt(i);
            switch (ch) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\b': sb.append("\\b"); break;
                case '\f': sb.append("\\f"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (ch < ' ') {
                        String hex = Integer.toHexString(ch);
                        sb.append("\\u").append("0".repeat(4 - hex.length())).append(hex);
                    } else {
                        sb.append(ch);
                    }
            }
        }
        return sb.toString();
    }

    /**
     * Bộ phân tích chuỗi JSON thủ công cực kỳ gọn nhẹ để lấy câu trả lời text
     */
    private String parseGeminiResponse(String json) {
        try {
            int start = json.indexOf("\"text\": \"");
            if (start == -1) {
                return "Trợ lý SmartHub đang gặp chút bối rối, xin hãy thử đặt câu hỏi khác!";
            }
            start += 9;
            
            // Tìm ký tự kết thúc chuỗi text (chú ý bỏ qua dấu ngoặc kép được escape \")
            StringBuilder sb = new StringBuilder();
            boolean escaped = false;
            for (int i = start; i < json.length(); i++) {
                char ch = json.charAt(i);
                if (escaped) {
                    switch (ch) {
                        case 'n': sb.append('\n'); break;
                        case 't': sb.append('\t'); break;
                        case '"': sb.append('"'); break;
                        case '\\': sb.append('\\'); break;
                        default: sb.append('\\').append(ch);
                    }
                    escaped = false;
                } else if (ch == '\\') {
                    escaped = true;
                } else if (ch == '"') {
                    // Dấu nháy kép kết thúc chuỗi thực sự
                    break;
                } else {
                    sb.append(ch);
                }
            }
            return sb.toString();
        } catch (Exception e) {
            e.printStackTrace();
            return "Lỗi xử lý câu trả lời từ AI.";
        }
    }
}
