package Homify.copy;

import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;
import java.util.logging.Logger;
import java.util.logging.Level;

public class OwnerDashboardServlet extends HttpServlet {
    private static final Logger logger = Logger.getLogger(OwnerDashboardServlet.class.getName());
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        String ownerEmail = (session != null) ? (String) session.getAttribute("email") : null;
        if (ownerEmail == null) {
            response.sendRedirect("login.html");
            return;
        }
        response.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            out.println("<!DOCTYPE html><html><head><title>Owner Dashboard - Homify</title>");
            out.println("<meta charset='UTF-8'><meta name='viewport' content='width=device-width, initial-scale=1.0'>");
            out.println("<link rel='stylesheet' href='style.css'>");
            out.println("<style>");
            out.println(".dashboard-container { max-width: 1200px; margin: 0 auto; padding: 0 1.5rem; }");
            out.println(".dashboard-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 2rem; }");
            out.println(".dashboard-title { font-size: 2rem; color: #007bff; font-weight: 600; }");
            out.println(".rooms-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(300px, 1fr)); gap: 2rem; margin-top: 2rem; }");
            out.println(".room-card { background: #fff; border-radius: 16px; box-shadow: 0 6px 32px rgba(0,0,0,0.10); padding: 1.5rem; transition: transform 0.2s, box-shadow 0.2s; }");
            out.println(".room-card:hover { transform: translateY(-4px); box-shadow: 0 12px 40px rgba(0,0,0,0.15); }");
            out.println(".room-image { width: 100%; height: 200px; object-fit: cover; border-radius: 12px; margin-bottom: 1rem; background: #f8f9fa; }");
            out.println(".room-title { font-size: 1.3rem; font-weight: 600; color: #007bff; margin-bottom: 0.5rem; }");
            out.println(".room-desc { color: #666; font-size: 0.95rem; margin-bottom: 1rem; line-height: 1.4; }");
            out.println(".room-info { font-size: 0.9rem; color: #555; margin-bottom: 0.3rem; }");
            out.println(".room-info b { color: #333; }");
            out.println(".booked-badge { background: #28a745; color: #fff; padding: 0.3rem 0.8rem; border-radius: 20px; font-size: 0.8rem; font-weight: 600; display: inline-block; margin-bottom: 1rem; }");
            out.println(".details-btn { background: #007bff; color: #fff; border: none; padding: 0.6rem 1.2rem; border-radius: 6px; cursor: pointer; font-size: 0.9rem; margin-top: 0.5rem; }");
            out.println(".details-btn:hover { background: #0056b3; }");
            out.println(".customer-details { background: #f8f9fa; padding: 1rem; border-radius: 8px; margin-top: 1rem; border-left: 4px solid #007bff; }");
            out.println(".no-rooms { text-align: center; color: #888; font-size: 1.1rem; padding: 3rem; background: #f8f9fa; border-radius: 12px; }");
            out.println("@media (max-width: 768px) { .dashboard-header { flex-direction: column; gap: 1rem; text-align: center; } .rooms-grid { grid-template-columns: 1fr; } }");
            out.println("</style></head><body>");
            
            // Navbar
            out.println("<div class='navbar'>");
            out.println("<div style='font-weight:700;font-size:1.3rem;letter-spacing:1px;'>Homify</div>");
            out.println("<div class='nav-links'>");
            out.println("<a href='upload-room.html'>Upload Room</a>");
            out.println("<a href='logout'>Logout</a>");
            out.println("<a href='index.html'>Home</a>");
            out.println("</div>");
            out.println("</div>");
            
            out.println("<div class='dashboard-container' style='margin-top: 7rem;'>");
            out.println("<div class='card' style='padding: 2rem;'>");
            out.println("<div class='dashboard-header'>");
            out.println("<div class='dashboard-title'>Owner Dashboard</div>");
            out.println("<a href='upload-room.html' class='btn'>Upload New Room</a>");
            out.println("</div>");
            
            out.println("<div class='rooms-grid'>");
            try (Connection con = DBUtil.getConnection();
                 PreparedStatement stmt = con.prepareStatement("SELECT * FROM rooms WHERE owner_email = ? ORDER BY id DESC")) {
                autoCheckoutExpiredBookings(con);
                stmt.setString(1, ownerEmail);
                ResultSet rs = stmt.executeQuery();
                boolean found = false;
                while (rs.next()) {
                    found = true;
                    String imagePath = rs.getString("image_path");
                    String bookedBy = rs.getString("booked_by");
                    Integer bookingDuration = rs.getObject("booking_duration") != null ? rs.getInt("booking_duration") : null;
                    
                    out.println("<div class='room-card'>");
                    if (imagePath != null && !imagePath.isEmpty()) {
                        out.println("<img src='images/" + imagePath + "' alt='Room Image' class='room-image'>");
                    } else {
                        out.println("<div class='room-image' style='display: flex; align-items: center; justify-content: center; color: #ccc; font-size: 1.2rem;'>No Image</div>");
                    }
                    
                    out.println("<div class='room-title'>" + Utils.escapeHtml(rs.getString("room_name")) + "</div>");
                    out.println("<div class='room-desc'>" + Utils.escapeHtml(rs.getString("description")) + "</div>");
                    out.println("<div class='room-info'><b>Price:</b> $" + rs.getDouble("price") + "/month</div>");
                    out.println("<div class='room-info'><b>Location:</b> " + Utils.escapeHtml(rs.getString("location")) + "</div>");
                    out.println("<div class='room-info'><b>Distance from University:</b> " + rs.getDouble("distance_university") + " km</div>");
                    
                    if (bookedBy != null && !bookedBy.isEmpty()) {
                        String detailsId = "details-" + rs.getInt("id");
                        out.println("<div class='booked-badge'>✓ Booked</div>");
                        out.println("<button onclick=\"toggleDetails('" + detailsId + "')\" class='details-btn'>View Customer Details</button>");
                        out.println("<div id='" + detailsId + "' class='customer-details' style='display:none;'>");
                        out.println("<div class='room-info'><b>Customer Email:</b> " + bookedBy + "</div>");
                        if (bookingDuration != null) {
                            out.println("<div class='room-info'><b>Rent Duration:</b> " + bookingDuration + " month(s)</div>");
                        }
                        out.println("</div>");
                    } else {
                        out.println("<div class='booked-badge' style='background: #6c757d;'>Available</div>");
                    }
                    out.println("</div>");
                }
                if (!found) {
                    out.println("<div class='no-rooms'>");
                    out.println("<h3 style='color: #007bff; margin-bottom: 1rem;'>No rooms uploaded yet</h3>");
                    out.println("<p>Start by uploading your first room to attract customers!</p>");
                    out.println("</div>");
                }
            } catch (Exception e) {
                logger.log(Level.SEVERE, "Error loading owner rooms", e);
                out.println("<div style='color:red;text-align:center;margin-top:2rem;'>An error occurred while loading your rooms. Please try again later.</div>");
            }
            out.println("</div>");
            out.println("</div>");
            out.println("</div>");
            
            out.println("<script>");
            out.println("function toggleDetails(id) {");
            out.println("    var e = document.getElementById(id);");
            out.println("    e.style.display = (e.style.display === 'none' || e.style.display === '') ? 'block' : 'none';");
            out.println("}");
            out.println("</script>");
            out.println("</body></html>");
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