<%--
  Created by IntelliJ IDEA.
  Author: manujayagunathilaka
  Date: 6/1/2025
  Time: 12:14 AM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>

<html>
<head>
    <title>Login - AuctionHub</title>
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

        .login-container {
            max-width: 500px;
            margin-top: 5rem;
        }
    </style>
</head>
<body>
<%@ include file="/header.jsp" %>

<main class="container">
    <div class="login-container mx-auto">
        <div class="card shadow-lg border-0">
            <div class="card-header bg-primary text-white text-center">
                <h3 class="mb-0">User Login</h3>
            </div>
            <div class="card-body p-4 p-md-5">

                <%-- Error or Success Messages --%>
                <c:if test="${not empty requestScope.error}">
                    <div class="alert alert-danger" role="alert"><i class="bi bi-exclamation-triangle-fill me-2"></i> <c:out value="${requestScope.error}" /></div>
                </c:if>
                <c:if test="${not empty sessionScope.bidError}">
                    <div class="alert alert-danger" role="alert"><i class="bi bi-exclamation-triangle-fill me-2"></i> <c:out value="${sessionScope.bidError}" /></div>
                    <c:remove var="bidError" scope="session"/>
                </c:if>
                <c:if test="${not empty requestScope.successMessageLogin}">
                    <div class="alert alert-success" role="alert"><i class="bi bi-check-circle-fill me-2"></i> <c:out value="${requestScope.successMessageLogin}" /></div>
                </c:if>

                <form action="${pageContext.request.contextPath}/user" method="post">
                    <input type="hidden" name="action" value="login" />

                    <div class="mb-3">
                        <label for="username" class="form-label">Username</label>
                        <div class="input-group">
                            <span class="input-group-text"><i class="bi bi-person"></i></span>
                            <input type="text" class="form-control" id="username" name="username" required value="<c:out value='${param.username}'/>">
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
                        <button type="submit" class="btn btn-primary btn-lg">Login</button>
                    </div>
                </form>

                <div class="mt-4 text-center">
                    <p class="text-muted mb-0">Don't have an account? <a href="${pageContext.request.contextPath}/user?action=showRegister">Register here</a></p>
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
