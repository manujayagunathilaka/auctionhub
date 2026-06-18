package lk.auctionhub.ejb.mdb;

import jakarta.ejb.ActivationConfigProperty;
import jakarta.ejb.MessageDriven;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import jakarta.jms.JMSException;
import jakarta.jms.MapMessage;
import jakarta.jms.Message;
import jakarta.jms.MessageListener;
import lk.auctionhub.ejb.events.AuctionUpdateEvent;

import java.math.BigDecimal;
import java.math.RoundingMode;

@MessageDriven(
        activationConfig = {
                @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "jms/AuctionHubTopic"),
                @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "jakarta.jms.Topic")
        }
)
public class AuctionUpdateMDB implements MessageListener {

    @Inject
    private Event<AuctionUpdateEvent> auctionEventNotifier;

    public AuctionUpdateMDB() {
    }

    @Override
    public void onMessage(Message message) {
        System.out.println("MDB: Message received! Type: " + (message != null ? message.getClass().getName() : "null"));
        if (message instanceof MapMessage) {
            MapMessage mapMessage = (MapMessage) message;
            try {
                String eventType = mapMessage.getString("eventType");
                String auctionId = mapMessage.getString("auctionId");
                String itemName = mapMessage.getString("itemName");

                System.out.println("MDB: Received eventType: " + eventType + " for Auction ID: " + auctionId);

                if ("STATUS_UPDATE".equals(eventType)) {
                    String newStatus = mapMessage.getString("newStatus");
                    System.out.println("MDB: Processing STATUS_UPDATE for Auction ID: " + auctionId + ", New Status: " + newStatus);

                    AuctionUpdateEvent eventPayload = new AuctionUpdateEvent(
                            eventType,
                            auctionId,
                            itemName,
                            newStatus
                    );
                    auctionEventNotifier.fire(eventPayload);
                    System.out.println("MDB: Fired AuctionUpdateEvent (STATUS_UPDATE) for Auction ID: " + auctionId);

                } else if ("NEW_BID".equals(eventType)) {
                    String highestBidderUsername = mapMessage.getString("highestBidderUsername");
                    BigDecimal newCurrentHighestBid = new BigDecimal(mapMessage.getString("newBidAmount"));

                    BigDecimal incrementPercentage = new BigDecimal("0.05");
                    BigDecimal calculatedIncrement = newCurrentHighestBid.multiply(incrementPercentage);
                    BigDecimal calculatedNextMinBid = newCurrentHighestBid.add(calculatedIncrement);
                    calculatedNextMinBid = calculatedNextMinBid.divide(new BigDecimal(10), 0, RoundingMode.UP).multiply(new BigDecimal(10));

                    System.out.println("MDB: Processing NEW_BID for Auction ID: " + auctionId +
                            ", New Bid: " + newCurrentHighestBid +
                            ", Next Min Bid: " + calculatedNextMinBid +
                            ", By: " + highestBidderUsername);

                    AuctionUpdateEvent eventPayload = new AuctionUpdateEvent(
                            eventType,
                            auctionId,
                            itemName,
                            highestBidderUsername,
                            newCurrentHighestBid,
                            calculatedNextMinBid
                    );
                    auctionEventNotifier.fire(eventPayload);
                    System.out.println("MDB: Fired AuctionUpdateEvent (NEW_BID) for Auction ID: " + auctionId);
                } else {
                    System.out.println("MDB: eventType not specified or unknown, assuming NEW_BID for Auction ID: " + auctionId);
                    String highestBidderUsername = mapMessage.getString("highestBidderUsername");
                    BigDecimal newCurrentHighestBid = new BigDecimal(mapMessage.getString("newBidAmount"));

                    BigDecimal incrementPercentage = new BigDecimal("0.05");
                    BigDecimal calculatedIncrement = newCurrentHighestBid.multiply(incrementPercentage);
                    BigDecimal calculatedNextMinBid = newCurrentHighestBid.add(calculatedIncrement);
                    calculatedNextMinBid = calculatedNextMinBid.divide(new BigDecimal(10), 0, RoundingMode.UP).multiply(new BigDecimal(10));

                    AuctionUpdateEvent eventPayload = new AuctionUpdateEvent(
                            "NEW_BID",
                            auctionId,
                            itemName,
                            highestBidderUsername,
                            newCurrentHighestBid,
                            calculatedNextMinBid
                    );
                    auctionEventNotifier.fire(eventPayload);
                    System.out.println("MDB: Fired AuctionUpdateEvent (Fallback NEW_BID) for Auction ID: " + auctionId);
                }

            } catch (JMSException e) {
                System.err.println("MDB_ERROR: Error processing JMS message: " + e.getMessage());
                e.printStackTrace();
            }
        } else {
            System.out.println("MDB: Received message of unknown type: " + message.getClass().getName());
        }
    }

}
