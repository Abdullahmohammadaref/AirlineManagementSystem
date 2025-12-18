import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.table.DefaultTableModel;
import java.awt.event.*;
import java.time.LocalDateTime;
import java.util.List;
/**
 * Panel for managing cargo aircrafts
 */
public class CargoAircrafts {
    private JPanel aircraftsPanel;
    private JButton backbutton;
    private JTable aircraftsTable;
    private JButton aircraftAddNewButton;
    private JButton aircraftDeleteButton;
    private JSplitPane aircraftsSplitPane;
    private JPanel aircraftEditPanel;
    private JTextField aircraftSearchTextField;
    private JButton aircraftSearchButton;
    private JCheckBox aircraftSearchByIdCheckBox;
    private JLabel aircraftLabel;
    private JComboBox currentAirportComboBox;
    private JComboBox manufacturerComboBox;
    private JComboBox modelComboBox;
    private JSpinner maxCargoWeightKgSpinner;
    private JButton aircraftSubmitButton;

    private final DefaultTableModel aircraftsTableModel = new DefaultTableModel(new String[]{"ID", "Current airport", "Model", "Max cargo weight (KG)"}, 0);
    private SubmitAction aircraftSubmitAction;
    private int selectedAircraftRow;
    private CargoAircraft selectedAircraft;

    private final AirlineManagementSystem airlineManagementSystem;


    public CargoAircrafts(AirlineManagementSystem airlineManagementSystem) {
        this.airlineManagementSystem  = airlineManagementSystem;

        aircraftsTable.setModel(aircraftsTableModel);

        populateData();

        backbutton.addActionListener(new ActionListener() {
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
                maxCargoWeightKgSpinner.setModel(new SpinnerNumberModel(0.0, 0.0, 9999999, 0.01));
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
                CargoAircraft deletedAircraft = airlineManagementSystem.removeCargoAircraft(selectedAircraft);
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
                    Double maxCargoWeightKg = (Double) maxCargoWeightKgSpinner.getValue();

                    Airport airport = (Airport) currentAirportComboBox.getSelectedItem();
                    Model model = (Model) modelComboBox.getSelectedItem();

                    if( airport == null || model == null || currentAirportComboBox.getSelectedItem().equals("select") || modelComboBox.getSelectedItem().equals("select")) {
                        JOptionPane.showMessageDialog(aircraftsPanel, "Error: Please fill in all mandatory fields.");
                        return;
                    }

                    if(aircraftSubmitAction == SubmitAction.ADD) {
                        synchronized (airlineManagementSystem.getLock()) {
                            CargoAircraft aircraft = airlineManagementSystem.addNewCargoAircraft(model, airport, maxCargoWeightKg);
                            JOptionPane.showMessageDialog(aircraftsPanel, "Success: New aircraft(" + aircraft + ") added.");
                        }
                    } else if(aircraftSubmitAction == SubmitAction.UPDATE) {
                        synchronized (airlineManagementSystem.getLock()) {
                            selectedAircraft.setCurrentAirport(airport);
                            selectedAircraft.setModel(model);
                            selectedAircraft.setMaxCargoWeightKg(maxCargoWeightKg);
                            JOptionPane.showMessageDialog(aircraftsPanel, "Success: Cargo aircraft("+ selectedAircraft +") data updated.");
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
                selectedAircraft = (CargoAircraft) airlineManagementSystem.searchAircraft("id", id);
                populateSelectedAircraftData();
            }
        });


        aircraftSearchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String input =  aircraftSearchTextField.getText().strip();
                CargoAircraft aircraft;
                if (aircraftSearchByIdCheckBox.isSelected()) {
                    try{
                        Integer id = Integer.parseInt(aircraftSearchTextField.getText());
                        aircraft = (CargoAircraft) airlineManagementSystem.searchAircraft("id", id);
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
    }
    /// Populate the edit panel attributes with the attribute values of the selected/queried object
    private void populateSelectedAircraftData() {
        maxCargoWeightKgSpinner.setValue(selectedAircraft.getMaxCargoWeightKg());


        Model model = selectedAircraft.getModel();
        Manufacturer manufacturer = model.getManufacturer();

        currentAirportComboBox.setSelectedItem(selectedAircraft.getCurrentAirport());
        manufacturerComboBox.setSelectedItem(manufacturer);
        modelComboBox.setSelectedItem(model);

        aircraftLabel.setText("Update");
        aircraftSubmitButton.setText("Update");
        aircraftDeleteButton.setEnabled(true);
        aircraftEditPanel.setVisible(true);
        aircraftsSplitPane.setDividerLocation(0.5);
        aircraftSubmitAction = SubmitAction.UPDATE;
    }
    /// Resets the panel attributes values and refreshes displayed data
    public void populateData() {
        aircraftDeleteButton.setEnabled(false);


        aircraftEditPanel.setVisible(false);


        aircraftSubmitAction = SubmitAction.NONE;


        selectedAircraft = null;

        currentAirportComboBox.setSelectedItem("select");
        manufacturerComboBox.setSelectedItem("select");
        modelComboBox.setSelectedItem("select");
        maxCargoWeightKgSpinner.setModel(new SpinnerNumberModel(0.0, 0.0, 9999999, 0.01));

        aircraftsTableModel.setRowCount(0);
        try{
            List<CargoAircraft> cargoAircrafts = airlineManagementSystem.getCargoAircrafts();
            Object [][] data = new Object[cargoAircrafts.size()][4];
            for (int i = 0; i < cargoAircrafts.size(); i++) {
                data[i][0] = cargoAircrafts.get(i).getId();
                data[i][1] = cargoAircrafts.get(i).getCurrentAirport().getName();
                data[i][2] = cargoAircrafts.get(i).getModel().getName();
                data[i][3] = cargoAircrafts.get(i).getMaxCargoWeightKg();
            }

            for (Object[] row : data) aircraftsTableModel.addRow(row);
        }catch (NullPointerException _){
            // Skip adding objects when there is no objects in the list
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
