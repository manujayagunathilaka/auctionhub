package lk.auctionhub.core.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

public class Auction implements Serializable {

    private String id;
    private Item item;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private AuctionStatus status;
    private List<Bid> bids;
    private User winner;

    public Auction() {
    }

    public Auction(String id, Item item, LocalDateTime startTime, LocalDateTime endTime) {
        this.id = id;
        this.item = item;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = AuctionStatus.SCHEDULED;
        this.bids = new CopyOnWriteArrayList<>();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Item getItem() {
        return item;
    }

    public void setItem(Item item) {
        this.item = item;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public AuctionStatus getStatus() {
        return status;
    }

    public void setStatus(AuctionStatus status) {
        this.status = status;
    }

    public List<Bid> getBids() {
        return bids;
    }

    public void addBid(Bid bid) {
        this.bids.add(bid);
    }

    public User getWinner() {
        return winner;
    }

    public void setWinner(User winner) {
        this.winner = winner;
    }

    public Optional<Bid> getHighestBid() {

        if (bids == null || bids.isEmpty()) {
            return Optional.empty();
        }

        Bid highestSoFar = bids.get(0);

        for (int i = 1; i < bids.size(); i++) {
            Bid currentBidInLoop = bids.get(i);
            if (currentBidInLoop.getAmount().compareTo(highestSoFar.getAmount()) > 0) {
                highestSoFar = currentBidInLoop;
            }
        }
        return Optional.of(highestSoFar);

    }

    public BigDecimal getCurrentHighestBidAmount() {
        return getHighestBid()
                .map(Bid::getAmount)
                .orElse(item != null ? item.getBasePrice() : BigDecimal.ZERO);
    }

    public java.util.Date getStartTimeAsDate() {
        if (this.startTime == null) {
            return null;
        }
        return java.util.Date.from(this.startTime.atZone(java.time.ZoneId.systemDefault()).toInstant());
    }

    public java.util.Date getEndTimeAsDate() {
        if (this.endTime == null) {
            return null;
        }
        return java.util.Date.from(this.endTime.atZone(java.time.ZoneId.systemDefault()).toInstant());
    }

}
