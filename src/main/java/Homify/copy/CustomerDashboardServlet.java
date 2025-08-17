package Homify.copy;

import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;
import java.util.logging.Logger;
import java.util.logging.Level;

public class CustomerDashboardServlet extends HttpServlet {
    private static final Logger logger = Logger.getLogger(CustomerDashboardServlet.class.getName());
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        String email = (session != null) ? (String) session.getAttribute("email") : null;
        String role = (session != null) ? (String) session.getAttribute("role") : null;
        if (email == null || role == null || !"customer".equalsIgnoreCase(role)) {
            response.sendRedirect("login.html");
            return;
        }
        response.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            out.println("<!DOCTYPE html><html><head><title>Customer Dashboard - Homify</title>");
            out.println("<meta charset='UTF-8'><meta name='viewport' content='width=device-width, initial-scale=1.0'>");
            out.println("<link rel='stylesheet' href='style.css'>");
            out.println("<style>");
            out.println(".dashboard-container { max-width: 1200px; margin: 0 auto; padding: 0 1.5rem; }");
            out.println(".dashboard-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 2rem; }");
            out.println(".dashboard-title { font-size: 2rem; color: #007bff; font-weight: 600; }");
            out.println(".section-title { font-size: 1.5rem; color: #007bff; margin: 2rem 0 1rem 0; padding-bottom: 0.5rem; border-bottom: 2px solid #e9ecef; }");
            out.println(".rooms-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(300px, 1fr)); gap: 2rem; margin-top: 1rem; }");
            out.println(".room-card { background: #fff; border-radius: 16px; box-shadow: 0 6px 32px rgba(0,0,0,0.10); padding: 1.5rem; transition: transform 0.2s, box-shadow 0.2s; }");
            out.println(".room-card:hover { transform: translateY(-4px); box-shadow: 0 12px 40px rgba(0,0,0,0.15); }");
            out.println(".room-image { width: 100%; height: 200px; object-fit: cover; border-radius: 12px; margin-bottom: 1rem; background: #f8f9fa; }");
            out.println(".room-title { font-size: 1.3rem; font-weight: 600; color: #007bff; margin-bottom: 0.5rem; }");
            out.println(".room-desc { color: #666; font-size: 0.95rem; margin-bottom: 1rem; line-height: 1.4; }");
            out.println(".room-info { font-size: 0.9rem; color: #555; margin-bottom: 0.3rem; }");
            out.println(".room-info b { color: #333; }");
            out.println(".booked-badge { background: #28a745; color: #fff; padding: 0.3rem 0.8rem; border-radius: 20px; font-size: 0.8rem; font-weight: 600; display: inline-block; margin-bottom: 1rem; }");
            out.println(".available-badge { background: #6c757d; color: #fff; padding: 0.3rem 0.8rem; border-radius: 20px; font-size: 0.8rem; font-weight: 600; display: inline-block; margin-bottom: 1rem; }");
            out.println(".booked-by-badge { background: #dc3545; color: #fff; padding: 0.3rem 0.8rem; border-radius: 20px; font-size: 0.8rem; font-weight: 600; display: inline-block; margin-bottom: 1rem; }");
            out.println(".no-rooms { text-align: center; color: #888; font-size: 1.1rem; padding: 3rem; background: #f8f9fa; border-radius: 12px; }");
            out.println(".section { margin-bottom: 3rem; }");
            out.println("@media (max-width: 768px) { .dashboard-header { flex-direction: column; gap: 1rem; text-align: center; } .rooms-grid { grid-template-columns: 1fr; } }");
            out.println("</style></head><body>");
            
            // Navbar
            out.println("<div class='navbar'>");
            out.println("<div style='font-weight:700;font-size:1.3rem;letter-spacing:1px;'>Homify</div>");
            out.println("<div class='nav-links'>");
            out.println("<a href='search-room.html'>Search Rooms</a>");
            out.println("<a href='logout'>Logout</a>");
            out.println("<a href='index.html'>Home</a>");
            out.println("</div>");
            out.println("</div>");
            
            out.println("<div class='dashboard-container' style='margin-top: 7rem;'>");
            out.println("<div class='card' style='padding: 2rem;'>");
            out.println("<div class='dashboard-header'>");
            out.println("<div class='dashboard-title'>Customer Dashboard</div>");
            out.println("<a href='search-room.html' class='btn'>Search More Rooms</a>");
            out.println("</div>");
            
