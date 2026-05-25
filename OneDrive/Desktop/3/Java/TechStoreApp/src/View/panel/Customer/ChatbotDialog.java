package View.panel.Customer;

import Service.GeminiService;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.JTextPane;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

/**
 * Giao diện Khung Chatbot AI thông minh (SmartHub Assistant)
 * Thiết kế hiện đại, hỗ trợ Modeless (chat song song khi xem hàng) và HTML Chat Bubbles.
 * 
 * @author HUY0406
 */
public class ChatbotDialog extends JDialog {

    private final GeminiService geminiService = new GeminiService();
    private final List<GeminiService.ChatMessage> chatHistory = new ArrayList<>();

    // Các thành phần UI
    private JTextPane txtChatHistory;
    private JTextField txtInput;
    private JButton btnSend;
    private JScrollPane scrollPane;
    private JLabel lblStatus;

    // Màu sắc chủ đạo (đồng bộ với Header và thương hiệu SmartHub)
    private final Color COLOR_PRIMARY = new Color(23, 37, 84);    // Deep Blue
    private final Color COLOR_ACCENT = new Color(255, 102, 0);     // Orange
    private final Color COLOR_BG = new Color(245, 247, 250);       // Light Gray
    private final Color COLOR_USER_BUBBLE = new Color(255, 220, 185); // Soft Light Orange
    private final Color COLOR_BOT_BUBBLE = new Color(230, 235, 245);  // Soft Light Blue-Gray

    public ChatbotDialog(Frame parent) {
        super(parent, "Trợ Lý Ảo Thông Minh - SmartHub AI", false); // false = Modeless Dialog
        initComponents();
        initDefaultMessage();
    }

    private void initComponents() {
        setSize(460, 620);
        setMinimumSize(new Dimension(400, 500));
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout());

        // 1. HEADER PANEL (Thanh tiêu đề Chatbot)
        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setBackground(COLOR_PRIMARY);
        pnlHeader.setPreferredSize(new Dimension(0, 60));
        pnlHeader.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JLabel lblTitle = new JLabel("TRỢ LÝ THÔNG MINH SMARTHUB");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblTitle.setForeground(Color.WHITE);

        lblStatus = new JLabel("Đang trực tuyến • Sẵn sàng tư vấn");
        lblStatus.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblStatus.setForeground(new Color(200, 220, 255));

        JPanel pnlHeaderText = new JPanel(new BorderLayout());
        pnlHeaderText.setOpaque(false);
        pnlHeaderText.add(lblTitle, BorderLayout.NORTH);
        pnlHeaderText.add(lblStatus, BorderLayout.SOUTH);

        pnlHeader.add(pnlHeaderText, BorderLayout.CENTER);
        add(pnlHeader, BorderLayout.NORTH);

