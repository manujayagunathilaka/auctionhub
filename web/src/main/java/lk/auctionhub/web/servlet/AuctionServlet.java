package lk.auctionhub.web.servlet;

import jakarta.ejb.EJB;
import jakarta.ejb.EJBException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lk.auctionhub.core.model.Auction;
import lk.auctionhub.core.model.User;
import lk.auctionhub.ejb.service.AuctionServiceLocal;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Collection;
import java.util.stream.Collectors;

@WebServlet(name = "AuctionServlet", urlPatterns = {"/auctions"})
public class AuctionServlet extends HttpServlet {

    @EJB
    private AuctionServiceLocal auctionService;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        String action = request.getParameter("action");

        if (action == null) {
            action = "list";
        }

        switch (action) {
            case "view":
                viewAuctionDetails(request, response);
                break;
            default:
                listAllAuctions(request, response);
                break;
        }
    }

    private void listAllAuctions(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String statusFilter = request.getParameter("status");

        Collection<Auction> allAuctions = auctionService.getAllAuctions();
        Collection<Auction> filteredAuctions = allAuctions;

        if (statusFilter != null && !statusFilter.isEmpty() && !statusFilter.equalsIgnoreCase("ALL")) {
            filteredAuctions = allAuctions.stream()
                    .filter(auction -> auction.getStatus().toString().equalsIgnoreCase(statusFilter))
                    .collect(Collectors.toList());
            System.out.println("SERVLET_INFO: Filtering auctions for status: " + statusFilter + ". Found " + filteredAuctions.size() + " auctions.");
        }

        request.setAttribute("allAuctions", filteredAuctions);
        request.getRequestDispatcher("/listAuctions.jsp").forward(request, response);
    }

    private void viewAuctionDetails(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        String auctionId = request.getParameter("id");

        Auction auction = auctionService.getAuctionById(auctionId);

        if (auctionId == null || auctionId.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/auctions");
            return;
        }

        if (auction == null) {
            request.setAttribute("errorMessage", "Auction with ID " + auctionId + " not found.");
            listAllAuctions(request, response);
            return;
        }

        if (auction != null && auction.getBids() != null) {
            java.util.List<lk.auctionhub.core.model.Bid> sortedBids = new java.util.ArrayList<>(auction.getBids());

            sortedBids.sort((b1, b2) -> b2.getAmount().compareTo(b1.getAmount()));

            request.setAttribute("sortedBids", sortedBids);
        }

        request.setAttribute("auction", auction);
        try {
            request.setAttribute("nextMinBid", auctionService.calculateNextMinimumBid(auctionId));
        } catch (IllegalArgumentException e) {
            request.setAttribute("nextMinBid", "N/A (Auction not active)");
        }
        request.getRequestDispatcher("/auctionDetail.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");

        if ("placeBid".equals(action)) {
            handleBidPlacement(request, response);
        } else {
            response.sendRedirect(request.getContextPath() + "/auctions");
        }
    }

    private void handleBidPlacement(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("loggedInUser") == null) {

            session = request.getSession();
            session.setAttribute("bidError", "Please login to place a bid.");

            response.sendRedirect(request.getContextPath() + "/user?action=showLogin");
            return;
        }

        User loggedInUser = (User) session.getAttribute("loggedInUser");
        String auctionId = request.getParameter("auctionId");
        String bidAmountStr = request.getParameter("bidAmount");

        try {
            if (bidAmountStr == null || bidAmountStr.trim().isEmpty()) {
                throw new NumberFormatException("Bid amount cannot be empty.");
            }
            BigDecimal bidAmount = new BigDecimal(bidAmountStr.trim());

            auctionService.placeBid(auctionId, loggedInUser, bidAmount);

            session.setAttribute("bidSuccess", "Your bid was placed successfully!");
            response.sendRedirect(request.getContextPath() + "/auctions?action=view&id=" + auctionId);

        } catch (NumberFormatException e) {
            session.setAttribute("bidError", "Invalid bid amount format. Please enter a valid number.");
            response.sendRedirect(request.getContextPath() + "/auctions?action=view&id=" + auctionId);

        } catch (EJBException e) {
            Throwable cause = e.getCause();
            if (cause instanceof IllegalStateException || cause instanceof IllegalArgumentException) {
                session.setAttribute("bidError", cause.getMessage());
            } else {
                session.setAttribute("bidError", "An unexpected error occurred while placing your bid. Please try again later.");
                e.printStackTrace();
            }
            response.sendRedirect(request.getContextPath() + "/auctions?action=view&id=" + auctionId);

        } catch (Exception e) {
            session.setAttribute("bidError", "An unexpected application error occurred: " + e.getMessage());
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/auctions?action=view&id=" + auctionId);
        }

    }

}
