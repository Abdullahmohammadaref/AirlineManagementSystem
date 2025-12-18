import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
/**
 * Panel for managing flight attendants.
 */
public class FlightAttendants {
    private JButton backButton;
    private JButton deleteButton;
    private JButton addNewFlightAttendantButton;
    private JTable flightAttendantsTable;
    private JButton submitButton;
    private JButton addLanguageButton;
    private JCheckBox certifiedInFirstAidCheckBox;
    private JTextField firstNameTextField;
    private JTextField lastNameTextField;
    private JTextField phoneNumberTextField;
    private JTextField emailTextField;
    private JTextField passportNumberTextField;
    private JComboBox passportCountryComboBox;
    private JComboBox languagesComboBox;
    private JPanel flightAttendantsPanel;
    private JSplitPane splitPane;
    private JPanel editPanel;
    private JLabel label;
    private JSpinner birthDateDaySpinner;
    private JSpinner birthDateMonthSpinner;
    private JSpinner birthDateYearSpinner;
    private JSpinner yearsOfExperienceSpinner;
    private JSpinner salarySpinner;
    private JButton flightAttendantSearchButton;
    private JTextField flightAttendantSearchTextField;
    private JCheckBox flightAttendantSearchByIdCheckBox;
    private final DefaultTableModel flightAttendantsTableModel = new DefaultTableModel(new String[]{"ID", "Years of experience", "Certified in first aid", "Salary", "Name", "Birth Date", "Email", "Phone number", "Passport number", "Passport country"}, 0);
    private SubmitAction submitAction;
    private int selectedFlightAttendantRow;
    private FlightAttendant selectedFlightAttendant;
    private final AirlineManagementSystem airlineManagementSystem;

    public FlightAttendants(AirlineManagementSystem airlineManagementSystem) {

        this.airlineManagementSystem = airlineManagementSystem;

        flightAttendantsTable.setModel(flightAttendantsTableModel);

        populateData();

        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                airlineManagementSystem.setPreviousPanel();
            }
        });
        addNewFlightAttendantButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                label.setText("Add New");
                submitButton.setText("Add New");
                editPanel.setVisible(true);
                splitPane.setDividerLocation(0.5);

                yearsOfExperienceSpinner.setModel(new SpinnerNumberModel(0, 0, 999999999, 1));
                salarySpinner.setModel(new SpinnerNumberModel(0, 0, 999999999, 1));
                birthDateDaySpinner.setModel(new SpinnerNumberModel(LocalDateTime.now().getDayOfMonth(), 1, 31, 1));
                birthDateMonthSpinner.setModel(new SpinnerNumberModel(LocalDateTime.now().getMonthValue(), 1, 12, 1));
                birthDateYearSpinner.setModel(new SpinnerNumberModel(LocalDateTime.now().getYear(), 1, 9999999, 1));
                passportNumberTextField.setText("");
                emailTextField.setText("");
                phoneNumberTextField.setText("");
                lastNameTextField.setText("");
                firstNameTextField.setText("");
                certifiedInFirstAidCheckBox.setSelected(false);
                passportCountryComboBox.setSelectedItem("select");
