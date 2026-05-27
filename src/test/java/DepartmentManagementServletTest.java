import dao.DepartmentDAO;
import dao.EmployeeDAO;
import model.Department;
import model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import servlet.admin.DepartmentManagementServlet;

import javax.servlet.RequestDispatcher;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class DepartmentManagementServletTest {

    @Mock private HttpServletRequest request;
    @Mock private HttpServletResponse response;
    @Mock private HttpSession session;
    @Mock private RequestDispatcher dispatcher;
    @Mock private DepartmentDAO deptDAO;
    @Mock private EmployeeDAO empDAO;

    @InjectMocks private DepartmentManagementServlet servlet;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        when(request.getSession(false)).thenReturn(session);
        User mockUser = new User();
        mockUser.setUserId(1);
        when(session.getAttribute("loggedUser")).thenReturn(mockUser);
    }

    // 1. Chưa đăng nhập -> redirect về login
    @Test
    void testNotLoggedIn() throws Exception {
        when(request.getSession(false)).thenReturn(null);
        servlet.doGet(request, response);
        verify(response).sendRedirect(contains("/login"));
    }

    // 2. Action "employees" với deptId hợp lệ -> redirect sang /admin/show-employees
    @Test
    void testActionEmployees() throws Exception {
        when(request.getParameter("action")).thenReturn("employees");
        when(request.getParameter("deptId")).thenReturn("5");
        servlet.doGet(request, response);
        verify(response).sendRedirect(contains("/admin/show-employees?deptId=5"));
    }

    // 3. Action "add" -> forward sang department-form.jsp
    @Test
    void testActionAdd() throws Exception {
        when(request.getParameter("action")).thenReturn("add");
        when(empDAO.findByRole("Manager")).thenReturn(new ArrayList<>());
        when(request.getRequestDispatcher("/view/admin/department-form.jsp")).thenReturn(dispatcher);
        servlet.doGet(request, response);
        verify(request).setAttribute(eq("managers"), any());
        verify(dispatcher).forward(request, response);
    }

    // 4. Action "edit" thiếu id -> redirect lỗi
    @Test
    void testActionEditMissingId() throws Exception {
        when(request.getParameter("action")).thenReturn("edit");
        when(request.getParameter("id")).thenReturn("");
        servlet.doGet(request, response);
        verify(response).sendRedirect(contains("error=missing_id"));
    }

    // 5. Action "edit" với id hợp lệ -> forward sang department-form.jsp
    @Test
    void testActionEdit() throws Exception {
        when(request.getParameter("action")).thenReturn("edit");
        when(request.getParameter("id")).thenReturn("10");
        Department mockDept = new Department();
        mockDept.setDeptId(10);
        when(deptDAO.findById(10)).thenReturn(mockDept);
        when(request.getRequestDispatcher("/view/admin/department-form.jsp")).thenReturn(dispatcher);
        servlet.doGet(request, response);
        verify(request).setAttribute(eq("department"), eq(mockDept));
        verify(dispatcher).forward(request, response);
    }

    // 6. Action "delete" thành công -> redirect success
    @Test
    void testActionDeleteSuccess() throws Exception {
        when(request.getParameter("action")).thenReturn("delete");
        when(request.getParameter("id")).thenReturn("10");
        when(deptDAO.delete(10)).thenReturn(true);
        servlet.doGet(request, response);
        verify(response).sendRedirect(contains("success=deleted"));
    }

    // 7. Action "delete" thất bại -> redirect error
    @Test
    void testActionDeleteFail() throws Exception {
        when(request.getParameter("action")).thenReturn("delete");
        when(request.getParameter("id")).thenReturn("10");
        when(deptDAO.delete(10)).thenReturn(false);
        servlet.doGet(request, response);
        verify(response).sendRedirect(contains("error=delete_failed"));
    }

    // 8. Mặc định: hiển thị danh sách phòng ban (có tìm kiếm, phân trang)
    @Test
    void testDefaultListDepartments() throws Exception {
        when(request.getParameter("action")).thenReturn(null);
        when(request.getParameter("keyword")).thenReturn(null);
        when(request.getParameter("page")).thenReturn(null);
        List<Department> deptList = new ArrayList<>();
        Department d = new Department();
        d.setDeptId(1);
        deptList.add(d);
        when(deptDAO.searchWithPagination(any(), anyInt(), anyInt())).thenReturn(deptList);
        when(deptDAO.countSearch(any())).thenReturn(1);
        when(empDAO.countByDepartment(anyInt())).thenReturn(0);
        when(request.getRequestDispatcher("/view/admin/department-list.jsp")).thenReturn(dispatcher);
        servlet.doGet(request, response);
        verify(request).setAttribute(eq("departmentList"), any());
        verify(dispatcher).forward(request, response);
    }
}