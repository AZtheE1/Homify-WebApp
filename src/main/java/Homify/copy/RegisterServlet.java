package Homify.copy;

import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.logging.Logger;
import java.util.logging.Level;

public class RegisterServlet extends HttpServlet {
    private static final Logger logger = Logger.getLogger(RegisterServlet.class.getName());
    
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String role = request.getParameter("role");

        // Server-side validation
        String validationError = validateRegistrationData(name, email, password, role);
        if (validationError != null) {
            response.setContentType("text/html;charset=UTF-8");
            try (PrintWriter out = response.getWriter()) {
                out.println("<!DOCTYPE html><html><head><title>Registration Error</title>");
                out.println("<meta charset='UTF-8'><meta name='viewport' content='width=device-width, initial-scale=1.0'>");
                out.println("<style>body{background:#f4f6f8;font-family:'Segoe UI',Tahoma,Geneva,Verdana,sans-serif;margin:0;padding:0;}");
                out.println(".container{max-width:400px;margin:100px auto;padding:2rem;background:#fff;border-radius:16px;box-shadow:0 4px 24px rgba(0,0,0,0.08);}");
                out.println(".error{color:#dc3545;text-align:center;margin-bottom:1rem;font-size:1.1rem;}");
                out.println(".back-btn{background:#007bff;color:#fff;padding:0.7rem 1.5rem;border:none;border-radius:8px;font-size:1rem;cursor:pointer;width:100%;}");
                out.println("</style></head><body>");
                out.println("<div class='container'>");
                out.println("<div class='error'>" + validationError + "</div>");
                out.println("<a href='register.html'><button class='back-btn'>Back to Registration</button></a>");
                out.println("</div></body></html>");
            }
            return;
        }
        
        try (Connection con = DBUtil.getConnection();
             PreparedStatement checkStmt = con.prepareStatement("SELECT email FROM users WHERE email = ?")) {
            
            // Check if email already exists
            checkStmt.setString(1, email);
            ResultSet rs = checkStmt.executeQuery();
            
            if (rs.next()) {
                response.setContentType("text/html;charset=UTF-8");
                try (PrintWriter out = response.getWriter()) {
                    out.println("<!DOCTYPE html><html><head><title>Registration Error</title>");
                    out.println("<meta charset='UTF-8'><meta name='viewport' content='width=device-width, initial-scale=1.0'>");
                    out.println("<style>body{background:#f4f6f8;font-family:'Segoe UI',Tahoma,Geneva,Verdana,sans-serif;margin:0;padding:0;}");
                    out.println(".container{max-width:400px;margin:100px auto;padding:2rem;background:#fff;border-radius:16px;box-shadow:0 4px 24px rgba(0,0,0,0.08);}");
                    out.println(".error{color:#dc3545;text-align:center;margin-bottom:1rem;font-size:1.1rem;}");
                    out.println(".back-btn{background:#007bff;color:#fff;padding:0.7rem 1.5rem;border:none;border-radius:8px;font-size:1rem;cursor:pointer;width:100%;}");
                    out.println("</style></head><body>");
                    out.println("<div class='container'>");
                    out.println("<div class='error'>Email already registered. Please use a different email or login.</div>");
                    out.println("<a href='register.html'><button class='back-btn'>Back to Registration</button></a>");
                    out.println("</div></body></html>");
                }
                return;
            }
            
            // Hash the password for security
            String hashedPassword = hashPassword(password);
            
            // Insert new user
            try (PreparedStatement stmt = con.prepareStatement(
                "INSERT INTO users (name, email, password, role) VALUES (?, ?, ?, ?)")
            ) {
                stmt.setString(1, name);
                stmt.setString(2, email);
                stmt.setString(3, hashedPassword);
                stmt.setString(4, role);

                int result = stmt.executeUpdate();

                if (result > 0) {
                    logger.info("User registered successfully: " + email);
                    
                    // Create session and redirect based on role
                    HttpSession session = request.getSession();
                    session.setAttribute("email", email);
                    session.setAttribute("name", name);
                    session.setAttribute("role", role);
                    
                    if ("owner".equalsIgnoreCase(role)) {
                        response.sendRedirect("owner-dashboard");
                        return;
                    } else if ("customer".equalsIgnoreCase(role)) {
                        response.sendRedirect("customer-dashboard");
                        return;
                    }
                }
            }
        } catch (ClassNotFoundException e) {
            logger.log(Level.SEVERE, "JDBC Driver not found", e);
            response.setContentType("text/html;charset=UTF-8");
            try (PrintWriter out = response.getWriter()) {
                out.println("<div style='color:red;text-align:center;margin-top:2rem;'>Database driver error. Please contact support.</div>");
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Database error during registration", e);
            response.setContentType("text/html;charset=UTF-8");
            try (PrintWriter out = response.getWriter()) {
                out.println("<div style='color:red;text-align:center;margin-top:2rem;'>Database error occurred. Please try again later.</div>");
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Unexpected error during registration", e);
            response.setContentType("text/html;charset=UTF-8");
            try (PrintWriter out = response.getWriter()) {
                out.println("<div style='color:red;text-align:center;margin-top:2rem;'>An unexpected error occurred. Please try again later.</div>");
            }
        }
    }
    
    private String validateRegistrationData(String name, String email, String password, String role) {
        if (name == null || name.trim().isEmpty()) {
            return "Name is required.";
        }
        if (name.trim().length() < 2) {
            return "Name must be at least 2 characters long.";
        }
        if (name.trim().length() > 50) {
            return "Name must be less than 50 characters.";
        }
        
        if (email == null || email.trim().isEmpty()) {
            return "Email is required.";
        }
        if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            return "Please enter a valid email address.";
        }
        if (email.length() > 100) {
            return "Email must be less than 100 characters.";
        }
        
        if (password == null || password.isEmpty()) {
            return "Password is required.";
        }
        if (password.length() < 6) {
            return "Password must be at least 6 characters long.";
        }
        if (password.length() > 50) {
            return "Password must be less than 50 characters.";
        }
        
        if (role == null || role.trim().isEmpty()) {
            return "Please select a role (Owner or Customer).";
        }
        if (!"owner".equalsIgnoreCase(role) && !"customer".equalsIgnoreCase(role)) {
            return "Invalid role selected. Please choose Owner or Customer.";
        }
        
        return null; // No validation errors
    }
    
    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashedBytes = md.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hashedBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            logger.log(Level.SEVERE, "Error hashing password", e);
            throw new RuntimeException("Password hashing failed", e);
        }
    }
}
