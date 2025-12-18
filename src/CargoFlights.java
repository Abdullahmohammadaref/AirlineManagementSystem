import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDateTime;
import java.util.List;
/**
 * Panel for managing cargo flights and their cargo flight instances
 */
public class CargoFlights {
    private JPanel flightsPanel;
    private JButton backButton;
    private JSplitPane flightsSplitPane;
    private JPanel flightEditPanel;
    private JLabel flightLabel;
    private JComboBox departureAirportComboBox;
    private JComboBox arrivalAirportComboBox;
    private JTextField numberTextField;
    private JButton submitFlightButton;
    private JPanel flightInstancesPanel;
    private JSplitPane flightInstancesSplitPane;
    private JPanel flightInstanceEditPanel;
    private JLabel flightInstanceLabel;
    private JButton flightInstanceSubmitButton;
    private JComboBox aircraftComboBox;
    private JSpinner distanceSpinner;
    private JSpinner departureDateDaySpinner;
    private JSpinner departureDateMonthSpinner;
    private JSpinner departureTimeHourSpinner;
    private JSpinner departureTimeMinuteSpinner;
    private JSpinner arrivalDateDaySpinner;
    private JSpinner arrivalDateMonthSpinner;
    private JSpinner arrivalTimeHourSpinner;
    private JSpinner arrivalTimeMinuteSpinner;
    private JSpinner departureDateYearSpinner;
    private JSpinner arrivalDateYearSpinner;
    private JTable flightInstancesTable;
    private JButton flightInstanceSearchButton;
    private JTextField flightInstanceSearchTextField;
    private JCheckBox flightInstanceSearchByIdCheckBox;
    private JButton flightInstanceDeleteButton;
    private JButton flightInstanceAddNewButton;
    private JTable flightsTable;
    private JButton flightSearchButton;
    private JTextField flightSearchTextField;
    private JCheckBox flightSearchByIdCheckBox;
    private JCheckBox flightSearchByNumberCheckBox;
    private JButton flightDeleteButton;
    private JButton flightAddNewButton;

    private final DefaultTableModel flightsTableModel = new DefaultTableModel(new String[]{"Id", "Number", "Departure Airport", "Arrival airport"}, 0);
    private SubmitAction flightSubmitAction;
    private int selectedFlightRow;
    private final DefaultTableModel flightInstancesTableModel = new DefaultTableModel(new String[]{"Id", "Aircraft", "Distance", "Departure date time", "Arrival date time"}, 0);
    private SubmitAction flightInstanceSubmitAction;
    private int selectedFlightInstanceRow;

    private CargoFlight selectedFlight;
    private CargoFlightInstance selectedFlightInstance;

    private AirlineManagementSystem airlineManagementSystem;

