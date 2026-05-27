package servlet.manager;

import dao.EmployeeDAO;
import dao.ReportDAO;
import model.Employee;
import model.User;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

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
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@WebServlet("/manager/export-excel")
public class ExportReportExcelServlet extends HttpServlet {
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
        if (reportType == null) reportType = "month";

        Date fromDate = null, toDate = null;

        switch (reportType) {
            case "month":
                int month = parseInt(req.getParameter("month"), LocalDate.now().getMonthValue());
                int year = parseInt(req.getParameter("year"), LocalDate.now().getYear());
                YearMonth ym = YearMonth.of(year, month);
                fromDate = Date.valueOf(ym.atDay(1));
                toDate = Date.valueOf(ym.atEndOfMonth());
                break;
            case "quarter":
                int quarter = parseInt(req.getParameter("quarter"), 1);
                int y = parseInt(req.getParameter("year"), LocalDate.now().getYear());
                int startMonth = (quarter - 1) * 3 + 1;
                int endMonth = quarter * 3;
                fromDate = Date.valueOf(YearMonth.of(y, startMonth).atDay(1));
                toDate = Date.valueOf(YearMonth.of(y, endMonth).atEndOfMonth());
                break;
            case "year":
                int yr = parseInt(req.getParameter("year"), LocalDate.now().getYear());
                fromDate = Date.valueOf(LocalDate.of(yr, 1, 1));
                toDate = Date.valueOf(LocalDate.of(yr, 12, 31));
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

        // Lấy dữ liệu báo cáo từ DAO với 3 tham số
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

        exportToExcel(resp, teamReport, summary, reportType, fromDate, toDate);
    }

    private void exportToExcel(HttpServletResponse resp, List<Map<String, Object>> teamReport, Map<String, Object> summary,
                               String reportType, Date fromDate, Date toDate) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Bao cao nhom");

        // Tiêu đề
        Row titleRow = sheet.createRow(0);
        Cell titleCell = titleRow.createCell(0);
        String title = getReportTitle(reportType, fromDate, toDate);
        titleCell.setCellValue(title);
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
        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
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

    private String getReportTitle(String reportType, Date fromDate, Date toDate) {
        DateTimeFormatter df = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        switch (reportType) {
            case "month":
                return "BÁO CÁO NHÓM - THÁNG " + fromDate.toLocalDate().getMonthValue() + "/" + fromDate.toLocalDate().getYear();
            case "quarter":
                int quarter = (fromDate.toLocalDate().getMonthValue() - 1) / 3 + 1;
                return "BÁO CÁO NHÓM - QUÝ " + quarter + "/" + fromDate.toLocalDate().getYear();
            case "year":
                return "BÁO CÁO NHÓM - NĂM " + fromDate.toLocalDate().getYear();
            default:
                return "BÁO CÁO NHÓM - TỪ " + fromDate.toLocalDate().format(df) + " ĐẾN " + toDate.toLocalDate().format(df);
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