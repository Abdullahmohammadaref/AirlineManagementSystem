import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
/**
 * Panel for managing countries and their cities
 */
public class Countries {
    private JPanel countriesPanel;
        private JButton backButton;
        private JSplitPane countriesSplitPane;
            private JPanel countryEditPanel;
                private JLabel countryLabel;
                private JComboBox languageComboBox;
                private JTextField countryNameTextField;
                private JButton countrySubmitButton;
                private JTextField nationalityTextField;
                private JPanel citiesPanel;
                    private JButton cityAddNewButton;
                    private JButton cityDeleteButton;
                    private JSplitPane citiesSplitPane;
                        private JPanel cityEditPanel;
                            private JButton citySubmitButton;
                            private JLabel cityLabel;
                            private JTextField cityNameTextField;
                        private JTable citiesTabel;
                        private JButton citySearchButton;
                        private JTextField citySearchTextField;
                        private JCheckBox citySearchByIdCheckBox;
                        private JCheckBox citySearchByNameCheckBox;
            private JTextField countrySearchTextField;
            private JCheckBox countrySearchByIdCheckBox;
            private JCheckBox countrySearchByNameCheckBox;
            private JCheckBox countrySearchByNationalityCheckBox;
            private JButton countrySearchButton;
        private JButton countryDeleteButton;
        private JButton countryAddNewButton;
        private JTable countriesTabel;



    private final DefaultTableModel countriesTableModel = new DefaultTableModel(new String[]{"id", "Name", "Nationality", "Language"}, 0);
    private SubmitAction countrySubmitAction;
    private int selectedCountryRow;

    private final DefaultTableModel citiesTableModel = new DefaultTableModel(new String[]{"Id", "Name"}, 0);
    private SubmitAction citySubmitAction;
    private int selectedCityRow;

    private Country selectedCountry;
    private City selectedCity;

    private final AirlineManagementSystem airlineManagementSystem;



