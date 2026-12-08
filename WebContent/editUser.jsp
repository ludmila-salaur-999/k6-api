<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" import="java.sql.*,java.util.Map"%>
<%
String user = (String) session.getAttribute("user");
if (user == null) {
    response.sendRedirect("login.jsp");
    return;
}

final String JDBC_URL =
        "jdbc:sqlserver://localhost:1433;databaseName=User_Management;encrypt=true;trustServerCertificate=true;integratedSecurity=true";

String dbError = null;
// UserId, FirstName, LastName, Sex, MaritalStatus, DOB, City, Telephone, Company, JobTitle, Faith
String[] u = (String[]) request.getAttribute("formValues"); // set by SaveUser when validation fails
@SuppressWarnings("unchecked")
Map<String, String> errors = (Map<String, String>) request.getAttribute("errors");
if (errors == null) {
    errors = new java.util.HashMap<String, String>();
}

if (u == null) {
    int userId = -1;
    try {
        userId = Integer.parseInt(request.getParameter("id"));
    } catch (NumberFormatException e) {
        dbError = "Invalid or missing user id.";
    }

    if (dbError == null) {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            String sql = "SELECT UserId, FirstName, LastName, Sex, MaritalStatus, DOB, CityOfResidence, "
                    + "Telephone, JobCompany, JobTitle, Faith FROM Users WHERE UserId = ?";
            try (Connection connection = DriverManager.getConnection(JDBC_URL);
                    PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, userId);
                try (ResultSet rs = statement.executeQuery()) {
                    if (rs.next()) {
                        u = new String[11];
                        for (int i = 0; i < u.length; i++) {
                            u[i] = rs.getString(i + 1);
                        }
                    } else {
                        dbError = "User not found.";
                    }
                }
            }
        } catch (Exception e) {
            dbError = "Unable to load the user from the database.";
            application.log("EditUser.jsp: failed to load user " + userId, e);
        }
    }
}

String[] sexOptions = {"Male", "Female", "Other"};
String[] maritalOptions = {"Single", "Married", "Divorced", "Widowed"};
String[] faithOptions = {"Christianity", "Islam", "Hinduism", "Buddhism", "Judaism",
        "Sikhism", "Unaffiliated", "Other"};
String today = java.time.LocalDate.now().toString();
%>
<%!
private static String h(String v) {
    if (v == null) return "";
    return v.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
            .replace("\"", "&quot;").replace("'", "&#39;");
}

private static boolean same(String a, String b) {
    return a != null && b != null && a.trim().equalsIgnoreCase(b.trim());
}

private static boolean contains(String[] options, String value) {
    for (String o : options) {
        if (same(o, value)) return true;
    }
    return false;
}

private static String err(Map<String, String> errors, String key) {
    String msg = errors.get(key);
    return msg == null ? "" : "<br><span style=\"color:#c00\">" + h(msg) + "</span>";
}
%>
<!DOCTYPE html>
<html>
<head><meta charset="UTF-8"><title>Edit User</title></head>
<body>
<h2>Edit User</h2>
<p><a href="welcome.jsp">Back to users</a></p>

