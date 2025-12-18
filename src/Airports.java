import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.table.DefaultTableModel;
/**
 * Panel for managing airports
 */
public class Airports {
    private JPanel airportsPanel;
        private JButton backButton;
        private JTable airportsTabel;
        private JButton airportAddNewButton;
    private JButton airportDeleteButton;
    private JPanel airportEditPanel;
    private JComboBox cityComboBox;
    private JComboBox countryComboBox;
    private JTextField nameTextField;
    private JTextField codeTextField;
    private JLabel airportLabel;
    private JButton submitButton;
    private JSplitPane airportsSplitPane;
    private JButton airportSearchButton;
    private JTextField airportSearchTextField;
    private JCheckBox airportSearchByIdCheckBox;
    private JCheckBox airportSearchByCodeCheckBox;
    private JCheckBox airportSearchByNameCheckBox;

    private final DefaultTableModel airportsTableModel = new DefaultTableModel(new String[]{"id", "Code", "Name", "City"}, 0);
    private SubmitAction airportSubmitAction;
    private int selectedAirportRow;
    private Airport selectedAirport;
    private final AirlineManagementSystem  airlineManagementSystem;


    public Airports(AirlineManagementSystem airlineManagementSystem) {

        this.airlineManagementSystem = airlineManagementSystem;

        airportsTabel.setModel(airportsTableModel);

        populateData();

        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                airlineManagementSystem.setPreviousPanel();
            }
        });
        airportAddNewButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                airportLabel.setText("Add New");
                submitButton.setText("Add New");
                airportEditPanel.setVisible(true);
                airportsSplitPane.setDividerLocation(0.5);
                nameTextField.setText("");
                codeTextField.setText("");
                countryComboBox.setSelectedItem("select");
                airportSubmitAction = SubmitAction.ADD;
            }
        });

        airportDeleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                synchronized (airlineManagementSystem.getLock()) {
                    airportsTableModel.removeRow(selectedAirportRow);
                    Airport deletedAirport = airlineManagementSystem.removeAirport(selectedAirport);
                    JOptionPane.showMessageDialog(airportsPanel, "Success: Airport(" + deletedAirport + ") deleted successfully.");
                    populateData();
                }
            }
        });
        airportsTabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                super.mouseClicked(e);
                selectedAirportRow = airportsTabel.getSelectedRow();
                Integer id = (Integer)airportsTabel.getValueAt(selectedAirportRow, 0);
                selectedAirport = airlineManagementSystem.searchAirport("id",id);
                nameTextField.setText(selectedAirport.getName());
                codeTextField.setText(selectedAirport.getCode().toUpperCase());

                City city = selectedAirport.getCity();
                Country country = city.getCountry();
                countryComboBox.setSelectedItem(country);
                cityComboBox.setSelectedItem(city);

                airportLabel.setText("Update");
                submitButton.setText("Update");
                airportDeleteButton.setEnabled(true);
                airportEditPanel.setVisible(true);
                airportsSplitPane.setDividerLocation(0.5);
                airportSubmitAction = SubmitAction.UPDATE;
            }
        });

        countryComboBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {

                cityComboBox.removeAllItems();
                cityComboBox.addItem("select");
                cityComboBox.setSelectedItem("select");
                try {
                    Country selectedCountry = (Country) countryComboBox.getSelectedItem();
                    for (City city : selectedCountry.getCities()) {
                        cityComboBox.addItem(city);
                    }
                } catch (ClassCastException ex) {
                  // Casting failed because no country was selected in the combbox.
                } catch (NullPointerException ex) {
                    // Don't add cities to the table if the cities list is empty.
                }

            }
        });
        submitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    String name = nameTextField.getText().strip();
                    String code = codeTextField.getText().strip();

                    if(name.isEmpty() || code.isEmpty()) {
                        JOptionPane.showMessageDialog(airportsPanel, "Error: Please fill in all mandatory fields.");
                        return;
                    }

                    City city = (City) cityComboBox.getSelectedItem();

                    if(airportSubmitAction == SubmitAction.ADD) {
                        synchronized (airlineManagementSystem.getLock()) {
                            Airport airport = airlineManagementSystem.addNewAirport(code, name, city);
                            if (airport == null) {
                                JOptionPane.showMessageDialog(airportsPanel, "Error: airport with the same code or name already exists.");
                            } else {
                                JOptionPane.showMessageDialog(airportsPanel, "Success: New airport(" + airport + ") added.");
                            }
                        }
                    } else if(airportSubmitAction == SubmitAction.UPDATE) {

                        synchronized (airlineManagementSystem.getLock()) {
                            Airport airportSearchCode = airlineManagementSystem.searchAirport("code", code);
                            Airport airportSearchName = airlineManagementSystem.searchAirport("name", name);
                            if ((airportSearchCode == null || airportSearchCode.equals(selectedAirport)) && (airportSearchName == null || airportSearchName.equals(selectedAirport))) {
                                selectedAirport.setCode(code);
                                selectedAirport.setName(name);
                                selectedAirport.setCity(city);
                                JOptionPane.showMessageDialog(airportsPanel, "Success: Airport("+ selectedAirport +") data updated.");
                            } else {
                                JOptionPane.showMessageDialog(airportsPanel, "Error: Airport with the same code or name already exists.");
                            }
                        }
                    }
                    populateData();
                } catch (ClassCastException ex) {
                    JOptionPane.showMessageDialog(airportsPanel, "Error: Please fill in all mandatory fields.");
                }
            }
        });
        airportSearchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String input =  airportSearchTextField.getText().strip();
                Airport airport;
                if (airportSearchByIdCheckBox.isSelected()) {
                    try{
                        Integer id = Integer.parseInt(airportSearchTextField.getText());
                        airport = airlineManagementSystem.searchAirport("id", id);
                    } catch (NumberFormatException ex){
                        JOptionPane.showMessageDialog(airportsPanel, "Error: Please enter a valid integer.");
                        return;
                    }
                } else if (airportSearchByCodeCheckBox.isSelected()) {
                    airport = airlineManagementSystem.searchAirport("code", input);
                } else if (airportSearchByNameCheckBox.isSelected()) {
                    airport = airlineManagementSystem.searchAirport("name", input);
                } else {
                    JOptionPane.showMessageDialog(airportsPanel, "Error: Please select one of the following searching methods available.");
                    return;
                }

                if (airport == null) {
                    JOptionPane.showMessageDialog(airportsPanel, "Error: No airport exist with this id, code, or name.");
                } else {
                    selectedAirport = airport;
                    nameTextField.setText(selectedAirport.getName());
                    codeTextField.setText(selectedAirport.getCode().toUpperCase());

                    City city = selectedAirport.getCity();
                    Country country = city.getCountry();
                    countryComboBox.setSelectedItem(country);
                    cityComboBox.setSelectedItem(city);

                    airportLabel.setText("Update");
                    submitButton.setText("Update");
                    airportDeleteButton.setEnabled(true);
                    airportEditPanel.setVisible(true);
                    airportsSplitPane.setDividerLocation(0.5);
                    airportSubmitAction = SubmitAction.UPDATE;
                }
            }
        });
        airportSearchByIdCheckBox.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                super.mouseClicked(e);
                airportSearchByCodeCheckBox.setSelected(false);
                airportSearchByNameCheckBox.setSelected(false);

            }
        });
        airportSearchByCodeCheckBox.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                super.mouseClicked(e);
                airportSearchByNameCheckBox.setSelected(false);
                airportSearchByIdCheckBox.setSelected(false);
            }
        });
        airportSearchByNameCheckBox.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                super.mouseClicked(e);
                airportSearchByCodeCheckBox.setSelected(false);
                airportSearchByIdCheckBox.setSelected(false);
            }
        });
    }

    /// Resets the panel attributes values and refreshes displayed data
    public void populateData() {

        airportDeleteButton.setEnabled(false);

        airportEditPanel.setVisible(false);

        airportSubmitAction = SubmitAction.NONE;

        selectedAirport = null;

        nameTextField.setText("");
        codeTextField.setText("");

        airportsTableModel.setRowCount(0);

        try{
            List<Airport> airports = airlineManagementSystem.getAirports();
            Object [][] data = new Object[airports.size()][4];
            for (int i = 0; i < airports.size(); i++) {
                data[i][0] = airports.get(i).getId();
                data[i][1] = airports.get(i).getCode().toUpperCase();
                data[i][2] = airports.get(i).getName();
                data[i][3] = airports.get(i).getCity().getName();
            }

            for (Object[] row : data) airportsTableModel.addRow(row);
        }catch (NullPointerException _){
            // Don't add airports to the table if the airports list is empty.
        }

        try{
            countryComboBox.removeAllItems();
            countryComboBox.addItem("select");
            for (Country country : airlineManagementSystem.getCountries()) {
                countryComboBox.addItem(country);
            }
        }catch (NullPointerException _){
            // Don't add countries to the combobox if the countries list is empty.
        }

    }

    public JPanel getAirportsPanel() {
        return airportsPanel;
    }
}
