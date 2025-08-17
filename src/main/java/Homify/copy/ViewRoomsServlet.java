package Homify.copy;

import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;

public class ViewRoomsServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Session validation
        HttpSession session = request.getSession(false);
        String userEmail = (session != null) ? (String) session.getAttribute("email") : null;
        String userRole = (session != null) ? (String) session.getAttribute("role") : null;
        
        if (userEmail == null || userRole == null) {
            response.sendRedirect("login.html");
            return;
        }

        response.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            out.println("<!DOCTYPE html><html><head><title>Available Rooms - Homify</title>");
            out.println("<meta charset='UTF-8'><meta name='viewport' content='width=device-width, initial-scale=1.0'>");
            out.println("<link rel='stylesheet' href='style.css'>");
            out.println("<style>");
            out.println(".view-container { max-width: 1200px; margin: 0 auto; padding: 0 1.5rem; }");
            out.println(".view-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 2rem; }");
            out.println(".view-title { font-size: 2rem; color: #007bff; font-weight: 600; }");
            out.println(".rooms-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(300px, 1fr)); gap: 2rem; margin-top: 1rem; }");
            out.println(".room-card { background: #fff; border-radius: 16px; box-shadow: 0 6px 32px rgba(0,0,0,0.10); padding: 1.5rem; transition: transform 0.2s, box-shadow 0.2s; }");
            out.println(".room-card:hover { transform: translateY(-4px); box-shadow: 0 12px 40px rgba(0,0,0,0.15); }");
            out.println(".room-image { width: 100%; height: 200px; object-fit: cover; border-radius: 12px; margin-bottom: 1rem; background: #f8f9fa; }");
            out.println(".room-title { font-size: 1.3rem; font-weight: 600; color: #007bff; margin-bottom: 0.5rem; }");
            out.println(".room-info { font-size: 0.9rem; color: #555; margin-bottom: 0.3rem; }");
            out.println(".room-info b { color: #333; }");
            out.println(".available-badge { background: #6c757d; color: #fff; padding: 0.3rem 0.8rem; border-radius: 20px; font-size: 0.8rem; font-weight: 600; display: inline-block; margin-bottom: 1rem; }");
            out.println(".booked-badge { background: #dc3545; color: #fff; padding: 0.3rem 0.8rem; border-radius: 20px; font-size: 0.8rem; font-weight: 600; display: inline-block; margin-bottom: 1rem; }");
            out.println(".no-results { text-align: center; color: #888; font-size: 1.1rem; padding: 3rem; background: #f8f9fa; border-radius: 12px; }");
            out.println("@media (max-width: 768px) { .view-header { flex-direction: column; gap: 1rem; text-align: center; } .rooms-grid { grid-template-columns: 1fr; } }");
            out.println("</style></head><body>");
            
            // Navbar
            out.println("<div class='navbar'>");
            out.println("<div style='font-weight:700;font-size:1.3rem;letter-spacing:1px;'>Homify</div>");
            out.println("<div class='nav-links'>");
            out.println("<a href='customer-dashboard'>Dashboard</a>");
            out.println("<a href='search-room.html'>Search Rooms</a>");
            out.println("<a href='logout'>Logout</a>");
            out.println("<a href='index.html'>Home</a>");
            out.println("</div>");
            out.println("</div>");
            
            out.println("<div class='view-container' style='margin-top: 7rem;'>");
            out.println("<div class='card' style='padding: 2rem;'>");
            out.println("<div class='view-header'>");
            out.println("<div class='view-title'>Available Rooms</div>");
            out.println("<a href='search-room.html' class='btn'>Search Rooms</a>");
            out.println("</div>");
            out.println("<div class='rooms-grid'>");

            try (Connection con = DBUtil.getConnection();
                 PreparedStatement stmt = con.prepareStatement("SELECT * FROM rooms ORDER BY id DESC")) {
                autoCheckoutExpiredBookings(con);
                ResultSet rs = stmt.executeQuery();

                boolean found = false;
                while (rs.next()) {
                    found = true;
                    String imagePath = rs.getString("image_path");
                    String bookedBy = rs.getString("booked_by");
                    out.println("<div class='room-card'>");
                    if (imagePath != null && !imagePath.isEmpty()) {
                        out.println("<img src='images/" + imagePath + "' alt='Room Image' class='room-image'>");
                    } else {
                        out.println("<div class='room-image' style='display: flex; align-items: center; justify-content: center; color: #ccc; font-size: 1.2rem;'>No Image</div>");
                    }
                    out.println("<div class='room-title'>" + Utils.escapeHtml(rs.getString("room_name")) + "</div>");
                    out.println("<div class='room-info'><b>Location:</b> " + Utils.escapeHtml(rs.getString("location")) + "</div>");
                    out.println("<div class='room-info'><b>Price:</b> $" + String.format("%.2f", rs.getDouble("price")) + "/month</div>");
                    out.println("<div class='room-info'><b>Distance from University:</b> " + String.format("%.1f", rs.getDouble("distance_university")) + " km</div>");
                    out.println("<div class='room-info'><b>Features:</b> " + (rs.getString("features") != null ? Utils.escapeHtml(rs.getString("features")) : "None") + "</div>");
                    out.println("<div class='room-info'><b>Description:</b> " + Utils.escapeHtml(rs.getString("description")) + "</div>");
                    
                    if (bookedBy == null) {
                        out.println("<div class='available-badge'>Available</div>");
                        out.println("<a href='payment.html?roomId=" + rs.getInt("id") + "' class='btn' style='width: 100%; margin-top: 0.5rem;'>Book Room</a>");
                    } else {
                        out.println("<div class='booked-badge'>Already booked</div>");
                    }
                    out.println("</div>");
                }
                if (!found) {
                    out.println("<div class='no-results'>");
                    out.println("<h3 style='color: #007bff; margin-bottom: 1rem;'>No rooms available</h3>");
                    out.println("<p>Check back later for new room listings!</p>");
                    out.println("</div>");
                }
                out.println("</div>");
                out.println("</div>");
                out.println("</div>");
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.setContentType("text/html;charset=UTF-8");
            try (PrintWriter out = response.getWriter()) {
                out.println("<div style='color:red;text-align:center;margin-top:2rem;'>An error occurred while loading rooms. Please try again later.</div>");
            }
        }
    }

    // Utility method to auto-checkout expired bookings
    private void autoCheckoutExpiredBookings(Connection con) throws SQLException {
        String sql = "UPDATE rooms SET booked_by=NULL, booking_duration=NULL, booking_time=NULL " +
                     "WHERE booked_by IS NOT NULL AND booking_duration IS NOT NULL AND booking_time IS NOT NULL " +
                     "AND TIMESTAMPADD(MONTH, booking_duration, booking_time) <= NOW()";
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.executeUpdate();
        }
    }
}