    public CargoFlights(AirlineManagementSystem airlineManagementSystem) {
        this.airlineManagementSystem = airlineManagementSystem;

        flightsTable.setModel(flightsTableModel);
        flightInstancesTable.setModel(flightInstancesTableModel);


        populateData();

        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                airlineManagementSystem.setPreviousPanel();
            }
        });
        flightAddNewButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                flightLabel.setText("Add New");
                submitFlightButton.setText("Add New");
                flightEditPanel.setVisible(true);
                flightInstancesPanel.setVisible(false);
                numberTextField.setText("");
                departureAirportComboBox.setSelectedItem("select");
                arrivalAirportComboBox.setSelectedItem("select");
                flightsSplitPane.setDividerLocation(0.5);
                flightDeleteButton.setEnabled(false);
                flightSubmitAction = SubmitAction.ADD;
                selectedFlight = null;
            }
        });
        flightDeleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                flightsTableModel.removeRow(selectedFlightRow);
                CargoFlight deletedCargoFlight = airlineManagementSystem.removeCargoFlight(selectedFlight);
                JOptionPane.showMessageDialog(flightsPanel, "Flight" + deletedCargoFlight + "deleted successfully!");
                populateData();
            }
        });
        submitFlightButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    String number = numberTextField.getText().strip();


                    if( number.isEmpty() ) {
                        JOptionPane.showMessageDialog(flightsPanel, "Error: Please fill in all mandatory fields.");
                        return;
                    }


                    Airport departureAirport = (Airport) departureAirportComboBox.getSelectedItem();
                    Airport arrivalAirport = (Airport) arrivalAirportComboBox.getSelectedItem();

                    if( departureAirport == null || arrivalAirport == null || departureAirportComboBox.getSelectedItem().equals("select") || arrivalAirportComboBox.getSelectedItem().equals("select")) {
                        JOptionPane.showMessageDialog(flightsPanel, "Error: Please fill in all mandatory fields.");
                        return;
                    }

                    if(flightSubmitAction == SubmitAction.ADD) {
                        synchronized (airlineManagementSystem.getLock()) {
                            CargoFlight cargoFlight = airlineManagementSystem.addNewCargoFlight(number, departureAirport, arrivalAirport);
                            if (cargoFlight == null) {
                                JOptionPane.showMessageDialog(flightsPanel, "Error: Cargo Flight with the same name already exists.");
                            } else {
                                JOptionPane.showMessageDialog(flightsPanel, "Success: New Cargo Flight(" + cargoFlight + ") added.");
                            }
                        }
                    } else if(flightSubmitAction == SubmitAction.UPDATE) {
                        synchronized (airlineManagementSystem.getLock()) {
                            CargoFlight flightSearchNumber = (CargoFlight) airlineManagementSystem.searchFlight("number", number);
                            if (flightSearchNumber == null || flightSearchNumber.equals(selectedFlight)) {
                                selectedFlight.setDepartureAirport(departureAirport);
                                selectedFlight.setArrivalAirport(arrivalAirport);
                                JOptionPane.showMessageDialog(flightsPanel, "Success: Cargo Flight("+ selectedFlight +") data updated.");
                            } else {
                                JOptionPane.showMessageDialog(flightsPanel, "Error: Cargo Flight with the same number already exists");
                            }
                        }
                    }
                    populateData();
                } catch (ClassCastException ex) {
                    JOptionPane.showMessageDialog(flightsPanel, "Error: Please fill in all mandatory fields.");
                }
            }
        });
        flightsTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                super.mouseClicked(e);
                selectedFlightRow = flightsTable.getSelectedRow();
                selectedFlight = airlineManagementSystem.getCargoFlights().get(selectedFlightRow);
                populateSelectedFlightData();
            }
        });




        flightInstanceAddNewButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                flightInstanceLabel.setText("Add New");
                flightInstanceSubmitButton.setText("Add New");
                flightInstanceEditPanel.setVisible(true);


                aircraftComboBox.setSelectedItem("select");

                distanceSpinner.setModel(new SpinnerNumberModel(0.0, 0.0, 9999999, 0.01));
                departureDateDaySpinner.setModel(new SpinnerNumberModel(LocalDateTime.now().getDayOfMonth(), 1, 31, 1));
                departureDateMonthSpinner.setModel(new SpinnerNumberModel(LocalDateTime.now().getMonthValue(), 1, 12, 1));
                departureDateYearSpinner.setModel(new SpinnerNumberModel(LocalDateTime.now().getYear(), 1, 9999999, 1));
                departureTimeHourSpinner.setModel(new SpinnerNumberModel(LocalDateTime.now().getHour(), 0, 23, 1));
                departureTimeMinuteSpinner.setModel(new SpinnerNumberModel(LocalDateTime.now().getMinute(), 0, 59, 1));
                arrivalDateDaySpinner.setModel(new SpinnerNumberModel(LocalDateTime.now().getDayOfMonth(), 1, 31, 1));
                arrivalDateMonthSpinner.setModel(new SpinnerNumberModel(LocalDateTime.now().getMonthValue(), 1, 12, 1));
                arrivalDateYearSpinner.setModel(new SpinnerNumberModel(LocalDateTime.now().getYear(), 1, 99999, 1));
                arrivalTimeHourSpinner.setModel(new SpinnerNumberModel(LocalDateTime.now().getHour(), 0, 23, 1));
                arrivalTimeMinuteSpinner.setModel(new SpinnerNumberModel(LocalDateTime.now().getMinute(), 0, 59, 1));

                flightInstancesSplitPane.setDividerLocation(0.5);
                flightInstanceDeleteButton.setEnabled(false);
                flightInstanceSubmitAction = SubmitAction.ADD;
                selectedFlightInstance = null;
            }
        });
        flightInstanceDeleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                flightInstancesTableModel.removeRow(selectedFlightInstanceRow);
                CargoFlightInstance deletedCargoFlightInstance = selectedFlight.removeCargoFlightInstance(selectedFlightInstance);
                JOptionPane.showMessageDialog(flightInstancesPanel, "Flight Instance" + deletedCargoFlightInstance + "deleted successfully!");
                populateData();
            }
        });


        flightInstancesTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                super.mouseClicked(e);
                selectedFlightInstanceRow = flightInstancesTable.getSelectedRow();
                selectedFlightInstance = selectedFlight.getFlightInstances().get(selectedFlightInstanceRow);
                populateSelectedFlightInstanceData();
            }
        });


        flightInstanceSubmitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    double distanceKm = (Double) distanceSpinner.getValue();
                    int departureDay = (Integer) departureDateDaySpinner.getValue();
                    int departureMonth = (Integer) departureDateMonthSpinner.getValue();
                    int departureYear = (Integer) departureDateYearSpinner.getValue();
                    int departureHour = (Integer) departureTimeHourSpinner.getValue();
                    int departureMinute = (Integer) departureTimeMinuteSpinner.getValue();
                    LocalDateTime departureDate = LocalDateTime.of(departureYear, departureMonth, departureDay, departureHour, departureMinute, 0);
                    int arrivalDay = (Integer) arrivalDateDaySpinner.getValue();
                    int arrivalMonth = (Integer) arrivalDateMonthSpinner.getValue();
                    int arrivalYear = (Integer) arrivalDateYearSpinner.getValue();
                    int arrivalHour = (Integer) arrivalTimeHourSpinner.getValue();
                    int arrivalMinute = (Integer) arrivalTimeMinuteSpinner.getValue();
                    LocalDateTime arrivalDate = LocalDateTime.of(arrivalYear, arrivalMonth, arrivalDay, arrivalHour, arrivalMinute, 0);

                    CargoAircraft aircraft = (CargoAircraft) aircraftComboBox.getSelectedItem();

                    if( aircraft == null || aircraftComboBox.getSelectedItem().equals("select")) {
                        JOptionPane.showMessageDialog(flightInstancesPanel, "Error: Please fill in all mandatory fields.");
                        return;
                    }

                    if(flightInstanceSubmitAction == SubmitAction.ADD) {
                        synchronized (airlineManagementSystem.getLock()) {
                            CargoFlightInstance flightInstance = selectedFlight.addCargoFlightInstance(aircraft, distanceKm, departureDate, arrivalDate);
                            JOptionPane.showMessageDialog(flightInstancesPanel, "Success: New cargo flight instance(" + flightInstance + ") added.");
                        }
                    } else if(flightInstanceSubmitAction == SubmitAction.UPDATE) {
                        synchronized (airlineManagementSystem.getLock()) {
                            selectedFlightInstance.setAircraft(aircraft);
                            selectedFlightInstance.setDistanceKm(distanceKm);
                            selectedFlightInstance.setDepartureDateTime(departureDate);
                            selectedFlightInstance.setArrivalDateTime(arrivalDate);
                            JOptionPane.showMessageDialog(flightInstancesPanel, "Success: Cargo flight instance(" + selectedFlightInstance + ") data updated.");
                        }
                    }
                    populateData();
                } catch (ClassCastException ex) {
                    JOptionPane.showMessageDialog(flightInstancesPanel, "Error: Please fill in all mandatory fields.");
                }
            }
        });

        flightSearchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String input =  flightSearchTextField.getText().strip();
                CargoFlight flight;
                if (flightSearchByIdCheckBox.isSelected()) {
                    try {
                        Integer id = Integer.parseInt(flightSearchTextField.getText());
                        flight = (CargoFlight) airlineManagementSystem.searchFlight("id", id);

                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(flightsPanel, "Error: Please enter a valid integer.");
                        return;
                    }
                } else if (flightSearchByNumberCheckBox.isSelected()) {
                    flight = (CargoFlight) airlineManagementSystem.searchFlight("number", input);
                } else {
                    JOptionPane.showMessageDialog(flightsPanel, "Error: Please select one of the following searching methods available.");
                    return;
                }

                if (flight == null) {
                    JOptionPane.showMessageDialog(flightsPanel, "Error: No flight exist with this id, name, or nationality.");
                } else {
                    selectedFlight = flight;
                    populateSelectedFlightData();
                }
            }
        });
        flightSearchByIdCheckBox.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                super.mouseClicked(e);
                flightSearchByNumberCheckBox.setSelected(false);
            }
        });
        flightSearchByNumberCheckBox.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                super.mouseClicked(e);
                flightSearchByIdCheckBox.setSelected(false);
            }
        });
        flightInstanceSearchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String input =  flightInstanceSearchTextField.getText().strip();
                CargoFlightInstance flightInstance;
                if (flightInstanceSearchByIdCheckBox.isSelected()) {
                    try{
                        Integer id = Integer.parseInt(flightInstanceSearchTextField.getText());
                        flightInstance = (CargoFlightInstance) selectedFlight.searchFlightInstance("id", id);
                    } catch (NumberFormatException ex){
                        JOptionPane.showMessageDialog(flightInstancesPanel, "Error: Please enter a valid integer.");
                        return;
                    }
                } else {
                    JOptionPane.showMessageDialog(flightInstancesPanel, "Error: Please select one of the following searching methods available.");
                    return;
                }

                if (flightInstance == null) {
                    JOptionPane.showMessageDialog(flightInstancesPanel, "Error: No flightInstance exist with this id or name exists in this aircraft("+selectedFlight+").");
                } else {
                    selectedFlightInstance = flightInstance;
                    populateSelectedFlightInstanceData();
                }
            }
        });
    }
    /// Populate the edit panel attributes with the attribute values of the selected/queried object
    private void populateSelectedFlightInstanceData() {
        aircraftComboBox.setSelectedItem(selectedFlightInstance.getAircraft());
        distanceSpinner.setValue(selectedFlightInstance.getDistanceKm());
        departureDateDaySpinner.setValue(selectedFlightInstance.getDepartureDateTime().getDayOfMonth());
        departureDateMonthSpinner.setValue(selectedFlightInstance.getDepartureDateTime().getMonthValue());
        departureDateYearSpinner.setValue(selectedFlightInstance.getDepartureDateTime().getYear());
        departureTimeHourSpinner.setValue(selectedFlightInstance.getDepartureDateTime().getHour());
        departureTimeMinuteSpinner.setValue(selectedFlightInstance.getDepartureDateTime().getMinute());
        arrivalDateDaySpinner.setValue(selectedFlightInstance.getArrivalDateTime().getDayOfMonth());
        arrivalDateMonthSpinner.setValue(selectedFlightInstance.getArrivalDateTime().getMonthValue());
        arrivalDateYearSpinner.setValue(selectedFlightInstance.getArrivalDateTime().getYear());
        arrivalTimeHourSpinner.setValue(selectedFlightInstance.getArrivalDateTime().getHour());
        arrivalTimeMinuteSpinner.setValue(selectedFlightInstance.getArrivalDateTime().getMinute());


        flightInstanceLabel.setText("Update");
        flightInstanceSubmitButton.setText("Update");
        flightInstanceDeleteButton.setEnabled(true);
        flightInstanceEditPanel.setVisible(true);
        flightInstancesSplitPane.setDividerLocation(0.5);
        flightSubmitAction = SubmitAction.UPDATE;

    }
    private void populateSelectedFlightData() {
        numberTextField.setText(selectedFlight.getNumber());

        departureAirportComboBox.setSelectedItem(selectedFlight.getDepartureAirport());
        arrivalAirportComboBox.setSelectedItem(selectedFlight.getArrivalAirport());

        flightLabel.setText("Update");
        submitFlightButton.setText("Update");
        flightDeleteButton.setEnabled(true);
        flightEditPanel.setVisible(true);
        flightInstancesPanel.setVisible(true);
        flightsSplitPane.setDividerLocation(0.5);
        flightSubmitAction = SubmitAction.UPDATE;
        flightInstancesTableModel.setRowCount(0);
        List<CargoFlightInstance> cargoFlightInstances = selectedFlight.getFlightInstances();
        Object [][] data = new Object[cargoFlightInstances.size()][5];
        for (int i = 0; i < cargoFlightInstances.size(); i++) {
            data[i][0] = cargoFlightInstances.get(i).getId();
            data[i][1] = cargoFlightInstances.get(i).getAircraft();
            data[i][2] = cargoFlightInstances.get(i).getDistanceKm();
            data[i][3] = cargoFlightInstances.get(i).getDepartureDateTime();
            data[i][4] = cargoFlightInstances.get(i).getArrivalDateTime();
        }
        for (Object[] row : data) flightInstancesTableModel.addRow(row);
    }

    /// Resets the panel attributes values and refreshes displayed data
    public void populateData() {
        flightDeleteButton.setEnabled(false);
        flightInstanceDeleteButton.setEnabled(false);



        flightEditPanel.setVisible(false);
        flightInstancesPanel.setVisible(false);
        flightInstanceEditPanel.setVisible(false);



        flightSubmitAction = SubmitAction.NONE;
        flightInstanceSubmitAction = SubmitAction.NONE;



        numberTextField.setText("");
        distanceSpinner.setModel(new SpinnerNumberModel(0.0, 0.0, 9999999, 0.01));
        departureDateDaySpinner.setModel(new SpinnerNumberModel(LocalDateTime.now().getDayOfMonth(), 1, 31, 1));
        departureDateMonthSpinner.setModel(new SpinnerNumberModel(LocalDateTime.now().getMonthValue(), 1, 12, 1));
        departureDateYearSpinner.setModel(new SpinnerNumberModel(LocalDateTime.now().getYear(), 1, 9999999, 1));
        departureTimeHourSpinner.setModel(new SpinnerNumberModel(LocalDateTime.now().getHour(), 0, 23, 1));
        departureTimeMinuteSpinner.setModel(new SpinnerNumberModel(LocalDateTime.now().getMinute(), 0, 59, 1));
        arrivalDateDaySpinner.setModel(new SpinnerNumberModel(LocalDateTime.now().getDayOfMonth(), 1, 31, 1));
        arrivalDateMonthSpinner.setModel(new SpinnerNumberModel(LocalDateTime.now().getMonthValue(), 1, 12, 1));
        arrivalDateYearSpinner.setModel(new SpinnerNumberModel(LocalDateTime.now().getYear(), 1, 99999, 1));
        arrivalTimeHourSpinner.setModel(new SpinnerNumberModel(LocalDateTime.now().getHour(), 0, 23, 1));
        arrivalTimeMinuteSpinner.setModel(new SpinnerNumberModel(LocalDateTime.now().getMinute(), 0, 59, 1));

        flightsTableModel.setRowCount(0);
        try{
            List<CargoFlight> cargoFlights = airlineManagementSystem.getCargoFlights();
            Object [][] data = new Object[cargoFlights.size()][4];
            for (int i = 0; i < cargoFlights.size(); i++) {
                data[i][0] = cargoFlights.get(i).getId();
                data[i][1] = cargoFlights.get(i).getNumber();
                data[i][2] = cargoFlights.get(i).getDepartureAirport().getName();
                data[i][3] = cargoFlights.get(i).getArrivalAirport().getName();
            }

            for (Object[] row : data) flightsTableModel.addRow(row);
        }catch (NullPointerException _){
            // Skip adding objects when there is no objects in the list
        }

        try{
            departureAirportComboBox.removeAllItems();
            departureAirportComboBox.addItem("select");
            for (Airport airport : airlineManagementSystem.getAirports()) {
                departureAirportComboBox.addItem(airport);
            }
        }catch (NullPointerException _){
            // Skip adding objects when there is no objects in the list
        }

        try{
            arrivalAirportComboBox.removeAllItems();
            arrivalAirportComboBox.addItem("select");
            for (Airport airport : airlineManagementSystem.getAirports()) {
                arrivalAirportComboBox.addItem(airport);
            }
        }catch (NullPointerException _){
            // Skip adding objects when there is no objects in the list
        }
        try{
            aircraftComboBox.removeAllItems();
            aircraftComboBox.addItem("select");
            for (CargoAircraft cargoAircraft : airlineManagementSystem.getCargoAircrafts()) {
                aircraftComboBox.addItem(cargoAircraft);
            }
        }catch (NullPointerException _){
            // Skip adding objects when there is no objects in the list
        }

    }

    public JPanel getFlightsPanel() {
        return flightsPanel;
    }
}
