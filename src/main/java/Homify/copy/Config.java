package Homify.copy;

/**
 * Configuration class for Homify application
 * Centralizes all application settings and constants
 */
public class Config {
    
    // Database Configuration
    public static final String DEFAULT_DB_URL = "jdbc:mysql://localhost:3306/home_finder";
    public static final String DEFAULT_DB_USER = "root";
    public static final String DEFAULT_DB_PASS = "";
    public static final String DB_DRIVER = "com.mysql.cj.jdbc.Driver";
    
    // File Upload Configuration
    public static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5MB
    public static final String UPLOAD_DIRECTORY = "uploads";
    public static final String[] ALLOWED_IMAGE_TYPES = {
        "image/jpeg", "image/jpg", "image/png", "image/gif", "image/webp"
    };
    
    // Session Configuration
    public static final int SESSION_TIMEOUT_MINUTES = 30;
    public static final String SESSION_EMAIL_KEY = "email";
    public static final String SESSION_NAME_KEY = "name";
    public static final String SESSION_ROLE_KEY = "role";
    
    // User Roles
    public static final String ROLE_OWNER = "owner";
    public static final String ROLE_CUSTOMER = "customer";
    
    // Booking Configuration
    public static final int MIN_BOOKING_DURATION = 1; // months
    public static final int MAX_BOOKING_DURATION = 24; // months
    public static final long CANCELLATION_WINDOW_HOURS = 24; // hours
    
    // Validation Limits
    public static final int MIN_NAME_LENGTH = 2;
    public static final int MAX_NAME_LENGTH = 50;
    public static final int MIN_PASSWORD_LENGTH = 6;
    public static final int MAX_PASSWORD_LENGTH = 50;
    public static final int MAX_EMAIL_LENGTH = 100;
    public static final int MIN_ROOM_NAME_LENGTH = 3;
    public static final int MAX_ROOM_NAME_LENGTH = 100;
    public static final int MIN_DESCRIPTION_LENGTH = 10;
    public static final int MAX_DESCRIPTION_LENGTH = 1000;
    public static final double MIN_PRICE = 0.01;
    public static final double MAX_PRICE = 10000.0;
    public static final double MIN_DISTANCE = 0.0;
    public static final double MAX_DISTANCE = 100.0;
    
    // Application URLs
    public static final String LOGIN_URL = "login.html";
    public static final String REGISTER_URL = "register.html";
    public static final String OWNER_DASHBOARD_URL = "owner-dashboard";
    public static final String CUSTOMER_DASHBOARD_URL = "customer-dashboard";
    public static final String HOME_URL = "index.html";
    public static final String ERROR_URL = "error.html";
    
    // Security Configuration
    public static final String PASSWORD_HASH_ALGORITHM = "SHA-256";
    
    // Logging Configuration
    public static final String LOGGER_NAME = "Homify";
    
    // Error Messages
    public static final String ERROR_DATABASE_CONNECTION = "Database connection error. Please try again later.";
    public static final String ERROR_INVALID_INPUT = "Invalid input provided. Please check your data.";
    public static final String ERROR_UNAUTHORIZED = "Access denied. Please login with appropriate permissions.";
    public static final String ERROR_ROOM_NOT_FOUND = "Room not found.";
    public static final String ERROR_ROOM_ALREADY_BOOKED = "This room is already booked by another customer.";
    public static final String ERROR_BOOKING_FAILED = "Failed to book room. Please try again.";
    public static final String ERROR_FILE_TOO_LARGE = "File size too large. Maximum size is 5MB.";
    public static final String ERROR_INVALID_FILE_TYPE = "Invalid file type. Only image files are allowed.";
    public static final String ERROR_UPLOAD_FAILED = "Failed to upload file. Please try again.";
    
    // Success Messages
    public static final String SUCCESS_REGISTRATION = "Registration successful!";
    public static final String SUCCESS_LOGIN = "Login successful!";
    public static final String SUCCESS_ROOM_UPLOAD = "Room uploaded successfully!";
    public static final String SUCCESS_ROOM_BOOKING = "Room booked successfully!";
    public static final String SUCCESS_BOOKING_CANCELLATION = "Booking cancelled successfully!";
    
    // Email Validation Pattern
    public static final String EMAIL_PATTERN = "^[A-Za-z0-9+_.-]+@(.+)$";
    
    // Private constructor to prevent instantiation
    private Config() {
        throw new UnsupportedOperationException("Config class cannot be instantiated");
    }
} 