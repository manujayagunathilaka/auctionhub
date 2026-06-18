<%--
  Created by IntelliJ IDEA.
  Author: manujayagunathilaka
  Date: 5/30/2025
  Time: 9:10 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>


<html>
<head>
    <title>Auction Details: <c:out value="${auction.item.name}"/></title>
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

        .bid-card {
            border: 1px solid #ddd;
            border-radius: .5rem;
            padding: 1.5rem;
            background-color: #fff;
            box-shadow: 0 .125rem .25rem rgba(0, 0, 0, .075);
        }
    </style>
</head>
<body>
<%@ include file="/header.jsp" %>
<%@ include file="/wonAuctionsAlert.jsp" %>


<main class="container my-4">

    <c:if test="${not empty auction}">
        <div class="row g-5">
            <div class="col-lg-7">
                <div class="mb-3">
                    <a href="${pageContext.request.contextPath}/auctions" class="text-decoration-none">&lt;&lt; Back to
                        All Auctions</a>
                </div>

                <div class="d-flex align-items-center mb-2">
                    <h1 class="mb-0 me-3"><c:out value="${auction.item.name}"/></h1>
                    <c:set var="statusClass" value="secondary"/>
                    <c:if test="${auction.status == 'ACTIVE'}"><c:set var="statusClass" value="success"/></c:if>
                    <c:if test="${auction.status == 'CLOSED'}"><c:set var="statusClass" value="danger"/></c:if>
                    <c:if test="${auction.status == 'SCHEDULED'}"><c:set var="statusClass" value="info"/></c:if>
                    <span id="auctionStatusDisplay" class="badge rounded-pill text-bg-${statusClass} fs-6"><c:out
                            value="${auction.status}"/></span>
                </div>

                <h4 class="mb-3">Item Description</h4>
                <p class="lead fs-6"><c:out value="${auction.item.description}"/></p>

                <hr class="my-4">

                <h5 class="mb-3">Key Dates & Times</h5>
                <p class="mb-1"><strong class="fw-normal">Starts On:</strong> <fmt:formatDate value="${auction.startTimeAsDate}" pattern="yyyy-MM-dd HH:mm:ss" /></p>
                <p><strong class="fw-normal">Ends On:</strong> <fmt:formatDate value="${auction.endTimeAsDate}" pattern="yyyy-MM-dd HH:mm:ss" /></p>

                <hr class="my-4">

                <div class="bid-card">
                    <h4 class="mb-3">Bidding Information</h4>

                    <ul class="list-unstyled">
                        <li class="mb-2 fs-5">
                            <strong>Base Price:</strong>
                            <span class="text-secondary"><fmt:formatNumber value="${auction.item.basePrice}"
                                                                           type="currency" currencyCode="LKR"/></span>
                        </li>
                        <li class="mb-2 fs-5">
                            <c:choose>
                                <c:when test="${not empty auction.bids}">
                                    <strong>Highest Bid:</strong>
                                    <span id="currentHighestBidDisplay" class="text-success fw-bold"><fmt:formatNumber
                                            value="${auction.getCurrentHighestBidAmount()}" type="currency"
                                            currencyCode="LKR"/></span>
                                    by <span id="highestBidderDisplay" class="fw-bold"><c:out
                                        value="${auction.getHighestBid().get().getUser().getUsername()}"/></span>
                                </c:when>
                                <c:otherwise>
                                    <strong>Highest Bid:</strong>
                                    <span id="currentHighestBidDisplay" class="text-muted fst-italic">No bids yet</span>
                                    <span id="highestBidderDisplay"></span>
                                </c:otherwise>
                            </c:choose>
                        </li>
                        <li class="mb-3 fs-5">
                            <strong>Time Remaining:</strong>
                            <span id="countdownTimer" class="text-danger fw-bold"></span>
                        </li>
                    </ul>

                    <c:if test="${auction.status == 'CLOSED' && not empty auction.winner}">
                        <li class="list-group-item fs-5 bg-light">
                            <strong class="text-success"><i class="bi bi-trophy-fill"></i> Winner:</strong>
                            <span class="fw-bold"><c:out value="${auction.winner.username}"/></span>
                        </li>
                    </c:if>
                    <c:if test="${auction.status == 'CLOSED' && empty auction.winner}">
                        <li class="list-group-item fs-5 bg-light">
                            <strong class="text-warning"><i class="bi bi-x-circle-fill"></i> Result:</strong>
                            <span class="fw-bold">Auction closed with no winner.</span>
                        </li>
                    </c:if>

                    <c:if test="${not empty sessionScope.bidError}">
                        <div class="alert alert-danger"><c:out value="${sessionScope.bidError}"/><c:remove
                                var="bidError" scope="session"/></div>
                    </c:if>
                    <c:if test="${not empty sessionScope.bidSuccess}">
                        <div class="alert alert-success"><c:out value="${sessionScope.bidSuccess}"/><c:remove
                                var="bidSuccess" scope="session"/></div>
                    </c:if>

                    <p id="auctionStateMessage" class="alert alert-warning" style="display: none;"></p>

                    <c:if test="${not empty sessionScope.loggedInUser}">
                        <form action="${pageContext.request.contextPath}/auctions" method="post" id="bidForm"
                              <c:if test="${auction.status != 'ACTIVE'}">style="display:none;"</c:if>>
                            <input type="hidden" name="action" value="placeBid"/>
                            <input type="hidden" name="auctionId" value="${auction.id}"/>
                            <label for="bidAmount" class="form-label">Your Bid (Min: <span id="nextMinBidDisplay"><c:out
                                    value="${nextMinBid}"/></span> LKR)</label>
                            <div class="input-group mb-3">
                                <span class="input-group-text">LKR</span>
                                <input type="number" id="bidAmount" name="bidAmount"
                                       class="form-control form-control-lg" step="10"
                                       placeholder="<c:out value="${nextMinBid}"/>" required/>
                                <button type="submit" class="btn btn-primary btn-lg"><i class="bi bi-gavel"></i> Place
                                    Bid
                                </button>
                            </div>
                        </form>
                    </c:if>

                    <c:if test="${empty sessionScope.loggedInUser}">
                        <div class="alert alert-info">Please <a
                                href="${pageContext.request.contextPath}/user?action=showLogin"
                                class="alert-link">login</a> to place a bid.
                        </div>
                    </c:if>
                </div>
            </div>

            <div class="col-lg-5">
                <div class="card">
                    <div class="card-header">
                        <h4 class="mb-0"><i class="bi bi-list-ol"></i> Bid History</h4>
                    </div>
                    <div class="card-body p-0" style="max-height: 80vh; overflow-y: auto;">
                        <table id="bidHistoryTable" class="table table-striped mb-0">
                            <thead class="table-light sticky-top">
                            <tr>
                                <th>User</th>
                                <th>Bid Amount</th>
                                <th>Time</th>
                            </tr>
                            </thead>
                            <tbody id="bidHistoryTableBody">
                            <c:forEach items="${sortedBids}" var="bid">
                                <tr>
                                    <td><i class="bi bi-person"></i> <c:out value="${bid.user.username}"/></td>
                                    <td><fmt:formatNumber value="${bid.amount}" type="currency"
                                                          currencyCode="LKR"/></td>
                                    <td><fmt:formatDate value="${bid.bidTimeAsDate}" pattern="HH:mm:ss"/></td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                        <c:if test="${empty sortedBids}">
                            <p id="noBidsMessage" class="p-3 text-muted text-center">No bids placed yet.</p>
                        </c:if>
                    </div>
                </div>
            </div>
        </div>
    </c:if>

    <c:if test="${empty auction}">
        <div class="alert alert-danger mt-4">Auction details could not be loaded. Please go back and try again.</div>
    </c:if>