    public Countries(AirlineManagementSystem airlineManagementSystem){

        this.airlineManagementSystem = airlineManagementSystem;

        countriesTabel.setModel(countriesTableModel);
        citiesTabel.setModel(citiesTableModel);

        populateData();

        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                airlineManagementSystem.setPreviousPanel();
            }
        });
        countryAddNewButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                countryLabel.setText("Add New");
                countrySubmitButton.setText("Add New");
                countryEditPanel.setVisible(true);
                citiesPanel.setVisible(false);


                countryNameTextField.setText("");
                nationalityTextField.setText("");
                languageComboBox.setSelectedItem("select");

                countriesSplitPane.setDividerLocation(0.5);
                countryDeleteButton.setEnabled(false);
                countrySubmitAction = SubmitAction.ADD;

            }
        });
        countryDeleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                synchronized (airlineManagementSystem.getLock()) {
                    countriesTableModel.removeRow(selectedCountryRow);
                    Country deletedCountry = airlineManagementSystem.removeCountry(selectedCountry);
                    JOptionPane.showMessageDialog(countriesPanel, "Success: Country(" + deletedCountry + ") deleted successfully.");
                    populateData();
                }
            }
        });
        countriesTabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                super.mouseClicked(e);
                selectedCountryRow = countriesTabel.getSelectedRow();
                Integer id = (Integer)countriesTabel.getValueAt(selectedCountryRow, 0);
                selectedCountry = airlineManagementSystem.searchCountry("id", id);
                populateSelectedCountryData();
            }
        });
        countrySubmitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {

                try {
                    String name = countryNameTextField.getText().strip();
                    String nationality = nationalityTextField.getText().strip();

                    if(name.isEmpty() || nationality.isEmpty()) {
                        JOptionPane.showMessageDialog(countriesPanel, "Error: Please fill in all mandatory fields.");
                        return;
                    }

                    Language language = (Language) languageComboBox.getSelectedItem();

                    if( language == null || languageComboBox.getSelectedItem().equals("select")) {
                        JOptionPane.showMessageDialog(countriesPanel, "Error: Please fill in all mandatory fields.");
                        return;
                    }

                    if(countrySubmitAction == SubmitAction.ADD) {
                        synchronized (airlineManagementSystem.getLock()) {
                            Country country = airlineManagementSystem.addNewCountry(name, nationality, language);
                            if (country == null) {
                                JOptionPane.showMessageDialog(countriesPanel, "Error: country with the same name or nationality already exists.");
                            } else {
                                JOptionPane.showMessageDialog(countriesPanel, "Success: New country(" + country + ") added.");
                            }
                        }

                    } else if(countrySubmitAction == SubmitAction.UPDATE) {
                        synchronized (airlineManagementSystem.getLock()) {
                            Country countrySearchName = airlineManagementSystem.searchCountry("name", name);
                            Country countrySearchNationality = airlineManagementSystem.searchCountry("nationality", nationality);
                            if ((countrySearchName == null || countrySearchName.equals(selectedCountry)) && (countrySearchNationality == null || countrySearchNationality.equals(selectedCountry))) {
                                selectedCountry.setName(name);
                                selectedCountry.setNationality(nationality);
                                selectedCountry.setLanguage(language);
                                JOptionPane.showMessageDialog(countriesPanel, "Success: Country("+ selectedCountry +") data updated.");
                            } else {
                                JOptionPane.showMessageDialog(countriesPanel, "Error: Country with the same name or nationality already exists.");
                            }
                        }
                    }
                    populateData();
                } catch (ClassCastException ex) {
                    JOptionPane.showMessageDialog(countriesPanel, "Error: Please fill in all mandatory fields.");
                }

            }
        });
        cityAddNewButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cityLabel.setText("Add New");
                citySubmitButton.setText("Add New");
                cityEditPanel.setVisible(true);

                cityNameTextField.setText("");


                citiesSplitPane.setDividerLocation(0.5);
                cityDeleteButton.setEnabled(false);
                citySubmitAction = SubmitAction.ADD;
                selectedCity = null;
            }
        });
        cityDeleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                synchronized (airlineManagementSystem.getLock()) {
                    citiesTableModel.removeRow(selectedCityRow);
                    City deletedCity = selectedCountry.removeCity(selectedCity);
                    JOptionPane.showMessageDialog(citiesPanel, "Success: City(" + deletedCity + ") deleted successfully.");
                    populateData();
                }
            }
        });
        citySubmitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    String name = cityNameTextField.getText().strip();


                    if( name.isEmpty()) {
                        JOptionPane.showMessageDialog(citiesPanel, "Error: Please fill in all mandatory fields.");
                        return;
                    }
                    if(citySubmitAction == SubmitAction.ADD) {
                        synchronized (airlineManagementSystem.getLock()) {
                            City city = selectedCountry.addCity(name);
                            if (city == null) {
                                JOptionPane.showMessageDialog(citiesPanel, "Error: City with the same name already exists in this country(" + selectedCountry + ").");
                            } else {
                                JOptionPane.showMessageDialog(citiesPanel, "Success: New city(" + city + ") added.");
                            }
                        }
                    } else if(citySubmitAction == SubmitAction.UPDATE) {
                        synchronized (airlineManagementSystem.getLock()) {
                            City citySearchName = selectedCountry.searchCity("name", name);
                            if (citySearchName == null || citySearchName.equals(selectedCity)) {
                                selectedCity.setName(name);
                                JOptionPane.showMessageDialog(citiesPanel, "Success: City("+ selectedCity +") data updated.");
                            } else {
                                JOptionPane.showMessageDialog(citiesPanel, "Error: City with the same name already exists in this country("+ selectedCountry+").");
                            }
                        }
                    }
                    populateData();
                } catch (ClassCastException ex) {
                    JOptionPane.showMessageDialog(citiesPanel, "Error: Please fill in all mandatory fields.");
                }
            }
        });
        citiesTabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
            super.mouseClicked(e);
            selectedCityRow = citiesTabel.getSelectedRow();
            Integer id = (Integer)citiesTabel.getValueAt(selectedCityRow, 0);
            selectedCity = selectedCountry.searchCity("id", id);
            populateSelectedCityData();
            }
        });
        countrySearchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {


                String input =  countrySearchTextField.getText().strip();
                Country country;
                if (countrySearchByIdCheckBox.isSelected()) {
                    try{
                        Integer id = Integer.parseInt(countrySearchTextField.getText());
                        country = airlineManagementSystem.searchCountry("id", id);
                    } catch (NumberFormatException ex){
                        JOptionPane.showMessageDialog(countriesPanel, "Error: Please enter a valid integer.");
                        return;
                    }
                } else if (countrySearchByNameCheckBox.isSelected()) {
                    country = airlineManagementSystem.searchCountry("name", input);
                } else if (countrySearchByNationalityCheckBox.isSelected()) {
                    country = airlineManagementSystem.searchCountry("nationality", input);
                } else {
                    JOptionPane.showMessageDialog(countriesPanel, "Error: Please select one of the following searching methods available.");
                    return;
                }

                if (country == null) {
                    JOptionPane.showMessageDialog(countriesPanel, "Error: No country exist with this id, name, or nationality.");
                } else {
                    selectedCountry = country;
                    populateSelectedCountryData();
                }
            }
        });
        citySearchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String input =  citySearchTextField.getText().strip();
                City city;
                if (citySearchByIdCheckBox.isSelected()) {
                    try{
                        Integer id = Integer.parseInt(citySearchTextField.getText());
                        city = selectedCountry.searchCity("id", id);
                    } catch (NumberFormatException ex){
                        JOptionPane.showMessageDialog(citiesPanel, "Error: Please enter a valid integer.");
                        return;
                    }
                } else if (citySearchByNameCheckBox.isSelected()) {
                    city = selectedCountry.searchCity("name", input);
                } else {
                    JOptionPane.showMessageDialog(citiesPanel, "Error: Please select one of the following searching methods available.");
                    return;
                }


                if (city == null) {
                    JOptionPane.showMessageDialog(citiesPanel, "Error: No city exist with this id or name exists in this country("+selectedCountry+").");
                } else {
                    selectedCity = city;
                    populateSelectedCityData();
                }
            }
        });

        countrySearchByIdCheckBox.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                super.mouseClicked(e);
                countrySearchByNameCheckBox.setSelected(false);
                countrySearchByNationalityCheckBox.setSelected(false);
            }
        });
        countrySearchByNameCheckBox.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                super.mouseClicked(e);
                countrySearchByIdCheckBox.setSelected(false);
                countrySearchByNationalityCheckBox.setSelected(false);
            }
        });
        countrySearchByNationalityCheckBox.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                super.mouseClicked(e);
                countrySearchByIdCheckBox.setSelected(false);
                countrySearchByNameCheckBox.setSelected(false);
            }
        });
        citySearchByIdCheckBox.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                super.mouseClicked(e);
                citySearchByNameCheckBox.setSelected(false);
            }
        });
        citySearchByNameCheckBox.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                super.mouseClicked(e);
                citySearchByIdCheckBox.setSelected(false);
            }
        });
    }
    /// Populate the edit panel attributes with the attribute values of the selected/queried object
    private void populateSelectedCountryData() {
        countryNameTextField.setText(selectedCountry.getName());
        nationalityTextField.setText(selectedCountry.getNationality());
        languageComboBox.setSelectedItem(selectedCountry.getLanguage());

        countryLabel.setText("Update");
        countrySubmitButton.setText("Update");
        countryDeleteButton.setEnabled(true);
        countryEditPanel.setVisible(true);
        citiesPanel.setVisible(true);
        countriesSplitPane.setDividerLocation(0.5);
        countrySubmitAction = SubmitAction.UPDATE;

        citiesTableModel.setRowCount(0);

        try{
            List<City> cities = selectedCountry.getCities();
            Object [][] data = new Object[cities.size()][2];
            for (int i = 0; i < cities.size(); i++) {
                data[i][0] = cities.get(i).getId();
                data[i][1] = cities.get(i).getName();
            }
            for (Object[] row : data) citiesTableModel.addRow(row);
        }catch (NullPointerException ex){
            // Don't add cities to the table if the cities list is empty.
        }
    }
    private void populateSelectedCityData() {
        cityNameTextField.setText(selectedCity.getName());
        cityLabel.setText("Update");
        citySubmitButton.setText("Update");
        cityEditPanel.setVisible(true);
        cityDeleteButton.setEnabled(true);
        citiesSplitPane.setDividerLocation(0.5);
        citySubmitAction = SubmitAction.UPDATE;
    }

    /// Resets the panel attributes values and refreshes displayed data
    public void populateData(){

        countryDeleteButton.setEnabled(false);
        cityDeleteButton.setEnabled(false);

        countryEditPanel.setVisible(false);
        citiesPanel.setVisible(false);
        cityEditPanel.setVisible(false);

        countrySubmitAction = SubmitAction.NONE;
        citySubmitAction = SubmitAction.NONE;

        countryNameTextField.setText("");
        nationalityTextField.setText("");
        cityNameTextField.setText("");

        countriesTableModel.setRowCount(0);

        try{
            List<Country> countries = airlineManagementSystem.getCountries();
            Object [][] data = new Object[countries.size()][4];
            for (int i = 0; i < countries.size(); i++) {
                data[i][0] = countries.get(i).getId();
                data[i][1] = countries.get(i).getName();
                data[i][2] = countries.get(i).getNationality();
                data[i][3] = countries.get(i).getLanguage().getName();
            }

            for (Object[] row : data) countriesTableModel.addRow(row);
        }catch (NullPointerException e){
            // Don't add countries to the table if the country list is empty.
        }

        try{
            languageComboBox.removeAllItems();
            languageComboBox.addItem("select");
            for (Language language : airlineManagementSystem.getLanguages()) {
                languageComboBox.addItem(language);
            }
        }catch (NullPointerException e){
            // Don't add languages to the combobox if the languages list is empty.
        }

    }

    public JPanel getCountriesPanel() {
        return countriesPanel;
    }

}