        // 2. CHAT HISTORY (Vùng hiển thị nội dung chat)
        txtChatHistory = new JTextPane();
        txtChatHistory.setContentType("text/html");
        txtChatHistory.setEditable(false);
        txtChatHistory.setBackground(COLOR_BG);
        txtChatHistory.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        scrollPane = new JScrollPane(txtChatHistory);
        scrollPane.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(220, 225, 230)));
        scrollPane.getVerticalScrollBar().setUnitIncrement(15);
        add(scrollPane, BorderLayout.CENTER);

        // 3. INPUT PANEL (Thanh nhập tin nhắn bên dưới)
        JPanel pnlInput = new JPanel(new BorderLayout(10, 0));
        pnlInput.setBackground(Color.WHITE);
        pnlInput.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        txtInput = new JTextField();
        txtInput.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtInput.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 205, 210), 1, true),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        
        // Sự kiện gửi tin nhắn khi gõ Enter
        txtInput.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    sendMessage();
                }
            }
        });

        btnSend = new JButton("Gửi");
        btnSend.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnSend.setBackground(COLOR_ACCENT);
        btnSend.setForeground(Color.WHITE);
        btnSend.setFocusPainted(false);
        btnSend.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSend.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        
        // Hiệu ứng Hover cho nút gửi
        btnSend.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnSend.setBackground(COLOR_ACCENT.brighter());
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnSend.setBackground(COLOR_ACCENT);
            }
        });
        
        btnSend.addActionListener(e -> sendMessage());

        pnlInput.add(txtInput, BorderLayout.CENTER);
        pnlInput.add(btnSend, BorderLayout.EAST);
        add(pnlInput, BorderLayout.SOUTH);
    }

    /**
     * Khởi tạo tin nhắn chào mừng ban đầu của Robot AI
     */
    private void initDefaultMessage() {
        String welcome = "Xin chào anh/chị! Em là **Trợ lý Tư vấn ảo SmartHub** đây ạ. ❤️<br/><br/>"
                + "Em có thể giúp gì cho anh/chị hôm nay?<br/>"
                + "- Tìm kiếm laptop, điện thoại theo nhu cầu, giá tiền.<br/>"
                + "- Tư vấn cấu hình, thời hạn bảo hành thiết bị.<br/>"
                + "- Giới thiệu các chương trình khuyến mãi hiện có.<br/><br/>"
                + "Anh/chị cứ nhập câu hỏi xuống bên dưới nhé!";
        chatHistory.add(new GeminiService.ChatMessage("model", welcome));
        updateChatView();
    }

    /**
     * Gửi tin nhắn hiện tại đi
     */
    private void sendMessage() {
        String text = txtInput.getText().trim();
        if (text.isEmpty()) {
            return;
        }

        // 1. Thêm tin nhắn của User vào lịch sử
        chatHistory.add(new GeminiService.ChatMessage("user", text));
        txtInput.setText("");
        
        // 2. Thêm tin nhắn giữ chỗ "AI đang suy nghĩ"
        GeminiService.ChatMessage placeholder = new GeminiService.ChatMessage("model", "<i>Trợ lý SmartHub đang suy nghĩ...</i>");
        chatHistory.add(placeholder);
        
        lblStatus.setText("Trợ lý AI đang soạn câu trả lời...");
        updateChatView();
        
        // Vô hiệu hóa ô nhập để tránh bấm liên tục khi đang xử lý
        txtInput.setEnabled(false);
        btnSend.setEnabled(false);

        // 3. Sử dụng SwingWorker chạy nền gọi API tránh đơ màn hình chính
        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                // Tạo một bản sao lịch sử không có tin nhắn chờ để gửi lên API
                List<GeminiService.ChatMessage> apiHistory = new ArrayList<>(chatHistory.subList(0, chatHistory.size() - 1));
                return geminiService.getChatResponse(apiHistory);
            }

            @Override
            protected void done() {
                try {
                    String reply = get();
                    // Loại bỏ tin nhắn chờ
                    chatHistory.remove(chatHistory.size() - 1);
                    // Thêm câu trả lời thực tế
                    chatHistory.add(new GeminiService.ChatMessage("model", reply));
                } catch (Exception e) {
                    e.printStackTrace();
                    chatHistory.remove(chatHistory.size() - 1);
                    chatHistory.add(new GeminiService.ChatMessage("model", "Rất tiếc, đã có lỗi kết nối mạng xảy ra. Xin hãy thử lại!"));
                }
                
                // Mở khóa UI
                lblStatus.setText("Đang trực tuyến • Sẵn sàng tư vấn");
                updateChatView();
                txtInput.setEnabled(true);
                btnSend.setEnabled(true);
                txtInput.requestFocus(); // Focus lại vào ô nhập tin nhắn
            }
        }.execute();
    }

    /**
     * Cập nhật JTextPane hiển thị tin nhắn dạng bóng chat HTML cao cấp
     */
    private void updateChatView() {
        StringBuilder html = new StringBuilder();
        html.append("<html><body style='font-family:sans-serif; margin:5px; background-color:#F5F7FA;'>");

        for (GeminiService.ChatMessage msg : chatHistory) {
            boolean isUser = msg.role.equals("user");
            String align = isUser ? "right" : "left";
            
            // Định dạng tên người gửi
            String senderName = isUser ? "Bạn" : "Trợ lý SmartHub AI";
            String senderColor = isUser ? "#E65100" : "#172554";
            
            // Format nội dung Markdown cơ bản sang HTML
            String content = msg.text;
            content = content.replace("\n", "<br/>");
            
            // Biến đổi **chữ đậm** thành <b>chữ đậm</b>
            content = content.replaceAll("\\*\\*(.*?)\\*\\*", "<b>$1</b>");
            
            // Biến đổi danh sách gạch đầu dòng "- sản phẩm" thành danh sách đẹp mắt
            content = content.replaceAll("(?m)^-\\s+(.*?)(<br/>|$)", "• $1<br/>");

            html.append("<div align='").append(align).append("' style='margin-bottom:12px;'>");
            html.append("<span style='font-size:9px; font-weight:bold; color:").append(senderColor).append(";'>")
                .append(senderName).append("</span><br/>");
            
            // Khung bóng chat bo góc
            if (isUser) {
                html.append("<div style='display:inline-block; padding:8px 12px; border-radius:12px 12px 0px 12px; ")
                    .append("background-color:#FFE4CC; color:#2D3748; max-width:80%; font-size:12px; text-align:left;'>")
                    .append(content)
                    .append("</div>");
            } else {
                html.append("<div style='display:inline-block; padding:8px 12px; border-radius:12px 12px 12px 0px; ")
                    .append("background-color:#E2E8F0; color:#1A202C; max-width:80%; font-size:12px; text-align:left;'>")
                    .append(content)
                    .append("</div>");
            }
            
            html.append("</div>");
        }

        html.append("</body></html>");
        txtChatHistory.setText(html.toString());

        // Tự động cuộn Scrollbar xuống tin nhắn mới nhất
        SwingUtilities.invokeLater(() -> {
            JScrollBar vertical = scrollPane.getVerticalScrollBar();
            vertical.setValue(vertical.getMaximum());
        });
    }
}
