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
import lk.auctionhub.ejb.service.UserServiceLocal;

import java.io.IOException;
import java.util.List;

@WebServlet(name = "UserServlet", urlPatterns = {"/user"})
public class UserServlet extends HttpServlet {

    @EJB
    private UserServiceLocal userService;

    @EJB
    private AuctionServiceLocal auctionService;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");

        if (action == null) {
            response.sendRedirect(request.getContextPath() + "/user?action=showLogin");
            return;
        }

        switch (action) {
            case "showRegister":
                request.getRequestDispatcher("/register.jsp").forward(request, response);
                break;
            case "showLogin":
                HttpSession session = request.getSession(false);
                if (session != null && session.getAttribute("successMessageLogin") != null) {
                    request.setAttribute("successMessageLogin", session.getAttribute("successMessageLogin"));
                    session.removeAttribute("successMessageLogin");
                }
                request.getRequestDispatcher("/login.jsp").forward(request, response);
                break;
            case "logout":
                handleLogout(request, response);
                break;
            default:
                response.sendRedirect(request.getContextPath() + "/user?action=showLogin");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");

        if ("register".equals(action)) {
            handleRegistration(request, response);
        } else if ("login".equals(action)) {
            handleLogin(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Unknown action");
        }
    }

    private void handleRegistration(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");

        try {
            userService.registerUser(username, password);

            HttpSession session = request.getSession();
            session.setAttribute("successMessageLogin", "Registration successful! Please login.");
            response.sendRedirect(request.getContextPath() + "/user?action=showLogin");

        } catch (EJBException e) {
            Throwable cause = e.getCause();
            String errorMessage = (cause != null) ? cause.getMessage() : e.getMessage();

            request.setAttribute("error", errorMessage);
            request.getRequestDispatcher("/register.jsp").forward(request, response);

        } catch (Exception e) {
            request.setAttribute("error", "An unexpected error occurred during registration.");
            request.getRequestDispatcher("/register.jsp").forward(request, response);
            e.printStackTrace();
        }
    }

    private void handleLogin(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");

        try {
            User loggedInUser = userService.loginUser(username, password);

            HttpSession session = request.getSession();
            session.setAttribute("loggedInUser", loggedInUser);

            List<Auction> wonAuctions = auctionService.getWonAuctionsForUser(loggedInUser.getUsername());
            if (wonAuctions != null && !wonAuctions.isEmpty()) {
                session.setAttribute("wonAuctions", wonAuctions);
            }

            response.sendRedirect(request.getContextPath() + "/auctions");

        } catch (EJBException e) {
            Throwable cause = e.getCause();
            String errorMessage = (cause != null) ? cause.getMessage() : e.getMessage();

            request.setAttribute("error", errorMessage);
            request.getRequestDispatcher("/login.jsp").forward(request, response);

        } catch (Exception e) {
            request.setAttribute("error", "An unexpected error occurred during login.");
            request.getRequestDispatcher("/login.jsp").forward(request, response);
        }
    }

    private void handleLogout(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        response.sendRedirect(request.getContextPath() + "/auctions");
    }

}
