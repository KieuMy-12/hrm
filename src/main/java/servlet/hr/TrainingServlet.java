package servlet.hr;

import dao.*;
import model.*;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

@WebServlet("/hr/training")
@MultipartConfig(fileSizeThreshold = 1024 * 1024 * 2,
        maxFileSize = 1024 * 1024 * 10,
        maxRequestSize = 1024 * 1024 * 50)
public class TrainingServlet extends HttpServlet {
    private TrainingCourseDAO courseDAO = new TrainingCourseDAO();
    private TrainingMaterialDAO materialDAO = new TrainingMaterialDAO();
    private TrainingRegistrationDAO regDAO = new TrainingRegistrationDAO();
    private EmployeeDAO empDAO = new EmployeeDAO();
    private static final int PAGE_SIZE = 10;
    private static final String UPLOAD_DIR = "uploads/training";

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

        String action = req.getParameter("action");
        try {
            if ("add".equals(action)) {
                req.getRequestDispatcher("/view/hr/training-form.jsp").forward(req, resp);
                return;
            } else if ("edit".equals(action)) {
                int id = Integer.parseInt(req.getParameter("id"));
                TrainingCourse course = courseDAO.findById(id);
                req.setAttribute("course", course);
                req.getRequestDispatcher("/view/hr/training-form.jsp").forward(req, resp);
                return;
            } else if ("delete".equals(action)) {
                int id = Integer.parseInt(req.getParameter("id"));
                courseDAO.delete(id);
                resp.sendRedirect(req.getContextPath() + "/hr/training?success=deleted");
                return;
            } else if ("materials".equals(action)) {
                int courseId = Integer.parseInt(req.getParameter("id"));
                TrainingCourse course = courseDAO.findById(courseId);
                List<TrainingMaterial> materials = materialDAO.findByCourseId(courseId);
                req.setAttribute("course", course);
                req.setAttribute("materials", materials);
                req.getRequestDispatcher("/view/hr/training-materials.jsp").forward(req, resp);
                return;
            } else if ("registrations".equals(action)) {
                int courseId = Integer.parseInt(req.getParameter("id"));
                TrainingCourse course = courseDAO.findById(courseId);
                List<Map<String, Object>> registrations = regDAO.findRegistrationsByCourse(courseId);
                // Thêm tên nhân viên vào mỗi registration
                for (Map<String, Object> reg : registrations) {
                    int empId = (int) reg.get("emp_id");
                    Employee emp = empDAO.findById(empId);
                    reg.put("employeeName", emp.getFirstName() + " " + emp.getLastName());
                }
                req.setAttribute("course", course);
                req.setAttribute("registrations", registrations);
                req.getRequestDispatcher("/view/hr/training-registrations.jsp").forward(req, resp);
                return;
            } else if ("updateStatus".equals(action)) {
                int regId = Integer.parseInt(req.getParameter("regId"));
                int courseId = Integer.parseInt(req.getParameter("courseId"));
                boolean completed = Boolean.parseBoolean(req.getParameter("completed"));
                java.sql.Date completionDate = completed ? new java.sql.Date(new Date().getTime()) : null;
                regDAO.updateCompletionStatus(regId, completed, completionDate);
                resp.sendRedirect(req.getContextPath() + "/hr/training?action=registrations&id=" + courseId + "&success=status_updated");
                return;
            }

            // Danh sách khóa học (mặc định)
            String keyword = req.getParameter("keyword");
            String status = req.getParameter("status");
            int page = 1;
            try {
                page = Integer.parseInt(req.getParameter("page"));
            } catch (NumberFormatException ignored) {}
            int offset = (page - 1) * PAGE_SIZE;

            List<TrainingCourse> courses = courseDAO.findAllWithFilters(keyword, status, offset, PAGE_SIZE);
            int totalRecords = courseDAO.countWithFilters(keyword, status);
            int totalPages = (int) Math.ceil((double) totalRecords / PAGE_SIZE);

            // Đếm số lượng đăng ký cho mỗi khóa học
            for (TrainingCourse course : courses) {
                int enrolled = regDAO.countRegistrationsByCourse(course.getCourseId());
                course.setEnrolledCount(enrolled);
            }

            req.setAttribute("courses", courses);
            req.setAttribute("currentPage", page);
            req.setAttribute("totalPages", totalPages);
            req.setAttribute("keyword", keyword);
            req.setAttribute("statusFilter", status);
            req.getRequestDispatcher("/view/hr/training-list.jsp").forward(req, resp);
        } catch (Exception e) {
            e.printStackTrace();
            resp.sendRedirect(req.getContextPath() + "/hr/training?error=system");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!checkLogin(req, resp)) return;