</main>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script type="text/javascript">
    const auctionId = "<c:out value='${auction.id}'/>";
    let webSocket = null;

    const initialAuctionStatus = "<c:out value='${auction.status}'/>";
    if (auctionId && (initialAuctionStatus === "ACTIVE" || initialAuctionStatus === "SCHEDULED")) {
        const wsUri = "ws://" + window.location.host + "${pageContext.request.contextPath}/auctionUpdates/" + auctionId;
        console.log("JS: Attempting to connect to WebSocket: " + wsUri + " for auction with initial status: " + initialAuctionStatus);
        webSocket = new WebSocket(wsUri);

        webSocket.onopen = function (event) {
            console.log("JS: WebSocket connection established for auction: " + auctionId);
        };

        webSocket.onmessage = function (event) {
            console.log("JS: WebSocket message received raw data:", event.data);
            try {
                const updateData = JSON.parse(event.data);
                console.log("JS: Parsed updateData:", updateData);

                console.log("JS: Current page auctionId (from JS variable): " + auctionId);
                console.log("JS: Message auctionId (from updateData): " + updateData.auctionId);

                if (updateData.auctionId === auctionId) {

                    if (updateData.eventType === "NEW_BID") {
                        console.log("JS: Processing NEW_BID event. Data:", updateData);

                        const bidAmountDisplay = document.getElementById("currentHighestBidDisplay");
                        if (bidAmountDisplay && updateData.newBidAmount !== undefined) {
                            bidAmountDisplay.textContent = "LKR " + parseFloat(updateData.newBidAmount).toFixed(2).replace(/\d(?=(\d{3})+\.)/g, '$&,');
                        }

                        const bidderDisplay = document.getElementById("highestBidderDisplay");
                        if (bidderDisplay && updateData.highestBidderUsername !== undefined) {
                            bidderDisplay.textContent = updateData.highestBidderUsername;
                        }

                        const nextMinBidFromServer = updateData.nextMinimumBid;
                        if (nextMinBidFromServer !== undefined) {
                            const nextMinBidDisplayEl = document.getElementById("nextMinBidDisplay");
                            if (nextMinBidDisplayEl) {
                                nextMinBidDisplayEl.textContent = parseFloat(nextMinBidFromServer).toFixed(0);
                            }
                            const bidAmountInputEl = document.getElementById("bidAmount");
                            if (bidAmountInputEl) {
                                bidAmountInputEl.placeholder = parseFloat(nextMinBidFromServer).toFixed(0);
                            }
                        }

                        const bidTableBody = document.getElementById("bidHistoryTableBody");
                        if (bidTableBody && updateData.highestBidderUsername !== undefined && updateData.newBidAmount !== undefined) {
                            const newRow = bidTableBody.insertRow(0);
                            const cell1 = newRow.insertCell(0);
                            const cell2 = newRow.insertCell(1);
                            const cell3 = newRow.insertCell(2);
                            cell1.innerHTML = escapeHTML(updateData.highestBidderUsername);
                            cell2.innerHTML = "LKR " + parseFloat(updateData.newBidAmount).toFixed(2).replace(/\d(?=(\d{3})+\.)/g, '$&,');
                            cell3.innerHTML = new Date().toLocaleTimeString([], {
                                hour: '2-digit',
                                minute: '2-digit',
                                second: '2-digit'
                            }) + " " + new Date().toLocaleDateString();

                            const noBidsMsg = document.getElementById("noBidsMessage");
                            if (noBidsMsg) noBidsMsg.style.display = "none";
                        }

                    } else if (updateData.eventType === "STATUS_UPDATE") {
                        console.log("JS: Processing STATUS_UPDATE event. Data:", updateData);
                        const newStatus = updateData.newStatus;
                        console.log("JS: New status from message: " + newStatus);

                        const statusDisplayEl = document.getElementById("auctionStatusDisplay");
                        console.log("JS: Found statusDisplayEl:", statusDisplayEl);
                        if (statusDisplayEl) {
                            statusDisplayEl.textContent = newStatus;
                            statusDisplayEl.className = "status-" + newStatus.toLowerCase();
                            console.log("JS: Updated statusDisplayEl.textContent to: " + newStatus + ", className to: " + statusDisplayEl.className);
                        } else {
                            console.error("JS_ERROR: Element with ID 'auctionStatusDisplay' not found!");
                        }

                        if (updateData.itemName) {
                            document.title = "Auction: " + escapeHTML(updateData.itemName) + " - Status: " + newStatus;
                            console.log("JS: Updated document.title");
                        }

                        const bidFormEl = document.getElementById("bidForm");
                        const auctionStateMessageEl = document.getElementById("auctionStateMessage");
                        console.log("JS: Found bidFormEl:", bidFormEl);
                        console.log("JS: Found auctionStateMessageEl:", auctionStateMessageEl);

                        if (bidFormEl && auctionStateMessageEl) {
                            if (newStatus === "ACTIVE") {
                                bidFormEl.style.display = "block";
                                auctionStateMessageEl.style.display = "none";
                                auctionStateMessageEl.textContent = "";
                                const bidAmountInput = bidFormEl.querySelector("#bidAmount");
                                const bidButton = bidFormEl.querySelector("button[type='submit']");
                                if (bidAmountInput) bidAmountInput.disabled = false;
                                if (bidButton) bidButton.disabled = false;
                                console.log("JS: Set auction to ACTIVE state in UI.");
                            } else { // CLOSED or SCHEDULED (or any other non-ACTIVE status)
                                bidFormEl.style.display = "none";
                                if (newStatus === "CLOSED") {
                                    auctionStateMessageEl.textContent = "This auction is now CLOSED.";
                                } else if (newStatus === "SCHEDULED") {
                                    auctionStateMessageEl.textContent = "This auction is SCHEDULED and not yet active.";
                                } else {
                                    auctionStateMessageEl.textContent = "Auction is currently not active (" + newStatus + ").";
                                }
                                auctionStateMessageEl.style.display = "block";
                                console.log("JS: Set auction to " + newStatus + " state in UI (bid form hidden).");
                            }
                        } else {
                            if (!bidFormEl) console.error("JS_ERROR: Element with ID 'bidForm' not found!");
                            if (!auctionStateMessageEl) console.error("JS_ERROR: Element with ID 'auctionStateMessage' not found!");
                        }
                    } else {
                        console.warn("JS_WARN: Received message with unknown or missing eventType. Data:", updateData);
                    }
                } else {
                    console.warn("JS_WARN: Received message for a different auctionId. Page auctionId: " + auctionId + ", Message auctionId: " + updateData.auctionId);
                }
            } catch (e) {
                console.error("JS_ERROR: Error processing WebSocket message data:", e);
            }
        };

        webSocket.onclose = function (event) {
            console.log("JS: WebSocket connection closed for auction: " + auctionId);
            if (event.wasClean) {
                console.log(`JS: Closed cleanly, code=${event.code}, reason=${event.reason}`);
            } else {
                console.error('JS_ERROR: Connection died');
            }
        };

        webSocket.onerror = function (error) {
            console.error("JS_ERROR: WebSocket error for auction " + auctionId + ": ", error);
        };

    } else {
        if (!auctionId) console.log("JS_INFO: Auction ID not found for WebSocket (auction object might be null on page).");
        else console.log("JS_INFO: WebSocket not started for auction " + auctionId + " as its initial status is: " + initialAuctionStatus);
    }

    function escapeHTML(str) {
        if (str === null || str === undefined) return "";
        var div = document.createElement('div');
        div.appendChild(document.createTextNode(str));
        return div.innerHTML;
    }
