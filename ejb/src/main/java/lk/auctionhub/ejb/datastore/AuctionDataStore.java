package lk.auctionhub.ejb.datastore;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.Lock;
import jakarta.ejb.LockType;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import lk.auctionhub.core.model.Auction;
import lk.auctionhub.core.model.AuctionStatus;
import lk.auctionhub.core.model.Item;
import lk.auctionhub.core.model.User;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Singleton
@Startup
public class AuctionDataStore {

    private Map<String, Auction> auctions = new ConcurrentHashMap<>();
    private Map<String, User> users = new ConcurrentHashMap<>();

    @PostConstruct
    public void initializeData() {

        addUser(new User("user_one", "pass123"));
        addUser(new User("user_two", "pass456"));
        addUser(new User("user_three", "pass789"));

        Item item1 = new Item("ITEM-001", "Vintage Rolex Watch", "A classic 1980s Rolex Submariner.", new BigDecimal("500000.00"));
        Auction auction1 = new Auction(
                UUID.randomUUID().toString(),
                item1,
                LocalDateTime.now().plusMinutes(10),
                LocalDateTime.now().plusMinutes(70)
        );
        addAuction(auction1);

        Item item2 = new Item("ITEM-002", "Signed Cricket Bat", "A bat signed by the 1996 World Cup winning team.", new BigDecimal("75000.00"));
        Auction auction2 = new Auction(
                UUID.randomUUID().toString(),
                item2,
                LocalDateTime.now().minusMinutes(30),
                LocalDateTime.now().plusMinutes(2)
        );
        auction2.setStatus(AuctionStatus.ACTIVE);
        addAuction(auction2);

        Item item3 = new Item("ITEM-003", "Antique Painting", "A 19th-century oil painting.", new BigDecimal("120000.00"));
        Auction auction3 = new Auction(
                UUID.randomUUID().toString(),
                item3,
                LocalDateTime.now().minusDays(2),
                LocalDateTime.now().minusDays(1)
        );
        auction3.setStatus(AuctionStatus.CLOSED);
        addAuction(auction3);
    }

    @Lock(LockType.WRITE)
    public void addAuction(Auction auction) {
        if (auction == null || auction.getId() == null) {
            System.err.println("STORE_ERROR: Attempted to add a null auction or auction with null ID.");
            return;
        }
        auctions.put(auction.getId(), auction);

        Auction storedAuction = auctions.get(auction.getId());
        if (storedAuction != null) {
            System.out.println("STORE_INFO: Auction ID " + storedAuction.getId() +
                    " put/updated. Highest bid in stored obj: " + storedAuction.getCurrentHighestBidAmount() +
                    ". Total bids: " + storedAuction.getBids().size());
        } else {
            System.err.println("STORE_ERROR: Auction ID " + auction.getId() + " was not found in map immediately after put!");
        }
    }

    @Lock(LockType.READ)
    public Auction findAuctionById(String id) {
        return auctions.get(id);
    }

    @Lock(LockType.READ)
    public Collection<Auction> getAllAuctions() {
        return auctions.values();
    }

    @Lock(LockType.WRITE)
    public void addUser(User user) {
        users.put(user.getUsername().toLowerCase(), user);
    }

    @Lock(LockType.READ)
    public User findUserByUsername(String username) {
        if (username == null) return null;
        return users.get(username.toLowerCase());
    }

    @Lock(LockType.READ)
    public Collection<User> getAllUsers() {
        return users.values();
    }

}
