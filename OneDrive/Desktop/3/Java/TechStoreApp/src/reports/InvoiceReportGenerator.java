package reports;

import java.awt.Component;
import java.awt.Desktop;
import java.io.File;
import java.io.FileOutputStream;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import javax.swing.JOptionPane;
import config.ConnectionOracle;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;

public class InvoiceReportGenerator {

    public static void generateInvoice(Component parent, int orderId) {
        Connection conn = null;
        PreparedStatement psOrder = null;
        PreparedStatement psDetail = null;
        ResultSet rsOrder = null;
        ResultSet rsDetail = null;

        try {
            conn = ConnectionOracle.getOracleConnection();
            String sqlOrder = "SELECT o.SUBTOTAL, o.DISCOUNT_AMOUNT, o.TOTAL, o.CREATED_AT, " +
                              "o.RECEIVER_NAME, o.RECEIVER_PHONE, o.SHIPPING_ADDRESS, " +
                              "p.PAYMENT_METHOD, u.EMAIL, u.FULL_NAME " +
                              "FROM ORDERS o " +
                              "JOIN APP_USER u ON o.USER_ID = u.USER_ID " +
                              "LEFT JOIN PAYMENT p ON o.ORDER_ID = p.ORDER_ID " +
                              "WHERE o.ORDER_ID = ?";
            psOrder = conn.prepareStatement(sqlOrder);
            psOrder.setInt(1, orderId);
            rsOrder = psOrder.executeQuery();
            if (!rsOrder.next()) {
                JOptionPane.showMessageDialog(parent, "Không tìm thấy dữ liệu đơn hàng!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            double subtotal = rsOrder.getDouble("SUBTOTAL");
            double discount = rsOrder.getDouble("DISCOUNT_AMOUNT");
            double total = rsOrder.getDouble("TOTAL");
            Timestamp createdAt = rsOrder.getTimestamp("CREATED_AT");
            String receiverName = rsOrder.getString("RECEIVER_NAME");
            String receiverPhone = rsOrder.getString("RECEIVER_PHONE");
            String shippingAddress = rsOrder.getString("SHIPPING_ADDRESS");
            String paymentMethod = rsOrder.getString("PAYMENT_METHOD");
            String email = rsOrder.getString("EMAIL");
            String fullName = rsOrder.getString("FULL_NAME");

            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
            String dateFormatted = createdAt != null ? sdf.format(createdAt) : "";

            reports.PdfReportHelper.initReportsDir();
            File outFile = new File("reports/HoaDon_" + orderId + ".pdf");

            String fontPath = "C:/Windows/Fonts/arial.ttf";
            String fontBoldPath = "C:/Windows/Fonts/arialbd.ttf";
            BaseFont bfBase = BaseFont.createFont(fontPath, BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
            BaseFont bfBold = BaseFont.createFont(fontBoldPath, BaseFont.IDENTITY_H, BaseFont.EMBEDDED);

            BaseColor BRAND_ORANGE = new BaseColor(255, 102, 0); 
            BaseColor HEADER_BG    = new BaseColor(241, 245, 249); 
            BaseColor TOTAL_BG     = new BaseColor(254, 243, 199); 
            BaseColor BORDER_C     = new BaseColor(203, 213, 225); 
            BaseColor TEXT_GRAY    = new BaseColor(100, 116, 139); 
            BaseColor ALT_ROW      = new BaseColor(248, 250, 252); 

            Font fontTitle    = new Font(bfBold, 18, Font.BOLD, BRAND_ORANGE);
            Font fontCompany  = new Font(bfBold, 14, Font.BOLD, BaseColor.BLACK);
            Font fontAddress  = new Font(bfBase, 9, Font.NORMAL, TEXT_GRAY);
            Font fontDate     = new Font(bfBase, 9, Font.ITALIC, TEXT_GRAY);
            Font fontValue    = new Font(bfBase, 10, Font.NORMAL, BaseColor.BLACK);
            Font fontTblHead  = new Font(bfBold, 10, Font.BOLD, BaseColor.BLACK);
            Font fontTblBody  = new Font(bfBase, 10, Font.NORMAL, BaseColor.BLACK);
            Font fontTotal    = new Font(bfBold, 10, Font.BOLD, BRAND_ORANGE);
            Font fontSig      = new Font(bfBold, 10, Font.BOLD, BaseColor.BLACK);
            Font fontSigSub   = new Font(bfBase, 9,  Font.ITALIC, TEXT_GRAY);

            Document doc = new Document(PageSize.A4, 36, 36, 36, 36);
            PdfWriter writer = PdfWriter.getInstance(doc, new FileOutputStream(outFile));
            writer.setPageEvent(new reports.PdfReportHelper.PageNumberEvent());
            doc.open();

            // Header Section: Logo + Company Info
            URL logoUrl = InvoiceReportGenerator.class.getResource("/Resource/logo.png");
            Image imgLogo = null;
            if (logoUrl != null) {
                imgLogo = Image.getInstance(logoUrl);
            } else {
                File logoFile = new File("src/Resource/logo.png");
                if (logoFile.exists()) {
                    imgLogo = Image.getInstance(logoFile.getAbsolutePath());
                }
            }

            PdfPTable headerTable = new PdfPTable(2);
            headerTable.setWidthPercentage(100);
            headerTable.setWidths(new float[]{1f, 4.5f});
            headerTable.setSpacingAfter(10);

            PdfPCell logoCell = new PdfPCell();
            logoCell.setBorder(Rectangle.NO_BORDER);
            logoCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            if (imgLogo != null) {
                imgLogo.scaleToFit(60, 60);
                logoCell.addElement(imgLogo);
            }
            headerTable.addCell(logoCell);

            PdfPCell infoCell = new PdfPCell();
            infoCell.setBorder(Rectangle.NO_BORDER);
            infoCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            Paragraph compName = new Paragraph("SMARTHUB TECHSTORE", fontCompany);
            Paragraph compAddr = new Paragraph("Địa chỉ: Khu phố 6, Phường Linh Trung, Thành phố Thủ Đức, TP. Hồ Chí Minh\n" +
                                               "Hotline: 1900 8888 | Email: contact@smarthub.com | Web: www.smarthub.com", fontAddress);
            infoCell.addElement(compName);
            infoCell.addElement(compAddr);
            headerTable.addCell(infoCell);
            
            doc.add(headerTable);

            // Separator Line
            doc.add(new Chunk(new com.itextpdf.text.pdf.draw.LineSeparator(
                1f, 100f, BORDER_C, Element.ALIGN_CENTER, -2
            )));
            doc.add(Chunk.NEWLINE);

            // Invoice Title
            Paragraph title = new Paragraph("HÓA ĐƠN BÁN HÀNG KIÊM PHIẾU GIAO NHẬN", fontTitle);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingBefore(5);
            title.setSpacingAfter(2);
            doc.add(title);

            Paragraph orderCode = new Paragraph("Mã hóa đơn: ORD" + orderId + "   |   Ngày lập: " + dateFormatted, fontDate);
            orderCode.setAlignment(Element.ALIGN_CENTER);
            orderCode.setSpacingAfter(15);
            doc.add(orderCode);

            // Customer and Order info blocks
            PdfPTable detailsTable = new PdfPTable(2);
            detailsTable.setWidthPercentage(100);
            detailsTable.setWidths(new float[]{1f, 1f});
            detailsTable.setSpacingAfter(15);

            // Left Block: Customer Details
            PdfPCell customerCell = new PdfPCell();
            customerCell.setBorder(Rectangle.BOX);
            customerCell.setBorderColor(BORDER_C);
            customerCell.setPadding(10);
            customerCell.setBackgroundColor(ALT_ROW);
            
            Paragraph cTitle = new Paragraph("THÔNG TIN KHÁCH HÀNG / BUYER", fontTblHead);
            cTitle.setSpacingAfter(5);
            customerCell.addElement(cTitle);
            customerCell.addElement(new Paragraph("Họ tên KH: " + fullName, fontValue));
            customerCell.addElement(new Paragraph("Email: " + (email != null ? email : "-"), fontValue));
            customerCell.addElement(new Paragraph("SĐT liên hệ: " + receiverPhone, fontValue));
            detailsTable.addCell(customerCell);

            // Right Block: Shipping & Payment Details
            PdfPCell deliveryCell = new PdfPCell();
            deliveryCell.setBorder(Rectangle.BOX);
            deliveryCell.setBorderColor(BORDER_C);
            deliveryCell.setPadding(10);
            deliveryCell.setBackgroundColor(ALT_ROW);

            Paragraph dTitle = new Paragraph("THÔNG TIN GIAO NHẬN & THANH TOÁN", fontTblHead);
            dTitle.setSpacingAfter(5);
            deliveryCell.addElement(dTitle);
            deliveryCell.addElement(new Paragraph("Người nhận: " + receiverName, fontValue));
            deliveryCell.addElement(new Paragraph("Hình thức TT: " + translatePaymentMethod(paymentMethod), fontValue));
            deliveryCell.addElement(new Paragraph("Địa chỉ nhận hàng: " + shippingAddress, fontValue));
            detailsTable.addCell(deliveryCell);

            doc.add(detailsTable);

            // Products Table Header
            Paragraph pHeader = new Paragraph("DANH SÁCH SẢN PHẨM THANH TOÁN", fontSig);
            pHeader.setSpacingAfter(8);
            doc.add(pHeader);

            PdfPTable itemsTable = new PdfPTable(5);
            itemsTable.setWidthPercentage(100);
            itemsTable.setWidths(new float[]{0.6f, 3.2f, 1.2f, 1.0f, 1.5f});
            itemsTable.setSpacingAfter(15);
            itemsTable.setHeaderRows(1);

            String[] colHeaders = {"STT", "Tên sản phẩm / Description", "Đơn giá / Price", "SL / Qty", "Thành tiền / Total"};
            for (String h : colHeaders) {
                PdfPCell hCell = new PdfPCell(new Phrase(h, fontTblHead));
                hCell.setBackgroundColor(HEADER_BG);
                hCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                hCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                hCell.setPadding(6);
                hCell.setBorderColor(BORDER_C);
                hCell.setBorderWidth(0.5f);
                itemsTable.addCell(hCell);
            }

            // Products list query
            String sqlDetail = "SELECT p.NAME, od.PRICE, od.QUANTITY, od.LINE_TOTAL " +
                               "FROM ORDER_DETAIL od " +
                               "JOIN PRODUCT p ON od.PRODUCT_ID = p.PRODUCT_ID " +
                               "WHERE od.ORDER_ID = ?";
            psDetail = conn.prepareStatement(sqlDetail);
            psDetail.setInt(1, orderId);
            rsDetail = psDetail.executeQuery();
            
            int stt = 1;
            DecimalFormat dfmt = new DecimalFormat("#,###");
            while (rsDetail.next()) {
                String prodName = rsDetail.getString("NAME");
                double price = rsDetail.getDouble("PRICE");
                int qty = rsDetail.getInt("QUANTITY");
                double lineTotal = rsDetail.getDouble("LINE_TOTAL");
                
                BaseColor rowBg = (stt % 2 == 0) ? ALT_ROW : BaseColor.WHITE;
                
                // STT
                PdfPCell cellStt = new PdfPCell(new Phrase(String.valueOf(stt), fontTblBody));
                cellStt.setHorizontalAlignment(Element.ALIGN_CENTER);
                cellStt.setBackgroundColor(rowBg);
                cellStt.setPadding(6); cellStt.setBorderColor(BORDER_C); cellStt.setBorderWidth(0.5f);
                itemsTable.addCell(cellStt);
                
                // Tên SP
                PdfPCell cellName = new PdfPCell(new Phrase(prodName, fontTblBody));
                cellName.setHorizontalAlignment(Element.ALIGN_LEFT);
                cellName.setBackgroundColor(rowBg);
                cellName.setPadding(6); cellName.setBorderColor(BORDER_C); cellName.setBorderWidth(0.5f);
                itemsTable.addCell(cellName);
                
                // Đơn giá
                PdfPCell cellPrice = new PdfPCell(new Phrase(dfmt.format(price) + " đ", fontTblBody));
                cellPrice.setHorizontalAlignment(Element.ALIGN_RIGHT);
                cellPrice.setBackgroundColor(rowBg);
                cellPrice.setPadding(6); cellPrice.setBorderColor(BORDER_C); cellPrice.setBorderWidth(0.5f);
                itemsTable.addCell(cellPrice);
                
                // Số lượng
                PdfPCell cellQty = new PdfPCell(new Phrase(String.valueOf(qty), fontTblBody));
                cellQty.setHorizontalAlignment(Element.ALIGN_CENTER);
                cellQty.setBackgroundColor(rowBg);
                cellQty.setPadding(6); cellQty.setBorderColor(BORDER_C); cellQty.setBorderWidth(0.5f);
                itemsTable.addCell(cellQty);
                
                // Thành tiền
                PdfPCell cellTotal = new PdfPCell(new Phrase(dfmt.format(lineTotal) + " đ", fontTblBody));
                cellTotal.setHorizontalAlignment(Element.ALIGN_RIGHT);
                cellTotal.setBackgroundColor(rowBg);
                cellTotal.setPadding(6); cellTotal.setBorderColor(BORDER_C); cellTotal.setBorderWidth(0.5f);
                itemsTable.addCell(cellTotal);
                
                stt++;
            }

            // Summary Rows
            PdfPCell cSubLabel = new PdfPCell(new Phrase("Tạm tính / Subtotal:", fontTblBody));
            cSubLabel.setColspan(4);
            cSubLabel.setHorizontalAlignment(Element.ALIGN_RIGHT);
            cSubLabel.setPadding(6); cSubLabel.setBorderColor(BORDER_C); cSubLabel.setBorderWidth(0.5f);
            itemsTable.addCell(cSubLabel);
            
            PdfPCell cSubVal = new PdfPCell(new Phrase(dfmt.format(subtotal) + " đ", fontTblBody));
            cSubVal.setHorizontalAlignment(Element.ALIGN_RIGHT);
            cSubVal.setPadding(6); cSubVal.setBorderColor(BORDER_C); cSubVal.setBorderWidth(0.5f);
            itemsTable.addCell(cSubVal);
 
            PdfPCell cDiscLabel = new PdfPCell(new Phrase("Giảm giá / Discount:", fontTblBody));
            cDiscLabel.setColspan(4);
            cDiscLabel.setHorizontalAlignment(Element.ALIGN_RIGHT);
            cDiscLabel.setPadding(6); cDiscLabel.setBorderColor(BORDER_C); cDiscLabel.setBorderWidth(0.5f);
            itemsTable.addCell(cDiscLabel);
            
            PdfPCell cDiscVal = new PdfPCell(new Phrase("-" + dfmt.format(discount) + " đ", fontTblBody));
            cDiscVal.setHorizontalAlignment(Element.ALIGN_RIGHT);
            cDiscVal.setPadding(6); cDiscVal.setBorderColor(BORDER_C); cDiscVal.setBorderWidth(0.5f);
            itemsTable.addCell(cDiscVal);

            PdfPCell cTotalLabel = new PdfPCell(new Phrase("TỔNG THANH TOÁN / TOTAL PAYMENT:", fontTotal));
            cTotalLabel.setColspan(4);
            cTotalLabel.setHorizontalAlignment(Element.ALIGN_RIGHT);
            cTotalLabel.setBackgroundColor(TOTAL_BG);
            cTotalLabel.setPadding(8); cTotalLabel.setBorderColor(BORDER_C); cTotalLabel.setBorderWidth(0.8f);
            itemsTable.addCell(cTotalLabel);
            
            PdfPCell cTotalVal = new PdfPCell(new Phrase(dfmt.format(total) + " VNĐ", fontTotal));
            cTotalVal.setHorizontalAlignment(Element.ALIGN_RIGHT);
            cTotalVal.setBackgroundColor(TOTAL_BG);
            cTotalVal.setPadding(8); cTotalVal.setBorderColor(BORDER_C); cTotalVal.setBorderWidth(0.8f);
            itemsTable.addCell(cTotalVal);

            doc.add(itemsTable);

            // Signatures block
            PdfPTable sigTable = new PdfPTable(2);
            sigTable.setWidthPercentage(100);
            sigTable.setSpacingBefore(20);

            PdfPCell scBuyer = new PdfPCell();
            scBuyer.setBorder(Rectangle.NO_BORDER);
            scBuyer.setHorizontalAlignment(Element.ALIGN_CENTER);
            scBuyer.addElement(new Paragraph("KHÁCH HÀNG / BUYER", fontSig));
            Paragraph bSub = new Paragraph("(Ký, ghi rõ họ tên / Signed)", fontSigSub);
            bSub.setAlignment(Element.ALIGN_CENTER);
            scBuyer.addElement(bSub);
            scBuyer.addElement(new Paragraph("\n\n\n", fontSigSub));
            sigTable.addCell(scBuyer);

            PdfPCell scSeller = new PdfPCell();
            scSeller.setBorder(Rectangle.NO_BORDER);
            scSeller.setHorizontalAlignment(Element.ALIGN_CENTER);
            scSeller.addElement(new Paragraph("ĐẠI DIỆN CỬA HÀNG / SELLER", fontSig));
            Paragraph sSub = new Paragraph("(Ký, đóng dấu / Signed & Stamped)", fontSigSub);
            sSub.setAlignment(Element.ALIGN_CENTER);
            scSeller.addElement(sSub);
            scSeller.addElement(new Paragraph("\n\n\n", fontSigSub));
            sigTable.addCell(scSeller);

            doc.add(sigTable);
            doc.close();

            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(outFile);
            } else {
                JOptionPane.showMessageDialog(parent, "Xuất hóa đơn điện tử thành công tại:\n" + outFile.getAbsolutePath(), "Thành công", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(parent, "Có lỗi khi xuất hóa đơn PDF: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        } finally {
            try {
                if (rsOrder != null) rsOrder.close();
                if (psOrder != null) psOrder.close();
                if (rsDetail != null) rsDetail.close();
                if (psDetail != null) psDetail.close();
                if (conn != null) conn.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private static String translatePaymentMethod(String method) {
        if (method == null || "-".equals(method)) return "";
        switch (method.toUpperCase()) {
            case "CASH": return "Tiền mặt";
            case "BANKING": return "Chuyển khoản";
            case "MOMO": return "Ví Momo";
            default: return method;
        }
    }
}
