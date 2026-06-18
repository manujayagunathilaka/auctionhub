package lk.auctionhub.ejb.events;

import java.io.Serializable;
import java.math.BigDecimal;

public class AuctionUpdateEvent implements Serializable {

    private final String eventType;
    private final String auctionId;
    private final String itemName;

    private final String highestBidderUsername;
    private final BigDecimal newBidAmount;
    private final BigDecimal nextMinimumBid;

    private final String newStatus;

    public AuctionUpdateEvent(String eventType, String auctionId, String itemName, String highestBidderUsername, BigDecimal newBidAmount, BigDecimal nextMinimumBid) {
        this.eventType = eventType;
        this.auctionId = auctionId;
        this.itemName = itemName;
        this.highestBidderUsername = highestBidderUsername;
        this.newBidAmount = newBidAmount;
        this.nextMinimumBid = nextMinimumBid;
        this.newStatus = null;
    }

    public AuctionUpdateEvent(String eventType, String auctionId, String itemName, String newStatus) {
        this.eventType = eventType;
        this.auctionId = auctionId;
        this.itemName = itemName;
        this.newStatus = newStatus;
        this.highestBidderUsername = null;
        this.newBidAmount = null;
        this.nextMinimumBid = null;
    }

    public String getEventType() {
        return eventType;
    }

    public String getAuctionId() {
        return auctionId;
    }

    public String getItemName() {
        return itemName;
    }

    public String getHighestBidderUsername() {
        return highestBidderUsername;
    }

    public BigDecimal getNewBidAmount() {
        return newBidAmount;
    }

    public String getNewStatus() {
        return newStatus;
    }

    public BigDecimal getNextMinimumBid() {
        return nextMinimumBid;
    }

}
