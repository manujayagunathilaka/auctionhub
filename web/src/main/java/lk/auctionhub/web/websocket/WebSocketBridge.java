package lk.auctionhub.web.websocket;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import lk.auctionhub.ejb.events.AuctionUpdateEvent;

import java.math.BigDecimal;

@ApplicationScoped
public class WebSocketBridge {

    public void onAuctionActivity(@Observes AuctionUpdateEvent event) {
        System.out.println("WebSocketBridge: Received AuctionUpdateEvent for Auction ID: " + event.getAuctionId());

        String auctionId = event.getAuctionId();
        String itemName = event.getItemName();
        String jsonUpdate;

        if ("NEW_BID".equals(event.getEventType())) {
            String highestBidderUsername = event.getHighestBidderUsername();
            BigDecimal newBidAmount = event.getNewBidAmount();
            BigDecimal nextMinimumBid = event.getNextMinimumBid();

            jsonUpdate = String.format(
                    "{\"eventType\":\"NEW_BID\", \"auctionId\":\"%s\", \"highestBidderUsername\":\"%s\", \"newBidAmount\":%.2f, \"itemName\":\"%s\", \"nextMinimumBid\":%.0f}",
                    escapeJson(auctionId),
                    escapeJson(highestBidderUsername),
                    newBidAmount.doubleValue(),
                    escapeJson(itemName),
                    nextMinimumBid.doubleValue()
            );
        } else if ("STATUS_UPDATE".equals(event.getEventType())) {
            String newStatus = event.getNewStatus();
            jsonUpdate = String.format(
                    "{\"eventType\":\"STATUS_UPDATE\", \"auctionId\":\"%s\", \"newStatus\":\"%s\", \"itemName\":\"%s\"}",
                    escapeJson(auctionId),
                    escapeJson(newStatus),
                    escapeJson(itemName)
            );
        } else {
            System.err.println("WebSocketBridge: Unknown event type received: " + event.getEventType());
            return;
        }

        System.out.println("WebSocketBridge: Broadcasting JSON: " + jsonUpdate);
        AuctionSocketServer.sendAuctionUpdate(auctionId, jsonUpdate);
    }

    private String escapeJson(String value) {
        if (value == null) return "";
        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\b", "\\b")
                .replace("\f", "\\f")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

}
