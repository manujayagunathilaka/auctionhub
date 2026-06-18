package lk.auctionhub.ejb.service;

import jakarta.ejb.Local;
import lk.auctionhub.core.model.Auction;
import lk.auctionhub.core.model.User;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

@Local
public interface AuctionServiceLocal {

    Auction createAuction(String itemName, String itemDescription, BigDecimal basePrice, LocalDateTime startTime, LocalDateTime endTime);

    Collection<Auction> getAllAuctions();

    Auction getAuctionById(String id);

    void placeBid(String auctionId, User user, BigDecimal bidAmount);

    BigDecimal calculateNextMinimumBid(String auctionId);

    void updateAuctionStatuses();

    List<Auction> getWonAuctionsForUser(String username);

}
