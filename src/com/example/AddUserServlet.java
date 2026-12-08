package com.example;

import static com.example.SaveUserServlet.MAX_COMPANY;
import static com.example.SaveUserServlet.MAX_FAITH;
import static com.example.SaveUserServlet.MAX_MARITAL;
import static com.example.SaveUserServlet.MAX_SEX;
import static com.example.SaveUserServlet.MAX_TITLE;
import static com.example.SaveUserServlet.clean;
import static com.example.SaveUserServlet.validateDob;
import static com.example.SaveUserServlet.validateName;
import static com.example.SaveUserServlet.validateRequired;
import static com.example.SaveUserServlet.validateTelephone;

import java.io.IOException;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/addUser")
public class AddUserServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final String JDBC_URL =
            "jdbc:sqlserver://localhost:1433;databaseName=User_Management;encrypt=true;trustServerCertificate=true;integratedSecurity=true";

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect("login.jsp");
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

        // Same rules as SaveUserServlet: every field is mandatory.
        Map<String, String> errors = new LinkedHashMap<String, String>();
        validateName(errors, "firstName", "First Name", firstName);
        validateName(errors, "lastName", "Last Name", lastName);
        validateRequired(errors, "sex", "Sex", sex, MAX_SEX);
        validateRequired(errors, "maritalStatus", "Marital Status", maritalStatus, MAX_MARITAL);
        Date dob = validateDob(errors, dobText);
        validateName(errors, "city", "City of Residence", city, SaveUserServlet.MAX_CITY);
        validateTelephone(errors, telephone);
        validateRequired(errors, "jobCompany", "Job Company", jobCompany, MAX_COMPANY);
        validateRequired(errors, "jobTitle", "Job Title", jobTitle, MAX_TITLE);
        validateRequired(errors, "faith", "Faith", faith, MAX_FAITH);

        if (!errors.isEmpty()) {
            // Order matches addUser.jsp: FirstName, LastName, Sex, MaritalStatus, DOB, City,
            // Telephone, JobCompany, JobTitle, Faith
            String[] values = {firstName, lastName, sex, maritalStatus, dobText, city, telephone,
                    jobCompany, jobTitle, faith};
            request.setAttribute("formValues", values);
            request.setAttribute("errors", errors);
            request.getRequestDispatcher("addUser.jsp").forward(request, response);
            return;
        }

        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException e) {
            throw new ServletException("SQL Server JDBC driver not found in WEB-INF/lib", e);
        }

        String sql = "INSERT INTO Users (FirstName, LastName, Sex, MaritalStatus, DOB, CityOfResidence, "
                + "Telephone, JobCompany, JobTitle, Faith) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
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
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new ServletException("Unable to add the user to the database", e);
        }

        response.sendRedirect("welcome.jsp");
    }
}
