import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.*;

import java.time.LocalDateTime;
import java.util.List;
/**
 * Panel for managing commercial flights, their commercial flight instances and the fares of these instances.
 */
public class CommercialFlights {
    private JPanel flightsPanel;
    private JButton backButton;
    private JButton flightDeleteButton;
    private JButton flightAddNewButton;
    private JTable flightsTable;
    private JComboBox departureAirportComboBox;
    private JComboBox arrivalAirportComboBox;
    private JTextField numberTextField;
    private JButton submitFlightButton;
    private JSplitPane flightsSplitPane;
    private JPanel flightEditPanel;
    private JLabel flightLabel;
    private JTable flightInstancesTable;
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
    private JButton flightInstanceAddNewButton;
    private JButton fareAddNewButton;
    private JTable faresTabel;
    private JButton fareDeleteButton;
    private JTextField nameTextField;
    private JButton fareSubmitButton;
    private JLabel flightInstanceLabel;
    private JLabel fareLabel;
    private JButton flightInstanceDeleteButton;
    private JButton flightInstanceSubmitButton;
    private JPanel flightInstancesPanel;
    private JSplitPane flightInstancesSplitPane;
    private JPanel flightInstanceEditPanel;
    private JPanel faresPanel;
    private JSplitPane faresSplitPane;
    private JPanel fareEditPanel;
    private JCheckBox accessToLoungeCheckBox;
    private JCheckBox refundableCheckBox;
    private JCheckBox accessToPriorityBoardingCheckBox;
    private JCheckBox freeMealIncludedCheckBox;
    private JSpinner baggageAllowanceKgSpinner;
    private JSpinner carryOnAllowanceKgSpinner;
    private JComboBox cabinComboBox;
    private JButton flightSearchButton;
    private JTextField flightSearchTextField;
    private JCheckBox flightSearchByIdCheckBox;
    private JButton flightInstanceSearchButton;
    private JTextField flightInstanceSearchTextField;
    private JCheckBox flightInstanceSearchByIdCheckBox;
    private JCheckBox fareSearchByNameCheckBox;
    private JButton fareSearchButton;
    private JTextField fareSearchTextField;
    private JCheckBox fareSearchByIdCheckBox;
    private JCheckBox flightSearchByNumberCheckBox;
    private final DefaultTableModel flightsTableModel = new DefaultTableModel(new String[]{"Id", "Number", "Departure Airport", "Arrival airport"}, 0);
    private SubmitAction flightSubmitAction;
    private int selectedFlightRow;
    private final DefaultTableModel flightInstancesTableModel = new DefaultTableModel(new String[]{"Id", "Aircraft", "Distance", "Departure date time", "Arrival date time"}, 0);
    private SubmitAction flightInstanceSubmitAction;
    private int selectedFlightInstanceRow;
    private final DefaultTableModel faresTableModel = new DefaultTableModel(new String[]{"id", "Name", "Cabin", "Baggage Allowance (Kg)", "Carry On Allowance (Kg)", "Access To Lounge", "Refundable", "Access To Priority Boarding", "Free Meal Included"}, 0);
    private SubmitAction fareSubmitAction;
    private int selectedFareRow;
    private CommercialFlight selectedFlight;
    private CommercialFlightInstance selectedFlightInstance;
    private Fare selectedFare;
    private AirlineManagementSystem airlineManagementSystem;


