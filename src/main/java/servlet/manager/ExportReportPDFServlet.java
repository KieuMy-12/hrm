package servlet.manager;

import dao.EmployeeDAO;
import dao.ReportDAO;
import model.Employee;
import model.User;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.BaseFont;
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
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@WebServlet("/manager/export-pdf")
public class ExportReportPDFServlet extends HttpServlet {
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

        // Lấy dữ liệu báo cáo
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

        exportToPdf(resp, teamReport, summary, reportType, fromDate, toDate);
    }

    private void exportToPdf(HttpServletResponse resp, List<Map<String, Object>> teamReport, Map<String, Object> summary,
                             String reportType, Date fromDate, Date toDate) throws IOException {
        try {
            Document document = new Document(PageSize.A4.rotate());
            resp.setContentType("application/pdf");
            resp.setHeader("Content-Disposition", "attachment; filename=team_report.pdf");
            PdfWriter.getInstance(document, resp.getOutputStream());
            document.open();

            // Load font hỗ trợ Unicode (tiếng Việt)
            BaseFont baseFont = getBaseFont();
            Font titleFont = new Font(baseFont, 16, Font.BOLD);
            Font boldFont = new Font(baseFont, 12, Font.BOLD);
            Font normalFont = new Font(baseFont, 12, Font.NORMAL);

            // Tiêu đề
            Paragraph title = new Paragraph(getReportTitle(reportType, fromDate, toDate), titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);
            document.add(new Paragraph(" ", normalFont));

            // Thống kê tổng hợp
            document.add(new Paragraph("Tổng số nhân viên: " + summary.get("totalEmployees"), boldFont));
            document.add(new Paragraph("KPI trung bình nhóm: " + summary.get("avgKpiTeam"), boldFont));
            document.add(new Paragraph("Tổng ngày nghỉ (có phép): " + summary.get("totalLeaveDays"), boldFont));
            document.add(new Paragraph("Tổng giờ OT: " + summary.get("totalOtHours"), boldFont));
            document.add(new Paragraph(" ", normalFont));

            // Bảng dữ liệu
            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);
            table.addCell(new PdfPCell(new Phrase("Nhân viên", boldFont)));
            table.addCell(new PdfPCell(new Phrase("KPI TB", boldFont)));
            table.addCell(new PdfPCell(new Phrase("Số ngày nghỉ", boldFont)));
            table.addCell(new PdfPCell(new Phrase("Tổng giờ OT", boldFont)));

            for (Map<String, Object> emp : teamReport) {
                table.addCell(new PdfPCell(new Phrase((String) emp.get("fullName"), normalFont)));
                table.addCell(new PdfPCell(new Phrase(emp.get("avgKpi") != null ? ((BigDecimal) emp.get("avgKpi")).toString() : "0", normalFont)));
                table.addCell(new PdfPCell(new Phrase(String.valueOf(emp.get("totalLeaves")), normalFont)));
                table.addCell(new PdfPCell(new Phrase(String.valueOf(emp.get("totalOtHours")), normalFont)));
            }
            document.add(table);
            document.close();
        } catch (Exception e) {
            e.printStackTrace();
            throw new IOException("Error generating PDF", e);
        }
    }

    /**
     * Load font hỗ trợ tiếng Việt (Unicode)
     * - Ưu tiên font Arial từ hệ thống Windows
     * - Nếu không có, thử Times New Roman
     * - Cuối cùng fallback sang Helvetica (có thể lỗi font)
     */
    private BaseFont getBaseFont() {
        // Thử các đường dẫn phổ biến
        String[] fontPaths = {
                "c:/windows/fonts/arial.ttf",
                "c:/windows/fonts/times.ttf",
                "/usr/share/fonts/truetype/msttcorefonts/Arial.ttf",
                "/Library/Fonts/Arial.ttf"
        };
        for (String path : fontPaths) {
            try {
                return BaseFont.createFont(path, BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
            } catch (Exception ignored) {}
        }

        // Nếu không tìm thấy, dùng font mặc định (có thể lỗi font tiếng Việt)
        try {
            return BaseFont.createFont(BaseFont.HELVETICA, BaseFont.CP1252, BaseFont.EMBEDDED);
        } catch (Exception e) {
            throw new RuntimeException("Không thể load font cho PDF", e);
        }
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