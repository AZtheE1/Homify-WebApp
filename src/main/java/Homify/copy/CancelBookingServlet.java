package Homify.copy;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.sql.*;

public class CancelBookingServlet extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        String customerEmail = (session != null) ? (String) session.getAttribute("email") : null;
        if (customerEmail == null) {
            response.sendRedirect("login.html");
            return;
        }
        String roomId = request.getParameter("roomId");
        
        // Validate roomId parameter
        if (roomId == null || roomId.trim().isEmpty()) {
            Utils.printErrorPage(response.getWriter(), "400", "Room ID is required.");
            return;
        }
        
        int roomIdInt;
        try {
            roomIdInt = Integer.parseInt(roomId);
        } catch (NumberFormatException e) {
            Utils.printErrorPage(response.getWriter(), "400", "Invalid room ID format.");
            return;
        }
        
        try (Connection con = DBUtil.getConnection();
             PreparedStatement selectStmt = con.prepareStatement("SELECT booked_by, booking_time FROM rooms WHERE id=?");
             PreparedStatement updateStmt = con.prepareStatement("UPDATE rooms SET booked_by=NULL, booking_duration=NULL, booking_time=NULL WHERE id=?")) {
            selectStmt.setInt(1, roomIdInt);
            ResultSet rs = selectStmt.executeQuery();
            if (rs.next()) {
                String bookedBy = rs.getString("booked_by");
                Timestamp bookingTime = rs.getTimestamp("booking_time");
                if (!customerEmail.equals(bookedBy)) {
                    response.sendError(HttpServletResponse.SC_FORBIDDEN, "You are not allowed to cancel this booking.");
                    return;
                }
                if (bookingTime == null || System.currentTimeMillis() - bookingTime.getTime() > 24L * 60 * 60 * 1000) {
                    response.sendError(HttpServletResponse.SC_FORBIDDEN, "Cancellation period expired.");
                    return;
                }
                updateStmt.setInt(1, roomIdInt);
                updateStmt.executeUpdate();
                response.sendRedirect("customer-dashboard");
            } else {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Room not found.");
            }
        } catch (Exception e) {
            response.setContentType("text/html;charset=UTF-8");
            response.getWriter().println("<div style='color:red;text-align:center;margin-top:2rem;'>An error occurred while cancelling booking. Please try again later.</div>");
        }
    }
} 