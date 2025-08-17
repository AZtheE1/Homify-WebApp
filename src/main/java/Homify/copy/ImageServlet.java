package Homify.copy;

import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.WebServlet;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class ImageServlet extends HttpServlet {
    
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        // Get the image filename from the URL path
        String imagePath = request.getPathInfo();
        if (imagePath == null || imagePath.isEmpty()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Image not found");
            return;
        }
        
        // Remove leading slash
        if (imagePath.startsWith("/")) {
            imagePath = imagePath.substring(1);
        }
        
        // Get the real path to the uploads directory
        String uploadsPath = getServletContext().getRealPath("/uploads");
        if (uploadsPath == null) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Uploads directory not found");
            return;
        }
        
        // Construct the full file path
        Path filePath = Paths.get(uploadsPath, imagePath);
        
        // Security check: ensure the file is within the uploads directory
        Path uploadsDir = Paths.get(uploadsPath).toAbsolutePath().normalize();
        Path requestedFile = filePath.toAbsolutePath().normalize();
        
        if (!requestedFile.startsWith(uploadsDir)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied");
            return;
        }
        
        // Check if file exists
        if (!Files.exists(filePath)) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Image not found: " + imagePath);
            return;
        }
        
        // Determine content type based on file extension
        String contentType = getContentType(imagePath);
        if (contentType == null) {
            response.sendError(HttpServletResponse.SC_UNSUPPORTED_MEDIA_TYPE, "Unsupported file type");
            return;
        }
        
        // Set response headers
        response.setContentType(contentType);
        response.setHeader("Cache-Control", "public, max-age=31536000"); // Cache for 1 year
        response.setHeader("Expires", "Thu, 31 Dec 2024 23:59:59 GMT");
        
        // Stream the file to the response
        try (InputStream in = Files.newInputStream(filePath);
             OutputStream out = response.getOutputStream()) {
            
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = in.read(buffer)) != -1) {
                out.write(buffer, 0, bytesRead);
            }
            out.flush();
        } catch (IOException e) {
            // Log the error but don't expose it to the client
            System.err.println("Error serving image: " + e.getMessage());
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error serving image");
        }
    }
    
    private String getContentType(String filename) {
        if (filename == null) return null;
        
        String lowerFilename = filename.toLowerCase();
        if (lowerFilename.endsWith(".jpg") || lowerFilename.endsWith(".jpeg")) {
            return "image/jpeg";
        } else if (lowerFilename.endsWith(".png")) {
            return "image/png";
        } else if (lowerFilename.endsWith(".gif")) {
            return "image/gif";
        } else if (lowerFilename.endsWith(".webp")) {
            return "image/webp";
        } else if (lowerFilename.endsWith(".bmp")) {
            return "image/bmp";
        }
        return null;
    }
} 