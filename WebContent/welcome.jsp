<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" import="java.sql.*"%>
<%
String user = (String) session.getAttribute("user");
if (user == null) {
    response.sendRedirect("login.jsp");
    return;
}

final String JDBC_URL =
        "jdbc:sqlserver://localhost:1433;databaseName=User_Management;encrypt=true;trustServerCertificate=true;integratedSecurity=true";
String dbError = null;
java.util.List<String[]> users = new java.util.ArrayList<String[]>();
try {
    Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
    String sql = "SELECT UserId, FirstName, LastName, Sex, MaritalStatus, DOB, CityOfResidence, "
            + "Telephone, JobCompany, JobTitle, Faith FROM Users ORDER BY UserId";
    try (Connection connection = DriverManager.getConnection(JDBC_URL);
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet rs = statement.executeQuery()) {
        while (rs.next()) {
            String[] row = new String[11];
            for (int i = 0; i < row.length; i++) {
                row[i] = rs.getString(i + 1);
            }
            users.add(row);
        }
    }
} catch (Exception e) {
    dbError = "Unable to load users from the database.";
    application.log("welcome.jsp: failed to load Users", e);
}
%>
<%!
private static String h(String v) {
    if (v == null) return "";
    return v.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
            .replace("\"", "&quot;").replace("'", "&#39;");
}
%>
<!DOCTYPE html>
<html>
<head><meta charset="UTF-8"><title>Welcome</title></head>
<body>
<h2>Welcome, <%= user %>!</h2>
<p>Login successful.</p>
<a href="logout">Logout</a>
<br><br>
<button type="button" id="addUserButton" onclick="window.location.href='addUser.jsp'">Add User</button>
<br><br>
<table border="1" cellpadding="6" cellspacing="0">
    <thead>
        <tr>
            <th>First Name</th>
            <th>Last Name</th>
            <th>Sex</th>
            <th>Marital Status</th>
            <th>DOB</th>
            <th>City of Residence</th>
            <th>Telephone</th>
            <th>Job Company</th>
            <th>Job Title</th>
            <th>Faith</th>
            <th>Actions</th>
        </tr>
    </thead>
    <tbody>
        <% if (dbError != null) { %>
        <tr><td colspan="11"><%= h(dbError) %></td></tr>
        <% } else if (users.isEmpty()) { %>
        <tr><td colspan="11">No users found.</td></tr>
        <% } else { for (String[] u : users) { %>
        <tr>
            <% for (int i = 1; i <= 10; i++) { %>
            <td><%= h(u[i]) %></td>
            <% } %>
            <td>
                <button type="button" data-user-id="<%= h(u[0]) %>"
                        onclick="window.location.href='editUser.jsp?id=' + encodeURIComponent(this.dataset.userId)">Edit</button>
                <form method="post" action="removeUser" style="display:inline"
                      onsubmit="return confirm('Remove this user? This cannot be undone.');">
                    <input type="hidden" name="userId" value="<%= h(u[0]) %>">
                    <button type="submit">Remove</button>
                </form>
            </td>
        </tr>
        <% } } %>
    </tbody>
</table>
</body>
</html>