/* 
 * Homify - Student Room Rental Platform
 * Created by: Md. Abu Zihad (AZtheE1)
 * Email: azihad783@gmail.com
 * GitHub: https://github.com/AZtheE1
 */
package Homify;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBUtil {
    public static Connection getConnection() throws SQLException, ClassNotFoundException {
        String url = System.getenv("DB_URL");
        String user = System.getenv("DB_USER");
        String pass = System.getenv("DB_PASS");
        
        // Use default values if environment variables are not set
        if (url == null || url.trim().isEmpty()) {
            url = Config.DEFAULT_DB_URL;
        }
        if (user == null || user.trim().isEmpty()) {
            user = Config.DEFAULT_DB_USER;
        }
        if (pass == null) {
            pass = Config.DEFAULT_DB_PASS;
        }
        
        try {
            Class.forName(Config.DB_DRIVER);
            return DriverManager.getConnection(url, user, pass);
        } catch (ClassNotFoundException e) {
            throw new ClassNotFoundException("MySQL JDBC Driver not found. Please ensure mysql-connector-j is in the classpath.", e);
        } catch (SQLException e) {
            throw new SQLException("Failed to connect to database. Please check your database configuration.", e);
        }
    }
} 