        String action = req.getParameter("action");
        try {
            if ("create".equals(action) || "update".equals(action)) {
                int courseId = action.equals("update") ? Integer.parseInt(req.getParameter("courseId")) : 0;
                String courseName = req.getParameter("courseName");
                String description = req.getParameter("description");
                Date startDate = parseDate(req.getParameter("startDate"));
                Date endDate = parseDate(req.getParameter("endDate"));
                Integer maxParticipants = parseIntToInteger(req.getParameter("maxParticipants"));
                String status = req.getParameter("status");

                HttpSession session = req.getSession(false);
                User user = (User) session.getAttribute("loggedUser");
                Employee hr = empDAO.findByUserId(user.getUserId());

                TrainingCourse course = new TrainingCourse();
                course.setCourseName(courseName);
                course.setDescription(description);
                course.setStartDate(startDate);
                course.setEndDate(endDate);
                course.setMaxParticipants(maxParticipants);
                course.setStatus(status);

                if ("create".equals(action)) {
                    course.setCreatedByHr(hr.getEmpId());
                    courseDAO.insert(course);
                } else {
                    course.setCourseId(courseId);
                    courseDAO.update(course);
                }
                resp.sendRedirect(req.getContextPath() + "/hr/training?success=save");
                return;

            } else if ("uploadMaterial".equals(action)) {
                int courseId = Integer.parseInt(req.getParameter("courseId"));
                String materialType = req.getParameter("materialType");
                String materialName = req.getParameter("materialName");
                String externalLink = req.getParameter("externalLink");

                // Xử lý upload nhiều file
                Collection<Part> parts = req.getParts();
                List<Part> fileParts = parts.stream()
                        .filter(p -> "files".equals(p.getName()) && p.getSize() > 0)
                        .collect(Collectors.toList());

                String uploadPath = getServletContext().getRealPath("") + File.separator + UPLOAD_DIR;
                File uploadDir = new File(uploadPath);
                if (!uploadDir.exists()) uploadDir.mkdirs();

                HttpSession session = req.getSession(false);
                User user = (User) session.getAttribute("loggedUser");
                Employee hr = empDAO.findByUserId(user.getUserId());

                // Nếu có upload file
                if (!fileParts.isEmpty()) {
                    for (Part filePart : fileParts) {
                        String fileName = extractFileName(filePart);
                        String safeFileName = getUniqueFileName(fileName);
                        String filePath = UPLOAD_DIR + File.separator + safeFileName;
                        filePart.write(uploadPath + File.separator + safeFileName);

                        TrainingMaterial material = new TrainingMaterial();
                        material.setCourseId(courseId);
                        material.setMaterialType(materialType);
                        String displayName = (materialName != null && !materialName.trim().isEmpty())
                                ? materialName + " (" + fileName + ")"
                                : fileName;
                        material.setMaterialName(displayName);
                        if ("file".equals(materialType)) {
                            material.setFilePath(filePath);
                        } else if ("image".equals(materialType)) {
                            material.setImageUrl(filePath);
                        } else if ("video".equals(materialType)) {
                            material.setVideoUrl(filePath);
                        }
                        material.setUploadedBy(hr.getEmpId());
                        materialDAO.insert(material);
                    }
                } else {
                    // Trường hợp thêm link
                    if ("link".equals(materialType) && externalLink != null && !externalLink.isEmpty()) {
                        TrainingMaterial material = new TrainingMaterial();
                        material.setCourseId(courseId);
                        material.setMaterialType(materialType);
                        material.setMaterialName(materialName);
                        material.setExternalLink(externalLink);
                        material.setUploadedBy(hr.getEmpId());
                        materialDAO.insert(material);
                    } else {
                        // Trường hợp nhập URL thủ công cho ảnh/video
                        String imageUrl = req.getParameter("imageUrl");
                        String videoUrl = req.getParameter("videoUrl");
                        if ("image".equals(materialType) && imageUrl != null && !imageUrl.isEmpty()) {
                            TrainingMaterial material = new TrainingMaterial();
                            material.setCourseId(courseId);
                            material.setMaterialType(materialType);
                            material.setMaterialName(materialName);
                            material.setImageUrl(imageUrl);
                            material.setUploadedBy(hr.getEmpId());
                            materialDAO.insert(material);
                        } else if ("video".equals(materialType) && videoUrl != null && !videoUrl.isEmpty()) {
                            TrainingMaterial material = new TrainingMaterial();
                            material.setCourseId(courseId);
                            material.setMaterialType(materialType);
                            material.setMaterialName(materialName);
                            material.setVideoUrl(videoUrl);
                            material.setUploadedBy(hr.getEmpId());
                            materialDAO.insert(material);
                        }
                    }
                }
                resp.sendRedirect(req.getContextPath() + "/hr/training?action=materials&id=" + courseId + "&success=material_added");
                return;

            } else if ("deleteMaterial".equals(action)) {
                int materialId = Integer.parseInt(req.getParameter("materialId"));
                int courseId = Integer.parseInt(req.getParameter("courseId"));
                materialDAO.delete(materialId);
                resp.sendRedirect(req.getContextPath() + "/hr/training?action=materials&id=" + courseId + "&success=material_deleted");
                return;
            }
        } catch (Exception e) {
            e.printStackTrace();
            resp.sendRedirect(req.getContextPath() + "/hr/training?error=system");
        }
    }

    private String extractFileName(Part part) {
        String contentDisp = part.getHeader("content-disposition");
        for (String cd : contentDisp.split(";")) {
            if (cd.trim().startsWith("filename")) {
                return cd.substring(cd.indexOf("=") + 2, cd.length() - 1);
            }
        }
        return null;
    }

    private String getUniqueFileName(String originalFileName) {
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss_SSS").format(new Date());
        String extension = "";
        int dotIndex = originalFileName.lastIndexOf(".");
        if (dotIndex > 0) {
            extension = originalFileName.substring(dotIndex);
            originalFileName = originalFileName.substring(0, dotIndex);
        }
        return timestamp + "_" + originalFileName.replaceAll("\\s+", "_") + extension;
    }

    private Date parseDate(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) return null;
        try {
            return new SimpleDateFormat("yyyy-MM-dd").parse(dateStr);
        } catch (Exception e) {
            return null;
        }
    }

    private Integer parseIntToInteger(String value) {
        if (value == null || value.trim().isEmpty()) return null;
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}