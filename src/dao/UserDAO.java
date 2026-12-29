package dao;

import config.DBConnection;
import model.User;
import util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDAO {

    /** Returns the User if username and password are correct, otherwise null. */
    public User login(String username, String password) throws SQLException {
        String sql = "SELECT user_id, username, salt, password_hash, full_name, role "
                   + "FROM users WHERE username = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String salt = rs.getString("salt");
                    String storedHash = rs.getString("password_hash");
                    if (PasswordUtil.verify(salt, password, storedHash)) {
                        return new User(rs.getInt("user_id"), rs.getString("username"),
                                        rs.getString("full_name"), rs.getString("role"));
                    }
                }
            }
        }
        return null;
    }
}
