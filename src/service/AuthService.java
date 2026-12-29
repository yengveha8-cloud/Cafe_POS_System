package service;

import dao.UserDAO;
import model.User;
import util.Session;

import java.sql.SQLException;

public class AuthService {

    private final UserDAO userDAO = new UserDAO();

    /** Returns the User on success, or null if username/password is wrong. */
    public User login(String username, String password) throws SQLException {
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Please enter username and password.");
        }
        User user = userDAO.login(username.trim(), password);
        if (user != null) Session.setCurrentUser(user);
        return user;
    }

    public void logout() { Session.clear(); }
}
