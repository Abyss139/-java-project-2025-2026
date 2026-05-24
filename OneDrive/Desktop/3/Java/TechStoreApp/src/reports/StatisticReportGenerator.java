package reports;

import java.awt.Component;
import java.awt.Desktop;
import java.io.File;
import java.io.FileOutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.table.TableModel;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;

public class StatisticReportGenerator {

    public static void generateReport(Component parent, String periodLabel, String growth, String retention, String topCategories, Component trendChart, Component donutChart, TableModel tblHotModel, TableModel tblDeadModel) {
        reports.PdfReportHelper.initReportsDir();

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Lưu báo cáo PDF");
        chooser.setSelectedFile(new File(
            "reports/BaoCaoThongKe_SMARTHUB_"
            + LocalDate.now().format(DateTimeFormatter.ofPattern("ddMMyyyy")) + "_" + System.currentTimeMillis() % 10000 + ".pdf"
        ));
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("PDF Files (*.pdf)", "pdf"));
        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) return;

        File outFile = chooser.getSelectedFile();
        if (!outFile.getName().toLowerCase().endsWith(".pdf")) {
            outFile = new File(outFile.getAbsolutePath() + ".pdf");
        }

        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

        BaseColor BRAND_BLUE  = new BaseColor(30,  64, 175);  // Blue-800
        BaseColor HEADER_BG   = new BaseColor(241, 245, 249); // Slate-100
        BaseColor BORDER_C    = new BaseColor(203, 213, 225); // Slate-300
        BaseColor TEXT_GRAY   = new BaseColor(100, 116, 139); // Slate-500
        BaseColor ALT_ROW     = new BaseColor(248, 250, 252); // Slate-50

        try {
            String fontPath = "C:/Windows/Fonts/arial.ttf";
            BaseFont bfBase = BaseFont.createFont(fontPath, BaseFont.IDENTITY_H, BaseFont.EMBEDDED);

            Font fontTitle    = new Font(bfBase, 18, Font.BOLD, BRAND_BLUE);
            Font fontCompany  = new Font(bfBase, 14, Font.BOLD, BaseColor.BLACK);
            Font fontAddress  = new Font(bfBase, 10, Font.NORMAL, TEXT_GRAY);
            Font fontDate     = new Font(bfBase, 10, Font.ITALIC, TEXT_GRAY);
            Font fontTblHead  = new Font(bfBase, 10, Font.BOLD, BaseColor.BLACK);
            Font fontTblBody  = new Font(bfBase, 10, Font.NORMAL, BaseColor.BLACK);
            Font fontSig      = new Font(bfBase, 10, Font.BOLD, BaseColor.BLACK);
            Font fontSigSub   = new Font(bfBase, 9,  Font.ITALIC, TEXT_GRAY);
            Font fontSubtitle = new Font(bfBase, 10, Font.NORMAL, TEXT_GRAY);

            Document doc = new Document(PageSize.A4, 50, 50, 50, 50);
            PdfWriter writer = PdfWriter.getInstance(doc, new FileOutputStream(outFile));
            writer.setPageEvent(new reports.PdfReportHelper.PageNumberEvent());
            doc.open();

            // ═══════════════════════════════════════════════════════════════════
            // 1. HEADER CÔNG TY
            // ═══════════════════════════════════════════════════════════════════
            PdfPTable headerTable = new PdfPTable(2);
            headerTable.setWidthPercentage(100);
            headerTable.setWidths(new float[]{3f, 1.2f});
            headerTable.setSpacingAfter(4);

            PdfPCell cellLeft = new PdfPCell();
            cellLeft.setBorder(Rectangle.NO_BORDER);
            cellLeft.setPaddingBottom(4);
            cellLeft.addElement(new Paragraph("SMARTHUB - CỬA HÀNG CÔNG NGHỆ", fontCompany));
            cellLeft.addElement(new Paragraph("Địa chỉ: Khu phố 6, Phường Linh Trung, Thành phố Thủ Đức, Thành phố Hồ Chí Minh", fontAddress));
            headerTable.addCell(cellLeft);

            PdfPCell cellRight = new PdfPCell();
            cellRight.setBorder(Rectangle.NO_BORDER);
            cellRight.setHorizontalAlignment(Element.ALIGN_RIGHT);
            Paragraph dateP = new Paragraph("Ngày in: " + dateStr, fontDate);
            dateP.setAlignment(Element.ALIGN_RIGHT);
            cellRight.addElement(dateP);
            headerTable.addCell(cellRight);

            doc.add(headerTable);

            doc.add(new Chunk(new com.itextpdf.text.pdf.draw.LineSeparator(0.8f, 100f, BORDER_C, Element.ALIGN_CENTER, -2)));
            doc.add(Chunk.NEWLINE);

            // ═══════════════════════════════════════════════════════════════════
            // 2. TIÊU ĐỀ
            // ═══════════════════════════════════════════════════════════════════
            Paragraph title = new Paragraph("BÁO CÁO PHÂN TÍCH THỐNG KÊ - " + periodLabel.toUpperCase(), fontTitle);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingBefore(4);
            title.setSpacingAfter(4);
            doc.add(title);

            Paragraph subtitle = new Paragraph("Kỳ báo cáo: " + periodLabel + "   |   Ngày xuất: " + dateStr, fontSubtitle);
            subtitle.setAlignment(Element.ALIGN_CENTER);
            subtitle.setSpacingAfter(14);
            doc.add(subtitle);

            // Overview Metrics cards values
            PdfPTable overviewTable = new PdfPTable(3);
            overviewTable.setWidthPercentage(100);
            overviewTable.setSpacingAfter(20);
            String[] metricsTitles = {"TĂNG TRƯỞNG ĐƠN HÀNG", "TỶ LỆ KHÁCH QUAY LẠI", "DANH MỤC PHỔ BIẾN"};
            String[] metricsValues = {growth, retention, topCategories};
            for (int i = 0; i < 3; i++) {
                PdfPCell cell = new PdfPCell();
                cell.setBackgroundColor(HEADER_BG);
                cell.setBorderColor(BORDER_C);
                cell.setPadding(8);
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                Paragraph pTitle = new Paragraph(metricsTitles[i], new Font(bfBase, 8, Font.BOLD, BRAND_BLUE));
                pTitle.setAlignment(Element.ALIGN_CENTER);
                Paragraph pVal = new Paragraph(metricsValues[i], new Font(bfBase, 10, Font.BOLD, BaseColor.BLACK));
                pVal.setAlignment(Element.ALIGN_CENTER);
                cell.addElement(pTitle);
                cell.addElement(pVal);
                overviewTable.addCell(cell);
            }
            doc.add(overviewTable);

            // ═══════════════════════════════════════════════════════════════════
            // 3. BIỂU ĐỒ (Chụp ảnh biểu đồ Swing)
            // ═══════════════════════════════════════════════════════════════════
            doc.add(new Paragraph("I. BIỂU ĐỒ XU HƯỚNG ĐƠN HÀNG & PHÂN KHÚC KHÁCH HÀNG", fontSig));
            doc.add(Chunk.NEWLINE);

            try {
                // Capture Trend Chart
                Image imgTrend = reports.PdfReportHelper.getComponentImage(trendChart, 500, 240);
                imgTrend.setAlignment(Element.ALIGN_CENTER);
                imgTrend.setSpacingAfter(15);
                doc.add(imgTrend);

                doc.newPage(); // Sang trang cho biểu đồ Donut

                // Capture Donut Chart
                Image imgDonut = reports.PdfReportHelper.getComponentImage(donutChart, 500, 240);
                imgDonut.setAlignment(Element.ALIGN_CENTER);
                imgDonut.setSpacingAfter(15);
                doc.add(imgDonut);

                doc.newPage(); // Sang trang mới cho bảng số liệu
            } catch (Exception ex) {
                ex.printStackTrace();
            }

            // ═══════════════════════════════════════════════════════════════════
            // 4. BẢNG DỮ LIỆU HOT (TOP BÁN CHẠY) & DEAD (TOP CHẬM BÁN)
            // ═══════════════════════════════════════════════════════════════════
            doc.add(new Paragraph("II. DANH SÁCH SẢN PHẨM TIÊU BIỂU", fontSig));
            doc.add(Chunk.NEWLINE);

            // 4a. Bảng sản phẩm bán chạy (Hot)
            doc.add(new Paragraph("1. Sản phẩm bán chạy nhất:", fontTblHead));
            doc.add(Chunk.NEWLINE);
            PdfPTable tblHot = new PdfPTable(3);
            tblHot.setWidthPercentage(100);
            tblHot.setWidths(new float[]{1f, 3f, 1.5f});
            tblHot.setSpacingAfter(15);
            
            // Header Hot
            for (String h : new String[]{"MÃ SẢN PHẨM", "TÊN SẢN PHẨM", "SỐ LƯỢNG BÁN"}) {
                PdfPCell hCell = new PdfPCell(new Phrase(h, fontTblHead));
                hCell.setBackgroundColor(HEADER_BG);
                hCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                hCell.setPadding(6);
                hCell.setBorderColor(BORDER_C);
                tblHot.addCell(hCell);
            }
            
            // Rows Hot
            for (int i = 0; i < tblHotModel.getRowCount(); i++) {
                BaseColor bg = (i % 2 == 0) ? ALT_ROW : BaseColor.WHITE;
                for (int j = 0; j < 3; j++) {
                    PdfPCell cell = new PdfPCell(new Phrase(tblHotModel.getValueAt(i, j).toString(), fontTblBody));
                    cell.setBackgroundColor(bg);
                    cell.setPadding(5);
                    cell.setBorderColor(BORDER_C);
                    if (j == 0 || j == 2) cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    else cell.setHorizontalAlignment(Element.ALIGN_LEFT);
                    tblHot.addCell(cell);
                }
            }
            doc.add(tblHot);

            // 4b. Bảng sản phẩm chậm bán (Dead)
            doc.add(new Paragraph("2. Sản phẩm tồn kho lâu / chậm bán:", fontTblHead));
            doc.add(Chunk.NEWLINE);
            PdfPTable tblDead = new PdfPTable(3);
            tblDead.setWidthPercentage(100);
            tblDead.setWidths(new float[]{1f, 3f, 1.5f});
            tblDead.setSpacingAfter(0);

            // Header Dead
            for (String h : new String[]{"MÃ SẢN PHẨM", "TÊN SẢN PHẨM", "SỐ LƯỢNG TỒN"}) {
                PdfPCell hCell = new PdfPCell(new Phrase(h, fontTblHead));
                hCell.setBackgroundColor(HEADER_BG);
                hCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                hCell.setPadding(6);
                hCell.setBorderColor(BORDER_C);
                tblDead.addCell(hCell);
            }

            // Rows Dead
            for (int i = 0; i < tblDeadModel.getRowCount(); i++) {
                BaseColor bg = (i % 2 == 0) ? ALT_ROW : BaseColor.WHITE;
                for (int j = 0; j < 3; j++) {
                    PdfPCell cell = new PdfPCell(new Phrase(tblDeadModel.getValueAt(i, j).toString(), fontTblBody));
                    cell.setBackgroundColor(bg);
                    cell.setPadding(5);
                    cell.setBorderColor(BORDER_C);
                    if (j == 0 || j == 2) cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    else cell.setHorizontalAlignment(Element.ALIGN_LEFT);
                    tblDead.addCell(cell);
                }
            }
            doc.add(tblDead);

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

                sc.addElement(new Paragraph(role, fontSig));
                sc.addElement(new Paragraph("(Ký, ghi rõ họ tên)", fontSigSub));
                sc.addElement(new Paragraph("\n\n\n", fontSigSub));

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

            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(outFile);
            }
            JOptionPane.showMessageDialog(parent,
                "Xuất báo cáo PDF thành công!\nFile: " + outFile.getAbsolutePath(),
                "Thành công", JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(parent, "Lỗi khi xuất PDF: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
}
