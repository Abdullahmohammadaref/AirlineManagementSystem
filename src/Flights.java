import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
/**
 * Panel for choosing between commercial and cargo flights
 */
public class Flights {
    private JButton backButton;
    private JButton cargoFlightsButton;
    private JPanel panel;
    private JButton commercialFlightsButton;

    public Flights(AirlineManagementSystem airlineManagementSystem) {
        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                airlineManagementSystem.setPreviousPanel();
            }
        });
        cargoFlightsButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                airlineManagementSystem.setCargoFlightsPanel();
            }
        });
        commercialFlightsButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                airlineManagementSystem.setCommercialFlightsPanel();
            }
        });
    }

    public JPanel getPanel() {
        return panel;
    }
}
