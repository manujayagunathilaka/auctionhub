<%--
  Created by IntelliJ IDEA.
  Author: manujayagunathilaka
  Date: 5/30/2025
  Time: 9:01 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>



<html>
<head>
    <title>Live Auctions - AuctionHub</title>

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

        .card {
            transition: transform 0.2s ease-in-out, box-shadow 0.2s ease-in-out;
        }

        .card:hover {
            transform: translateY(-5px);
            box-shadow: 0 0.5rem 1rem rgba(0, 0, 0, 0.15) !important;
        }

        .card-footer {
            background-color: #fff;
            border-top: none;
        }
    </style>
</head>

<body>
<%@ include file="/header.jsp" %>
<%@ include file="/wonAuctionsAlert.jsp" %>

<main class="container mt-4">
    <div class="d-flex justify-content-between align-items-center mb-4">
        <h1 class="mb-0">Live & Upcoming Auctions</h1>
        <a href="#" class="btn btn-success"><i class="bi bi-plus-circle"></i> Add New Auction</a>
    </div>

    <div class="mb-4">
        <span>Filter by status: </span>
        <div class="btn-group" role="group" aria-label="Auction Status Filter">
            <a href="${pageContext.request.contextPath}/auctions?status=ALL"
               class="btn ${empty param.status || param.status == 'ALL' ? 'btn-primary' : 'btn-outline-primary'}">All</a>

            <a href="${pageContext.request.contextPath}/auctions?status=ACTIVE"
               class="btn ${param.status == 'ACTIVE' ? 'btn-primary' : 'btn-outline-primary'}">Active</a>

            <a href="${pageContext.request.contextPath}/auctions?status=SCHEDULED"
               class="btn ${param.status == 'SCHEDULED' ? 'btn-primary' : 'btn-outline-primary'}">Scheduled</a>

            <a href="${pageContext.request.contextPath}/auctions?status=CLOSED"
               class="btn ${param.status == 'CLOSED' ? 'btn-primary' : 'btn-outline-primary'}">Closed</a>
        </div>
    </div>

    <c:if test="${not empty errorMessage}">
        <div class="alert alert-danger" role="alert">
            <c:out value="${errorMessage}"/>
        </div>
    </c:if>

    <div class="row row-cols-1 row-cols-md-2 row-cols-lg-3 g-4">
        <c:forEach items="${allAuctions}" var="auction">
            <div class="col">
                <div class="card h-100 shadow-sm">
                    <div class="card-header bg-white d-flex justify-content-between align-items-center">
                        <h5 class="card-title mb-0 text-primary"><c:out value="${auction.item.name}"/></h5>
                        <div>
                            <c:set var="statusClass" value="secondary"/>
                            <c:if test="${auction.status == 'ACTIVE'}"><c:set var="statusClass" value="success"/></c:if>
                            <c:if test="${auction.status == 'CLOSED'}"><c:set var="statusClass" value="danger"/></c:if>
                            <c:if test="${auction.status == 'SCHEDULED'}"><c:set var="statusClass" value="info"/></c:if>
                            <span class="badge rounded-pill text-bg-${statusClass}"><c:out
                                    value="${auction.status}"/></span>
                        </div>
                    </div>
                    <div class="card-body">
                        <p class="card-text text-muted"><c:out value="${auction.item.description}"/></p>

                        <ul class="list-group list-group-flush">

                            <li class="list-group-item d-flex justify-content-between px-0">
                                <span>Base Price:</span>
                                <span><fmt:formatNumber value="${auction.item.basePrice}" type="currency"
                                                        currencyCode="LKR"/></span>
                            </li>

                            <li class="list-group-item d-flex justify-content-between px-0">
                                <span>Highest Bid:</span>
                                <c:choose>
                                    <c:when test="${not empty auction.bids}">
                                        <strong class="text-success">
                                            <fmt:formatNumber value="${auction.getCurrentHighestBidAmount()}"
                                                              type="currency" currencyCode="LKR"/>
                                        </strong>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="text-muted fst-italic">No bids yet</span>
                                    </c:otherwise>
                                </c:choose>
                            </li>

                            <li class="list-group-item d-flex justify-content-between px-0">
                                <span>Starts On:</span>
                                <span class="text-muted"><fmt:formatDate value="${auction.startTimeAsDate}" pattern="yyyy-MM-dd HH:mm"/></span>
                            </li>

                            <li class="list-group-item d-flex justify-content-between px-0">
                                <span>Ends On:</span>
                                <span><fmt:formatDate value="${auction.endTimeAsDate}" pattern="yyyy-MM-dd HH:mm"/></span>
                            </li>
                        </ul>
                    </div>

                    <div class="card-footer text-center p-3">
                        <a href="${pageContext.request.contextPath}/auctions?action=view&id=${auction.id}"
                           class="btn btn-primary w-100">
                            <i class="bi bi-gavel"></i> View & Bid
                        </a>
                    </div>
                </div>
            </div>
        </c:forEach>
    </div>

    <c:if test="${empty allAuctions}">
        <div class="alert alert-info mt-4" role="alert">
            No auctions available at the moment. Please check back later!
        </div>
    </c:if>

</main>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<%@ include file="/footer.jsp" %>

</body>
</html>
