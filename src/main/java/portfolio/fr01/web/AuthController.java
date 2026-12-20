package portfolio.fr01.web;
import java.io.IOException;
import java.sql.SQLException;
import java.time.Clock;
import javax.servlet.*;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import portfolio.fr01.business.AuthService;
import portfolio.fr01.data.JdbcUserDao;
import portfolio.fr01.model.*;
import portfolio.fr01.security.*;
@WebServlet(urlPatterns={"/auth", "/dashboard", "/dashboard/sponsor", "/dashboard/maintainer"})
public final class AuthController extends HttpServlet {
    private final AuthService auth = new AuthService(new JdbcUserDao());
    private final RateLimiter attempts = new RateLimiter(Clock.systemUTC(), 10, 120, 4096, 60_000);
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        if (req.getServletPath().startsWith("/dashboard")) {
            try { dashboard(req, resp); } catch (SQLException e) { unavailable(resp); }
            return;
        }
        String action = req.getParameter("action");
        if ("logout".equals(action)) { resp.sendError(405); return; }
        form(req, resp, "register".equals(action) ? "register" : "login");
    }
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        if (!"/auth".equals(req.getServletPath())) { resp.sendError(405); return; }
        HttpSession session = req.getSession(false);
        if (session == null || !Tokens.match((String)session.getAttribute("csrf"), req.getParameter("csrf"))) {
            resp.sendError(403, "Invalid form token"); return;
        }
        String action = req.getParameter("action");
        if ("logout".equals(action)) {
            session.invalidate(); resp.sendRedirect(req.getContextPath()+"/auth"); return;
        }
        if (!"login".equals(action) && !"register".equals(action)) { resp.sendError(400); return; }
        if (!attempts.allow(req.getRemoteAddr())) { resp.setHeader("Retry-After", "60"); resp.sendError(429, "Try again later"); return; }
        try {
            if ("login".equals(action)) {
                var user = auth.login(req.getParameter("email"), req.getParameter("password"));
                if (user.isEmpty()) { req.setAttribute("notice", "Invalid email or password."); form(req,resp,"login"); return; }
                session.invalidate();
                HttpSession fresh = req.getSession(true);
                fresh.setAttribute("userId", user.get().id());
                fresh.setAttribute("csrf", Tokens.create());
                fresh.setMaxInactiveInterval(900);
                resp.sendRedirect(req.getContextPath()+"/dashboard");
            } else {
                try {
                    auth.register(req.getParameter("name"), req.getParameter("email"), req.getParameter("password"),
                        req.getParameter("confirmPassword"), req.getParameter("requestedRole"));
                    req.setAttribute("notice", "If the details were accepted, you can sign in. Requested roles require approval.");
                    form(req,resp,"login");
                } catch (IllegalArgumentException e) { req.setAttribute("notice", e.getMessage()); form(req,resp,"register"); }
            }
        } catch (SQLException e) { unavailable(resp); }
    }
    private void dashboard(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException, SQLException {
        HttpSession session = req.getSession(false);
        if (session == null || !(session.getAttribute("userId") instanceof Long id)) {
            resp.sendRedirect(req.getContextPath()+"/auth"); return;
        }
        var user = auth.currentUser(id);
        if (user.isEmpty()) { session.invalidate(); resp.sendRedirect(req.getContextPath()+"/auth"); return; }
        Role actual = user.get().role();
        if (("/dashboard/sponsor".equals(req.getServletPath()) && actual != Role.SPONSOR) ||
            ("/dashboard/maintainer".equals(req.getServletPath()) && actual != Role.MAINTAINER)) {
            resp.sendError(403); return;
        }
        req.setAttribute("displayName", user.get().name());
        req.setAttribute("activeRole", actual.name());
        req.setAttribute("requestedRole", user.get().requestedRole().name());
        req.setAttribute("csrf", session.getAttribute("csrf"));
        req.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(req, resp);
    }
    private void form(HttpServletRequest req, HttpServletResponse resp, String view) throws IOException, ServletException {
        HttpSession session = req.getSession(true);
        if (session.getAttribute("csrf") == null) session.setAttribute("csrf", Tokens.create());
        req.setAttribute("csrf", session.getAttribute("csrf"));
        req.getRequestDispatcher("/WEB-INF/views/"+view+".jsp").forward(req, resp);
    }
    private void unavailable(HttpServletResponse resp) throws IOException {
        getServletContext().log("FR01 database operation failed; check server configuration.");
        resp.sendError(503, "Service temporarily unavailable");
    }
}
