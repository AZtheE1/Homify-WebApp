package Homify.copy;

import java.io.IOException;
import javax.servlet.*;
import javax.servlet.http.*;
import java.util.logging.Logger;
import java.util.logging.Level;

/**
 * Security filter to add security headers and implement additional security measures
 */
public class SecurityFilter implements Filter {
    private static final Logger logger = Logger.getLogger(SecurityFilter.class.getName());
    
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        logger.info("SecurityFilter initialized");
    }
    
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        // Add security headers
        httpResponse.setHeader("X-Content-Type-Options", "nosniff");
        httpResponse.setHeader("X-Frame-Options", "DENY");
        httpResponse.setHeader("X-XSS-Protection", "1; mode=block");
        httpResponse.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");
        httpResponse.setHeader("Content-Security-Policy", "default-src 'self'; script-src 'self' 'unsafe-inline'; style-src 'self' 'unsafe-inline'; img-src 'self' data: https:; font-src 'self';");
        
        // Prevent caching of sensitive pages
        String requestURI = httpRequest.getRequestURI();
        if (requestURI.contains("dashboard") || requestURI.contains("Servlet")) {
            httpResponse.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
            httpResponse.setHeader("Pragma", "no-cache");
            httpResponse.setHeader("Expires", "0");
        }
        
        // Log security events
        String userAgent = httpRequest.getHeader("User-Agent");
        String remoteAddr = httpRequest.getRemoteAddr();
        if (userAgent != null && (userAgent.contains("bot") || userAgent.contains("crawler"))) {
            logger.warning("Bot detected: " + userAgent + " from " + remoteAddr);
        }
        
        try {
            chain.doFilter(request, response);
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error in security filter", e);
            throw e;
        }
    }
    
    @Override
    public void destroy() {
        logger.info("SecurityFilter destroyed");
    }
} 