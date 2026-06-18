package lk.auctionhub.ejb.service;

import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import lk.auctionhub.core.model.User;
import lk.auctionhub.ejb.datastore.AuctionDataStore;

import java.time.LocalDateTime;

@Stateless
public class UserService implements UserServiceLocal {

    @Inject
    private AuctionDataStore dataStore;

    @Override
    public User registerUser(String username, String password) {
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Username and password cannot be empty.");
        }

        String trimmedUsername = username.trim();
        if (dataStore.findUserByUsername(trimmedUsername) != null) {
            throw new IllegalStateException("Username '" + trimmedUsername + "' is already taken. Please choose another.");
        }

        User newUser = new User(trimmedUsername, password);
        dataStore.addUser(newUser);

        System.out.println("User registered: " + newUser.getUsername() + " at " + LocalDateTime.now());
        return newUser;
    }

    @Override
    public User loginUser(String username, String password) {
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Username and password cannot be empty.");
        }

        String trimmedUsername = username.trim();
        User user = dataStore.findUserByUsername(trimmedUsername);

        if (user == null) {
            throw new IllegalStateException("Invalid username or password.");
        }

        if (!user.getPassword().equals(password)) {
            throw new IllegalStateException("Invalid username or password.");
        }

        System.out.println("User logged in: " + user.getUsername() + " at " + LocalDateTime.now());
        return user;
    }

}
