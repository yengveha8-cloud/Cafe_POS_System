package controller;

import model.User;
import service.AuthService;
import view.DashboardFrame;
import view.HistoryPanel;
import view.LoginFrame;
import view.PosPanel;
import view.ProductPanel;

/** Handles the Dashboard: logout, and plugs the real panels into the menu slots. */
public class DashboardController {

    private final DashboardFrame view;
    private final AuthService auth = new AuthService();

    public DashboardController(DashboardFrame view, User user) {
        this.view = view;
        view.addLogoutListener(e -> logout());

        // Everyone: POS screen
        PosPanel posPanel = new PosPanel();
        new PosController(posPanel);
        view.setPanel(DashboardFrame.POS, posPanel);

        // ADMIN only
        if (user.isAdmin()) {
            ProductPanel productPanel = new ProductPanel();
            new ProductController(productPanel);
            view.setPanel(DashboardFrame.PRODUCTS, productPanel);

            HistoryPanel historyPanel = new HistoryPanel();
            new HistoryController(historyPanel);
            view.setPanel(DashboardFrame.HISTORY, historyPanel);
        }

        view.showPanel(DashboardFrame.POS);   // always start on the POS screen
    }

    private void logout() {
        if (!view.confirmLogout()) return;
        auth.logout();
        view.dispose();
        new LoginController(new LoginFrame()).show();
    }
}