<% if (dbError != null) { %>
<p><%= h(dbError) %></p>
<% } else { %>
<% if (!errors.isEmpty()) { %>
<p style="color:#c00">Please correct the errors below. All fields are required.</p>
<% } else { %>
<p>All fields are required.</p>
<% } %>
<form method="post" action="saveUser">
    <input type="hidden" name="userId" value="<%= h(u[0]) %>">
    <table cellpadding="6" cellspacing="0">
        <tr>
            <td><label for="firstName">First Name *</label></td>
            <td>
                <input type="text" id="firstName" name="firstName" value="<%= h(u[1]) %>"
                       required maxlength="100" pattern="\p{L}[\p{L} .'\-]*"
                       title="Letters, spaces, periods, apostrophes and hyphens only">
                <%= err(errors, "firstName") %>
            </td>
        </tr>
        <tr>
            <td><label for="lastName">Last Name *</label></td>
            <td>
                <input type="text" id="lastName" name="lastName" value="<%= h(u[2]) %>"
                       required maxlength="100" pattern="\p{L}[\p{L} .'\-]*"
                       title="Letters, spaces, periods, apostrophes and hyphens only">
                <%= err(errors, "lastName") %>
            </td>
        </tr>
        <tr>
            <td>Sex *</td>
            <td>
                <% for (String o : sexOptions) { %>
                <label><input type="radio" name="sex" value="<%= h(o) %>" required <%= same(o, u[3]) ? "checked" : "" %>> <%= h(o) %></label>
                <% } %>
                <% if (u[3] != null && !u[3].trim().isEmpty() && !contains(sexOptions, u[3])) { %>
                <label><input type="radio" name="sex" value="<%= h(u[3]) %>" required checked> <%= h(u[3]) %></label>
                <% } %>
                <%= err(errors, "sex") %>
            </td>
        </tr>
        <tr>
            <td>Marital Status *</td>
            <td>
                <% for (String o : maritalOptions) { %>
                <label><input type="radio" name="maritalStatus" value="<%= h(o) %>" required <%= same(o, u[4]) ? "checked" : "" %>> <%= h(o) %></label>
                <% } %>
                <% if (u[4] != null && !u[4].trim().isEmpty() && !contains(maritalOptions, u[4])) { %>
                <label><input type="radio" name="maritalStatus" value="<%= h(u[4]) %>" required checked> <%= h(u[4]) %></label>
                <% } %>
                <%= err(errors, "maritalStatus") %>
            </td>
        </tr>
        <tr>
            <td><label for="dob">DOB *</label></td>
            <td>
                <input type="date" id="dob" name="dob" value="<%= h(u[5]) %>"
                       required min="1900-01-01" max="<%= today %>">
                <%= err(errors, "dob") %>
            </td>
        </tr>
        <tr>
            <td><label for="city">City of Residence *</label></td>
            <td>
                <input type="text" id="city" name="city" value="<%= h(u[6]) %>"
                       required maxlength="100" pattern="\p{L}[\p{L} .'\-]*"
                       title="Letters, spaces, periods, apostrophes and hyphens only">
                <%= err(errors, "city") %>
            </td>
        </tr>
        <tr>
            <td><label for="telephone">Telephone *</label></td>
            <td>
                <input type="tel" id="telephone" name="telephone" value="<%= h(u[7]) %>"
                       required maxlength="30" pattern="\+?[0-9][0-9 \(\)\-.]{5,28}"
                       title="7 to 15 digits; may include +, spaces, parentheses, periods and hyphens">
                <%= err(errors, "telephone") %>
            </td>
        </tr>
        <tr>
            <td><label for="jobCompany">Job Company *</label></td>
            <td>
                <input type="text" id="jobCompany" name="jobCompany" value="<%= h(u[8]) %>"
                       required maxlength="200">
                <%= err(errors, "jobCompany") %>
            </td>
        </tr>
        <tr>
            <td><label for="jobTitle">Job Title *</label></td>
            <td>
                <input type="text" id="jobTitle" name="jobTitle" value="<%= h(u[9]) %>"
                       required maxlength="150">
                <%= err(errors, "jobTitle") %>
            </td>
        </tr>
        <tr>
            <td><label for="faith">Faith *</label></td>
            <td>
                <select id="faith" name="faith" required>
                    <% for (String o : faithOptions) { %>
                    <option value="<%= h(o) %>" <%= same(o, u[10]) ? "selected" : "" %>><%= h(o) %></option>
                    <% } %>
                    <% if (u[10] != null && !u[10].trim().isEmpty() && !contains(faithOptions, u[10])) { %>
                    <option value="<%= h(u[10]) %>" selected><%= h(u[10]) %></option>
                    <% } %>
                </select>
                <%= err(errors, "faith") %>
            </td>
        </tr>
        <tr>
            <td></td>
            <td>
                <button type="submit">Save</button>
                <a href="welcome.jsp">Cancel</a>
            </td>
        </tr>
    </table>
</form>
<% } %>
</body>
</html>