            try (Connection con = DBUtil.getConnection()) {
                autoCheckoutExpiredBookings(con);
                PreparedStatement stmt = con.prepareStatement("SELECT * FROM rooms ORDER BY id DESC");
                ResultSet rs = stmt.executeQuery();
                java.util.List<java.util.Map<String, Object>> bookedRooms = new java.util.ArrayList<>();
                java.util.List<java.util.Map<String, Object>> availableRooms = new java.util.ArrayList<>();
                String customerEmail = email;
                while (rs.next()) {
                    java.util.Map<String, Object> room = new java.util.HashMap<>();
                    room.put("id", rs.getInt("id"));
                    room.put("imagePath", rs.getString("image_path"));
                    room.put("roomName", rs.getString("room_name"));
                    room.put("description", rs.getString("description"));
                    room.put("price", rs.getDouble("price"));
                    room.put("location", rs.getString("location"));
                    room.put("duration", rs.getInt("booking_duration"));
                    room.put("distance", rs.getDouble("distance_university"));
                    room.put("features", rs.getString("features"));
                    room.put("bookedBy", rs.getString("booked_by"));
                    room.put("bookingTime", rs.getTimestamp("booking_time"));
                    if (customerEmail.equals(rs.getString("booked_by"))) {
                        bookedRooms.add(room);
                    } else if (rs.getString("booked_by") == null) {
                        availableRooms.add(room);
                    }
                }
                // Section 1: Your Booked Rooms
                out.println("<div class='section'>");
                out.println("<h2 class='section-title'>Your Booked Rooms</h2>");
                out.println("<div class='rooms-grid'>");
                if (bookedRooms.isEmpty()) {
                    out.println("<div class='no-rooms'>");
                    out.println("<h3 style='color: #007bff; margin-bottom: 1rem;'>No rooms booked yet</h3>");
                    out.println("<p>Start exploring and book your perfect room!</p>");
                    out.println("</div>");
                } else {
                    for (java.util.Map<String, Object> room : bookedRooms) {
                        out.println("<div class='room-card'>");
                        String imagePath = (String) room.get("imagePath");
                        if (imagePath != null && !imagePath.isEmpty()) {
                            out.println("<img src='images/" + imagePath + "' alt='Room Image' class='room-image'>");
                        } else {
                            out.println("<div class='room-image' style='display: flex; align-items: center; justify-content: center; color: #ccc; font-size: 1.2rem;'>No Image</div>");
                        }
                        out.println("<div class='room-title'>" + Utils.escapeHtml((String) room.get("roomName")) + "</div>");
                        out.println("<div class='room-desc'>" + Utils.escapeHtml((String) room.get("description")) + "</div>");
                        out.println("<div class='room-info'><b>Price:</b> $" + room.get("price") + "/month</div>");
                        out.println("<div class='room-info'><b>Location:</b> " + Utils.escapeHtml((String) room.get("location")) + "</div>");
                        out.println("<div class='room-info'><b>Duration:</b> " + room.get("duration") + " month(s)</div>");
                        out.println("<div class='room-info'><b>Distance from University:</b> " + room.get("distance") + " km</div>");
                        java.sql.Timestamp bookingTime = (java.sql.Timestamp) room.get("bookingTime");
                        if (bookingTime != null) {
                            out.println("<div class='room-info'><b>Booking Time:</b> " + bookingTime + "</div>");
                            long now = System.currentTimeMillis();
                            long diff = now - bookingTime.getTime();
                            if (diff <= 24L * 60 * 60 * 1000) {
                                out.println("<form method='POST' action='CancelBookingServlet' onsubmit=\"return confirm('Are you sure you want to cancel this booking?');\">");
                                out.println("<input type='hidden' name='roomId' value='" + room.get("id") + "'>");
                                out.println("<button type='submit' class='btn btn-danger' style='width:100%;margin-top:0.5rem;'>Cancel Booking</button>");
                                out.println("</form>");
                            } else {
                                out.println("<div style='color:#dc3545;font-size:0.95rem;margin-top:0.5rem;'>Cancellation period expired</div>");
                            }
                        }
                        out.println("<div class='booked-badge'>✓ You booked this room</div>");
                        out.println("</div>");
                    }
                }
                out.println("</div>");
                out.println("</div>");
                // Section 2: All Available Rooms
                out.println("<div class='section'>");
                out.println("<h2 class='section-title'>All Available Rooms</h2>");
                out.println("<div class='rooms-grid'>");
                if (availableRooms.isEmpty()) {
                    out.println("<div class='no-rooms'>");
                    out.println("<h3 style='color: #007bff; margin-bottom: 1rem;'>No rooms available</h3>");
                    out.println("<p>Check back later for new room listings!</p>");
                    out.println("</div>");
                } else {
                    for (java.util.Map<String, Object> room : availableRooms) {
                        out.println("<div class='room-card'>");
                        String imagePath = (String) room.get("imagePath");
                        if (imagePath != null && !imagePath.isEmpty()) {
                            out.println("<img src='images/" + imagePath + "' alt='Room Image' class='room-image'>");
                        } else {
                            out.println("<div class='room-image' style='display: flex; align-items: center; justify-content: center; color: #ccc; font-size: 1.2rem;'>No Image</div>");
                        }
                        out.println("<div class='room-title'>" + Utils.escapeHtml((String) room.get("roomName")) + "</div>");
                        out.println("<div class='room-desc'>" + Utils.escapeHtml((String) room.get("description")) + "</div>");
                        out.println("<div class='room-info'><b>Price:</b> $" + room.get("price") + "/month</div>");
                        out.println("<div class='room-info'><b>Location:</b> " + Utils.escapeHtml((String) room.get("location")) + "</div>");
                        out.println("<div class='room-info'><b>Distance from University:</b> " + room.get("distance") + " km</div>");
                        out.println("<div class='room-info'><b>Features:</b> " + (room.get("features") != null ? Utils.escapeHtml((String) room.get("features")) : "None") + "</div>");
                        out.println("<div class='available-badge'>Available</div>");
                        out.println("<a href='payment.html?roomId=" + room.get("id") + "' class='btn' style='width: 100%; margin-top: 0.5rem;'>Book Room</a>");
                        out.println("</div>");
                    }
                }
                out.println("</div>");
                out.println("</div>");
            } catch (Exception e) {
                logger.log(Level.SEVERE, "Error loading rooms for customer", e);
                out.println("<div style='color:red;text-align:center;margin-top:2rem;'>An error occurred while loading rooms. Please try again later.</div>");
                out.println("<pre style='color:red;text-align:left;font-size:0.9rem;overflow-x:auto;'>" + e + "\n");
                for (StackTraceElement ste : e.getStackTrace()) {
                    out.println(ste + "\n");
                }
                out.println("</pre>");
            }
            out.println("</div>");
            out.println("</div>");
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