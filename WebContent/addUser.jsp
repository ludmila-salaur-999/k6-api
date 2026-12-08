<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" import="java.util.Map"%>
<%
String user = (String) session.getAttribute("user");
if (user == null) {
    response.sendRedirect("login.jsp");
    return;
}

// Empty form by default. If a server-side check fails, the servlet that handles the
// submission can forward back here with "formValues" (FirstName, LastName, Sex, MaritalStatus,
// DOB, City, Telephone, JobCompany, JobTitle, Faith) and "errors" (field name -> message).
String[] u = (String[]) request.getAttribute("formValues");
if (u == null) {
    u = new String[10];
}
@SuppressWarnings("unchecked")
Map<String, String> errors = (Map<String, String>) request.getAttribute("errors");
if (errors == null) {
    errors = new java.util.HashMap<String, String>();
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

private static String err(Map<String, String> errors, String key) {
    String msg = errors.get(key);
    return msg == null ? "" : "<br><span style=\"color:#c00\">" + h(msg) + "</span>";
}
%>
<!DOCTYPE html>
<html>
<head><meta charset="UTF-8"><title>Add User</title></head>
<body>
<h2>Add User</h2>
<p><a href="welcome.jsp">Back to users</a></p>

<% if (!errors.isEmpty()) { %>
<p style="color:#c00">Please correct the errors below. All fields are required.</p>
<% } else { %>
<p>All fields are required.</p>
<% } %>
<form method="post" action="addUser">
    <table cellpadding="6" cellspacing="0">
        <tr>
            <td><label for="firstName">First Name *</label></td>
            <td>
                <input type="text" id="firstName" name="firstName" value="<%= h(u[0]) %>"
                       required maxlength="100" pattern="\p{L}[\p{L} .'\-]*"
                       title="Letters, spaces, periods, apostrophes and hyphens only">
                <%= err(errors, "firstName") %>
            </td>
        </tr>
        <tr>
            <td><label for="lastName">Last Name *</label></td>
            <td>
                <input type="text" id="lastName" name="lastName" value="<%= h(u[1]) %>"
                       required maxlength="100" pattern="\p{L}[\p{L} .'\-]*"
                       title="Letters, spaces, periods, apostrophes and hyphens only">
                <%= err(errors, "lastName") %>
            </td>
        </tr>
        <tr>
            <td>Sex *</td>
            <td>
                <% for (String o : sexOptions) { %>
                <label><input type="radio" name="sex" value="<%= h(o) %>" required <%= same(o, u[2]) ? "checked" : "" %>> <%= h(o) %></label>
                <% } %>
                <%= err(errors, "sex") %>
            </td>
        </tr>
        <tr>
            <td>Marital Status *</td>
            <td>
                <% for (String o : maritalOptions) { %>
                <label><input type="radio" name="maritalStatus" value="<%= h(o) %>" required <%= same(o, u[3]) ? "checked" : "" %>> <%= h(o) %></label>
                <% } %>
                <%= err(errors, "maritalStatus") %>
            </td>
        </tr>
        <tr>
            <td><label for="dob">DOB *</label></td>
            <td>
                <input type="date" id="dob" name="dob" value="<%= h(u[4]) %>"
                       required min="1900-01-01" max="<%= today %>">
                <%= err(errors, "dob") %>
            </td>
        </tr>
        <tr>
            <td><label for="city">City of Residence *</label></td>
            <td>
                <input type="text" id="city" name="city" value="<%= h(u[5]) %>"
                       required maxlength="100" pattern="\p{L}[\p{L} .'\-]*"
                       title="Letters, spaces, periods, apostrophes and hyphens only">
                <%= err(errors, "city") %>
            </td>
        </tr>
        <tr>
            <td><label for="telephone">Telephone *</label></td>
            <td>
                <input type="tel" id="telephone" name="telephone" value="<%= h(u[6]) %>"
                       required maxlength="30" pattern="\+?[0-9][0-9 \(\)\-.]{5,28}"
                       title="7 to 15 digits; may include +, spaces, parentheses, periods and hyphens">
                <%= err(errors, "telephone") %>
            </td>
        </tr>
        <tr>
            <td><label for="jobCompany">Job Company *</label></td>
            <td>
                <input type="text" id="jobCompany" name="jobCompany" value="<%= h(u[7]) %>"
                       required maxlength="200">
                <%= err(errors, "jobCompany") %>
            </td>
        </tr>
        <tr>
            <td><label for="jobTitle">Job Title *</label></td>
            <td>
                <input type="text" id="jobTitle" name="jobTitle" value="<%= h(u[8]) %>"
                       required maxlength="150">
                <%= err(errors, "jobTitle") %>
            </td>
        </tr>
        <tr>
            <td><label for="faith">Faith *</label></td>
            <td>
                <select id="faith" name="faith" required>
                    <option value="">-- Select --</option>
                    <% for (String o : faithOptions) { %>
                    <option value="<%= h(o) %>" <%= same(o, u[9]) ? "selected" : "" %>><%= h(o) %></option>
                    <% } %>
                </select>
                <%= err(errors, "faith") %>
            </td>
        </tr>
        <tr>
            <td></td>
            <td>
                <button type="submit">Add</button>
                <a href="welcome.jsp">Cancel</a>
            </td>
        </tr>
    </table>
</form>
</body>
</html>
