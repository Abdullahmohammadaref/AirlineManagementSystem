import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
/**
 * Panel for choosing between employee panels
 */
public class Employees {
    private JPanel panel;
        private JButton backButton;
        private JButton pilotsButton;
        private JButton flightAttendantsButton;


    public Employees(AirlineManagementSystem airlineManagementSystem) {
        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                airlineManagementSystem.setPreviousPanel();
            }
        });
        pilotsButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                airlineManagementSystem.setPilotsPanel();
            }
        });
        flightAttendantsButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                airlineManagementSystem.setFlightAttendantsPanel();
            }
        });
    }

    public JPanel getPanel() {
        return panel;
    }
}
