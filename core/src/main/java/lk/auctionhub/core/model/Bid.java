package lk.auctionhub.core.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Bid implements Serializable {

    private User user;
    private BigDecimal amount;
    private LocalDateTime bidTime;

    public Bid() {
    }

    public Bid(User user, BigDecimal amount) {
        this.user = user;
        this.amount = amount;
        this.bidTime = LocalDateTime.now();
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public LocalDateTime getBidTime() {
        return bidTime;
    }

    public void setBidTime(LocalDateTime bidTime) {
        this.bidTime = bidTime;
    }

    public java.util.Date getBidTimeAsDate() {
        if (this.bidTime == null) {
            return null;
        }
        return java.util.Date.from(this.bidTime.atZone(java.time.ZoneId.systemDefault()).toInstant());
    }

}
