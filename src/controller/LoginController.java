package controller;

import exception.InvalidInputException;
import service.KuliahRepoService;
import view.DashboardFrame;
import view.LoginFrame;

import javax.swing.JOptionPane;

public class LoginController {
    private final KuliahRepoService service;

    public LoginController(KuliahRepoService service) {
        this.service = service;
    }

    public void handleLogin(String nama, String nomorInduk, String role, LoginFrame loginFrame) {
        try {
            service.login(nama, nomorInduk, role);
            loginFrame.dispose();
            DashboardController dashboardController = new DashboardController(service);
            DashboardFrame dashboardFrame = new DashboardFrame(dashboardController);
            dashboardFrame.setVisible(true);
        } catch (InvalidInputException ex) {
            JOptionPane.showMessageDialog(
                    loginFrame,
                    ex.getMessage(),
                    "Validasi Login",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }
}
