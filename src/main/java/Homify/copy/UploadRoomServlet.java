package Homify.copy;

import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.sql.*;
import java.nio.file.Paths;
import java.util.logging.Logger;
import java.util.logging.Level;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.http.Part;

@MultipartConfig
public class UploadRoomServlet extends HttpServlet {
    private static final Logger logger = Logger.getLogger(UploadRoomServlet.class.getName());
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        String ownerEmail = (session != null) ? (String) session.getAttribute("email") : null;

        if (ownerEmail == null) {
            response.sendRedirect("login.html");
            return;
        }

        String roomName = request.getParameter("roomName");
        String location = request.getParameter("location");
        String[] featuresArr = request.getParameterValues("features");
        String features = (featuresArr != null) ? String.join(",", featuresArr) : "";
        String description = request.getParameter("description");
        String price = request.getParameter("price");
        String distanceUniversity = request.getParameter("distanceUniversity");

        // Server-side validation
        String validationError = validateRoomData(roomName, location, description, price, distanceUniversity);
        if (validationError != null) {
            response.setContentType("text/html;charset=UTF-8");
            try (PrintWriter out = response.getWriter()) {
                out.println("<!DOCTYPE html><html><head><title>Upload Error</title>");
                out.println("<meta charset='UTF-8'><meta name='viewport' content='width=device-width, initial-scale=1.0'>");
                out.println("<style>body{background:#f4f6f8;font-family:'Segoe UI',Tahoma,Geneva,Verdana,sans-serif;margin:0;padding:0;}");
                out.println(".container{max-width:400px;margin:100px auto;padding:2rem;background:#fff;border-radius:16px;box-shadow:0 4px 24px rgba(0,0,0,0.08);}");
                out.println(".error{color:#dc3545;text-align:center;margin-bottom:1rem;font-size:1.1rem;}");
                out.println(".back-btn{background:#007bff;color:#fff;padding:0.7rem 1.5rem;border:none;border-radius:8px;font-size:1rem;cursor:pointer;width:100%;}");
                out.println("</style></head><body>");
                out.println("<div class='container'>");
                out.println("<div class='error'>" + validationError + "</div>");
                out.println("<a href='upload-room.html'><button class='back-btn'>Back to Upload</button></a>");
                out.println("</div></body></html>");
            }
            return;
        }

        // Handle file upload with security validation
        Part imagePart = request.getPart("image");
        String imageFileName = null;
        if (imagePart != null && imagePart.getSize() > 0) {
            // Validate file size (max 5MB)
            if (imagePart.getSize() > 5 * 1024 * 1024) {
                response.setContentType("text/html;charset=UTF-8");
                try (PrintWriter out = response.getWriter()) {
                    out.println("<!DOCTYPE html><html><head><title>Upload Error</title>");
                    out.println("<meta charset='UTF-8'><meta name='viewport' content='width=device-width, initial-scale=1.0'>");
                    out.println("<style>body{background:#f4f6f8;font-family:'Segoe UI',Tahoma,Geneva,Verdana,sans-serif;margin:0;padding:0;}");
                    out.println(".container{max-width:400px;margin:100px auto;padding:2rem;background:#fff;border-radius:16px;box-shadow:0 4px 24px rgba(0,0,0,0.08);}");
                    out.println(".error{color:#dc3545;text-align:center;margin-bottom:1rem;font-size:1.1rem;}");
                    out.println(".back-btn{background:#007bff;color:#fff;padding:0.7rem 1.5rem;border:none;border-radius:8px;font-size:1rem;cursor:pointer;width:100%;}");
                    out.println("</style></head><body>");
                    out.println("<div class='container'>");
                    out.println("<div class='error'>File size too large. Maximum size is 5MB.</div>");
                    out.println("<a href='upload-room.html'><button class='back-btn'>Back to Upload</button></a>");
                    out.println("</div></body></html>");
                }
                return;
            }
            
            // Validate file type
            String contentType = imagePart.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                response.setContentType("text/html;charset=UTF-8");
                try (PrintWriter out = response.getWriter()) {
                    out.println("<!DOCTYPE html><html><head><title>Upload Error</title>");
                    out.println("<meta charset='UTF-8'><meta name='viewport' content='width=device-width, initial-scale=1.0'>");
                    out.println("<style>body{background:#f4f6f8;font-family:'Segoe UI',Tahoma,Geneva,Verdana,sans-serif;margin:0;padding:0;}");
                    out.println(".container{max-width:400px;margin:100px auto;padding:2rem;background:#fff;border-radius:16px;box-shadow:0 4px 24px rgba(0,0,0,0.08);}");
                    out.println(".error{color:#dc3545;text-align:center;margin-bottom:1rem;font-size:1.1rem;}");
                    out.println(".back-btn{background:#007bff;color:#fff;padding:0.7rem 1.5rem;border:none;border-radius:8px;font-size:1rem;cursor:pointer;width:100%;}");
                    out.println("</style></head><body>");
                    out.println("<div class='container'>");
                    out.println("<div class='error'>Invalid file type. Only image files are allowed.</div>");
                    out.println("<a href='upload-room.html'><button class='back-btn'>Back to Upload</button></a>");
                    out.println("</div></body></html>");
                }
                return;
            }
            
