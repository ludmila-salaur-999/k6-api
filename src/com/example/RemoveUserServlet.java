package com.example;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/removeUser")
public class RemoveUserServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final String JDBC_URL =
            "jdbc:sqlserver://localhost:1433;databaseName=User_Management;encrypt=true;trustServerCertificate=true;integratedSecurity=true";

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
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

        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException e) {
            throw new ServletException("SQL Server JDBC driver not found in WEB-INF/lib", e);
        }

        try (Connection connection = DriverManager.getConnection(JDBC_URL);
                PreparedStatement statement = connection.prepareStatement("DELETE FROM Users WHERE UserId = ?")) {
            statement.setInt(1, userId);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new ServletException("Unable to remove the user from the database", e);
        }

        // Redirect (post/redirect/get) so a browser refresh does not resubmit the delete.
        response.sendRedirect("welcome.jsp");
    }
}
