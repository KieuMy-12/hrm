package servlet.hr;

import com.itextpdf.text.Font;
import com.itextpdf.text.pdf.BaseFont;
import dao.*;
import model.User;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@WebServlet("/hr/report")
public class HRReportServlet extends HttpServlet {
    private ReportDAO reportDAO = new ReportDAO();
    private DepartmentDAO deptDAO = new DepartmentDAO();

    private boolean checkLogin(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("loggedUser") == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return false;
        }
        return true;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!checkLogin(req, resp)) return;

        String format = req.getParameter("format");
        if ("excel".equals(format) || "pdf".equals(format)) {
            try {
                exportReport(req, resp, format);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            return;
        }

        int month = req.getParameter("month") != null ? Integer.parseInt(req.getParameter("month")) : LocalDate.now().getMonthValue();
        int year = req.getParameter("year") != null ? Integer.parseInt(req.getParameter("year")) : LocalDate.now().getYear();
        String deptIdStr = req.getParameter("deptId");
        Integer deptId = (deptIdStr != null && !deptIdStr.isEmpty()) ? Integer.parseInt(deptIdStr) : null;

        List<Map<String, Object>> reportData = null;
        try {
            reportData = reportDAO.getHRReport(month, year, deptId);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        Map<String, Object> summary = null;
        try {
            summary = reportDAO.getHRSummary(month, year, deptId);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        List<model.Department> departments = null;
        try {
            departments = deptDAO.findAll();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        req.setAttribute("reportData", reportData);
        req.setAttribute("summary", summary);
        req.setAttribute("departments", departments);
        req.setAttribute("selectedMonth", month);
        req.setAttribute("selectedYear", year);
        req.setAttribute("selectedDept", deptId);
        req.getRequestDispatcher("/view/hr/hr-report.jsp").forward(req, resp);
    }

    private void exportReport(HttpServletRequest req, HttpServletResponse resp, String format) throws Exception {
        int month = Integer.parseInt(req.getParameter("month"));
        int year = Integer.parseInt(req.getParameter("year"));
        String deptIdStr = req.getParameter("deptId");
        Integer deptId = (deptIdStr != null && !deptIdStr.isEmpty()) ? Integer.parseInt(deptIdStr) : null;

        List<Map<String, Object>> reportData = reportDAO.getHRReport(month, year, deptId);
        Map<String, Object> summary = reportDAO.getHRSummary(month, year, deptId);
        String title = "BÁO CÁO NHÂN SỰ - THÁNG " + month + "/" + year;

        if ("excel".equals(format)) {
            exportToExcel(resp, reportData, summary, title);
        } else if ("pdf".equals(format)) {
            exportToPdf(resp, reportData, summary, title);
        }
    }

    private void exportToExcel(HttpServletResponse resp, List<Map<String, Object>> data, Map<String, Object> summary, String title) throws IOException {
        Workbook wb = new XSSFWorkbook();
        Sheet sheet = wb.createSheet("Bao cao HR");
        int rowNum = 0;

        // Title
        Row titleRow = sheet.createRow(rowNum++);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue(title);
        sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(0,0,0,7));
        rowNum++;

        // Summary
        Row sumRow = sheet.createRow(rowNum++);
        sumRow.createCell(0).setCellValue("Tổng nhân viên: " + summary.get("totalEmployees"));
        sumRow.createCell(1).setCellValue("KPI TB: " + summary.get("avgKpiAll"));
        sumRow.createCell(2).setCellValue("Tổng nghỉ: " + summary.get("totalLeaveDays"));
        sumRow.createCell(3).setCellValue("Tổng OT: " + summary.get("totalOtHours"));
        sumRow.createCell(4).setCellValue("Tổng chi lương: " + summary.get("totalSalaryCost"));
        rowNum++;

        // Header
        String[] headers = {"Nhân viên", "Phòng ban", "Chức vụ", "KPI TB", "Số ngày nghỉ", "Tổng giờ OT", "Thực lĩnh"};
        Row headerRow = sheet.createRow(rowNum++);
        for (int i=0; i<headers.length; i++) headerRow.createCell(i).setCellValue(headers[i]);

        // Data
        for (Map<String, Object> row : data) {
            Row r = sheet.createRow(rowNum++);
            r.createCell(0).setCellValue((String) row.get("fullName"));
            r.createCell(1).setCellValue((String) row.get("department"));
            r.createCell(2).setCellValue((String) row.get("position"));
            r.createCell(3).setCellValue(((BigDecimal) row.get("avgKpi")).doubleValue());
            r.createCell(4).setCellValue((Double) row.get("totalLeaves"));
            r.createCell(5).setCellValue((Double) row.get("totalOtHours"));
            r.createCell(6).setCellValue(((BigDecimal) row.get("totalNetSalary")).doubleValue());
        }

        for (int i=0; i<headers.length; i++) sheet.autoSizeColumn(i);
        resp.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        resp.setHeader("Content-Disposition", "attachment; filename=hr_report.xlsx");
        wb.write(resp.getOutputStream());
        wb.close();
    }

    private void exportToPdf(HttpServletResponse resp, List<Map<String, Object>> data, Map<String, Object> summary, String title) throws IOException {
        try {
            Document document = new Document(PageSize.A4.rotate());
            resp.setContentType("application/pdf");
            resp.setHeader("Content-Disposition", "attachment; filename=hr_report.pdf");
            PdfWriter.getInstance(document, resp.getOutputStream());
            document.open();

            // Sử dụng font hỗ trợ Unicode (tiếng Việt)
            // Cần tải file font .ttf vào thư mục resources/fonts/ hoặc dùng font có sẵn trong hệ thống
            // Cách 1: Dùng font Times New Roman (thường hỗ trợ tiếng Việt)
            BaseFont baseFont = BaseFont.createFont("c:/windows/fonts/times.ttf", BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
            // Hoặc dùng font Arial: "c:/windows/fonts/arial.ttf"
            // Nếu chạy trên Linux, có thể dùng: "/usr/share/fonts/truetype/liberation/LiberationSans-Regular.ttf"

            Font titleFont = new Font(baseFont, 16, Font.BOLD);
            Font boldFont = new Font(baseFont, 12, Font.BOLD);
            Font normalFont = new Font(baseFont, 10, Font.NORMAL);

            Paragraph p = new Paragraph(title, titleFont);
            p.setAlignment(Element.ALIGN_CENTER);
            document.add(p);
            document.add(new Paragraph(" "));

            document.add(new Paragraph("Tổng nhân viên: " + summary.get("totalEmployees"), boldFont));
            document.add(new Paragraph("KPI trung bình: " + summary.get("avgKpiAll"), boldFont));
            document.add(new Paragraph("Tổng ngày nghỉ: " + summary.get("totalLeaveDays"), boldFont));
            document.add(new Paragraph("Tổng giờ OT: " + summary.get("totalOtHours"), boldFont));
            document.add(new Paragraph("Tổng chi lương: " + summary.get("totalSalaryCost"), boldFont));
            document.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(7);
            table.setWidthPercentage(100);
            String[] headers = {"Nhân viên", "Phòng ban", "Chức vụ", "KPI TB", "Nghỉ", "OT", "Thực lĩnh"};
            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(h, boldFont));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                table.addCell(cell);
            }

            for (Map<String, Object> row : data) {
                table.addCell(new Phrase((String) row.get("fullName"), normalFont));
                table.addCell(new Phrase((String) row.get("department"), normalFont));
                table.addCell(new Phrase((String) row.get("position"), normalFont));
                table.addCell(new Phrase(((BigDecimal) row.get("avgKpi")).toString(), normalFont));
                table.addCell(new Phrase(String.valueOf(row.get("totalLeaves")), normalFont));
                table.addCell(new Phrase(String.valueOf(row.get("totalOtHours")), normalFont));
                table.addCell(new Phrase(((BigDecimal) row.get("totalNetSalary")).toString(), normalFont));
            }
            document.add(table);
            document.close();
        } catch (Exception e) {
            e.printStackTrace();
            throw new IOException("Error generating PDF: " + e.getMessage(), e);
        }
    }
}