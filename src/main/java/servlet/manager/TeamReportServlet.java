package servlet.manager;

import dao.EmployeeDAO;
import dao.ReportDAO;
import model.Employee;
import model.User;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.usermodel.Font;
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
import java.sql.Date;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

@WebServlet("/manager/team-report")
public class TeamReportServlet extends HttpServlet {
    private EmployeeDAO empDAO = new EmployeeDAO();
    private ReportDAO reportDAO = new ReportDAO();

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
        if (format != null && (format.equals("excel") || format.equals("pdf"))) {
            try {
                exportReport(req, resp, format);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            return;
        }

        HttpSession session = req.getSession(false);
        User user = (User) session.getAttribute("loggedUser");
        Employee manager = null;
        try {
            manager = empDAO.findByUserId(user.getUserId());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // Lấy tham số lọc
        String reportType = req.getParameter("reportType");
        if (reportType == null || reportType.isEmpty()) reportType = "month";

        Date fromDate = null, toDate = null;
        int month = 0, year = 0, quarter = 0;

        switch (reportType) {
            case "month":
                month = parseInt(req.getParameter("month"), LocalDate.now().getMonthValue());
                year = parseInt(req.getParameter("year"), LocalDate.now().getYear());
                YearMonth ym = YearMonth.of(year, month);
                fromDate = Date.valueOf(ym.atDay(1));
                toDate = Date.valueOf(ym.atEndOfMonth());
                break;
            case "quarter":
                quarter = parseInt(req.getParameter("quarter"), 1);
                year = parseInt(req.getParameter("year"), LocalDate.now().getYear());
                int startMonth = (quarter - 1) * 3 + 1;
                int endMonth = quarter * 3;
                YearMonth startQ = YearMonth.of(year, startMonth);
                YearMonth endQ = YearMonth.of(year, endMonth);
                fromDate = Date.valueOf(startQ.atDay(1));
                toDate = Date.valueOf(endQ.atEndOfMonth());
                break;
            case "year":
                year = parseInt(req.getParameter("year"), LocalDate.now().getYear());
                fromDate = Date.valueOf(LocalDate.of(year, 1, 1));
                toDate = Date.valueOf(LocalDate.of(year, 12, 31));
                break;
            case "custom":
                String from = req.getParameter("fromDate");
                String to = req.getParameter("toDate");
                if (from != null && !from.isEmpty()) fromDate = Date.valueOf(from);
                if (to != null && !to.isEmpty()) toDate = Date.valueOf(to);
                break;
        }

        // Nếu không có khoảng thời gian, mặc định tháng hiện tại
        if (fromDate == null || toDate == null) {
            YearMonth current = YearMonth.now();
            fromDate = Date.valueOf(current.atDay(1));
            toDate = Date.valueOf(current.atEndOfMonth());
            reportType = "month";
            month = current.getMonthValue();
            year = current.getYear();
        }

        List<Map<String, Object>> teamReport = null;
        try {
            teamReport = reportDAO.getTeamReport(manager.getEmpId(), fromDate, toDate);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        Map<String, Object> summary = null;
        try {
            summary = reportDAO.getTeamSummary(manager.getEmpId(), fromDate, toDate);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        req.setAttribute("teamReport", teamReport);
        req.setAttribute("summary", summary);
        req.setAttribute("reportType", reportType);
        req.setAttribute("selectedMonth", month);
        req.setAttribute("selectedYear", year);
        req.setAttribute("selectedQuarter", quarter);
        req.setAttribute("fromDate", fromDate.toString());
        req.setAttribute("toDate", toDate.toString());
        req.getRequestDispatcher("/view/manager/team-report.jsp").forward(req, resp);
    }

    private void exportReport(HttpServletRequest req, HttpServletResponse resp, String format) throws Exception {
        if (!checkLogin(req, resp)) return;

        HttpSession session = req.getSession(false);
        User user = (User) session.getAttribute("loggedUser");
        Employee manager = empDAO.findByUserId(user.getUserId());

        String reportType = req.getParameter("reportType");
        if (reportType == null || reportType.isEmpty()) reportType = "month";

        Date fromDate = null, toDate = null;
        int month = 0, year = 0, quarter = 0;

        switch (reportType) {
            case "month":
                month = parseInt(req.getParameter("month"), LocalDate.now().getMonthValue());
                year = parseInt(req.getParameter("year"), LocalDate.now().getYear());
                YearMonth ym = YearMonth.of(year, month);
                fromDate = Date.valueOf(ym.atDay(1));
                toDate = Date.valueOf(ym.atEndOfMonth());
                break;
            case "quarter":
                quarter = parseInt(req.getParameter("quarter"), 1);
                year = parseInt(req.getParameter("year"), LocalDate.now().getYear());
                int startMonth = (quarter - 1) * 3 + 1;
                int endMonth = quarter * 3;
                fromDate = Date.valueOf(YearMonth.of(year, startMonth).atDay(1));
                toDate = Date.valueOf(YearMonth.of(year, endMonth).atEndOfMonth());
                break;
            case "year":
                year = parseInt(req.getParameter("year"), LocalDate.now().getYear());
                fromDate = Date.valueOf(LocalDate.of(year, 1, 1));
                toDate = Date.valueOf(LocalDate.of(year, 12, 31));
                break;
            case "custom":
                String from = req.getParameter("fromDate");
                String to = req.getParameter("toDate");
                if (from != null && !from.isEmpty()) fromDate = Date.valueOf(from);
                if (to != null && !to.isEmpty()) toDate = Date.valueOf(to);
                break;
        }

        if (fromDate == null || toDate == null) {
            YearMonth current = YearMonth.now();
            fromDate = Date.valueOf(current.atDay(1));
            toDate = Date.valueOf(current.atEndOfMonth());
        }

        List<Map<String, Object>> teamReport = reportDAO.getTeamReport(manager.getEmpId(), fromDate, toDate);
        Map<String, Object> summary = reportDAO.getTeamSummary(manager.getEmpId(), fromDate, toDate);

        if ("excel".equals(format)) {
            exportToExcel(resp, teamReport, summary, reportType, fromDate, toDate);
        } else if ("pdf".equals(format)) {
            exportToPdf(resp, teamReport, summary, reportType, fromDate, toDate);
        }
    }

    private void exportToExcel(HttpServletResponse resp, List<Map<String, Object>> teamReport, Map<String, Object> summary,
                               String reportType, Date fromDate, Date toDate) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Bao cao nhom");

        // Tiêu đề
        Row titleRow = sheet.createRow(0);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue(getReportTitle(reportType, fromDate, toDate));
        CellStyle titleStyle = workbook.createCellStyle();
        Font titleFont = workbook.createFont();
        titleFont.setBold(true);
        titleFont.setFontHeightInPoints((short) 14);
        titleStyle.setFont(titleFont);
        titleCell.setCellStyle(titleStyle);
        sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(0, 0, 0, 4));

        // Dòng tổng hợp
        Row summaryRow = sheet.createRow(2);
        summaryRow.createCell(0).setCellValue("Tổng số nhân viên: " + summary.get("totalEmployees"));
        summaryRow.createCell(1).setCellValue("KPI TB nhóm: " + summary.get("avgKpiTeam"));
        summaryRow.createCell(2).setCellValue("Tổng ngày nghỉ: " + summary.get("totalLeaveDays"));
        summaryRow.createCell(3).setCellValue("Tổng giờ OT: " + summary.get("totalOtHours"));

        // Header bảng
        Row headerRow = sheet.createRow(4);
        String[] headers = {"Nhân viên", "KPI TB", "Số ngày nghỉ", "Tổng giờ OT"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            cell.setCellStyle(headerStyle);
        }

        // Dữ liệu
        int rowNum = 5;
        for (Map<String, Object> emp : teamReport) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue((String) emp.get("fullName"));
            row.createCell(1).setCellValue(emp.get("avgKpi") != null ? ((BigDecimal) emp.get("avgKpi")).doubleValue() : 0);
            row.createCell(2).setCellValue((Integer) emp.get("totalLeaves"));
            row.createCell(3).setCellValue((Double) emp.get("totalOtHours"));
        }

        for (int i = 0; i < headers.length; i++) sheet.autoSizeColumn(i);

        resp.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        resp.setHeader("Content-Disposition", "attachment; filename=team_report.xlsx");
        workbook.write(resp.getOutputStream());
        workbook.close();
    }

