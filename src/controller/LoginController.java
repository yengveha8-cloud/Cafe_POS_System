package controller;

import model.User;
import service.AuthService;
import view.DashboardFrame;
import view.LoginFrame;

import java.sql.SQLException;

/** Connects LoginFrame (view) to AuthService (service). */
public class LoginController {

    private final LoginFrame view;
    private final AuthService auth = new AuthService();

    public LoginController(LoginFrame view) {
        this.view = view;
        view.addLoginListener(e -> login());
    }

    public void show() { view.setVisible(true); }

    private void login() {
        try {
            User user = auth.login(view.getUsername(), view.getPassword());
            if (user == null) {
                view.showError("Wrong username or password.");
                view.clearPassword();
                return;
            }
            view.dispose();
            DashboardFrame dashboard = new DashboardFrame(user);
            new DashboardController(dashboard , user);
            dashboard.setVisible(true);
        } catch (IllegalArgumentException ex) {
            view.showError(ex.getMessage());
        } catch (SQLException ex) {
            view.showError("Database error: " + ex.getMessage());
        }
    }
}
