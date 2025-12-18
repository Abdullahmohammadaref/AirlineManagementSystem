import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * MainMeny panel containing a bunch of buttons that lead to other panels
 */
public class MainMenu {
    private JPanel panel;
        private JButton airportsButton;
        private JButton flightsButton;
        private JButton aircraftsButton;
        private JButton employeesButton;
    private JButton passengersAndBookingsButton;
    private JButton countriesButton;
    private JButton languagesButton;


    public MainMenu(AirlineManagementSystem airlineManagementSystem) {

        airportsButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                airlineManagementSystem.setAirportsPanel();
            }
        });
        aircraftsButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                airlineManagementSystem.setAircraftsPanel();
            }
        });
        employeesButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                airlineManagementSystem.setEmployeesPanel();
            }
        });
        flightsButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                airlineManagementSystem.setFlightsPanel();
            }
        });
        passengersAndBookingsButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                airlineManagementSystem.setPassengersPanel();
            }
        });
        countriesButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                airlineManagementSystem.setCountriesPanel();
            }
        });
        languagesButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                airlineManagementSystem.setLanguagesPanel();
            }
        });
    }

    public JPanel getPanel() {
        return panel;
    }
}
