import dao.EmployeeDAO;
import dao.LeaveRequestDAO;
import dao.LeaveTypeDAO;
import model.Employee;
import model.LeaveRequest;
import model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import servlet.employee.LeaveRequestServlet;

import javax.servlet.RequestDispatcher;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TestLeaveRequestServlet {

    @Mock private LeaveRequestDAO leaveDAO;
    @Mock private EmployeeDAO empDAO;
    @Mock private LeaveTypeDAO leaveTypeDAO;
    @Mock private HttpServletRequest request;
    @Mock private HttpServletResponse response;
    @Mock private HttpSession session;
    @Mock private RequestDispatcher dispatcher;

    @InjectMocks private LeaveRequestServlet servlet;

    private User mockUser;
    private Employee mockEmployee;

    @BeforeEach
    void setUp() {
        mockUser = new User();
        mockUser.setUserId(1);
        mockEmployee = new Employee();
        mockEmployee.setEmpId(100);
    }

    @Test
    void testDoPostCancelSuccess() throws Exception {
        // Mock session
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("loggedUser")).thenReturn(mockUser);
        when(empDAO.findByUserId(1)).thenReturn(mockEmployee);

        // Mock cancel action
        when(request.getParameter("action")).thenReturn("cancel");
        when(request.getParameter("leaveId")).thenReturn("26");

        when(leaveDAO.cancel(26)).thenReturn(true);

        servlet.doPost(request, response);

        verify(response).sendRedirect(contains("/employee/leave?success=cancelled"));
    }

    @Test
    void testDoPostCancelFailure() throws Exception {
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("loggedUser")).thenReturn(mockUser);
        when(empDAO.findByUserId(1)).thenReturn(mockEmployee);

        when(request.getParameter("action")).thenReturn("cancel");
        when(request.getParameter("leaveId")).thenReturn("26");

        when(leaveDAO.cancel(26)).thenReturn(false);

        servlet.doPost(request, response);

        verify(response).sendRedirect(contains("/employee/leave?error=cancel_failed"));
    }

    @Test
    void testDoPostCreateSuccess() throws Exception {
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("loggedUser")).thenReturn(mockUser);
        when(empDAO.findByUserId(1)).thenReturn(mockEmployee);

        when(request.getParameter("action")).thenReturn("create");
        when(request.getParameter("leaveTypeId")).thenReturn("1");
        when(request.getParameter("startDate")).thenReturn("2025-05-01");
        when(request.getParameter("endDate")).thenReturn("2025-05-02");
        when(request.getParameter("days")).thenReturn("1.5");
        when(request.getParameter("reason")).thenReturn("Test reason");

        when(leaveDAO.insert(any(LeaveRequest.class))).thenReturn(true);

        servlet.doPost(request, response);

        verify(response).sendRedirect(contains("/employee/leave?success=created"));
    }

    @Test
    void testDoGetForwardToJSP() throws Exception {
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("loggedUser")).thenReturn(mockUser);
        when(empDAO.findByUserId(1)).thenReturn(mockEmployee);

        when(request.getParameter("status")).thenReturn(null);
        when(request.getParameter("fromDate")).thenReturn(null);
        when(request.getParameter("toDate")).thenReturn(null);
        when(request.getParameter("page")).thenReturn(null);

        List<LeaveRequest> leaveList = new ArrayList<>();
        when(leaveDAO.findByEmployeeWithFilters(eq(100), any(), any(), any(), anyInt(), anyInt())).thenReturn(leaveList);
        when(leaveDAO.countByEmployeeWithFilters(eq(100), any(), any(), any())).thenReturn(0);
        when(leaveTypeDAO.findAll()).thenReturn(new ArrayList<>());

        when(request.getRequestDispatcher("/view/employee/leave.jsp")).thenReturn(dispatcher);

        servlet.doGet(request, response);

        verify(dispatcher).forward(request, response);
    }
}