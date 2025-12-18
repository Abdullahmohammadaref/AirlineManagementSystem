import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
/**
 * Panel for choosing between commercial and cargo aircrafts
 */
public class Aircrafts {
    private JPanel panel;
        private JButton commercialButton;
        private JButton manufacturersButton;
        private JButton cargoButton;
        private JButton backButton;


    public Aircrafts(AirlineManagementSystem airlineManagementSystem) {

        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                airlineManagementSystem.setPreviousPanel();
            }
        });

        commercialButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                airlineManagementSystem.setCommercialAircraftsPanel();
            }
        });
        cargoButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                airlineManagementSystem.setCargoAircraftsPanel();
            }
        });
        manufacturersButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                airlineManagementSystem.setManufacturersPanel();
            }
        });
    }

    public JPanel getPanel() {
        return panel;
    }
}
