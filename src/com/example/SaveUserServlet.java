package com.example;

import java.io.IOException;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/saveUser")
public class SaveUserServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final String JDBC_URL =
            "jdbc:sqlserver://localhost:1433;databaseName=User_Management;encrypt=true;trustServerCertificate=true;integratedSecurity=true";

    // Limits match the column sizes of the Users table.
    static final int MAX_NAME = 100;
    static final int MAX_SEX = 30;
    static final int MAX_MARITAL = 30;
    static final int MAX_CITY = 100;
    static final int MAX_TELEPHONE = 30;
    static final int MAX_COMPANY = 200;
    static final int MAX_TITLE = 150;
    static final int MAX_FAITH = 100;

    private static final Pattern NAME = Pattern.compile("\\p{L}[\\p{L} .'\\-]*");
    private static final Pattern PHONE = Pattern.compile("\\+?[0-9][0-9 ()\\-.]*");
    private static final LocalDate MIN_DOB = LocalDate.of(1900, 1, 1);

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        int userId;
        try {
            userId = Integer.parseInt(request.getParameter("userId"));
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid user id");
            return;
        }

        String firstName = clean(request.getParameter("firstName"));
        String lastName = clean(request.getParameter("lastName"));
        String sex = clean(request.getParameter("sex"));
        String maritalStatus = clean(request.getParameter("maritalStatus"));
        String dobText = clean(request.getParameter("dob"));
        String city = clean(request.getParameter("city"));
        String telephone = clean(request.getParameter("telephone"));
        String jobCompany = clean(request.getParameter("jobCompany"));
        String jobTitle = clean(request.getParameter("jobTitle"));
        String faith = clean(request.getParameter("faith"));

        Map<String, String> errors = new LinkedHashMap<String, String>();
        validateName(errors, "firstName", "First Name", firstName);
        validateName(errors, "lastName", "Last Name", lastName);
        validateRequired(errors, "sex", "Sex", sex, MAX_SEX);
        validateRequired(errors, "maritalStatus", "Marital Status", maritalStatus, MAX_MARITAL);
        Date dob = validateDob(errors, dobText);
        validateName(errors, "city", "City of Residence", city, MAX_CITY);
        validateTelephone(errors, telephone);
        validateRequired(errors, "jobCompany", "Job Company", jobCompany, MAX_COMPANY);
        validateRequired(errors, "jobTitle", "Job Title", jobTitle, MAX_TITLE);
        validateRequired(errors, "faith", "Faith", faith, MAX_FAITH);

        if (!errors.isEmpty()) {
            // Order matches EditUser.jsp: UserId, FirstName, LastName, Sex, MaritalStatus, DOB,
            // City, Telephone, JobCompany, JobTitle, Faith
            String[] values = {Integer.toString(userId), firstName, lastName, sex, maritalStatus,
                    dobText, city, telephone, jobCompany, jobTitle, faith};
            request.setAttribute("formValues", values);
            request.setAttribute("errors", errors);
            request.getRequestDispatcher("EditUser.jsp").forward(request, response);
            return;
        }

        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException e) {
            throw new ServletException("SQL Server JDBC driver not found in WEB-INF/lib", e);
        }

        String sql = "UPDATE Users SET FirstName = ?, LastName = ?, Sex = ?, MaritalStatus = ?, DOB = ?, "
                + "CityOfResidence = ?, Telephone = ?, JobCompany = ?, JobTitle = ?, Faith = ? "
                + "WHERE UserId = ?";
        int updated;
        try (Connection connection = DriverManager.getConnection(JDBC_URL);
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, firstName);
            statement.setString(2, lastName);
            statement.setString(3, sex);
            statement.setString(4, maritalStatus);
            statement.setDate(5, dob);
            statement.setString(6, city);
            statement.setString(7, telephone);
            statement.setString(8, jobCompany);
            statement.setString(9, jobTitle);
            statement.setString(10, faith);
            statement.setInt(11, userId);
            updated = statement.executeUpdate();
        } catch (SQLException e) {
            throw new ServletException("Unable to update the user in the database", e);
        }

        if (updated == 0) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "User not found");
            return;
        }
        response.sendRedirect("welcome.jsp");
    }

    static void validateRequired(Map<String, String> errors, String key, String label,
            String value, int maxLength) {
        if (value.isEmpty()) {
            errors.put(key, label + " is required.");
        } else if (value.length() > maxLength) {
            errors.put(key, label + " must be at most " + maxLength + " characters.");
        }
    }

    static void validateName(Map<String, String> errors, String key, String label, String value) {
        validateName(errors, key, label, value, MAX_NAME);
    }

    static void validateName(Map<String, String> errors, String key, String label,
            String value, int maxLength) {
        validateRequired(errors, key, label, value, maxLength);
        if (!errors.containsKey(key) && !NAME.matcher(value).matches()) {
            errors.put(key, label + " may contain only letters, spaces, periods, apostrophes and hyphens.");
        }
    }

    static Date validateDob(Map<String, String> errors, String value) {
        if (value.isEmpty()) {
            errors.put("dob", "DOB is required.");
            return null;
        }
        try {
            LocalDate dob = LocalDate.parse(value);
            if (dob.isAfter(LocalDate.now())) {
                errors.put("dob", "DOB cannot be in the future.");
            } else if (dob.isBefore(MIN_DOB)) {
                errors.put("dob", "DOB cannot be before " + MIN_DOB + ".");
            } else {
                return Date.valueOf(dob);
            }
        } catch (DateTimeParseException e) {
            errors.put("dob", "DOB must be a valid date (yyyy-mm-dd).");
        }
        return null;
    }

    static void validateTelephone(Map<String, String> errors, String value) {
        validateRequired(errors, "telephone", "Telephone", value, MAX_TELEPHONE);
        if (errors.containsKey("telephone")) {
            return;
        }
        int digits = 0;
        for (int i = 0; i < value.length(); i++) {
            if (Character.isDigit(value.charAt(i))) {
                digits++;
            }
        }
        if (!PHONE.matcher(value).matches() || digits < 7 || digits > 15) {
            errors.put("telephone", "Telephone must contain 7 to 15 digits and may include +, spaces, "
                    + "parentheses, periods and hyphens.");
        }
    }

    static String clean(String value) {
        return value == null ? "" : value.trim();
    }
}
