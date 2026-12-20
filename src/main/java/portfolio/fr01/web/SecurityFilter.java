package portfolio.fr01.web;
import java.io.IOException;
import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.*;
@WebFilter("/*")
public final class SecurityFilter implements Filter {
    @Override public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        boolean local = "true".equalsIgnoreCase(System.getenv("FR01_ALLOW_LOCAL_HTTP")) &&
            ("127.0.0.1".equals(req.getRemoteAddr()) || "::1".equals(req.getRemoteAddr()) || "0:0:0:0:0:0:0:1".equals(req.getRemoteAddr()));
        resp.setHeader("X-Content-Type-Options", "nosniff");
        resp.setHeader("Referrer-Policy", "no-referrer");
        resp.setHeader("X-Frame-Options", "DENY");
        resp.setHeader("Content-Security-Policy", "default-src 'none'; style-src 'self'; form-action 'self'; frame-ancestors 'none'; base-uri 'none'");
        resp.setHeader("Cache-Control", "no-store");
        if (!req.isSecure() && !local) { resp.sendError(403, "HTTPS required"); return; }
        if (req.isSecure()) resp.setHeader("Strict-Transport-Security", "max-age=31536000");
        req.setCharacterEncoding("UTF-8");
        chain.doFilter(req, resp);
    }
}
