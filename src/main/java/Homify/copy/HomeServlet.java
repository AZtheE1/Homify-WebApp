package Homify.copy;

import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;

public class HomeServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            out.println("<!DOCTYPE html>");
            out.println("<html><head><title>Welcome to Homify</title>");
            out.println("<meta charset='UTF-8'><meta name='viewport' content='width=device-width, initial-scale=1.0'>");
            out.println("<style>body{background:linear-gradient(135deg,#e0e7ff 0%,#f4f6f8 100%);font-family:'Segoe UI',Tahoma,Geneva,Verdana,sans-serif;min-height:100vh;margin:0;display:flex;flex-direction:column;align-items:center;justify-content:center;}.home-container{background:#fff;padding:3rem 2.5rem 2rem 2.5rem;border-radius:18px;box-shadow:0 6px 32px rgba(0,0,0,0.10);text-align:center;max-width:400px;}h1{color:#007bff;font-size:2.3rem;margin-bottom:1rem;letter-spacing:1px;}.subtitle{color:#333;font-size:1.15rem;margin-bottom:2.2rem;}.creator{color:#555;font-size:1rem;margin-bottom:2.5rem;}.nav-btns{display:flex;flex-direction:column;gap:1rem;}.nav-btns a{display:block;background:#007bff;color:#fff;text-decoration:none;padding:0.9rem 0;border-radius:8px;font-weight:600;font-size:1.1rem;transition:background 0.2s,box-shadow 0.2s;box-shadow:0 2px 8px rgba(0,123,255,0.08);}.nav-btns a:hover{background:#0056b3;box-shadow:0 4px 16px rgba(0,123,255,0.15);}</style>");
            out.println("</head><body>");
            out.println("<div class='home-container'>");
            out.println("<h1>Welcome to Homify</h1>");
            out.println("<div class='subtitle'>You're one stop home finder partner</div>");
            out.println("<div class='creator'>Creator: Md. Abu Zihad (ID: 2352420270)</div>");
            out.println("<div class='nav-btns'>");
            out.println("<a href='register.html'>Register</a>");
            out.println("<a href='login.html'>Login</a>");
            out.println("</div></div></body></html>");
        }
    }
} 