</script>

<script type="text/javascript">

    const auctionEndTimeString = "<c:out value='${auction.endTime.toString()}'/>";
    const auctionStatusForTimer = "<c:out value='${auction.status}'/>";
    const countdownElement = document.getElementById("countdownTimer");

    let timerInterval = null;

    function updateCountdown() {
        if (!auctionEndTimeString || !countdownElement) {
            if (timerInterval) clearInterval(timerInterval);
            return;
        }

        const endTime = new Date(auctionEndTimeString).getTime();
        const now = new Date().getTime();
        const distance = endTime - now;

        if (distance < 0) {
            clearInterval(timerInterval);
            countdownElement.innerHTML = "Auction Ended";

            const statusDisplayEl = document.getElementById("auctionStatusDisplay");
            if (statusDisplayEl) {
                statusDisplayEl.textContent = "CLOSED";
                statusDisplayEl.className = "badge rounded-pill text-bg-danger fs-6";
            }

            const bidFormEl = document.getElementById("bidForm");
            if (bidFormEl) {
                bidFormEl.style.display = "none";
            }

            const auctionStateMessageEl = document.getElementById("auctionStateMessage");
            if (auctionStateMessageEl) {
                auctionStateMessageEl.textContent = "This auction has ended.";
                auctionStateMessageEl.style.display = "block";
            }
            return;
        }

        const days = Math.floor(distance / (1000 * 60 * 60 * 24));
        const hours = Math.floor((distance % (1000 * 60 * 60 * 24)) / (1000 * 60 * 60));
        const minutes = Math.floor((distance % (1000 * 60 * 60)) / (1000 * 60));
        const seconds = Math.floor((distance % (1000 * 60)) / 1000);

        let countdownText = "";
        if (days > 0) countdownText += days + "d ";
        if (hours > 0 || days > 0) countdownText += hours + "h ";
        if (minutes > 0 || hours > 0 || days > 0) countdownText += minutes + "m ";
        countdownText += seconds + "s ";

        countdownElement.innerHTML = countdownText.trim();
    }

    if (auctionStatusForTimer === "ACTIVE") {
        updateCountdown();
        timerInterval = setInterval(updateCountdown, 1000);
    } else if (auctionStatusForTimer === "SCHEDULED") {
        if (countdownElement) countdownElement.innerHTML = "Starts Soon";
    } else if (auctionStatusForTimer === "CLOSED") {
        if (countdownElement) countdownElement.innerHTML = "Auction Ended";
    }

</script>
<%@ include file="/footer.jsp" %>

</body>
</html>
