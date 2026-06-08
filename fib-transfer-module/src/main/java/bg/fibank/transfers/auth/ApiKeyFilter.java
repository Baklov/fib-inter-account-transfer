package bg.fibank.transfers.auth;

import bg.fibank.transfers.config.FibProperties;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class ApiKeyFilter implements Filter {
    private final FibProperties properties;

    public ApiKeyFilter(FibProperties properties) {
        this.properties = properties;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        String path = req.getRequestURI();
        if (path.startsWith("/h2-console") || path.startsWith("/actuator")) {
            chain.doFilter(request, response);
            return;
        }
        String expected = properties.security().apiKey();
        if (expected == null || expected.isBlank() || !expected.equals(req.getHeader("X-FIB-AUTH"))) {
            res.setStatus(HttpStatus.UNAUTHORIZED.value());
            res.setContentType("application/json");
            res.getWriter().write("{\"status\":401,\"error\":\"Unauthorized\",\"message\":\"Missing or invalid X-FIB-AUTH header\"}");
            return;
        }
        chain.doFilter(request, response);
    }
}
