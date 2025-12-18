import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
/**
 * Panel for managing commercial aircrafts, their cabins, and the seats of those cabins.
 */
public class CommercialAircrafts {
    private JPanel aircraftsPanel;
    private JButton backButton;
    private JButton aircraftAddNewButton;
    private JTable aircraftsTable;
    private JButton seatsButton;
    private JComboBox currentAirportComboBox;
    private JComboBox manufacturerComboBox;
    private JComboBox modelComboBox;

    private JButton aircraftSubmitButton;
    private JButton aircraftDeleteButton;
    private JLabel aircraftLabel;
    private JSplitPane aircraftsSplitPane;
    private JPanel aircraftEditPanel;
    private JTable cabinsTable;
    private JTextField nameTextField;
    private JCheckBox flightEntertainmentCheckBox;
    private JCheckBox wifiCheckBox;
    private JCheckBox powerOutletsCheckBox;
    private JButton cabinAddNewButton;
    private JTable seatsTable;
    private JTextField columnTextField;
    private JButton seatAddNewButton;
    private JButton cabinDeleteButton;
    private JPanel cabinsPanel;
    private JPanel seatsPanel;
    private JButton seatDeleteButton;
    private JLabel cabinLabel;
    private JLabel seatLabel;
    private JButton cabinSubmitButton;
    private JButton submitSeatButton;

    private JSpinner crewCapacitySpinner;
    private JSpinner maxOverheadBaggaeWeightKgSpinner;
    private JSpinner maxCheckedBaggaeWeightKgSpinner;
    private JSpinner rowSpinner;
    private JPanel seatEditPanel;
    private JPanel cabinEditPanel;
    private JSplitPane seatsSplitPane;
    private JSplitPane cabinsSplitPane;
    private JButton aircraftSearchButton;
    private JTextField aircraftSearchTextField;
    private JCheckBox aircraftSearchByIdCheckBox;
    private JButton cabinSearchButton;
    private JTextField cabinSearchTextField;
    private JCheckBox cabinSearchByIdCheckBox;
    private JCheckBox cabinSearchByNameCheckBox;
    private JButton seatSearchButton;
    private JTextField seatSearchTextField;
    private JCheckBox seatSearchByIdCheckBox;
    private JCheckBox seatSearchByRowAndColumnCheckBox;

    private final DefaultTableModel aircraftsTableModel = new DefaultTableModel(new String[]{"Id", "Current airport", "Model", "Passengers capacabin", "Crew capacabin", "Max overhead baggage weight (KG)", "Max checked baggage weight (KG)"}, 0);
    private SubmitAction aircraftSubmitAction;
    private int selectedAircraftRow;
    private final DefaultTableModel cabinsTableModel = new DefaultTableModel(new String[]{"Id", "Name", "Flight entertainment", "Wifi", "Power outlets"}, 0);
    private SubmitAction cabinSubmitAction;
    private int selectedCabinRow;
    private final DefaultTableModel seatsTableModel = new DefaultTableModel(new String[]{"Id", "Row", "Column"}, 0);
    private SubmitAction seatSubmitAction;
    private int selectedSeatRow;
    private CommercialAircraft selectedAircraft;
    private Cabin selectedCabin;
    private Seat selectedSeat;
    private final AirlineManagementSystem airlineManagementSystem;




