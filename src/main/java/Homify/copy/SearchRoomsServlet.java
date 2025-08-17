package Homify.copy;

import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;
import java.util.logging.Logger;
import java.util.logging.Level;

public class SearchRoomsServlet extends HttpServlet {
    private static final Logger logger = Logger.getLogger(SearchRoomsServlet.class.getName());
    private static class Room {
        int id;
        String roomName, ownerEmail, location, features, description, imagePath;
        double price, distanceFromUniversity;
        int matchCount;
        String bookedBy;
    }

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

        String location = request.getParameter("location");
        String features = request.getParameter("features");
        String maxPriceStr = request.getParameter("maxPrice");
        double maxPrice = Double.MAX_VALUE;

        if (maxPriceStr != null && !maxPriceStr.isEmpty()) {
            try {
                maxPrice = Double.parseDouble(maxPriceStr);
            } catch (NumberFormatException e) {
                maxPrice = Double.MAX_VALUE;
            }
        }

        response.setContentType("text/html;charset=UTF-8");

        try (PrintWriter out = response.getWriter()) {
            out.println("<!DOCTYPE html><html><head><title>Search Results - Homify</title>");
            out.println("<meta charset='UTF-8'><meta name='viewport' content='width=device-width, initial-scale=1.0'>");
            out.println("<link rel='stylesheet' href='style.css'>");
            out.println("<style>");
            out.println(".search-container { max-width: 1200px; margin: 0 auto; padding: 0 1.5rem; }");
            out.println(".search-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 2rem; }");
            out.println(".search-title { font-size: 2rem; color: #007bff; font-weight: 600; }");
            out.println(".rooms-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(300px, 1fr)); gap: 2rem; margin-top: 1rem; }");
            out.println(".room-card { background: #fff; border-radius: 16px; box-shadow: 0 6px 32px rgba(0,0,0,0.10); padding: 1.5rem; transition: transform 0.2s, box-shadow 0.2s; }");
            out.println(".room-card:hover { transform: translateY(-4px); box-shadow: 0 12px 40px rgba(0,0,0,0.15); }");
            out.println(".room-title { font-size: 1.3rem; font-weight: 600; color: #007bff; margin-bottom: 0.5rem; }");
            out.println(".room-info { font-size: 0.9rem; color: #555; margin-bottom: 0.3rem; }");
            out.println(".room-info b { color: #333; }");
            out.println(".match-badge { background: #28a745; color: #fff; padding: 0.3rem 0.8rem; border-radius: 20px; font-size: 0.8rem; font-weight: 600; display: inline-block; margin-bottom: 1rem; }");
            out.println(".available-badge { background: #6c757d; color: #fff; padding: 0.3rem 0.8rem; border-radius: 20px; font-size: 0.8rem; font-weight: 600; display: inline-block; margin-bottom: 1rem; }");
            out.println(".booked-badge { background: #dc3545; color: #fff; padding: 0.3rem 0.8rem; border-radius: 20px; font-size: 0.8rem; font-weight: 600; display: inline-block; margin-bottom: 1rem; }");
            out.println(".no-results { text-align: center; color: #888; font-size: 1.1rem; padding: 3rem; background: #f8f9fa; border-radius: 12px; }");
            out.println(".section-divider { text-align: center; color: #888; margin: 2rem 0 1rem 0; font-weight: 600; padding: 1rem; background: #f8f9fa; border-radius: 8px; }");
            out.println("@media (max-width: 768px) { .search-header { flex-direction: column; gap: 1rem; text-align: center; } .rooms-grid { grid-template-columns: 1fr; } }");
            out.println("</style></head><body>");
            
            // Navbar
            out.println("<div class='navbar'>");
            out.println("<div style='font-weight:700;font-size:1.3rem;letter-spacing:1px;'>Homify</div>");
            out.println("<div class='nav-links'>");
            out.println("<a href='customer-dashboard'>Dashboard</a>");
            out.println("<a href='search-room.html'>New Search</a>");
            out.println("<a href='logout'>Logout</a>");
            out.println("<a href='index.html'>Home</a>");
            out.println("</div>");
            out.println("</div>");
            
            out.println("<div class='search-container' style='margin-top: 7rem;'>");
            out.println("<div class='card' style='padding: 2rem;'>");
            out.println("<div class='search-header'>");
            out.println("<div class='search-title'>Search Results</div>");
            out.println("<a href='search-room.html' class='btn'>New Search</a>");
            out.println("</div>");

            try (Connection con = DBUtil.getConnection()) {
                autoCheckoutExpiredBookings(con);
                StringBuilder sql = new StringBuilder("SELECT * FROM rooms WHERE price <= ?");
                if (location != null && !location.isEmpty()) {
                    sql.append(" AND location = ?");
                }
                sql.append(" ORDER BY distance_university ASC");
                PreparedStatement stmt = con.prepareStatement(sql.toString());
                int paramIdx = 1;
                stmt.setDouble(paramIdx++, maxPrice);
                if (location != null && !location.isEmpty()) {
                    stmt.setString(paramIdx++, location);
                }
                ResultSet rs = stmt.executeQuery();

                // Collect rooms and calculate match count
                java.util.List<Room> rooms = new java.util.ArrayList<>();
                java.util.Set<String> selectedFeatures = new java.util.HashSet<>();
                if (features != null && !features.isEmpty()) {
                    for (String f : features.split(",")) {
                        selectedFeatures.add(f.trim().toLowerCase());
                    }
                }
                while (rs.next()) {
                    Room room = new Room();
                    room.id = rs.getInt("id");
                    room.roomName = rs.getString("room_name");
                    room.ownerEmail = rs.getString("owner_email");
                    room.location = rs.getString("location");
                    room.features = rs.getString("features");
                    room.price = rs.getDouble("price");
                    room.description = rs.getString("description");
                    room.distanceFromUniversity = rs.getDouble("distance_university");
                    room.imagePath = rs.getString("image_path");
                    room.bookedBy = rs.getString("booked_by");
                    // Count matching features
                    room.matchCount = 0;
                    if (room.features != null && !room.features.isEmpty() && !selectedFeatures.isEmpty()) {
                        for (String f : room.features.split(",")) {
                            if (selectedFeatures.contains(f.trim().toLowerCase())) {
                                room.matchCount++;
                            }
                        }
                    }
                    rooms.add(room);
                }


                // LCS function
                java.util.function.BiFunction<String, String, Integer> lcs = (a, b) -> {
                    if (a == null || b == null) return 0;
                    String[] arrA = a.toLowerCase().split(",");
                    String[] arrB = b.toLowerCase().split(",");
                    int m = arrA.length, n = arrB.length;
                    int[][] dp = new int[m+1][n+1];
                    for (int i = 1; i <= m; i++) {
                        for (int j = 1; j <= n; j++) {
                            if (arrA[i-1].trim().equals(arrB[j-1].trim())) {
                                dp[i][j] = dp[i-1][j-1] + 1;
                            } else {
                                dp[i][j] = Math.max(dp[i-1][j], dp[i][j-1]);
                            }
                        }
                    }
                    return dp[m][n];
                };

                

                java.util.List<Room> bestMatchRooms = new java.util.ArrayList<>();
                java.util.List<Room> otherRooms = new java.util.ArrayList<>();
                for (Room room : rooms) {
                    if (room.bookedBy == null) {
                        int lcsScore = lcs.apply(features, room.features);
                        room.matchCount = lcsScore;
                        if (lcsScore > 0) {
                            bestMatchRooms.add(room);
                        } else {
                            otherRooms.add(room);
                        }
                    }
                }
                
                
                // Merge sort implementation for Room
                mergeSort(bestMatchRooms, (a, b) -> {
                    if (b.matchCount != a.matchCount) return b.matchCount - a.matchCount;
                    return Double.compare(a.distanceFromUniversity, b.distanceFromUniversity);
                });
                
                
                // Sort other rooms by price asc
                otherRooms.sort((a, b) -> Double.compare(a.price, b.price));

                out.println("<div class='rooms-grid'>");
                boolean found = false;
                for (Room room : bestMatchRooms) {
                    found = true;
                    out.println("<div class='room-card'>");
                    if (room.imagePath != null && !room.imagePath.isEmpty()) {
                        out.println("<img src='images/" + room.imagePath + "' alt='Room Image' style='width: 100%; height: 200px; object-fit: cover; border-radius: 12px; margin-bottom: 1rem; background: #f8f9fa;'>");
                    } else {
                        out.println("<div style='width: 100%; height: 200px; display: flex; align-items: center; justify-content: center; color: #ccc; font-size: 1.2rem; background: #f8f9fa; border-radius: 12px; margin-bottom: 1rem;'>No Image</div>");
                    }
                    out.println("<div class='room-title'>" + room.roomName + "</div>");
                    out.println("<div class='room-info'><b>Location:</b> " + room.location + "</div>");
                    out.println("<div class='room-info'><b>Price:</b> $" + String.format("%.2f", room.price) + "/month</div>");
                    out.println("<div class='room-info'><b>Distance from University:</b> " + String.format("%.1f", room.distanceFromUniversity) + " km</div>");
                    out.println("<div class='room-info'><b>Features:</b> " + (room.features != null ? room.features : "None") + "</div>");
                    out.println("<div class='room-info'><b>Description:</b> " + room.description + "</div>");
                    out.println("<div class='match-badge'>LCS Match: " + room.matchCount + "</div>");
                    if (room.bookedBy == null) {
                        out.println("<div class='available-badge'>Available</div>");
                        out.println("<a href='payment.html?roomId=" + room.id + "' class='btn' style='width: 100%; margin-top: 0.5rem;'>Book Room</a>");
                    } else {
                        out.println("<div class='booked-badge'>Already booked</div>");
                    }
                    out.println("</div>");
                }
                if (!bestMatchRooms.isEmpty() && !otherRooms.isEmpty()) {
                    out.println("<div class='section-divider'>Other available rooms (no feature match)</div>");
                }
                for (Room room : otherRooms) {
                    out.println("<div class='room-card'>");
                    if (room.imagePath != null && !room.imagePath.isEmpty()) {
                        out.println("<img src='images/" + Utils.escapeHtml(room.imagePath) + "' alt='Room Image' style='width: 100%; height: 200px; object-fit: cover; border-radius: 12px; margin-bottom: 1rem; background: #f8f9fa;'>");
                    } else {
                        out.println("<div style='width: 100%; height: 200px; display: flex; align-items: center; justify-content: center; color: #ccc; font-size: 1.2rem; background: #f8f9fa; border-radius: 12px; margin-bottom: 1rem;'>No Image</div>");
                    }
                    out.println("<div class='room-title'>" + Utils.escapeHtml(room.roomName) + "</div>");
                    out.println("<div class='room-info'><b>Location:</b> " + Utils.escapeHtml(room.location) + "</div>");
                    out.println("<div class='room-info'><b>Price:</b> $" + String.format("%.2f", room.price) + "/month</div>");
                    out.println("<div class='room-info'><b>Distance from University:</b> " + String.format("%.1f", room.distanceFromUniversity) + " km</div>");
                    out.println("<div class='room-info'><b>Features:</b> " + (room.features != null ? Utils.escapeHtml(room.features) : "None") + "</div>");
                    out.println("<div class='room-info'><b>Description:</b> " + Utils.escapeHtml(room.description) + "</div>");
                    if (room.bookedBy == null) {
                        out.println("<div class='available-badge'>Available</div>");
                        out.println("<a href='payment.html?roomId=" + room.id + "' class='btn' style='width: 100%; margin-top: 0.5rem;'>Book Room</a>");
                    } else {
                        out.println("<div class='booked-badge'>Already booked</div>");
                    }
                    out.println("</div>");
                }

                if (!found) {
                    out.println("<div class='no-results'>");
                    out.println("<h3 style='color: #007bff; margin-bottom: 1rem;'>No rooms found</h3>");
                    out.println("<p>Try adjusting your search criteria or check back later for new listings.</p>");
                    out.println("</div>");
                }

                out.println("</div>");
                out.println("</div>");
                out.println("</div>");
            }
        } catch (ClassNotFoundException e) {
            logger.log(Level.SEVERE, "JDBC Driver not found", e);
            response.getWriter().println("<div style='color:red;text-align:center;margin-top:2rem;'>Database driver error. Please contact support.</div>");
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Database error during search", e);
            response.getWriter().println("<div style='color:red;text-align:center;margin-top:2rem;'>Database error occurred. Please try again later.</div>");
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Unexpected error during search", e);
            response.getWriter().println("<div style='color:red;text-align:center;margin-top:2rem;'>An unexpected error occurred. Please try again later.</div>");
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

    
    // Merge sort implementation for Room
    private void mergeSort(java.util.List<Room> list, java.util.Comparator<Room> comparator) {
        if (list.size() <= 1) return;
        int mid = list.size() / 2;
        java.util.List<Room> left = new java.util.ArrayList<>(list.subList(0, mid));
        java.util.List<Room> right = new java.util.ArrayList<>(list.subList(mid, list.size()));
        mergeSort(left, comparator);
        mergeSort(right, comparator);
        merge(list, left, right, comparator);
    }
    private void merge(java.util.List<Room> result, java.util.List<Room> left, java.util.List<Room> right, java.util.Comparator<Room> comparator) {
        int i = 0, j = 0, k = 0;
        while (i < left.size() && j < right.size()) {
            if (comparator.compare(left.get(i), right.get(j)) <= 0) {
                result.set(k++, left.get(i++));
            } else {
                result.set(k++, right.get(j++));
            }
        }
        while (i < left.size()) result.set(k++, left.get(i++));
        while (j < right.size()) result.set(k++, right.get(j++));
    }
}
