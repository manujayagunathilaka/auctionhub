<%--
  Created by IntelliJ IDEA.
  Author: manujayagunathilaka
  Date: 5/31/2025
  Time: 2:39 AM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>

<html>
<head>
    <title>Registration - AuctionHub</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">

    <style>
        html, body {
            height: 100%;
        }
        body {
            padding-top: 56px;
            background-color: #f8f9fa;
            display: flex;
            flex-direction: column;
        }
        main {
            flex: 1 0 auto;
        }
        footer {
            flex-shrink: 0;
        }

        .register-container {
            max-width: 500px;
            margin-top: 5rem;
        }
    </style>
</head>

<body>
<%@ include file="/header.jsp" %>

<main class="container">
    <div class="register-container mx-auto">
        <div class="card shadow-lg border-0">
            <div class="card-header bg-success text-white text-center">
                <h3 class="mb-0">Create an Account</h3>
            </div>
            <div class="card-body p-4 p-md-5">

                <%-- Error Message --%>
                <c:if test="${not empty error}">
                    <div class="alert alert-danger" role="alert"><i class="bi bi-exclamation-triangle-fill me-2"></i> <c:out value="${error}" /></div>
                </c:if>

                <form action="${pageContext.request.contextPath}/user" method="post">
                    <input type="hidden" name="action" value="register" />

                    <div class="mb-3">
                        <label for="username" class="form-label">Username</label>
                        <div class="input-group">
                            <span class="input-group-text"><i class="bi bi-person"></i></span>
                            <input type="text" class="form-control" id="username" name="username" required>
                        </div>
                    </div>
                    <div class="mb-4">
                        <label for="password" class="form-label">Password</label>
                        <div class="input-group">
                            <span class="input-group-text"><i class="bi bi-lock"></i></span>
                            <input type="password" class="form-control" id="password" name="password" required>
                        </div>
                    </div>

                    <div class="d-grid">
                        <button type="submit" class="btn btn-success btn-lg">Create Account</button>
                    </div>
                </form>

                <div class="mt-4 text-center">
                    <p class="text-muted mb-0">Already have an account? <a href="${pageContext.request.contextPath}/user?action=showLogin">Login here</a></p>
                </div>
            </div>
        </div>
    </div>
</main>

<%-- Bootstrap JS Bundle --%>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<%@ include file="/footer.jsp" %>

</body>
</html>
