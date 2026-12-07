package com.example;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import io.github.cdimascio.dotenv.Dotenv;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final String JDBC_URL =
            "jdbc:sqlserver://localhost:1433;databaseName=User_Management;encrypt=true;trustServerCertificate=true;integratedSecurity=true";

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        if (username != null && password != null && authenticate(username, password)) {
            HttpSession session = request.getSession();
            session.setAttribute("user", username);
            response.sendRedirect("welcome.jsp");
        } else {
            request.setAttribute("error", "Invalid username or password");
            request.getRequestDispatcher("login.jsp").forward(request, response);
        }
    }

    private boolean authenticate(String username, String password) throws ServletException {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException e) {
            throw new ServletException("SQL Server JDBC driver not found in WEB-INF/lib", e);
        }

        String sql = "SELECT CONVERT(VARCHAR(64), PasswordHash, 2) AS PasswordHash "
                + "FROM Administrators WHERE Admin_Name = ?";
        try (Connection connection = DriverManager.getConnection(JDBC_URL);
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet results = statement.executeQuery()) {
                if (!results.next()) {
                    return false;
                }
                byte[] storedHash = parseSha2_256Hash(results.getString("PasswordHash"));
                return storedHash != null
                        && MessageDigest.isEqual(storedHash, sha2_256(password));
            }
        } catch (SQLException | NoSuchAlgorithmException e) {
            throw new ServletException("Unable to authenticate against the user database", e);
        }
    }

    private byte[] sha2_256(String password) throws NoSuchAlgorithmException {
        return MessageDigest.getInstance("SHA-256").digest(password.getBytes(StandardCharsets.UTF_16LE));
    }

    private byte[] parseSha2_256Hash(String hash) {
        if (hash == null) {
            return null;
        }
        String value = hash.trim();
        if (value.length() != 64) {
            return null;
        }

        byte[] bytes = new byte[32];
        for (int i = 0; i < bytes.length; i++) {
            int high = Character.digit(value.charAt(i * 2), 16);
            int low = Character.digit(value.charAt(i * 2 + 1), 16);
            if (high < 0 || low < 0) {
                return null;
            }
            bytes[i] = (byte) ((high << 4) + low);
        }
        return bytes;
    }
}