            // Generate unique filename to prevent conflicts and path traversal
            String originalFileName = Paths.get(imagePart.getSubmittedFileName()).getFileName().toString();
            String fileExtension = "";
            if (originalFileName.contains(".")) {
                fileExtension = originalFileName.substring(originalFileName.lastIndexOf(".")).toLowerCase();
                // Validate file extension
                if (!fileExtension.matches("\\.(jpg|jpeg|png|gif|webp|bmp)$")) {
                    response.setContentType("text/html;charset=UTF-8");
                    try (PrintWriter out = response.getWriter()) {
                        out.println("<!DOCTYPE html><html><head><title>Upload Error</title>");
                        out.println("<meta charset='UTF-8'><meta name='viewport' content='width=device-width, initial-scale=1.0'>");
                        out.println("<style>body{background:#f4f6f8;font-family:'Segoe UI',Tahoma,Geneva,Verdana,sans-serif;margin:0;padding:0;}");
                        out.println(".container{max-width:400px;margin:100px auto;padding:2rem;background:#fff;border-radius:16px;box-shadow:0 4px 24px rgba(0,0,0,0.08);}");
                        out.println(".error{color:#dc3545;text-align:center;margin-bottom:1rem;font-size:1.1rem;}");
                        out.println(".back-btn{background:#007bff;color:#fff;padding:0.7rem 1.5rem;border:none;border-radius:8px;font-size:1rem;cursor:pointer;width:100%;}");
                        out.println("</style></head><body>");
                        out.println("<div class='container'>");
                        out.println("<div class='error'>Invalid file extension. Only image files are allowed.</div>");
                        out.println("<a href='upload-room.html'><button class='back-btn'>Back to Upload</button></a>");
                        out.println("</div></body></html>");
                    }
                    return;
                }
            }
            // Generate secure filename with timestamp and hash
            imageFileName = System.currentTimeMillis() + "_" + Math.abs(ownerEmail.hashCode()) + fileExtension;
            
            // Ensure uploads directory exists
            String uploadPath = getServletContext().getRealPath("/uploads");
            File uploadDir = new File(uploadPath);
            if (!uploadDir.exists()) {
                if (!uploadDir.mkdirs()) {
                    logger.log(Level.SEVERE, "Failed to create uploads directory: " + uploadPath);
                    response.setContentType("text/html;charset=UTF-8");
                    try (PrintWriter out = response.getWriter()) {
                        out.println("<div style='color:red;text-align:center;margin-top:2rem;'>Failed to create upload directory. Please contact support.</div>");
                    }
                    return;
                }
            }
            
