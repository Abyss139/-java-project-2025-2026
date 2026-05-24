package reports;

import java.awt.Component;
import java.awt.Desktop;
import java.io.File;
import java.io.FileOutputStream;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;

public class SalesReportGenerator {

    public static void generateReport(Component parent, String periodLabel, String gross, String discount, String net, String profit, Component barChart, Component donutChart, List<Object[]> allDetailData) {
        if (allDetailData == null || allDetailData.isEmpty()) {
            JOptionPane.showMessageDialog(parent, "Không có dữ liệu để xuất báo cáo!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Khởi tạo thư mục reports
        reports.PdfReportHelper.initReportsDir();

        // Chọn nơi lưu file
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Lưu báo cáo PDF");
        chooser.setSelectedFile(new File(
            "reports/BaoCaoDoanhThu_SMARTHUB_"
            + LocalDate.now().format(DateTimeFormatter.ofPattern("ddMMyyyy")) + "_" + System.currentTimeMillis() % 10000 + ".pdf"
        ));
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("PDF Files (*.pdf)", "pdf"));
        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) return;

        File outFile = chooser.getSelectedFile();
        if (!outFile.getName().toLowerCase().endsWith(".pdf")) {
            outFile = new File(outFile.getAbsolutePath() + ".pdf");
        }

        // Tính tổng doanh thu thuần
        double tongDoanhThu = 0;
        for (Object[] row : allDetailData) {
            if (row != null && row[5] != null) {
                try {
                    String s = row[5].toString().replace(",", "").replace(" VNĐ", "").trim();
                    tongDoanhThu += Double.parseDouble(s);
                } catch (NumberFormatException ignored) {}
            }
        }

        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        DecimalFormat dfmt = new DecimalFormat("#,###");

        // Màu sắc thương hiệu
        BaseColor BRAND_BLUE  = new BaseColor(30,  64, 175);  // Blue-800
        BaseColor HEADER_BG   = new BaseColor(241, 245, 249); // Slate-100
        BaseColor TOTAL_BG    = new BaseColor(219, 234, 254); // Blue-100
        BaseColor BORDER_C    = new BaseColor(203, 213, 225); // Slate-300
        BaseColor TEXT_GRAY   = new BaseColor(100, 116, 139); // Slate-500
        BaseColor ALT_ROW     = new BaseColor(248, 250, 252); // Slate-50

        try {
            // Font hỗ trợ tiếng Việt
            String fontPath = "C:/Windows/Fonts/arial.ttf";
            BaseFont bfBase = BaseFont.createFont(fontPath, BaseFont.IDENTITY_H, BaseFont.EMBEDDED);

            Font fontTitle    = new Font(bfBase, 18, Font.BOLD, BRAND_BLUE);
            Font fontCompany  = new Font(bfBase, 14, Font.BOLD, BaseColor.BLACK);
            Font fontAddress  = new Font(bfBase, 10, Font.NORMAL, TEXT_GRAY);
            Font fontDate     = new Font(bfBase, 10, Font.ITALIC, TEXT_GRAY);
            Font fontTblHead  = new Font(bfBase, 10, Font.BOLD, BaseColor.BLACK);
            Font fontTblBody  = new Font(bfBase, 10, Font.NORMAL, BaseColor.BLACK);
            Font fontTotal    = new Font(bfBase, 10, Font.BOLD, BRAND_BLUE);
            Font fontSig      = new Font(bfBase, 10, Font.BOLD, BaseColor.BLACK);
            Font fontSigSub   = new Font(bfBase, 9,  Font.ITALIC, TEXT_GRAY);
            Font fontSubtitle = new Font(bfBase, 10, Font.NORMAL, TEXT_GRAY);

            // Tạo Document A4
            Document doc = new Document(PageSize.A4, 50, 50, 50, 50);
            PdfWriter writer = PdfWriter.getInstance(doc, new FileOutputStream(outFile));
            writer.setPageEvent(new reports.PdfReportHelper.PageNumberEvent());
            doc.open();

            // ═══════════════════════════════════════════════════════════════════
            // 1. HEADER CÔNG TY (2 cột: thông tin công ty | ngày tháng)
            // ═══════════════════════════════════════════════════════════════════
            PdfPTable headerTable = new PdfPTable(2);
            headerTable.setWidthPercentage(100);
            headerTable.setWidths(new float[]{3f, 1.2f});
            headerTable.setSpacingAfter(4);

            // Cột trái – tên + địa chỉ
            PdfPCell cellLeft = new PdfPCell();
            cellLeft.setBorder(Rectangle.NO_BORDER);
            cellLeft.setPaddingBottom(4);
            Paragraph companyName = new Paragraph("SMARTHUB - CỬA HÀNG CÔNG NGHỆ", fontCompany);
            Paragraph address = new Paragraph(
                "Địa chỉ: Khu phố 6, Phường Linh Trung, Thành phố Thủ Đức, Thành phố Hồ Chí Minh",
                fontAddress
            );
            cellLeft.addElement(companyName);
            cellLeft.addElement(address);
            headerTable.addCell(cellLeft);

            // Cột phải – ngày in
            PdfPCell cellRight = new PdfPCell();
            cellRight.setBorder(Rectangle.NO_BORDER);
            cellRight.setHorizontalAlignment(Element.ALIGN_RIGHT);
            Paragraph dateP = new Paragraph("Ngày in: " + dateStr, fontDate);
            dateP.setAlignment(Element.ALIGN_RIGHT);
            cellRight.addElement(dateP);
            headerTable.addCell(cellRight);

            doc.add(headerTable);

            // Đường kẻ phân cách
            doc.add(new Chunk(new com.itextpdf.text.pdf.draw.LineSeparator(
                0.8f, 100f, BORDER_C, Element.ALIGN_CENTER, -2
            )));
            doc.add(Chunk.NEWLINE);

            // ═══════════════════════════════════════════════════════════════════
            // 2. TIÊU ĐỀ BÁO CÁO
            // ═══════════════════════════════════════════════════════════════════
            Paragraph title = new Paragraph(
                "BÁO CÁO DOANH THU & DOANH SỐ - " + periodLabel.toUpperCase(),
                fontTitle
            );
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingBefore(4);
            title.setSpacingAfter(4);
            doc.add(title);

            Paragraph subtitle = new Paragraph(
                "Kỳ báo cáo: " + periodLabel + "   |   Ngày xuất: " + dateStr,
                fontSubtitle
            );
            subtitle.setAlignment(Element.ALIGN_CENTER);
            subtitle.setSpacingAfter(14);
            doc.add(subtitle);

            // Bảng tóm tắt chỉ số tài chính (Overview metrics)
            PdfPTable overviewTable = new PdfPTable(4);
            overviewTable.setWidthPercentage(100);
            overviewTable.setSpacingAfter(20);
            String[] metricsTitles = {"DOANH THU GỘP", "KHUYẾN MÃI", "DOANH THU THỰC NHẬN", "LỢI NHUẬN ƯỚC TÍNH"};
            String[] metricsValues = {gross, discount, net, profit};
            for (int i = 0; i < 4; i++) {
                PdfPCell cell = new PdfPCell();
                cell.setBackgroundColor(HEADER_BG);
                cell.setBorderColor(BORDER_C);
                cell.setPadding(8);
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                Paragraph pTitle = new Paragraph(metricsTitles[i], new Font(bfBase, 8, Font.BOLD, BRAND_BLUE));
                pTitle.setAlignment(Element.ALIGN_CENTER);
                Paragraph pVal = new Paragraph(metricsValues[i], new Font(bfBase, 11, Font.BOLD, BaseColor.BLACK));
                pVal.setAlignment(Element.ALIGN_CENTER);
                cell.addElement(pTitle);
                cell.addElement(pVal);
                overviewTable.addCell(cell);
            }
            doc.add(overviewTable);

            // ═══════════════════════════════════════════════════════════════════
            // 3. BIỂU ĐỒ (Chụp ảnh biểu đồ Swing)
            // ═══════════════════════════════════════════════════════════════════
            doc.add(new Paragraph("I. BIỂU ĐỒ PHÂN TÍCH DOANH THU & PHƯƠNG THỨC THANH TOÁN", fontSig));
            doc.add(Chunk.NEWLINE);

            try {
                // Capture Bar Chart
                Image imgBar = reports.PdfReportHelper.getComponentImage(barChart, 500, 240);
                imgBar.setAlignment(Element.ALIGN_CENTER);
                imgBar.setSpacingAfter(15);
                doc.add(imgBar);

                doc.newPage(); // Sang trang cho biểu đồ Donut

                // Capture Donut Chart
                Image imgDonut = reports.PdfReportHelper.getComponentImage(donutChart, 500, 240);
                imgDonut.setAlignment(Element.ALIGN_CENTER);
                imgDonut.setSpacingAfter(15);
                doc.add(imgDonut);

                doc.newPage(); // Sang trang mới cho bảng chi tiết sản phẩm
            } catch (Exception ex) {
                ex.printStackTrace();
            }

            // ═══════════════════════════════════════════════════════════════════
            // 4. BẢNG DỮ LIỆU CHI TIẾT SẢN PHẨM
            // ═══════════════════════════════════════════════════════════════════
            doc.add(new Paragraph("II. CHI TIẾT DOANH THU THEO SẢN PHẨM", fontSig));
            doc.add(Chunk.NEWLINE);

            PdfPTable tbl = new PdfPTable(6);
            tbl.setWidthPercentage(100);
            tbl.setWidths(new float[]{0.7f, 3.1f, 1.2f, 1.8f, 1.4f, 1.8f});
            tbl.setSpacingAfter(0);
            tbl.setHeaderRows(1);

            // Helper để tạo cell header
            String[] colHeaders = {"STT", "TÊN SẢN PHẨM", "SỐ LƯỢNG", "TỔNG TIỀN HÀNG", "GIẢM GIÁ", "DOANH THU RÒNG"};
            for (String h : colHeaders) {
                PdfPCell hCell = new PdfPCell(new Phrase(h, fontTblHead));
                hCell.setBackgroundColor(HEADER_BG);
                hCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                hCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                hCell.setPadding(7);
                hCell.setBorderColor(BORDER_C);
                hCell.setBorderWidth(0.5f);
                tbl.addCell(hCell);
            }

            // Các dòng dữ liệu
            int stt = 1;
            for (Object[] row : allDetailData) {
                BaseColor rowBg = (stt % 2 == 0) ? ALT_ROW : BaseColor.WHITE;

                // STT
                PdfPCell cStt = new PdfPCell(new Phrase(String.valueOf(stt), fontTblBody));
                cStt.setHorizontalAlignment(Element.ALIGN_CENTER);
                cStt.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cStt.setBackgroundColor(rowBg);
                cStt.setPadding(6); cStt.setBorderColor(BORDER_C); cStt.setBorderWidth(0.5f);
                tbl.addCell(cStt);

                // Tên SP
                String tenSP = row[1] != null ? row[1].toString() : "";
                PdfPCell cName = new PdfPCell(new Phrase(tenSP, fontTblBody));
                cName.setHorizontalAlignment(Element.ALIGN_LEFT);
                cName.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cName.setBackgroundColor(rowBg);
                cName.setPadding(6); cName.setBorderColor(BORDER_C); cName.setBorderWidth(0.5f);
                tbl.addCell(cName);

                // Số lượng
                String sl = row[2] != null ? row[2].toString() : "0";
                PdfPCell cSl = new PdfPCell(new Phrase(sl, fontTblBody));
                cSl.setHorizontalAlignment(Element.ALIGN_CENTER);
                cSl.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cSl.setBackgroundColor(rowBg);
                cSl.setPadding(6); cSl.setBorderColor(BORDER_C); cSl.setBorderWidth(0.5f);
                tbl.addCell(cSl);

                // Doanh thu gộp
                String dtGop = row[3] != null ? row[3].toString() : "0";
                PdfPCell cGop = new PdfPCell(new Phrase(dtGop, fontTblBody));
                cGop.setHorizontalAlignment(Element.ALIGN_RIGHT);
                cGop.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cGop.setBackgroundColor(rowBg);
                cGop.setPadding(6); cGop.setBorderColor(BORDER_C); cGop.setBorderWidth(0.5f);
                tbl.addCell(cGop);

                // Giảm giá
                String giam = row[4] != null ? row[4].toString() : "0";
                PdfPCell cGiam = new PdfPCell(new Phrase(giam, fontTblBody));
                cGiam.setHorizontalAlignment(Element.ALIGN_RIGHT);
                cGiam.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cGiam.setBackgroundColor(rowBg);
                cGiam.setPadding(6); cGiam.setBorderColor(BORDER_C); cGiam.setBorderWidth(0.5f);
                tbl.addCell(cGiam);

                // Doanh thu thuần
                String dtThuan = row[5] != null ? row[5].toString() : "0";
                PdfPCell cThuan = new PdfPCell(new Phrase(dtThuan, fontTblBody));
                cThuan.setHorizontalAlignment(Element.ALIGN_RIGHT);
                cThuan.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cThuan.setBackgroundColor(rowBg);
                cThuan.setPadding(6); cThuan.setBorderColor(BORDER_C); cThuan.setBorderWidth(0.5f);
                tbl.addCell(cThuan);

                stt++;
            }

            // Dòng tổng cộng
            PdfPCell cTongLabel = new PdfPCell(new Phrase("TỔNG DOANH THU THỰC NHẬN", fontTotal));
            cTongLabel.setColspan(5);
            cTongLabel.setHorizontalAlignment(Element.ALIGN_RIGHT);
            cTongLabel.setVerticalAlignment(Element.ALIGN_MIDDLE);
            cTongLabel.setBackgroundColor(TOTAL_BG);
            cTongLabel.setPadding(8);
            cTongLabel.setBorderColor(BORDER_C);
            cTongLabel.setBorderWidth(0.8f);
            tbl.addCell(cTongLabel);

            PdfPCell cTongVal = new PdfPCell(new Phrase(dfmt.format((long) tongDoanhThu) + " VNĐ", fontTotal));
            cTongVal.setHorizontalAlignment(Element.ALIGN_RIGHT);
            cTongVal.setVerticalAlignment(Element.ALIGN_MIDDLE);
            cTongVal.setBackgroundColor(TOTAL_BG);
            cTongVal.setPadding(8);
            cTongVal.setBorderColor(BORDER_C);
            cTongVal.setBorderWidth(0.8f);
            tbl.addCell(cTongVal);

            doc.add(tbl);

            // ═══════════════════════════════════════════════════════════════════
            // 5. KÝ TÊN
            // ═══════════════════════════════════════════════════════════════════
            PdfPTable sigTable = new PdfPTable(2);
            sigTable.setWidthPercentage(100);
            sigTable.setSpacingBefore(30);

            for (String role : new String[]{"NGƯỜI LẬP BÁO CÁO", "BAN GIÁM ĐỐC"}) {
                PdfPCell sc = new PdfPCell();
                sc.setBorder(Rectangle.NO_BORDER);
                sc.setHorizontalAlignment(Element.ALIGN_CENTER);
                sc.setPadding(4);

                Paragraph roleP = new Paragraph(role, fontSig);
                roleP.setAlignment(Element.ALIGN_CENTER);
                Paragraph noteP = new Paragraph("(Ký, ghi rõ họ tên)", fontSigSub);
                noteP.setAlignment(Element.ALIGN_CENTER);
                Paragraph spaceP = new Paragraph("\n\n\n", fontSigSub);

                sc.addElement(roleP);
                sc.addElement(noteP);
                sc.addElement(spaceP);

                PdfPTable lineTable = new PdfPTable(1);
                lineTable.setWidthPercentage(60);
                PdfPCell lineCell = new PdfPCell(new Phrase(" "));
                lineCell.setBorder(Rectangle.BOTTOM);
                lineCell.setBorderColor(new BaseColor(150, 150, 150));
                lineCell.setBorderWidth(0.7f);
                lineCell.setPaddingBottom(2);
                lineTable.addCell(lineCell);
                sc.addElement(lineTable);

                sigTable.addCell(sc);
            }
            doc.add(sigTable);

            doc.close();

            // Mở file PDF vừa xuất
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(outFile);
            }
            JOptionPane.showMessageDialog(parent,
                "Xuất báo cáo PDF thành công!\nFile: " + outFile.getAbsolutePath(),
                "Thành công", JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(parent,
                "Lỗi khi xuất PDF: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
}