    private void exportToPdf(HttpServletResponse resp, List<Map<String, Object>> teamReport, Map<String, Object> summary,
                             String reportType, Date fromDate, Date toDate) throws IOException {
        try {
            Document document = new Document(PageSize.A4.rotate());
            resp.setContentType("application/pdf");
            resp.setHeader("Content-Disposition", "attachment; filename=team_report.pdf");
            PdfWriter.getInstance(document, resp.getOutputStream());
            document.open();

            Font titleFont = (Font) FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
            Paragraph title = new Paragraph(getReportTitle(reportType, fromDate, toDate), (com.itextpdf.text.Font) titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);
            document.add(new Paragraph(" "));

            Font boldFont = (Font) FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
            document.add(new Paragraph("Tổng số nhân viên: " + summary.get("totalEmployees"), (com.itextpdf.text.Font) boldFont));
            document.add(new Paragraph("KPI trung bình nhóm: " + summary.get("avgKpiTeam"), (com.itextpdf.text.Font) boldFont));
            document.add(new Paragraph("Tổng ngày nghỉ (có phép): " + summary.get("totalLeaveDays"), (com.itextpdf.text.Font) boldFont));
            document.add(new Paragraph("Tổng giờ OT: " + summary.get("totalOtHours"), (com.itextpdf.text.Font) boldFont));
            document.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);
            table.addCell(new PdfPCell(new Phrase("Nhân viên", (com.itextpdf.text.Font) boldFont)));
            table.addCell(new PdfPCell(new Phrase("KPI TB", (com.itextpdf.text.Font) boldFont)));
            table.addCell(new PdfPCell(new Phrase("Số ngày nghỉ", (com.itextpdf.text.Font) boldFont)));
            table.addCell(new PdfPCell(new Phrase("Tổng giờ OT", (com.itextpdf.text.Font) boldFont)));

            for (Map<String, Object> emp : teamReport) {
                table.addCell((String) emp.get("fullName"));
                table.addCell(emp.get("avgKpi") != null ? ((BigDecimal) emp.get("avgKpi")).toString() : "0");
                table.addCell(String.valueOf(emp.get("totalLeaves")));
                table.addCell(String.valueOf(emp.get("totalOtHours")));
            }
            document.add(table);
            document.close();
        } catch (Exception e) {
            e.printStackTrace();
            throw new IOException("Error generating PDF", e);
        }
    }

    private String getReportTitle(String reportType, Date fromDate, Date toDate) {
        switch (reportType) {
            case "month": return "BÁO CÁO NHÓM - THÁNG " + fromDate.toString().substring(0, 7);
            case "quarter": return "BÁO CÁO NHÓM - QUÝ (từ " + fromDate + " đến " + toDate + ")";
            case "year": return "BÁO CÁO NHÓM - NĂM " + fromDate.toString().substring(0, 4);
            case "custom": return "BÁO CÁO NHÓM - TỪ " + fromDate + " ĐẾN " + toDate;
            default: return "BÁO CÁO NHÓM";
        }
    }

    private int parseInt(String value, int defaultValue) {
        try {
            return Integer.parseInt(value);
        } catch (Exception e) {
            return defaultValue;
        }
    }
}