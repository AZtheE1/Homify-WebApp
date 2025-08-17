package Homify.copy;

import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;
import java.util.logging.Logger;
import java.util.logging.Level;

public class BookRoomServlet extends HttpServlet {
    private static final Logger logger = Logger.getLogger(BookRoomServlet.class.getName());
    
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        HttpSession session = request.getSession(false);
        String customerEmail = (session != null) ? (String) session.getAttribute("email") : null;
        String userRole = (session != null) ? (String) session.getAttribute("role") : null;
        
        // Check if user is logged in and is a customer
        if (customerEmail == null || userRole == null || !"customer".equalsIgnoreCase(userRole)) {
            response.setContentType("text/html;charset=UTF-8");
            try (PrintWriter out = response.getWriter()) {
                out.println("<!DOCTYPE html><html><head><title>Access Denied</title>");
                out.println("<meta charset='UTF-8'><meta name='viewport' content='width=device-width, initial-scale=1.0'>");
                out.println("<style>body{background:#f4f6f8;font-family:'Segoe UI',Tahoma,Geneva,Verdana,sans-serif;margin:0;padding:0;}");
                out.println(".container{max-width:400px;margin:100px auto;padding:2rem;background:#fff;border-radius:16px;box-shadow:0 4px 24px rgba(0,0,0,0.08);}");
                out.println(".error{color:#dc3545;text-align:center;margin-bottom:1rem;font-size:1.1rem;}");
                out.println(".back-btn{background:#007bff;color:#fff;padding:0.7rem 1.5rem;border:none;border-radius:8px;font-size:1rem;cursor:pointer;width:100%;}");
                out.println("</style></head><body>");
                out.println("<div class='container'>");
                out.println("<div class='error'>Access denied. Please login as a customer.</div>");
                out.println("<a href='login.html'><button class='back-btn'>Go to Login</button></a>");
                out.println("</div></body></html>");
            }
            return;
        }
        
        String roomId = request.getParameter("roomId");
        String duration = request.getParameter("duration");
        
        // Validate input parameters
        if (roomId == null || roomId.trim().isEmpty() || duration == null || duration.trim().isEmpty()) {
            sendErrorResponse(response, "Invalid room or duration information.");
            return;
        }
        
        try {
            int roomIdInt = Integer.parseInt(roomId);
            int durationInt = Integer.parseInt(duration);
            
            // Validate duration
            if (durationInt < 1 || durationInt > 24) {
                sendErrorResponse(response, "Invalid booking duration. Please select between 1-24 months.");
                return;
            }
            
            try (Connection con = DBUtil.getConnection()) {
                // First check if room exists and is available
                try (PreparedStatement checkStmt = con.prepareStatement(
                    "SELECT id, room_name, booked_by FROM rooms WHERE id = ?")) {
                    checkStmt.setInt(1, roomIdInt);
                    ResultSet rs = checkStmt.executeQuery();
                    
                    if (!rs.next()) {
                        sendErrorResponse(response, "Room not found.");
                        return;
                    }
                    
                    String bookedBy = rs.getString("booked_by");
                    if (bookedBy != null) {
                        sendErrorResponse(response, "This room is already booked by another customer.");
                        return;
                    }
                }
                
                // Book the room
                try (PreparedStatement stmt = con.prepareStatement(
                    "UPDATE rooms SET booked_by=?, booking_duration=?, booking_time=NOW() WHERE id=? AND booked_by IS NULL")) {
                    stmt.setString(1, customerEmail);
                    stmt.setInt(2, durationInt);
                    stmt.setInt(3, roomIdInt);
                    
                    int rowsAffected = stmt.executeUpdate();
                    
                    if (rowsAffected > 0) {
                        logger.info("Room " + roomIdInt + " booked successfully by " + customerEmail);
                        response.setStatus(200);
                    } else {
                        sendErrorResponse(response, "Failed to book room. It may have been booked by another user.");
                    }
                }
            }
            
        } catch (NumberFormatException e) {
            logger.log(Level.WARNING, "Invalid number format in booking request", e);
            sendErrorResponse(response, "Invalid room ID or duration format.");
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Database error during booking", e);
            sendErrorResponse(response, "Database error occurred. Please try again later.");
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Unexpected error during booking", e);
            sendErrorResponse(response, "An unexpected error occurred. Please try again later.");
        }
    }
    
    private void sendErrorResponse(HttpServletResponse response, String message) throws IOException {
        response.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            out.println("<!DOCTYPE html><html><head><title>Booking Error</title>");
            out.println("<meta charset='UTF-8'><meta name='viewport' content='width=device-width, initial-scale=1.0'>");
            out.println("<style>body{background:#f4f6f8;font-family:'Segoe UI',Tahoma,Geneva,Verdana,sans-serif;margin:0;padding:0;}");
            out.println(".container{max-width:400px;margin:100px auto;padding:2rem;background:#fff;border-radius:16px;box-shadow:0 4px 24px rgba(0,0,0,0.08);}");
            out.println(".error{color:#dc3545;text-align:center;margin-bottom:1rem;font-size:1.1rem;}");
            out.println(".back-btn{background:#007bff;color:#fff;padding:0.7rem 1.5rem;border:none;border-radius:8px;font-size:1rem;cursor:pointer;width:100%;}");
            out.println("</style></head><body>");
            out.println("<div class='container'>");
            out.println("<div class='error'>" + message + "</div>");
            out.println("<a href='customer-dashboard'><button class='back-btn'>Back to Dashboard</button></a>");
            out.println("</div></body></html>");
        }
    }
} 