            // Save the file
            try {
                imagePart.write(uploadPath + File.separator + imageFileName);
                logger.info("Image uploaded successfully: " + imageFileName);
            } catch (Exception e) {
                logger.log(Level.SEVERE, "Error saving uploaded file", e);
                response.setContentType("text/html;charset=UTF-8");
                try (PrintWriter out = response.getWriter()) {
                    out.println("<div style='color:red;text-align:center;margin-top:2rem;'>Error saving uploaded file. Please try again.</div>");
                }
                return;
            }
        }

        try (Connection con = DBUtil.getConnection();
             PreparedStatement stmt = con.prepareStatement(
                 "INSERT INTO rooms (owner_email, room_name, location, features, description, price, distance_university, image_path) VALUES (?, ?, ?, ?, ?, ?, ?, ?)")
        ) {
            stmt.setString(1, ownerEmail);
            stmt.setString(2, roomName);
            stmt.setString(3, location);
            stmt.setString(4, features);
            stmt.setString(5, description);
            stmt.setBigDecimal(6, new java.math.BigDecimal(price));
            stmt.setBigDecimal(7, new java.math.BigDecimal(distanceUniversity));
            stmt.setString(8, imageFileName);

            int result = stmt.executeUpdate();

            if (result > 0) {
                response.sendRedirect("owner-dashboard");
                return;
            } else {
                response.setContentType("text/html;charset=UTF-8");
                try (PrintWriter out = response.getWriter()) {
                    out.println("<div style='color:red;text-align:center;margin-top:2rem;'>Upload failed. Try again.</div>");
                }
            }
        } catch (ClassNotFoundException e) {
            logger.log(Level.SEVERE, "JDBC Driver not found", e);
            response.setContentType("text/html;charset=UTF-8");
            try (PrintWriter out = response.getWriter()) {
                out.println("<div style='color:red;text-align:center;margin-top:2rem;'>Database driver error. Please contact support.</div>");
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Database error during room upload", e);
            response.setContentType("text/html;charset=UTF-8");
            try (PrintWriter out = response.getWriter()) {
                out.println("<div style='color:red;text-align:center;margin-top:2rem;'>Database error occurred. Please try again later.</div>");
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Unexpected error during room upload", e);
            response.setContentType("text/html;charset=UTF-8");
            try (PrintWriter out = response.getWriter()) {
                out.println("<div style='color:red;text-align:center;margin-top:2rem;'>An unexpected error occurred. Please try again later.</div>");
            }
        }
    }

    private String validateRoomData(String roomName, String location, String description, String price, String distanceUniversity) {
        if (roomName == null || roomName.trim().isEmpty()) {
            return "Room name is required.";
        }
        if (roomName.trim().length() < 3) {
            return "Room name must be at least 3 characters long.";
        }
        if (roomName.trim().length() > 100) {
            return "Room name must be less than 100 characters.";
        }
        
        if (location == null || location.trim().isEmpty()) {
            return "Location is required.";
        }
        if (location.trim().length() < 3) {
            return "Location must be at least 3 characters long.";
        }
        if (location.trim().length() > 200) {
            return "Location must be less than 200 characters.";
        }
        
        if (description == null || description.trim().isEmpty()) {
            return "Description is required.";
        }
        if (description.trim().length() < 10) {
            return "Description must be at least 10 characters long.";
        }
        if (description.trim().length() > 1000) {
            return "Description must be less than 1000 characters.";
        }
        
        if (price == null || price.trim().isEmpty()) {
            return "Price is required.";
        }
        try {
            double priceValue = Double.parseDouble(price);
            if (priceValue <= 0) {
                return "Price must be greater than 0.";
            }
            if (priceValue > 10000) {
                return "Price must be less than $10,000.";
            }
        } catch (NumberFormatException e) {
            return "Please enter a valid price (numbers only).";
        }
        
        if (distanceUniversity == null || distanceUniversity.trim().isEmpty()) {
            return "Distance to university is required.";
        }
        try {
            double distanceValue = Double.parseDouble(distanceUniversity);
            if (distanceValue < 0) {
                return "Distance cannot be negative.";
            }
            if (distanceValue > 100) {
                return "Distance must be less than 100 km.";
            }
        } catch (NumberFormatException e) {
            return "Please enter a valid distance (numbers only).";
        }
        
        return null; // No validation errors
    }
}
