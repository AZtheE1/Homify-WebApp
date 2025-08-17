package Homify.copy;

import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.logging.Logger;
import java.util.logging.Level;

public class LoginServlet extends HttpServlet {
    private static final Logger logger = Logger.getLogger(LoginServlet.class.getName());
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String email = request.getParameter("email");
        String password = request.getParameter("password");
        
        // Input validation
        if (email == null || email.trim().isEmpty() || password == null || password.isEmpty()) {
            response.setContentType("text/html;charset=UTF-8");
            try (PrintWriter out = response.getWriter()) {
                out.println("<!DOCTYPE html><html><head><title>Login Error</title>");
                out.println("<meta charset='UTF-8'><meta name='viewport' content='width=device-width, initial-scale=1.0'>");
                out.println("<style>body{background:#f4f6f8;font-family:'Segoe UI',Tahoma,Geneva,Verdana,sans-serif;margin:0;padding:0;}");
                out.println(".container{max-width:400px;margin:100px auto;padding:2rem;background:#fff;border-radius:16px;box-shadow:0 4px 24px rgba(0,0,0,0.08);}");
                out.println(".error{color:#dc3545;text-align:center;margin-bottom:1rem;font-size:1.1rem;}");
                out.println(".back-btn{background:#007bff;color:#fff;padding:0.7rem 1.5rem;border:none;border-radius:8px;font-size:1rem;cursor:pointer;width:100%;}");
                out.println("</style></head><body>");
                out.println("<div class='container'>");
                out.println("<div class='error'>Email and password are required.</div>");
                out.println("<a href='login.html'><button class='back-btn'>Back to Login</button></a>");
                out.println("</div></body></html>");
            }
            return;
        }
        
        // Validate email format
        if (!Utils.isValidEmail(email)) {
            response.setContentType("text/html;charset=UTF-8");
            try (PrintWriter out = response.getWriter()) {
                out.println("<!DOCTYPE html><html><head><title>Login Error</title>");
                out.println("<meta charset='UTF-8'><meta name='viewport' content='width=device-width, initial-scale=1.0'>");
                out.println("<style>body{background:#f4f6f8;font-family:'Segoe UI',Tahoma,Geneva,Verdana,sans-serif;margin:0;padding:0;}");
                out.println(".container{max-width:400px;margin:100px auto;padding:2rem;background:#fff;border-radius:16px;box-shadow:0 4px 24px rgba(0,0,0,0.08);}");
                out.println(".error{color:#dc3545;text-align:center;margin-bottom:1rem;font-size:1.1rem;}");
                out.println(".back-btn{background:#007bff;color:#fff;padding:0.7rem 1.5rem;border:none;border-radius:8px;font-size:1rem;cursor:pointer;width:100%;}");
                out.println("</style></head><body>");
                out.println("<div class='container'>");
                out.println("<div class='error'>Please enter a valid email address.</div>");
                out.println("<a href='login.html'><button class='back-btn'>Back to Login</button></a>");
                out.println("</div></body></html>");
            }
            return;
        }
        
        String hashedPassword = hashPassword(password);

        response.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            try (Connection con = DBUtil.getConnection();
                 PreparedStatement stmt = con.prepareStatement(
                         "SELECT * FROM users WHERE email=? AND password=?")) {

                stmt.setString(1, email);
                stmt.setString(2, hashedPassword);
                ResultSet rs = stmt.executeQuery();

                if (rs.next()) {
                    // ✅ Store user info in session
                    HttpSession session = request.getSession();
                    session.setAttribute("email", rs.getString("email"));
                    session.setAttribute("name", rs.getString("name"));
                    session.setAttribute("role", rs.getString("role"));

                    String role = rs.getString("role");

                    // ✅ Redirect based on role
                    if ("owner".equalsIgnoreCase(role)) {
                        response.sendRedirect("owner-dashboard");
                        return;
                    } else if ("customer".equalsIgnoreCase(role)) {
                        response.sendRedirect("customer-dashboard");
                        return;
                    } else {
                        // Use consistent error page styling for unknown role
                        out.println("<!DOCTYPE html><html><head><title>Login Error</title>");
                        out.println("<meta charset='UTF-8'><meta name='viewport' content='width=device-width, initial-scale=1.0'>");
                        out.println("<style>body{background:#f4f6f8;font-family:'Segoe UI',Tahoma,Geneva,Verdana,sans-serif;margin:0;padding:0;}");
                        out.println(".container{max-width:400px;margin:100px auto;padding:2rem;background:#fff;border-radius:16px;box-shadow:0 4px 24px rgba(0,0,0,0.08);}");
                        out.println(".error{color:#dc3545;text-align:center;margin-bottom:1rem;font-size:1.1rem;}");
                        out.println(".back-btn{background:#007bff;color:#fff;padding:0.7rem 1.5rem;border:none;border-radius:8px;font-size:1rem;cursor:pointer;width:100%;}");
                        out.println("</style></head><body>");
                        out.println("<div class='container'>");
                        out.println("<div class='error'>Unknown user role! Please contact support.</div>");
                        out.println("<a href='login.html'><button class='back-btn'>Back to Login</button></a>");
                        out.println("</div></body></html>");
                    }

                } else {
                    // Use consistent error page styling
                    out.println("<!DOCTYPE html><html><head><title>Login Error</title>");
                    out.println("<meta charset='UTF-8'><meta name='viewport' content='width=device-width, initial-scale=1.0'>");
                    out.println("<style>body{background:#f4f6f8;font-family:'Segoe UI',Tahoma,Geneva,Verdana,sans-serif;margin:0;padding:0;}");
                    out.println(".container{max-width:400px;margin:100px auto;padding:2rem;background:#fff;border-radius:16px;box-shadow:0 4px 24px rgba(0,0,0,0.08);}");
                    out.println(".error{color:#dc3545;text-align:center;margin-bottom:1rem;font-size:1.1rem;}");
                    out.println(".back-btn{background:#007bff;color:#fff;padding:0.7rem 1.5rem;border:none;border-radius:8px;font-size:1rem;cursor:pointer;width:100%;}");
                    out.println("</style></head><body>");
                    out.println("<div class='container'>");
                    out.println("<div class='error'>Login failed! Invalid email or password.</div>");
                    out.println("<a href='login.html'><button class='back-btn'>Back to Login</button></a>");
                    out.println("</div></body></html>");
                }
            }

        } catch (Exception e) {
            logger.log(Level.SEVERE, "Login error", e);
            response.getWriter().println("<div style='color:red;text-align:center;margin-top:2rem;'>An error occurred during login. Please try again later.</div>");
        }
    }

    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashed = md.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hashed) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
}
