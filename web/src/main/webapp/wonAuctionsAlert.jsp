<%--
  Created by IntelliJ IDEA.
  Author: manujayagunathilaka
  Date: 6/6/2025
  Time: 3:22 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>

<c:if test="${not empty sessionScope.wonAuctions}">
    <div class="container mt-4">
        <div class="alert alert-success alert-dismissible fade show" role="alert">
            <h4 class="alert-heading"><i class="bi bi-trophy-fill"></i> Congratulations!</h4>
            <p>You have won the following auction(s):</p>
            <hr>
            <ul class="mb-0">
                <c:forEach items="${sessionScope.wonAuctions}" var="wonAuction">
                    <li>
                        You won <strong><c:out value="${wonAuction.item.name}"/></strong> with a final bid of
                        <strong><fmt:formatNumber value="${wonAuction.getCurrentHighestBidAmount()}" type="currency" currencyCode="LKR"/>.</strong>
                    </li>
                </c:forEach>
            </ul>
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
        </div>
    </div>
    <c:remove var="wonAuctions" scope="session"/>
</c:if>
