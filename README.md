# Homify - Student Room Rental Platform

A modern web application for connecting room owners and students for seamless rental experiences. Built with Java Servlets, HTML/CSS, and MySQL.

## 🏠 Features

### For Room Owners
- **Room Management**: Upload and manage room listings
- **Dashboard**: View all your rooms and booking status
- **Customer Details**: See who booked your rooms and for how long
- **Image Upload**: Add photos to showcase your rooms

### For Students/Customers
- **Room Discovery**: Browse available rooms with advanced search
- **Smart Matching**: LCS algorithm for feature-based room matching
- **Easy Booking**: Simple booking process with multiple payment options
- **Booking Management**: View and cancel bookings (within 24 hours)

### General Features
- **User Authentication**: Secure login/registration system
- **Role-based Access**: Separate interfaces for owners and customers
- **Responsive Design**: Mobile-friendly interface
- **Real-time Updates**: Instant booking status updates

## 🛠️ Technology Stack

- **Backend**: Java Servlets
- **Frontend**: HTML5, CSS3, JavaScript
- **Database**: MySQL
- **Server**: Apache Tomcat
- **Security**: SHA-256 password hashing, session management

## 📋 Prerequisites

- Java JDK 8 or higher
- Apache Tomcat 9.x
- MySQL 8.0 or higher
- Maven (optional, for dependency management)

## 🚀 Installation & Setup

### 1. Database Setup

1. **Create MySQL Database**:
   ```sql
   -- Run the database_schema.sql file
   mysql -u root -p < database_schema.sql
   ```

2. **Configure Database Connection**:
   - Set environment variables (optional):
     ```bash
     export DB_URL=jdbc:mysql://localhost:3306/home_finder
     export DB_USER=your_username
     export DB_PASS=your_password
     ```
   - Or use default settings in `DBUtil.java`:
     - URL: `jdbc:mysql://localhost:3306/home_finder`
     - User: `root`
     - Password: `""` (empty)

### 2. Project Setup

1. **Clone/Download the project**:
   ```bash
   git clone <repository-url>
   cd Homify-webApp
   ```

2. **Configure Tomcat**:
   - Deploy the project to Tomcat webapps directory
   - Or use your IDE's Tomcat integration

3. **Add Dependencies**:
   Ensure these JAR files are in `WEB-INF/lib/`:
   - `mysql-connector-j-9.3.0.jar`
   - `servlet-api.jar`

### 3. Run the Application

1. **Start Tomcat Server**
2. **Access the application**: `http://localhost:8080/Homify-webApp/`

## 👥 Default Users

For testing purposes, the database includes sample users:

- **Owner Account**:
  - Email: `owner@homify.com`
  - Password: `admin`
  - Role: Owner

- **Customer Account**:
  - Email: `customer@homify.com`
  - Password: `admin`
  - Role: Customer

## 📁 Project Structure

```
Homify-webApp/
├── src/
│   ├── main/
│   │   ├── java/Homify/copy/
│   │   │   ├── DBUtil.java              # Database connection utility
│   │   │   ├── LoginServlet.java        # User authentication
│   │   │   ├── RegisterServlet.java     # User registration
│   │   │   ├── UploadRoomServlet.java   # Room upload functionality
│   │   │   ├── ViewRoomsServlet.java    # Display available rooms
│   │   │   ├── SearchRoomsServlet.java  # Advanced room search
│   │   │   ├── BookRoomServlet.java     # Room booking
│   │   │   ├── CancelBookingServlet.java # Booking cancellation
│   │   │   ├── OwnerDashboardServlet.java # Owner dashboard
│   │   │   ├── CustomerDashboardServlet.java # Customer dashboard
│   │   │   ├── LogoutServlet.java       # User logout
│   │   │   └── HomeServlet.java         # Home page
│   │   └── webapp/
│   │       ├── WEB-INF/
│   │       │   ├── web.xml              # Servlet mappings
│   │       │   └── lib/                 # JAR dependencies
│   │       ├── index.html               # Landing page
│   │       ├── login.html               # Login page
│   │       ├── register.html            # Registration page
│   │       ├── upload-room.html         # Room upload form
│   │       ├── search-room.html         # Search interface
│   │       ├── payment.html             # Payment page
│   │       ├── style.css                # Main stylesheet
│   │       └── uploads/                 # Image upload directory
├── database_schema.sql                  # Database schema
└── README.md                           # This file
```

## 🔧 Configuration

### Database Configuration
Edit `DBUtil.java` to modify database connection settings:

```java
// Default settings
String url = "jdbc:mysql://localhost:3306/home_finder";
String user = "root";
String pass = "";
```

### File Upload Settings
- **Maximum file size**: 5MB
- **Allowed file types**: Images only (jpg, png, gif, etc.)
- **Upload directory**: `/uploads/`

### Session Configuration
- **Session timeout**: Default Tomcat settings
- **Session attributes**: email, name, role

## 🐛 Troubleshooting

### Common Issues

1. **Database Connection Error**:
   - Verify MySQL is running
   - Check database credentials in `DBUtil.java`
   - Ensure database `home_finder` exists

2. **Servlet Not Found**:
   - Check `web.xml` for correct servlet mappings
   - Verify JAR files are in `WEB-INF/lib/`
   - Restart Tomcat server

3. **File Upload Issues**:
   - Ensure `uploads/` directory has write permissions
   - Check file size (max 5MB)
   - Verify file type is image

4. **404 Errors**:
   - Check URL patterns in `web.xml`
   - Verify file paths are correct
   - Ensure Tomcat is properly configured

### Logs
- **Application logs**: Check Tomcat logs in `logs/` directory
- **Database logs**: Check MySQL error logs
- **Servlet logs**: Use Java logging framework

## 🔒 Security Features

- **Password Hashing**: SHA-256 encryption
- **SQL Injection Prevention**: Prepared statements with parameterized queries
- **XSS Prevention**: HTML escaping for all user input
- **File Upload Security**: Type, size, and extension validation
- **Session Management**: Secure session handling with timeout
- **Input Validation**: Comprehensive server-side validation
- **Security Headers**: X-Content-Type-Options, X-Frame-Options, X-XSS-Protection
- **Content Security Policy**: CSP headers to prevent XSS and injection attacks
- **Path Traversal Prevention**: Secure file path handling
- **CSRF Protection**: Form validation and session checks

## 🚀 Future Enhancements

- [ ] User profile management
- [ ] Room reviews and ratings
- [ ] Advanced search filters
- [ ] Email notifications
- [ ] Admin dashboard
- [ ] Payment gateway integration
- [ ] Mobile app
- [ ] Real-time chat
- [ ] Room availability calendar

## 👨‍💻 Developer

**Created by**: Md. Abu Zihad
**Email**: [azihad783@gmail.com](mailto:azihad783@gmail.com)
**GitHub**: [AZtheE1](https://github.com/AZtheE1)

## 📄 License

This project is created for educational purposes.

## 🤝 Contributing

Feel free to submit issues and enhancement requests!

---

**Note**: This is a student project created for learning purposes. For production use, additional security measures and testing should be implemented. 