    public CommercialAircrafts(AirlineManagementSystem airlineManagementSystem) {

        this.airlineManagementSystem  = airlineManagementSystem;

        aircraftsTable.setModel(aircraftsTableModel);
        cabinsTable.setModel(cabinsTableModel);
        seatsTable.setModel(seatsTableModel);

        populateData();

        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                airlineManagementSystem.setPreviousPanel();
            }
        });

        ///  Aircrafts Listeners ///

        aircraftAddNewButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                aircraftLabel.setText("Add New");
                aircraftSubmitButton.setText("Add New");
                aircraftEditPanel.setVisible(true);
                cabinsPanel.setVisible(false);
                seatsPanel.setVisible(false);
                crewCapacitySpinner.setValue(0);
                maxOverheadBaggaeWeightKgSpinner.setValue(0);
                maxCheckedBaggaeWeightKgSpinner.setValue(0);
                currentAirportComboBox.setSelectedItem("select");
                manufacturerComboBox.setSelectedItem("select");
                aircraftsSplitPane.setDividerLocation(0.5);
                aircraftDeleteButton.setEnabled(false);
                aircraftSubmitAction = SubmitAction.ADD;
                selectedAircraft = null;
            }
        });
        aircraftDeleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                aircraftsTableModel.removeRow(selectedAircraftRow);
                CommercialAircraft deletedAircraft = airlineManagementSystem.removeCommercialAircraft(selectedAircraft);
                JOptionPane.showMessageDialog(aircraftsPanel, "Success: Aircraft(" + deletedAircraft + ") deleted successfully.");
                populateData();
            }
        });
        manufacturerComboBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                modelComboBox.removeAllItems();
                modelComboBox.addItem("select");
                modelComboBox.setSelectedItem("select");
                try {
                    Manufacturer selectedManufacturer = (Manufacturer) manufacturerComboBox.getSelectedItem();
                    for (Model model : selectedManufacturer.getModels()) {
                        modelComboBox.addItem(model);
                    }
                } catch (ClassCastException | NullPointerException ex) {
                    // Ignore if casting fails or null pointer exception occures
                }
            }
        });
        aircraftSubmitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    Integer crewCapacabin = (Integer) crewCapacitySpinner.getValue();
                    Integer maxOverheadBaggageWeightKg = (Integer) maxOverheadBaggaeWeightKgSpinner.getValue();
                    Integer maxCheckedBaggageWeightKg = (Integer) maxCheckedBaggaeWeightKgSpinner.getValue();

                    Airport airport = (Airport) currentAirportComboBox.getSelectedItem();
                    Model model = (Model) modelComboBox.getSelectedItem();

                    if( airport == null || model == null || currentAirportComboBox.getSelectedItem().equals("select") || modelComboBox.getSelectedItem().equals("select")) {
                        JOptionPane.showMessageDialog(aircraftsPanel, "Error: Please fill in all mandatory fields.");
                        return;
                    }

                    if(aircraftSubmitAction == SubmitAction.ADD) {
                        synchronized (airlineManagementSystem.getLock()) {
                            CommercialAircraft aircraft = airlineManagementSystem.addNewCommercialAircraft(model, airport, crewCapacabin, maxOverheadBaggageWeightKg, maxCheckedBaggageWeightKg);
                            JOptionPane.showMessageDialog(aircraftsPanel, "Success: New aircraft(" + aircraft + ") added.");
                        }
                    } else if(aircraftSubmitAction == SubmitAction.UPDATE) {
                        synchronized (airlineManagementSystem.getLock()) {
                            selectedAircraft.setCurrentAirport(airport);
                            selectedAircraft.setModel(model);
                            selectedAircraft.setCrewCapacity(crewCapacabin);
                            selectedAircraft.setMaxOverheadBaggageWeightKg(maxOverheadBaggageWeightKg);
                            selectedAircraft.setMaxCheckedBaggageweightKg(maxCheckedBaggageWeightKg);
                            JOptionPane.showMessageDialog(aircraftsPanel, "Success: CommercialAircraft("+ selectedAircraft +") data updated.");
                        }
                    }
                    populateData();
                } catch (ClassCastException ex) {
                    JOptionPane.showMessageDialog(aircraftsPanel, "Error: Please fill in all mandatory fields.");
                }
            }
        });
        aircraftsTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                super.mouseClicked(e);
                selectedAircraftRow = aircraftsTable.getSelectedRow();
                Integer id = (Integer)aircraftsTable.getValueAt(selectedAircraftRow, 0);
                selectedAircraft = (CommercialAircraft) airlineManagementSystem.searchAircraft("id", id);
                populateSelectedAircraftData();
            }
        });


        crewCapacitySpinner.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                try{
                    if ((Integer) crewCapacitySpinner.getValue() < 0){
                        JOptionPane.showMessageDialog(aircraftsPanel, "Capacabin cannot be negative.");

                        if (selectedAircraft != null){
                            crewCapacitySpinner.setValue(selectedAircraft.getCrewCapacity());
                        } else {
                            crewCapacitySpinner.setValue(0);
                        }
                    }
                } catch (ClassCastException ex) {
                    JOptionPane.showMessageDialog(aircraftsPanel, "Error: Please enter an integer.");
                }
            }
        });


        maxOverheadBaggaeWeightKgSpinner.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                try{
                    if ((Integer) maxOverheadBaggaeWeightKgSpinner.getValue() < 0){
                        JOptionPane.showMessageDialog(aircraftsPanel, "Weight cannot be negative.");
                        if (selectedAircraft != null){
                            maxOverheadBaggaeWeightKgSpinner.setValue(selectedAircraft.getMaxOverheadBaggageWeightKg());
                        } else {
                            maxOverheadBaggaeWeightKgSpinner.setValue(0);
                        }
                    }
                } catch (ClassCastException ex) {
                    JOptionPane.showMessageDialog(aircraftsPanel, "Error: Please enter an integer value.");
                }
            }
        });
        maxCheckedBaggaeWeightKgSpinner.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                try{
                    if ((Integer) maxCheckedBaggaeWeightKgSpinner.getValue() < 0){
                        JOptionPane.showMessageDialog(aircraftsPanel, "Weight cannot be negative.");
                        if (selectedAircraft != null){
                            maxCheckedBaggaeWeightKgSpinner.setValue(selectedAircraft.getMaxCheckedBaggageweightKg());
                        } else {
                            maxCheckedBaggaeWeightKgSpinner.setValue(0);
                        }
                    }
                } catch (ClassCastException ex) {
                    JOptionPane.showMessageDialog(aircraftsPanel, "Error: Please enter a integer value.");
                }
            }
        });

        //// Cabins Listeners ///

        cabinAddNewButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cabinLabel.setText("Add New");
                cabinSubmitButton.setText("Add New");
                cabinEditPanel.setVisible(true);
                seatsPanel.setVisible(false);

                nameTextField.setText("");
                flightEntertainmentCheckBox.setSelected(false);
                wifiCheckBox.setSelected(false);
                powerOutletsCheckBox.setSelected(false);

                cabinsSplitPane.setDividerLocation(0.5);
                cabinDeleteButton.setEnabled(false);
                cabinSubmitAction = SubmitAction.ADD;
                selectedCabin = null;
            }
        });
        cabinDeleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cabinsTableModel.removeRow(selectedCabinRow);
                Cabin deletedCabin = selectedAircraft.removeCabin(selectedCabin);
                JOptionPane.showMessageDialog(aircraftsPanel, "Success: Cabin(" + deletedCabin + ") deleted successfully.");
                populateData();
            }
        });
        cabinSubmitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    String name = nameTextField.getText();
                    boolean hasInFlightEntertainment = flightEntertainmentCheckBox.isSelected();
                    boolean hasWiFi = wifiCheckBox.isSelected();
                    boolean hasPowerOutlets = powerOutletsCheckBox.isSelected();
                    if( name.isEmpty()) {
                        JOptionPane.showMessageDialog(aircraftsPanel, "Error: Please fill in all mandatory fields.");
                        return;
                    }

                    if(cabinSubmitAction == SubmitAction.ADD) {
                        synchronized (airlineManagementSystem.getLock()) {
                            Cabin cabin = selectedAircraft.addCabin(name, hasInFlightEntertainment, hasWiFi, hasPowerOutlets);
                            if (cabin == null) {
                                JOptionPane.showMessageDialog(cabinsPanel, "Error: Cabin with the same name already exists in this aircraft(" + selectedAircraft + ").");
                            } else {
                                JOptionPane.showMessageDialog(cabinsPanel, "Success: New cabin(" + cabin + ") added.");
                            }
                        }
                    } else if(cabinSubmitAction == SubmitAction.UPDATE) {

                        synchronized (airlineManagementSystem.getLock()) {
                            Cabin cabinSearchName = selectedAircraft.searchCabin("name", name);
                            if (cabinSearchName == null || cabinSearchName.equals(selectedCabin)) {
                                selectedCabin.setName(name);
                                selectedCabin.setHasInFlightEntertainment(hasInFlightEntertainment);
                                selectedCabin.setHasWiFi(hasWiFi);
                                selectedCabin.setHasPowerOutlets(hasPowerOutlets);
                                JOptionPane.showMessageDialog(cabinsPanel, "Success: Cabin("+ selectedCabin +") data updated.");
                            } else {
                                JOptionPane.showMessageDialog(cabinsPanel, "Error: Cabin with the same name already exists in this aircraft("+ selectedAircraft+").");
                            }
                        }
                    }
                    populateData();
                } catch (ClassCastException ex) {
                    JOptionPane.showMessageDialog(aircraftsPanel, "Error: Please fill in all mandatory fields.");
                }
            }
        });
        cabinsTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                super.mouseClicked(e);
                selectedCabinRow = cabinsTable.getSelectedRow();
                Integer id = (Integer)cabinsTable.getValueAt(selectedCabinRow, 0);
                selectedCabin = selectedAircraft.searchCabin("id", id);
                populateSelectedCabinData();
            }
        });


        /// Seats Listeners ///



        seatAddNewButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                seatLabel.setText("Add New");
                submitSeatButton.setText("Add New");
                seatEditPanel.setVisible(true);
                rowSpinner.setValue(1);
                columnTextField.setText("");
                seatsSplitPane.setDividerLocation(0.5);
                seatDeleteButton.setEnabled(false);
                seatSubmitAction = SubmitAction.ADD;
                selectedSeat = null;
            }
        });
        seatDeleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                seatsTableModel.removeRow(selectedSeatRow);
                Seat deletedSeat = selectedCabin.removeSeat(selectedSeat);
                JOptionPane.showMessageDialog(seatsPanel, "Success: Seat(" + deletedSeat + ") deleted successfully.");
                populateData();
            }
        });
        submitSeatButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    Integer row = (Integer) rowSpinner.getValue();
                    String columnInput = columnTextField.getText();
                    Character column;
                    if( columnInput.isEmpty()) {
                        JOptionPane.showMessageDialog(aircraftsPanel, "Error: Please fill in all mandatory fields.");
                        return;
                    } else if (columnInput.length() != 1 || !Character.isLetter(columnInput.charAt(0))) {
                        JOptionPane.showMessageDialog(seatsPanel, "Error: The column should be a single letter");
                        return;
                    } else {
                        column = columnInput.toUpperCase().charAt(0);
                    }



                    if(seatSubmitAction == SubmitAction.ADD) {
                        synchronized (airlineManagementSystem.getLock()) {
                            Seat seat = selectedCabin.addSeat(row, column);
                            if (seat == null) {
                                JOptionPane.showMessageDialog(seatsPanel, "Error: Seat with the same row and column already exists.");
                            } else {
                                JOptionPane.showMessageDialog(seatsPanel, "Success: New seat(" + seat + ") added.");
                            }
                        }
                    } else if(seatSubmitAction == SubmitAction.UPDATE) {
                        synchronized (airlineManagementSystem.getLock()) {
                            Seat seatSearchRowAndColumn = selectedCabin.searchSeat("name", row+""+column);
                            if (seatSearchRowAndColumn == null || seatSearchRowAndColumn.equals(selectedSeat)) {
                                selectedSeat.setRow(row);
                                selectedSeat.setColumn(column);
                                JOptionPane.showMessageDialog(seatsPanel, "Success: Seat("+ selectedSeat +") data updated.");
                            } else {
                                JOptionPane.showMessageDialog(seatsPanel, "Error: Seat with the same row and column already exists.");
                            }
                        }
                    }
                    populateData();
                } catch (ClassCastException ex) {
                    JOptionPane.showMessageDialog(aircraftsPanel, "Error: Please fill in all mandatory fields.");
                }
            }
        });
        seatsTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                super.mouseClicked(e);
                selectedSeatRow = seatsTable.getSelectedRow();
                Integer id = (Integer)seatsTable.getValueAt(selectedSeatRow, 0);
                selectedSeat = selectedCabin.searchSeat("id", id);
                populateSelectedSeatData();
            }
        });

        rowSpinner.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                try{
                    if ((Integer) rowSpinner.getValue() < 1){
                        JOptionPane.showMessageDialog(seatsPanel, "Row number cannot be smaller than 1.");
                        if (selectedSeat != null){
                            rowSpinner.setValue(selectedSeat.getRow());
                        } else {
                            rowSpinner.setValue(1);
                        }
                    }
                } catch (ClassCastException ex) {
                    JOptionPane.showMessageDialog(seatsPanel, "Error: Please enter an integer.");
                }
            }
        });
        aircraftSearchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String input =  aircraftSearchTextField.getText().strip();
                CommercialAircraft aircraft;
                if (aircraftSearchByIdCheckBox.isSelected()) {
                    try{
                        Integer id = Integer.parseInt(aircraftSearchTextField.getText());
                        aircraft = (CommercialAircraft) airlineManagementSystem.searchAircraft("id", id);
                    } catch (NumberFormatException ex){
                        JOptionPane.showMessageDialog(aircraftsPanel, "Error: Please enter a valid integer.");
                        return;
                    }
                } else {
                    JOptionPane.showMessageDialog(aircraftsPanel, "Error: Please select one of the following searching methods available.");
                    return;
                }

                if (aircraft == null) {
                    JOptionPane.showMessageDialog(aircraftsPanel, "Error: No aircraft exist with this id, name, or nationality.");
                } else {
                    selectedAircraft = aircraft;
                    populateSelectedAircraftData();
                }
            }
        });
        cabinSearchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String input =  cabinSearchTextField.getText().strip();
                Cabin cabin;
                if (cabinSearchByIdCheckBox.isSelected()) {
                    try{
                        Integer id = Integer.parseInt(cabinSearchTextField.getText());
                        cabin = selectedAircraft.searchCabin("id", id);
                    } catch (NumberFormatException ex){
                        JOptionPane.showMessageDialog(cabinsPanel, "Error: Please enter a valid integer.");
                        return;
                    }
                } else if (cabinSearchByNameCheckBox.isSelected()) {
                    cabin = selectedAircraft.searchCabin("name", input);
                } else {
                    JOptionPane.showMessageDialog(cabinsPanel, "Error: Please select one of the following searching methods available.");
                    return;
                }


                if (cabin == null) {
                    JOptionPane.showMessageDialog(cabinsPanel, "Error: No cabin exist with this id or name exists in this aircraft("+selectedAircraft+").");
                } else {
                    selectedCabin = cabin;
                    populateSelectedCabinData();

                }
            }
        });
        seatSearchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String input =  seatSearchTextField.getText().strip();
                Seat seat;
                if (seatSearchByIdCheckBox.isSelected()) {
                    try {
                        Integer id = Integer.parseInt(seatSearchTextField.getText());
                        seat = selectedCabin.searchSeat("id", id);
                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(seatsPanel, "Error: Please enter a valid integer.");
                        return;
                    }
                } else if (seatSearchByRowAndColumnCheckBox.isSelected()) {
                    seat = selectedCabin.searchSeat("rowAndColumn", input);
                } else {
                    JOptionPane.showMessageDialog(seatsPanel, "Error: Please select one of the following searching methods available.");
                    return;
                }

                if (seat == null) {
                    JOptionPane.showMessageDialog(seatsPanel, "Error: No seat exist with this id or row and column exits.");
                } else {
                    selectedSeat = seat;
                    populateSelectedSeatData();
                }
            }
        });
        cabinSearchByIdCheckBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cabinSearchByNameCheckBox.setSelected(false);
            }
        });
        cabinSearchByNameCheckBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cabinSearchByIdCheckBox.setSelected(false);
            }
        });

        seatSearchByIdCheckBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
             seatSearchByRowAndColumnCheckBox.setSelected(false);
            }
        });
        seatSearchByRowAndColumnCheckBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                seatSearchByIdCheckBox.setSelected(false);
            }
        });
    }
    /// Populate the edit panel attributes with the attribute values of the selected/queried object
    private void populateSelectedSeatData() {
        rowSpinner.setValue(selectedSeat.getRow());
        columnTextField.setText(selectedSeat.getColumn().toString());
        seatLabel.setText("Update");
        submitSeatButton.setText("Update");
        seatEditPanel.setVisible(true);
        seatDeleteButton.setEnabled(true);
        seatsSplitPane.setDividerLocation(0.5);
        seatSubmitAction = SubmitAction.UPDATE;
    }
    private void populateSelectedAircraftData() {
        crewCapacitySpinner.setValue(selectedAircraft.getCrewCapacity());
        maxOverheadBaggaeWeightKgSpinner.setValue(selectedAircraft.getMaxOverheadBaggageWeightKg());
        maxCheckedBaggaeWeightKgSpinner.setValue(selectedAircraft.getMaxCheckedBaggageweightKg());

        Model model = selectedAircraft.getModel();
        Manufacturer manufacturer = model.getManufacturer();

        currentAirportComboBox.setSelectedItem(selectedAircraft.getCurrentAirport());
        manufacturerComboBox.setSelectedItem(manufacturer);
        modelComboBox.setSelectedItem(model);

        aircraftLabel.setText("Update");
        aircraftSubmitButton.setText("Update");
        aircraftDeleteButton.setEnabled(true);
        aircraftEditPanel.setVisible(true);
        cabinsPanel.setVisible(true);
        aircraftsSplitPane.setDividerLocation(0.5);
        aircraftSubmitAction = SubmitAction.UPDATE;

        cabinsTableModel.setRowCount(0);

        List<Cabin> cabins = selectedAircraft.getCabins();
        Object [][] data = new Object[cabins.size()][5];
        for (int i = 0; i < cabins.size(); i++) {
            data[i][0] = cabins.get(i).getId();
            data[i][1] = cabins.get(i).getName();
            data[i][2] = cabins.get(i).isHasInFlightEntertainment();
            data[i][3] = cabins.get(i).isHasWiFi();
            data[i][4] = cabins.get(i).isHasPowerOutlets();
        }
        for (Object[] row : data) cabinsTableModel.addRow(row);
    }
    private void populateSelectedCabinData() {
        nameTextField.setText(selectedCabin.getName());
        flightEntertainmentCheckBox.setSelected(selectedCabin.isHasInFlightEntertainment());
        wifiCheckBox.setSelected(selectedCabin.isHasWiFi());
        powerOutletsCheckBox.setSelected(selectedCabin.isHasPowerOutlets());
        cabinLabel.setText("Update");
        cabinSubmitButton.setText("Update");
        cabinDeleteButton.setEnabled(true);
        cabinEditPanel.setVisible(true);
        seatsPanel.setVisible(true);
        cabinsSplitPane.setDividerLocation(0.5);
        cabinSubmitAction = SubmitAction.UPDATE;

        seatsTableModel.setRowCount(0);

        List<Seat> seats = selectedCabin.getSeats();
        Object [][] data = new Object[seats.size()][3];
        for (int i = 0; i < seats.size(); i++) {
            data[i][0] = seats.get(i).getId();
            data[i][1] = seats.get(i).getRow();
            data[i][2] = seats.get(i).getColumn();
        }
        for (Object[] row : data) seatsTableModel.addRow(row);
    }

    /// Resets the panel attributes values and refreshes displayed data
    public void populateData() {
        aircraftDeleteButton.setEnabled(false);
        cabinDeleteButton.setEnabled(false);
        seatDeleteButton.setEnabled(false);

        aircraftEditPanel.setVisible(false);
        cabinsPanel.setVisible(false);
        cabinEditPanel.setVisible(false);
        seatsPanel.setVisible(false);
        seatEditPanel.setVisible(false);

        aircraftSubmitAction = SubmitAction.NONE;
        cabinSubmitAction = SubmitAction.NONE;
        seatSubmitAction = SubmitAction.NONE;

        selectedAircraft = null;
        selectedCabin = null;
        selectedSeat = null;

        crewCapacitySpinner.setValue(0);
        maxOverheadBaggaeWeightKgSpinner.setValue(0);
        maxCheckedBaggaeWeightKgSpinner.setValue(0);
        nameTextField.setText("");
        flightEntertainmentCheckBox.setSelected(false);
        wifiCheckBox.setSelected(false);
        powerOutletsCheckBox.setSelected(false);
        rowSpinner.setValue(1);
        columnTextField.setText("");

        aircraftsTableModel.setRowCount(0);
        try{
            List<CommercialAircraft> commercialAircrafts = airlineManagementSystem.getCommercialAircrafts();
            Object [][] data = new Object[commercialAircrafts.size()][7];
            for (int i = 0; i < commercialAircrafts.size(); i++) {
                data[i][0] = commercialAircrafts.get(i).getId();
                data[i][1] = commercialAircrafts.get(i).getCurrentAirport().getName();
                data[i][2] = commercialAircrafts.get(i).getModel().getName();
                data[i][3] = commercialAircrafts.get(i).getPassengersCapacity();
                data[i][4] = commercialAircrafts.get(i).getCrewCapacity();
                data[i][5] = commercialAircrafts.get(i).getMaxOverheadBaggageWeightKg();
                data[i][6] = commercialAircrafts.get(i).getMaxCheckedBaggageweightKg();
            }

            for (Object[] row : data) aircraftsTableModel.addRow(row);
        }catch (NullPointerException e){
            // Don't add aircraft to the table if the aircrafts list is empty
        }
        try{
            currentAirportComboBox.removeAllItems();
            currentAirportComboBox.addItem("select");
            for (Airport airport : airlineManagementSystem.getAirports()) {
                currentAirportComboBox.addItem(airport);
            }
        }catch (NullPointerException e){
            // Don't add airports to the comboBox if the airports list is empty
        }

        try{
            manufacturerComboBox.removeAllItems();
            manufacturerComboBox.addItem("select");
            for (Manufacturer manufacturer : airlineManagementSystem.getManufacturers()) {
                manufacturerComboBox.addItem(manufacturer);
            }
        }catch (NullPointerException e){
            // Don't add manufacturers to the table if the manufacturers list is empty
        }

    }

    public JPanel getAircraftsPanel() {
        return aircraftsPanel;
    }
}