//        languagesList.setListData(new String[0]);

                submitAction = SubmitAction.ADD;
                selectedFlightAttendant = null;
            }
        });
        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                flightAttendantsTableModel.removeRow(selectedFlightAttendantRow);
                FlightAttendant deletedFlightAttendant = airlineManagementSystem.removeFlightAttendant(selectedFlightAttendant);
                JOptionPane.showMessageDialog(flightAttendantsPanel, "Success: Flight Attendant(" + deletedFlightAttendant + ") deleted successfully.");
                populateData();
            }
        });
        submitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    Integer yearsOfExperience = (Integer) yearsOfExperienceSpinner.getValue();
                    Integer salary = (Integer) salarySpinner.getValue();
                    String firstName = firstNameTextField.getText().strip();
                    String lastName = lastNameTextField.getText().strip();
                    String phoneNumber = phoneNumberTextField.getText().strip();
                    String email = emailTextField.getText().strip();
                    String passportNumber = passportNumberTextField.getText().strip();
                    Boolean certifiedInFirstAid = certifiedInFirstAidCheckBox.isSelected();
                    int day = (Integer) birthDateDaySpinner.getValue();
                    int month = (Integer) birthDateMonthSpinner.getValue();
                    int year = (Integer) birthDateYearSpinner.getValue();
                    LocalDate birthDate = LocalDate.of(year, month, day);


                    if( firstName.isEmpty() || lastName.isEmpty() || email.isEmpty() || phoneNumber.isEmpty() || passportNumber.isEmpty()) {
                        JOptionPane.showMessageDialog(flightAttendantsPanel, "Error: Please fill in all mandatory fields.");
                        return;
                    }

                    Country passportCountry = (Country) passportCountryComboBox.getSelectedItem();

                    // Todo: check if this is good validation
                    if( passportCountry == null || passportCountryComboBox.getSelectedItem().equals("select")) {
                        JOptionPane.showMessageDialog(flightAttendantsPanel, "Error: Please fill in all mandatory fields.");
                        return;
                    }

                    if(submitAction == SubmitAction.ADD) {
                        synchronized (airlineManagementSystem.getLock()) {
                            FlightAttendant newFlightAttendant = airlineManagementSystem.addNewFlightAttendant(yearsOfExperience, certifiedInFirstAid, firstName, lastName, phoneNumber, email, passportNumber, passportCountry, birthDate, salary);
                            JOptionPane.showMessageDialog(flightAttendantsPanel, "Success: New flight attendant(" + newFlightAttendant + ") added.");
                        }
                    } else if(submitAction == SubmitAction.UPDATE) {
                        synchronized (airlineManagementSystem.getLock()) {
                            selectedFlightAttendant = airlineManagementSystem.getFlightAttendants().get(selectedFlightAttendantRow);
                            selectedFlightAttendant.setCertifiedInFirstAid(certifiedInFirstAid);
                            selectedFlightAttendant.setYearsOfExperience(yearsOfExperience);
                            selectedFlightAttendant.setSalary(salary);
                            selectedFlightAttendant.setFirstName(firstName);
                            selectedFlightAttendant.setLastName(lastName);
                            selectedFlightAttendant.setEmail(email);
                            selectedFlightAttendant.setPhoneNumber(phoneNumber);
                            selectedFlightAttendant.setPassportNumber(passportNumber);
                            selectedFlightAttendant.setPassportCountry(passportCountry);
                            selectedFlightAttendant.setBirthDate(birthDate);
                            JOptionPane.showMessageDialog(flightAttendantsPanel, "Success: Flight Attendant("+ selectedFlightAttendant +") data updated.");
                        }
                    }
                    populateData();
                } catch (ClassCastException ex) {
                    JOptionPane.showMessageDialog(flightAttendantsPanel, "Error: Please fill in all mandatory fields.");
                }
            }
        });
        flightAttendantsTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                super.mouseClicked(e);
                selectedFlightAttendantRow = flightAttendantsTable.getSelectedRow();
                selectedFlightAttendant = airlineManagementSystem.getFlightAttendants().get(selectedFlightAttendantRow);
                populateSelectedFlightAttendantData();
            }
        });

        flightAttendantSearchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String input =  flightAttendantSearchTextField.getText().strip();
                FlightAttendant flightAttendant;
                if (flightAttendantSearchByIdCheckBox.isSelected()) {
                    try{
                        Integer id = Integer.parseInt(flightAttendantSearchTextField.getText());
                        flightAttendant = airlineManagementSystem.searchFlightAttendant("id", id);
                    } catch (NumberFormatException ex){
                        JOptionPane.showMessageDialog(flightAttendantsPanel, "Error: Please enter a valid integer.");
                        return;
                    }
                } else {
                    JOptionPane.showMessageDialog(flightAttendantsPanel, "Error: Please select one of the following searching methods available.");
                    return;
                }

                if (flightAttendant == null) {
                    JOptionPane.showMessageDialog(flightAttendantsPanel, "Error: No flightAttendant exist with this id.");
                } else {
                    selectedFlightAttendant = flightAttendant;
                    populateSelectedFlightAttendantData();
                }
            }
        });
    }
    /// Populate the edit panel attributes with the attribute values of the selected/queried object
    private void populateSelectedFlightAttendantData() {
        yearsOfExperienceSpinner.setValue(selectedFlightAttendant.getYearsOfExperience());
        salarySpinner.setValue(selectedFlightAttendant.getSalary());
        firstNameTextField.setText(selectedFlightAttendant.getFirstName());
        lastNameTextField.setText(selectedFlightAttendant.getLastName());
        phoneNumberTextField.setText(selectedFlightAttendant.getPhoneNumber());
        emailTextField.setText(selectedFlightAttendant.getEmail());
        passportNumberTextField.setText(selectedFlightAttendant.getPassportNumber());
        birthDateDaySpinner.setValue(selectedFlightAttendant.getBirthDate().getDayOfMonth());
        birthDateMonthSpinner.setValue(selectedFlightAttendant.getBirthDate().getMonthValue());
        birthDateYearSpinner.setValue(selectedFlightAttendant.getBirthDate().getYear());
        certifiedInFirstAidCheckBox.setSelected(selectedFlightAttendant.isCertifiedInFirstAid());

        passportCountryComboBox.setSelectedItem(selectedFlightAttendant.getPassportCountry());


        label.setText("Update");
        submitButton.setText("Update");
        deleteButton.setEnabled(true);
        editPanel.setVisible(true);
        splitPane.setDividerLocation(0.5);
        submitAction = SubmitAction.UPDATE;
    }
    /// Resets the panel attributes values and refreshes displayed data
    public void populateData() {
        deleteButton.setEnabled(false);

        editPanel.setVisible(false);

        submitAction = SubmitAction.NONE;

        selectedFlightAttendant = null;

        yearsOfExperienceSpinner.setModel(new SpinnerNumberModel(0, 0, 999999999, 1));
        salarySpinner.setModel(new SpinnerNumberModel(0, 0, 999999999, 1));
        birthDateDaySpinner.setModel(new SpinnerNumberModel(LocalDateTime.now().getDayOfMonth(), 1, 31, 1));
        birthDateMonthSpinner.setModel(new SpinnerNumberModel(LocalDateTime.now().getMonthValue(), 1, 12, 1));
        birthDateYearSpinner.setModel(new SpinnerNumberModel(LocalDateTime.now().getYear(), 1, 9999999, 1));
        passportNumberTextField.setText("");
        emailTextField.setText("");
        phoneNumberTextField.setText("");
        lastNameTextField.setText("");
        firstNameTextField.setText("");
        certifiedInFirstAidCheckBox.setSelected(false);



        flightAttendantsTableModel.setRowCount(0);
        try{
            List<FlightAttendant> flightAttendants = airlineManagementSystem.getFlightAttendants();
            Object [][] data = new Object[flightAttendants.size()][10];
            for (int i = 0; i < flightAttendants.size(); i++) {
                data[i][0] = flightAttendants.get(i).getId();
                data[i][1] = flightAttendants.get(i).getYearsOfExperience();
    //            data[i][2] = FlightAttendant.flightAttendants.get(i).getLanguages();
                data[i][2] = flightAttendants.get(i).isCertifiedInFirstAid();
                data[i][3] = flightAttendants.get(i).getSalary();
                data[i][4] = flightAttendants.get(i).getFirstName() + " " + flightAttendants.get(i).getLastName();
                data[i][5] = flightAttendants.get(i).getBirthDate();
                data[i][6] = flightAttendants.get(i).getEmail();
                data[i][7] = flightAttendants.get(i).getPhoneNumber();
                data[i][8] = flightAttendants.get(i).getPassportNumber();
                data[i][9] = flightAttendants.get(i).getPassportCountry().getName();
            }

            for (Object[] row : data) flightAttendantsTableModel.addRow(row);

        }catch (NullPointerException _){
            // Skip adding objects to the table when there is no objects in the list
        }

        try{
            passportCountryComboBox.removeAllItems();
            passportCountryComboBox.addItem("select");
            for (Country country : airlineManagementSystem.getCountries()) {
                passportCountryComboBox.addItem(country);
            }
        }catch (NullPointerException _){
            // Skip adding objects when there is no objects in the list
        }

        try{
            languagesComboBox.removeAllItems();
            languagesComboBox.addItem("select");
            for (Language language : airlineManagementSystem.getLanguages()) {
                languagesComboBox.addItem(language);
            }
        }catch (NullPointerException _){
            // Skip adding objects when there is no objects in the list
        }
    }

    public JPanel getPanel() {
        return flightAttendantsPanel;
    }
}
