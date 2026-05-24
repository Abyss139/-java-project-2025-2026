package reports;

import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.ColumnText;
import com.itextpdf.text.pdf.PdfPageEventHelper;
import com.itextpdf.text.pdf.PdfWriter;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.BaseColor;
import java.awt.Component;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import javax.imageio.ImageIO;

public class PdfReportHelper {

    public static void initReportsDir() {
        File dir = new File("reports");
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    public static com.itextpdf.text.Image getComponentImage(Component c, int width, int height) throws Exception {
        // Create an image buffer
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        java.awt.Graphics2D g2 = img.createGraphics();
        
        // Quality rendering hints
        g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(java.awt.RenderingHints.KEY_TEXT_ANTIALIASING, java.awt.RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        
        // Fill white background
        g2.setColor(java.awt.Color.WHITE);
        g2.fillRect(0, 0, width, height);
        
        // Temporarily size and paint
        int origW = c.getWidth();
        int origH = c.getHeight();
        c.setSize(width, height);
        c.doLayout();
        c.paint(g2);
        c.setSize(origW, origH);
        c.doLayout();
        
        g2.dispose();
        
        // Convert to PNG byte array
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(img, "png", baos);
        baos.flush();
        byte[] bytes = baos.toByteArray();
        baos.close();
        
        // Return iText Image
        com.itextpdf.text.Image itextImg = com.itextpdf.text.Image.getInstance(bytes);
        return itextImg;
    }

    public static class PageNumberEvent extends PdfPageEventHelper {
        private BaseFont bf;

        public PageNumberEvent() {
            try {
                bf = BaseFont.createFont("C:/Windows/Fonts/arial.ttf", BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
            } catch (Exception e) {
                // Fallback if Windows fonts are elsewhere
                try {
                    bf = BaseFont.createFont(BaseFont.HELVETICA, BaseFont.CP1252, BaseFont.NOT_EMBEDDED);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        }

        @Override
        public void onEndPage(PdfWriter writer, Document document) {
            if (bf == null) return;
            com.itextpdf.text.Font font = new com.itextpdf.text.Font(bf, 9, com.itextpdf.text.Font.ITALIC, new BaseColor(100, 116, 139));
            String text = "Trang " + writer.getPageNumber();
            
            // Draw in the middle bottom
            float x = (document.right() - document.left()) / 2 + document.leftMargin();
            float y = document.bottom() - 20;
            
            ColumnText.showTextAligned(writer.getDirectContent(),
                    Element.ALIGN_CENTER,
                    new Phrase(text, font),
                    x, y, 0);
        }
    }
}
