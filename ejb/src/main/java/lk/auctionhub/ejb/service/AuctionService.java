package lk.auctionhub.ejb.service;

import jakarta.annotation.Resource;
import jakarta.ejb.Schedule;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.jms.JMSContext;
import jakarta.jms.JMSException;
import jakarta.jms.MapMessage;
import jakarta.jms.Topic;
import lk.auctionhub.core.model.*;
import lk.auctionhub.ejb.datastore.AuctionDataStore;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Stateless
public class AuctionService implements AuctionServiceLocal {

    @Inject
    private AuctionDataStore auctionDataStore;

    @Inject
    private JMSContext jmsContext;

    @Resource(lookup = "jms/AuctionHubTopic")
    private Topic auctionTopic;

    @Override
    public Auction createAuction(String itemName, String itemDescription, BigDecimal basePrice, LocalDateTime startTime, LocalDateTime endTime) {
        String itemId = "ITEM-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        Item newItem = new Item(itemId, itemName, itemDescription, basePrice);

        String auctionId = "AUC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Auction newAuction = new Auction(auctionId, newItem, startTime, endTime);

        auctionDataStore.addAuction(newAuction);
        return newAuction;
    }

    @Override
    public Collection<Auction> getAllAuctions() {
        return auctionDataStore.getAllAuctions();
    }

    @Override
    public Auction getAuctionById(String id) {
        return auctionDataStore.findAuctionById(id);
    }

    @Override
    public void placeBid(String auctionId, User user, BigDecimal bidAmount) {
        Auction auction = auctionDataStore.findAuctionById(auctionId);

        if (auction == null) {
            throw new IllegalArgumentException("Auction not found with ID: " + auctionId);
        }

        if (auction.getStatus() != AuctionStatus.ACTIVE) {
            throw new IllegalArgumentException("This auction is not active. You cannot place bids.");
        }

        if (LocalDateTime.now().isAfter(auction.getEndTime())) {
            auction.setStatus(AuctionStatus.CLOSED);
            auctionDataStore.addAuction(auction);
            throw new IllegalArgumentException("This auction has already ended.");
        }

        BigDecimal currentHighestBid = auction.getCurrentHighestBidAmount();
        if (bidAmount.compareTo(currentHighestBid) <= 0) {
            throw new IllegalStateException("Your bid ( " + bidAmount + ") must be higher than the current highest bid of " + currentHighestBid);
        }

        Bid newBid = new Bid(user, bidAmount);
        auction.addBid(newBid);

        for (Bid b : auction.getBids()) {
            System.out.println("SVC:  - Bid Amount: " + b.getAmount() + " by User: " + b.getUser().getUsername());
        }
        BigDecimal newCalculatedHighestBid = auction.getCurrentHighestBidAmount();

        auctionDataStore.addAuction(auction);

        try {
            MapMessage message = jmsContext.createMapMessage();
            message.setString("auctionId", auction.getId());
            message.setString("highestBidderUsername", newBid.getUser().getUsername());
            message.setDouble("newBidAmount", newBid.getAmount().doubleValue());
            message.setString("itemName", auction.getItem().getName());

            jmsContext.createProducer().send(auctionTopic, message);
            System.out.println("JMS Message sent for auction: " + auction.getId());

        } catch (JMSException e) {
            System.err.println("Error sending JMS message: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public BigDecimal calculateNextMinimumBid(String auctionId) {
        Auction auction = auctionDataStore.findAuctionById(auctionId);
        if (auction == null) {
            throw new IllegalArgumentException("Auction not found with ID: " + auctionId);
        }

        BigDecimal currentHighestBid = auction.getCurrentHighestBidAmount();
        BigDecimal increment = currentHighestBid.multiply(new BigDecimal("0.05"));
        BigDecimal nextBid = currentHighestBid.add(increment);
        return nextBid.divide(new BigDecimal(10)).setScale(0, RoundingMode.UP).multiply(new BigDecimal(10));
    }

    @Override
    @Schedule(hour = "*", minute = "*/1", second = "0", persistent = false, info = "Auction Status Update Timer")
    public void updateAuctionStatuses() {
        System.out.println("TIMER_SVC_STATUS_UPDATE: Running [updateAuctionStatusesScheduled] at " + LocalDateTime.now());
        Collection<Auction> allAuctions = auctionDataStore.getAllAuctions();
        LocalDateTime currentTime = LocalDateTime.now();

        for (Auction auction : allAuctions) {
            boolean statusChanged = false;
            AuctionStatus originalStatus = auction.getStatus();
            AuctionStatus newStatus = originalStatus;

            if (auction.getStatus() == AuctionStatus.SCHEDULED &&
                    (currentTime.isEqual(auction.getStartTime()) || currentTime.isAfter(auction.getStartTime()))) {

                if (currentTime.isBefore(auction.getEndTime())) {
                    newStatus = AuctionStatus.ACTIVE;
                    statusChanged = true;
                } else {
                    newStatus = AuctionStatus.CLOSED;
                }
            } else if (originalStatus == AuctionStatus.ACTIVE && (currentTime.isEqual(auction.getEndTime()) || currentTime.isAfter(auction.getEndTime()))) {
                newStatus = AuctionStatus.CLOSED;
                statusChanged = true;

                Optional<Bid> highestBidOptional = auction.getHighestBid();
                if (highestBidOptional.isPresent()) {
                    User auctionWinner = highestBidOptional.get().getUser();
                    auction.setWinner(auctionWinner);
                    System.out.println("TIMER_SVC_STATUS_UPDATE: Winner for auction [" + auction.getId() + "] is [" + auctionWinner.getUsername() + "]");
                } else {
                    System.out.println("TIMER_SVC_STATUS_UPDATE: Auction [" + auction.getId() + "] closed with no bids. No winner.");
                }

            }

            if (statusChanged) {
                auction.setStatus(newStatus);
                auctionDataStore.addAuction(auction);
                System.out.println("TIMER_SVC_STATUS_UPDATE: Auction ID [" + auction.getId() +
                        "] status changed from [" + originalStatus +
                        "] to [" + newStatus + "]");

                try {
                    MapMessage message = jmsContext.createMapMessage();
                    message.setString("eventType", "STATUS_UPDATE");
                    message.setString("auctionId", auction.getId());
                    message.setString("newStatus", newStatus.toString());
                    message.setString("itemName", auction.getItem().getName());

                    jmsContext.createProducer().send(auctionTopic, message);
                    System.out.println("TIMER_SVC_STATUS_UPDATE: JMS Message sent for STATUS_UPDATE - Auction ID: " + auction.getId() + ", New Status: " + newStatus);
                } catch (JMSException e) {
                    System.err.println("TIMER_SVC_ERROR: Failed to send STATUS_UPDATE JMS message for auction " + auction.getId());
                    e.printStackTrace();
                }
            }
        }
        System.out.println("TIMER_SVC_STATUS_UPDATE: Finished [updateAuctionStatusesScheduled] at " + LocalDateTime.now());
    }

    @Override
    public List<Auction> getWonAuctionsForUser(String username) {
        if (username == null || username.trim().isEmpty()) {
            return java.util.Collections.emptyList();
        }

        return auctionDataStore.getAllAuctions().stream()
                .filter(auction -> auction.getWinner() != null &&
                        username.equalsIgnoreCase(auction.getWinner().getUsername()))
                .collect(java.util.stream.Collectors.toList());
    }

}
