<%--
  Created by IntelliJ IDEA.
  Author: manujayagunathilaka
  Date: 5/30/2025
  Time: 9:34 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>Welcome to AuctionHub</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet"
          integrity="sha384-QWTKZyjpPEjISv5WaRU9OFeRpok6YctnYmDr5pNlyT2bRjXh0JMhjY6hW+ALEwIH" crossorigin="anonymous">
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

        .welcome-section {
            padding: 5rem 1.5rem;
            margin-top: 3rem;
            background-color: #ffffff;
            border-radius: .5rem;
            box-shadow: 0 0.5rem 1rem rgba(0, 0, 0, 0.1);
        }

        .welcome-section h1 {
            font-size: 3.5rem;
            font-weight: 300;
        }

        .welcome-section .lead {
            font-size: 1.25rem;
            font-weight: 300;
        }

        .action-button {
            padding: 0.75rem 1.5rem;
            font-size: 1.25rem;
            font-weight: 500;
        }
    </style>
</head>
<body>
<%@ include file="/header.jsp" %>
<%@ include file="/wonAuctionsAlert.jsp" %>

<main class="container">
    <div class="welcome-section text-center">
        <h1 class="display-4">Welcome to AuctionHub!</h1>
        <p class="lead text-muted">Your real-time online auction marketplace where every second counts.</p>
        <hr class="my-4">
        <p>Explore active auctions, place your bids, and win exclusive items. Our platform ensures a seamless and
            exciting bidding experience with live updates.</p>
        <a class="btn btn-primary btn-lg action-button mt-3" href="${pageContext.request.contextPath}/auctions"
           role="button">
            <i class="bi bi-eye-fill"></i> View Live Auctions
        </a>
    </div>

</main>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"
        integrity="sha384-YvpcrYf0tY3lHB60NNkmXc5s9fDVZLESaAA55NDzOxhy9GkcIdslK1eN7N6jIeHz"
        crossorigin="anonymous"></script>

<%@ include file="/footer.jsp" %>

</body>
</html>
