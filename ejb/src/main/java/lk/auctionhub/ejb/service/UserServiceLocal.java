package lk.auctionhub.ejb.service;

import jakarta.ejb.Local;
import lk.auctionhub.core.model.User;

@Local
public interface UserServiceLocal {

    User registerUser(String username, String password);

    User loginUser(String username, String password);

}
