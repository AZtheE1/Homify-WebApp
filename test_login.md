# Login Functionality Test Guide

## Prerequisites
1. Ensure the database is set up with the schema from `database_schema.sql`
2. Insert test data using `test_data.sql`
3. Deploy the application to Tomcat
4. Access the application at `http://localhost:8080/Homify-webApp/`

## Test Cases

### Test Case 1: Valid Owner Login
- **Email**: `owner@homify.com`
- **Password**: `admin`
- **Expected Result**: Redirected to owner dashboard
- **URL**: `http://localhost:8080/Homify-webApp/login.html`

### Test Case 2: Valid Customer Login
- **Email**: `customer@homify.com`
- **Password**: `admin`
- **Expected Result**: Redirected to customer dashboard

### Test Case 3: Invalid Email Format
- **Email**: `invalid-email`
- **Password**: `admin`
- **Expected Result**: Error message "Please enter a valid email address."

### Test Case 4: Empty Fields
- **Email**: (empty)
- **Password**: (empty)
- **Expected Result**: Error message "Email and password are required."

### Test Case 5: Invalid Credentials
- **Email**: `nonexistent@example.com`
- **Password**: `wrongpassword`
- **Expected Result**: Error message "Login failed! Invalid email or password."

### Test Case 6: Database Connection Error
- **Scenario**: Stop MySQL service
- **Expected Result**: Error message "An error occurred during login. Please try again later."

## Manual Testing Steps

1. **Navigate to Login Page**:
   - Go to `http://localhost:8080/Homify-webApp/login.html`
   - Verify the page loads correctly with form fields

2. **Test Form Validation**:
   - Try submitting empty form
   - Try invalid email format
   - Verify error messages appear

3. **Test Successful Login**:
   - Enter valid credentials
   - Verify redirect to appropriate dashboard
   - Check session attributes are set

4. **Test Error Handling**:
   - Enter invalid credentials
   - Verify error page displays correctly
   - Test "Back to Login" button functionality

## Technical Verification

### Check Servlet Mapping
- Verify `LoginServlet` is mapped to `/LoginServlet` in `web.xml`
- Confirm form action points to correct URL

### Check Database Connection
- Ensure `DBUtil.getConnection()` works
- Verify database credentials are correct

### Check Password Hashing
- Confirm SHA-256 hashing is working
- Test with known password hash

### Check Session Management
- Verify session attributes are set correctly
- Test session timeout functionality

## Common Issues and Solutions

### Issue: "Servlet not found" error
**Solution**: Check web.xml servlet mapping and ensure Tomcat is properly configured

### Issue: Database connection error
**Solution**: Verify MySQL is running and database credentials are correct

### Issue: Login always fails
**Solution**: Check if password hashing matches the stored hash in database

### Issue: Redirect not working
**Solution**: Ensure dashboard servlets are properly mapped in web.xml 