package lk.auctionhub.web.websocket;

import jakarta.websocket.*;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;

import java.io.IOException;
import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@ServerEndpoint("/auctionUpdates/{auctionId}")
public class AuctionSocketServer {

    private static Map<String, Set<Session>> auctionSubscribers = new ConcurrentHashMap<>();

    @OnOpen
    public void onOpen(Session session, @PathParam("auctionId") String auctionId) {
        System.out.println("WebSocket: Client connected for auction " + auctionId + ", Session ID: " + session.getId());
        auctionSubscribers.computeIfAbsent(auctionId, k -> Collections.synchronizedSet(new HashSet<>())).add(session);
        System.out.println("WebSocket: Total subscribers for auction " + auctionId + ": " + auctionSubscribers.get(auctionId).size());
    }

    @OnMessage
    public void onMessage(String message, Session session, @PathParam("auctionId") String auctionId) {

        System.out.println("WebSocket: Message received from client for auction " + auctionId + " (Session: " + session.getId() + "): " + message);

    }

    @OnClose
    public void onClose(Session session, @PathParam("auctionId") String auctionId, CloseReason closeReason) {
        System.out.println("WebSocket: Client disconnected for auction " + auctionId + ", Session ID: " + session.getId() + ", Reason: " + closeReason.getReasonPhrase());
        Set<Session> subscribers = auctionSubscribers.get(auctionId);
        if (subscribers != null) {
            subscribers.remove(session);
            if (subscribers.isEmpty()) {
                auctionSubscribers.remove(auctionId);
            }
        }
        System.out.println("WebSocket: Total subscribers for auction " + auctionId + " after disconnect: " + (subscribers != null ? subscribers.size() : 0));
    }

    @OnError
    public void onError(Session session, @PathParam("auctionId") String auctionId, Throwable error) {
        System.err.println("WebSocket: Error for auction " + auctionId + ", Session ID: " + session.getId());
        error.printStackTrace();
        Set<Session> subscribers = auctionSubscribers.get(auctionId);
        if (subscribers != null) {
            subscribers.remove(session);
            if (subscribers.isEmpty()) {
                auctionSubscribers.remove(auctionId);
            }
        }
    }

    public static void sendAuctionUpdate(String auctionId, String message) {
        Set<Session> subscribers = auctionSubscribers.get(auctionId);
        if (subscribers != null && !subscribers.isEmpty()) {
            System.out.println("WebSocket: Broadcasting update for auction " + auctionId + " to " + subscribers.size() + " subscribers. Message: " + message);
            for (Session session : subscribers) {
                try {
                    if (session.isOpen()) {
                        session.getBasicRemote().sendText(message);
                    } else {
                        subscribers.remove(session);
                        if (subscribers.isEmpty()) {
                            auctionSubscribers.remove(auctionId);
                        }
                    }
                } catch (IOException e) {
                    System.err.println("WebSocket: Error sending message to session " + session.getId() + " for auction " + auctionId);
                    e.printStackTrace();
                    subscribers.remove(session);
                    if (subscribers.isEmpty()) {
                        auctionSubscribers.remove(auctionId);
                    }
                }
            }
        } else {
            System.out.println("WebSocket: No subscribers for auction " + auctionId + " to send update: " + message);
        }
    }

}
