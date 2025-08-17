package Homify.copy;

import java.io.PrintWriter;
import java.util.regex.Pattern;

/**
 * Utility class for common operations
 */
public class Utils {
    
    /**
     * Validates email format
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return Pattern.matches(Config.EMAIL_PATTERN, email);
    }
    
    /**
     * Validates password strength
     */
    public static boolean isValidPassword(String password) {
        return password != null && 
               password.length() >= Config.MIN_PASSWORD_LENGTH && 
               password.length() <= Config.MAX_PASSWORD_LENGTH;
    }
    
    /**
     * Validates name format
     */
    public static boolean isValidName(String name) {
        return name != null && 
               name.trim().length() >= Config.MIN_NAME_LENGTH && 
               name.trim().length() <= Config.MAX_NAME_LENGTH;
    }
    
    /**
     * Validates price range
     */
    public static boolean isValidPrice(double price) {
        return price >= Config.MIN_PRICE && price <= Config.MAX_PRICE;
    }
    
    /**
     * Validates distance range
     */
    public static boolean isValidDistance(double distance) {
        return distance >= Config.MIN_DISTANCE && distance <= Config.MAX_DISTANCE;
    }
    
    /**
     * Validates booking duration
     */
    public static boolean isValidBookingDuration(int duration) {
        return duration >= Config.MIN_BOOKING_DURATION && 
               duration <= Config.MAX_BOOKING_DURATION;
    }
    
    /**
     * Escapes HTML special characters to prevent XSS
     */
    public static String escapeHtml(String input) {
        if (input == null) {
            return "";
        }
        return input.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;")
                   .replace("'", "&#x27;");
    }
    
    /**
     * Generates common HTML header
     */
    public static void printHtmlHeader(PrintWriter out, String title) {
        out.println("<!DOCTYPE html><html><head><title>" + escapeHtml(title) + " - Homify</title>");
        out.println("<meta charset='UTF-8'><meta name='viewport' content='width=device-width, initial-scale=1.0'>");
        out.println("<link rel='stylesheet' href='style.css'>");
        out.println("</head><body>");
    }
    
    /**
     * Generates common navbar
     */
    public static void printNavbar(PrintWriter out, String... links) {
        out.println("<div class='navbar'>");
        out.println("<div style='font-weight:700;font-size:1.3rem;letter-spacing:1px;'>Homify</div>");
        out.println("<div class='nav-links'>");
        for (String link : links) {
            out.println("<a href='" + link + "'>" + getLinkText(link) + "</a>");
        }
        out.println("</div>");
        out.println("</div>");
    }
    
    /**
     * Gets display text for navigation links
     */
    private static String getLinkText(String link) {
        switch (link) {
            case "index.html": return "Home";
            case "login.html": return "Login";
            case "register.html": return "Register";
            case "owner-dashboard": return "Dashboard";
            case "customer-dashboard": return "Dashboard";
            case "upload-room.html": return "Upload Room";
            case "search-room.html": return "Search Rooms";
            case "logout": return "Logout";
            default: return link;
        }
    }
    
    /**
     * Generates error page HTML
     */
    public static void printErrorPage(PrintWriter out, String errorCode, String errorMessage) {
        printHtmlHeader(out, "Error");
        out.println("<div class='navbar'>");
        out.println("<div style='font-weight:700;font-size:1.3rem;letter-spacing:1px;'>Homify</div>");
        out.println("<div class='nav-links'>");
        out.println("<a href='index.html'>Home</a>");
        out.println("<a href='login.html'>Login</a>");
        out.println("<a href='register.html'>Register</a>");
        out.println("</div>");
        out.println("</div>");
        
        out.println("<div class='container' style='max-width:600px;margin-top:7rem;'>");
        out.println("<div class='card'>");
        out.println("<div style='text-align:center;padding:3rem 2rem;'>");
        out.println("<div style='font-size:4rem;color:#dc3545;margin-bottom:1rem;'>⚠️</div>");
        out.println("<div style='font-size:2rem;color:#007bff;margin-bottom:1rem;font-weight:600;'>" + escapeHtml(errorCode) + "</div>");
        out.println("<div style='font-size:1.2rem;color:#555;margin-bottom:2rem;line-height:1.5;'>" + escapeHtml(errorMessage) + "</div>");
        out.println("<div style='display:flex;gap:1rem;justify-content:center;flex-wrap:wrap;'>");
        out.println("<a href='index.html' class='btn'>Go Home</a>");
        out.println("<a href='javascript:history.back()' class='btn btn-secondary'>Go Back</a>");
        out.println("</div>");
        out.println("</div>");
        out.println("</div>");
        out.println("</div>");
        out.println("</body></html>");
    }
    
    /**
     * Generates success page HTML
     */
    public static void printSuccessPage(PrintWriter out, String title, String message, String redirectUrl, String buttonText) {
        printHtmlHeader(out, "Success");
        out.println("<div class='navbar'>");
        out.println("<div style='font-weight:700;font-size:1.3rem;letter-spacing:1px;'>Homify</div>");
        out.println("<div class='nav-links'>");
        out.println("<a href='index.html'>Home</a>");
        out.println("</div>");
        out.println("</div>");
        
        out.println("<div class='container' style='max-width:600px;margin-top:7rem;'>");
        out.println("<div class='card'>");
        out.println("<div style='text-align:center;padding:3rem 2rem;'>");
        out.println("<div style='font-size:4rem;color:#28a745;margin-bottom:1rem;'>✅</div>");
        out.println("<div style='font-size:2rem;color:#007bff;margin-bottom:1rem;font-weight:600;'>" + escapeHtml(title) + "</div>");
        out.println("<div style='font-size:1.2rem;color:#555;margin-bottom:2rem;line-height:1.5;'>" + escapeHtml(message) + "</div>");
        out.println("<a href='" + redirectUrl + "' class='btn'>" + escapeHtml(buttonText) + "</a>");
        out.println("</div>");
        out.println("</div>");
        out.println("</div>");
        out.println("</body></html>");
    }
    
    /**
     * Formats price for display
     */
    public static String formatPrice(double price) {
        return String.format("$%.2f", price);
    }
    
    /**
     * Formats distance for display
     */
    public static String formatDistance(double distance) {
        return String.format("%.1f km", distance);
    }
    
    /**
     * Checks if a string is null or empty
     */
    public static boolean isEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }
    
    /**
     * Safely parses integer with default value
     */
    public static int parseInt(String str, int defaultValue) {
        try {
            return Integer.parseInt(str);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
    
    /**
     * Safely parses double with default value
     */
    public static double parseDouble(String str, double defaultValue) {
        try {
            return Double.parseDouble(str);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
} 