    public CommercialFlights(AirlineManagementSystem airlineManagementSystem) {

        this.airlineManagementSystem = airlineManagementSystem;

        flightsTable.setModel(flightsTableModel);
        flightInstancesTable.setModel(flightInstancesTableModel);
        faresTabel.setModel(faresTableModel);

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
                faresPanel.setVisible(false);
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
                CommercialFlight deletedCommercialFlight = airlineManagementSystem.removeCommercialFlight(selectedFlight);
                JOptionPane.showMessageDialog(flightsPanel, "Flight" + deletedCommercialFlight + "deleted successfully!");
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
                            CommercialFlight commercialFlight = airlineManagementSystem.addNewCommercialFlight(number, departureAirport, arrivalAirport);
                            if (commercialFlight == null) {
                                JOptionPane.showMessageDialog(flightsPanel, "Error: Commercial Flight with the same name already exists.");
                            } else {
                                JOptionPane.showMessageDialog(flightsPanel, "Success: New Commercial Flight(" + commercialFlight + ") added.");
                            }
                        }
                    } else if(flightSubmitAction == SubmitAction.UPDATE) {
                        synchronized (airlineManagementSystem.getLock()) {
                            CommercialFlight flightSearchNumber = (CommercialFlight) airlineManagementSystem.searchFlight("number", number);
                            if (flightSearchNumber == null || flightSearchNumber.equals(selectedFlight)) {
                                selectedFlight.setDepartureAirport(departureAirport);
                                selectedFlight.setArrivalAirport(arrivalAirport);
                                JOptionPane.showMessageDialog(flightsPanel, "Success: Commercial Flight("+ selectedFlight +") data updated.");
                            } else {
                                JOptionPane.showMessageDialog(flightsPanel, "Error: Commercial Flight with the same number already exists");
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
                selectedFlight = airlineManagementSystem.getCommercialFlights().get(selectedFlightRow);
                populateSelectedFlightData();
            }
        });




        flightInstanceAddNewButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                flightInstanceLabel.setText("Add New");
                flightInstanceSubmitButton.setText("Add New");
                flightInstanceEditPanel.setVisible(true);
                faresPanel.setVisible(false);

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
                CommercialFlightInstance deletedCommercialFlightInstance = selectedFlight.removeCommercialFlightInstance(selectedFlightInstance);
                JOptionPane.showMessageDialog(flightInstancesPanel, "Flight Instance" + deletedCommercialFlightInstance + "deleted successfully!");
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

                    CommercialAircraft aircraft = (CommercialAircraft) aircraftComboBox.getSelectedItem();

                    if( aircraft == null || aircraftComboBox.getSelectedItem().equals("select")) {
                        JOptionPane.showMessageDialog(flightInstancesPanel, "Error: Please fill in all mandatory fields.");
                        return;
                    }

                    if(flightInstanceSubmitAction == SubmitAction.ADD) {
                        synchronized (airlineManagementSystem.getLock()) {
                            CommercialFlightInstance flightInstance = selectedFlight.addCommercialFlightInstance(aircraft, distanceKm, departureDate, arrivalDate);
                            JOptionPane.showMessageDialog(flightInstancesPanel, "Success: New commercial flight instance(" + flightInstance + ") added.");
                        }
                    } else if(flightInstanceSubmitAction == SubmitAction.UPDATE) {
                        synchronized (airlineManagementSystem.getLock()) {
                            selectedFlightInstance.setAircraft(aircraft);
                            selectedFlightInstance.setDistanceKm(distanceKm);
                            selectedFlightInstance.setDepartureDateTime(departureDate);
                            selectedFlightInstance.setArrivalDateTime(arrivalDate);
                            JOptionPane.showMessageDialog(flightInstancesPanel, "Success: Commercial flight instance(" + selectedFlightInstance + ") data updated.");
                        }
                    }
                    populateData();
                } catch (ClassCastException ex) {
                    JOptionPane.showMessageDialog(flightInstancesPanel, "Error: Please fill in all mandatory fields.");
                }
            }
        });

        fareAddNewButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                fareLabel.setText("Add New");
                fareSubmitButton.setText("Add New");
                fareEditPanel.setVisible(true);

                nameTextField.setText("");
                accessToLoungeCheckBox.setSelected(false);
                refundableCheckBox.setSelected(false);
                accessToPriorityBoardingCheckBox.setSelected(false);
                freeMealIncludedCheckBox.setSelected(false);
                baggageAllowanceKgSpinner.setModel(new  SpinnerNumberModel(0.0, 0.0, 9999999, 0.01));
                carryOnAllowanceKgSpinner.setModel(new  SpinnerNumberModel(0.0, 0.0, 9999999, 0.01));
                cabinComboBox.setSelectedItem("select");

                faresSplitPane.setDividerLocation(0.5);
                fareDeleteButton.setEnabled(false);
                fareSubmitAction = SubmitAction.ADD;
                selectedFare = null;
            }
        });
        fareDeleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                faresTableModel.removeRow(selectedFareRow);
                Fare deletedFare = selectedFlightInstance.removeFare(selectedFare);
                JOptionPane.showMessageDialog(faresPanel, "Fare" + deletedFare + "deleted successfully!");
                populateData();
            }
        });

        faresTabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                super.mouseClicked(e);
                selectedFareRow = faresTabel.getSelectedRow();
                selectedFare = selectedFlightInstance.getFares().get(selectedFareRow);
                populateSelectedFareData();
            }
        });
        fareSubmitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    Double baggageAllowance = (Double) baggageAllowanceKgSpinner.getValue();
                    Double carryOnAllowance = (Double) carryOnAllowanceKgSpinner.getValue();
                    String name = nameTextField.getText().strip();
                    boolean accessToLounge = accessToLoungeCheckBox.isSelected();
                    boolean isRefundable = refundableCheckBox.isSelected();
                    boolean accessToPriorityBoarding = accessToPriorityBoardingCheckBox.isSelected();
                    boolean freeMealIncluded = freeMealIncludedCheckBox.isSelected();

                    if( name.isEmpty()) {
                        JOptionPane.showMessageDialog(faresPanel, "Error: Please fill in all mandatory fields.");
                        return;
                    }

                    Cabin cabin = (Cabin) cabinComboBox.getSelectedItem();
                    if( cabin == null || cabinComboBox.getSelectedItem().equals("select")) {
                        JOptionPane.showMessageDialog(faresPanel, "Error: Please fill in all mandatory fields.");
                        return;
                    }



                    if(fareSubmitAction == SubmitAction.ADD) {
                        synchronized (airlineManagementSystem.getLock()) {
                            Fare fare = selectedFlightInstance.addFare(name, accessToLounge, baggageAllowance, carryOnAllowance, isRefundable, accessToPriorityBoarding, freeMealIncluded, cabin);
                            if (fare == null) {
                                JOptionPane.showMessageDialog(faresPanel, "Error: Fare with the same name already exists.");
                            } else {
                                JOptionPane.showMessageDialog(faresPanel, "Success: New fare(" + fare + ") added.");
                            }
                        }
                    } else if(fareSubmitAction == SubmitAction.UPDATE) {

                        synchronized (airlineManagementSystem.getLock()) {
                            Fare fareSearchRowAndColumn = selectedFlightInstance.searchFare("name", name);
                            if (fareSearchRowAndColumn == null || fareSearchRowAndColumn.equals(selectedFare)) {
                                selectedFare.setName(name);
                                selectedFare.setAccessToLounge(accessToLounge);
                                selectedFare.setBaggageAllowanceInKg(baggageAllowance);
                                selectedFare.setCarryOnAllowanceInKg(carryOnAllowance);
                                selectedFare.setRefundable(isRefundable);
                                selectedFare.setAccessToPriorityBoarding(accessToPriorityBoarding);
                                selectedFare.setFreeMealIncluded(freeMealIncluded);
                                selectedFare.setCabin(cabin);
                                JOptionPane.showMessageDialog(faresPanel, "Success: Fare("+ selectedFare +") data updated.");
                            } else {
                                JOptionPane.showMessageDialog(faresPanel, "Error: Fare with the same name already exists.");
                            }
                        }
                    }
                    populateData();
                } catch (ClassCastException ex) {
                    JOptionPane.showMessageDialog(faresPanel, "Error: Please fill in all mandatory fields.");
                }
            }
        });
        flightSearchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String input =  flightSearchTextField.getText().strip();
                CommercialFlight flight;
                if (flightSearchByIdCheckBox.isSelected()) {
                    try {
                        Integer id = Integer.parseInt(flightSearchTextField.getText());
                        flight = (CommercialFlight) airlineManagementSystem.searchFlight("id", id);

                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(flightsPanel, "Error: Please enter a valid integer.");
                        return;
                    }
                } else if (flightSearchByNumberCheckBox.isSelected()) {
                    flight = (CommercialFlight) airlineManagementSystem.searchFlight("number", input);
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
                CommercialFlightInstance flightInstance;
                if (flightInstanceSearchByIdCheckBox.isSelected()) {
                    try{
                        Integer id = Integer.parseInt(flightInstanceSearchTextField.getText());
                        flightInstance = (CommercialFlightInstance) selectedFlight.searchFlightInstance("id", id);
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
        fareSearchByIdCheckBox.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                super.mouseClicked(e);
                fareSearchByNameCheckBox.setSelected(false);
            }
        });
        fareSearchByNameCheckBox.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                super.mouseClicked(e);
                fareSearchByIdCheckBox.setSelected(false);
            }
        });
        fareSearchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String input =  fareSearchTextField.getText().strip();
                Fare fare;
                if (fareSearchByIdCheckBox.isSelected()) {
                    try {
                        Integer id = Integer.parseInt(fareSearchTextField.getText());
                        fare = selectedFlightInstance.searchFare("id", id);
                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(faresPanel, "Error: Please enter a valid integer.");
                        return;
                    }
                } else if (fareSearchByNameCheckBox.isSelected()) {
                    fare = selectedFlightInstance.searchFare("name", input);
                } else {
                    JOptionPane.showMessageDialog(faresPanel, "Error: Please select one of the following searching methods available.");
                    return;
                }

                if (fare == null) {
                    JOptionPane.showMessageDialog(faresPanel, "Error: No fare exist with this id or name.");
                } else {
                    selectedFare = fare;
                    populateSelectedFareData();
                }
            }
        });
    }
    /// Populate the edit panel attributes with the attribute values of the selected/queried object
    private void populateSelectedFareData() {
        nameTextField.setText(selectedFare.getName());
        accessToLoungeCheckBox.setSelected(selectedFare.isAccessToLounge());
        refundableCheckBox.setSelected(selectedFare.isRefundable());
        accessToPriorityBoardingCheckBox.setSelected(selectedFare.isAccessToPriorityBoarding());
        freeMealIncludedCheckBox.setSelected(selectedFare.isFreeMealIncluded());
        baggageAllowanceKgSpinner.setValue(selectedFare.getBaggageAllowanceInKg());
        carryOnAllowanceKgSpinner.setValue(selectedFare.getCarryOnAllowanceInKg());
        cabinComboBox.setSelectedItem(selectedFare.getCabin());

        fareLabel.setText("Update");
        fareSubmitButton.setText("Update");
        fareEditPanel.setVisible(true);
        fareDeleteButton.setEnabled(true);
        faresSplitPane.setDividerLocation(0.5);
        fareSubmitAction = SubmitAction.UPDATE;
    }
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
        faresPanel.setVisible(true);
        flightInstancesSplitPane.setDividerLocation(0.5);
        flightSubmitAction = SubmitAction.UPDATE;

        faresTableModel.setRowCount(0);
        List<Fare> fares = selectedFlightInstance.getFares();
        Object [][] data = new Object[fares.size()][9];
        for (int i = 0; i < fares.size(); i++) {
            data[i][0] = fares.get(i).getId();
            data[i][1] = fares.get(i).getName();
            data[i][2] = fares.get(i).getCabin();
            data[i][3] = fares.get(i).getBaggageAllowanceInKg();
            data[i][4] = fares.get(i).getCarryOnAllowanceInKg();
            data[i][5] = fares.get(i).isAccessToLounge();
            data[i][6] = fares.get(i).isRefundable();
            data[i][7] = fares.get(i).isAccessToPriorityBoarding();
            data[i][8] = fares.get(i).isFreeMealIncluded();
        }
        for (Object[] row : data) faresTableModel.addRow(row);

        cabinComboBox.removeAllItems();
        cabinComboBox.addItem("select");

        CommercialAircraft aircraft = (CommercialAircraft) selectedFlightInstance.getAircraft();
        if (aircraft != null) {
            for (Cabin cabin : aircraft.getCabins()) {
                cabinComboBox.addItem(cabin);
            }
        }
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
        List<CommercialFlightInstance> commercialFlightInstances = selectedFlight.getFlightInstances();
        Object [][] data = new Object[commercialFlightInstances.size()][5];
        for (int i = 0; i < commercialFlightInstances.size(); i++) {
            data[i][0] = commercialFlightInstances.get(i).getId();
            data[i][1] = commercialFlightInstances.get(i).getAircraft();
            data[i][2] = commercialFlightInstances.get(i).getDistanceKm();
            data[i][3] = commercialFlightInstances.get(i).getDepartureDateTime();
            data[i][4] = commercialFlightInstances.get(i).getArrivalDateTime();
        }
        for (Object[] row : data) flightInstancesTableModel.addRow(row);
    }

    /// Resets the panel attributes values and refreshes displayed data
    public void populateData() {
        flightDeleteButton.setEnabled(false);
        flightInstanceDeleteButton.setEnabled(false);
        fareDeleteButton.setEnabled(false);


        flightEditPanel.setVisible(false);
        flightInstancesPanel.setVisible(false);
        flightInstanceEditPanel.setVisible(false);
        faresPanel.setVisible(false);
        fareEditPanel.setVisible(false);


        flightSubmitAction = SubmitAction.NONE;
        flightInstanceSubmitAction = SubmitAction.NONE;
        fareSubmitAction = SubmitAction.NONE;

        selectedFlight = null;
        selectedFlightInstance = null;
        selectedFare = null;

        numberTextField.setText("");
        nameTextField.setText("");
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
        baggageAllowanceKgSpinner.setModel(new  SpinnerNumberModel(0.0, 0.0, 9999999, 0.01));
        carryOnAllowanceKgSpinner.setModel(new  SpinnerNumberModel(0.0, 0.0, 9999999, 0.01));
        accessToLoungeCheckBox.setSelected(false);
        refundableCheckBox.setSelected(false);
        accessToPriorityBoardingCheckBox.setSelected(false);
        freeMealIncludedCheckBox.setSelected(false);

        flightsTableModel.setRowCount(0);
        try{
            List<CommercialFlight> commercialFlights = airlineManagementSystem.getCommercialFlights();
            Object [][] data = new Object[commercialFlights.size()][4];
            for (int i = 0; i < commercialFlights.size(); i++) {
                data[i][0] = commercialFlights.get(i).getId();
                data[i][1] = commercialFlights.get(i).getNumber();
                data[i][2] = commercialFlights.get(i).getDepartureAirport().getName();
                data[i][3] = commercialFlights.get(i).getArrivalAirport().getName();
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
            for (CommercialAircraft commercialAircraft : airlineManagementSystem.getCommercialAircrafts()) {
                aircraftComboBox.addItem(commercialAircraft);
            }
        }catch (NullPointerException _){
            // Skip adding objects when there is no objects in the list
        }

    }

    public JPanel getFlightsPanel() {
        return flightsPanel;
    }
}
