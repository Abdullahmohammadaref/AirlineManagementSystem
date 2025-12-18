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
 * Panel for managing pilots
 */
public class Pilots {
    private JButton backButton;
    private JButton deleteButton;
    private JButton addNewPilotButton;
    private JTable pilotsTable;
    private JTextField licenceNumberTextField;
    private JButton submitButton;
    private JTextField firstNameTextField;
    private JTextField lastNameTextField;
    private JTextField phoneNumberTextField;
    private JTextField emailTextField;
    private JTextField passportNumberTextField;
    private JPanel editPanel;
    private JSplitPane splitPane;
    private JLabel label;
    private JPanel pilotsPanel;
    private JComboBox passportCountryComboBox;
    private JSpinner birthDateDaySpinner;
    private JSpinner birthDateMonthSpinner;
    private JSpinner birthDateYearSpinner;
    private JSpinner flightHoursSpinner;
    private JSpinner salarySpinner;
    private JButton pilotSearchButton;
    private JTextField pilotSearchTextField;
    private JCheckBox pilotSearchByIdCheckBox;
    private final DefaultTableModel pilotsTableModel = new DefaultTableModel(new String[]{"ID", "Licence Number", "Flight Hours", "Salary", "Name", "Birth Date", "Phone Number", "Email", "Passport Number", "Passport Country"}, 0);
    private SubmitAction submitAction;
    private int selectedPilotRow;
    private Pilot selectedPilot;
    private final AirlineManagementSystem airlineManagementSystem;

    public Pilots(AirlineManagementSystem airlineManagementSystem) {

        this.airlineManagementSystem = airlineManagementSystem;

        pilotsTable.setModel(pilotsTableModel);

        populateData();

        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                airlineManagementSystem.setPreviousPanel();
            }
        });
        addNewPilotButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                label.setText("Add New");
                submitButton.setText("Add New");
                editPanel.setVisible(true);
                splitPane.setDividerLocation(0.5);
                flightHoursSpinner.setModel(new SpinnerNumberModel(0, 0, 999999999, 1));
                salarySpinner.setModel(new SpinnerNumberModel(0, 0, 999999999, 1));
                birthDateDaySpinner.setModel(new SpinnerNumberModel(LocalDateTime.now().getDayOfMonth(), 1, 31, 1));
                birthDateMonthSpinner.setModel(new SpinnerNumberModel(LocalDateTime.now().getMonthValue(), 1, 12, 1));
                birthDateYearSpinner.setModel(new SpinnerNumberModel(LocalDateTime.now().getYear(), 1, 9999999, 1));
                licenceNumberTextField.setText("");
                firstNameTextField.setText("");
                lastNameTextField.setText("");
                phoneNumberTextField.setText("");
                emailTextField.setText("");
                passportNumberTextField.setText("");
                passportCountryComboBox.setSelectedItem("select");
                submitAction = SubmitAction.ADD;
                selectedPilot = null;
            }
        });
        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                pilotsTableModel.removeRow(selectedPilotRow);
                Pilot deletedPilot = airlineManagementSystem.removePilot(selectedPilot);
                JOptionPane.showMessageDialog(pilotsPanel, "Success: Pilot(" + deletedPilot + ") deleted successfully.");
                populateData();
            }
        });
        pilotsTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                super.mouseClicked(e);
                selectedPilotRow = pilotsTable.getSelectedRow();
                selectedPilot = airlineManagementSystem.getPilots().get(selectedPilotRow);
                populateSelectedPilotData();
            }
        });
        submitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    String licenceNumber = licenceNumberTextField.getText();
                    Integer flightHours = ((Integer) flightHoursSpinner.getValue());
                    Integer salary = ((Integer) salarySpinner.getValue());
                    String firstName = firstNameTextField.getText();
                    String lastName = lastNameTextField.getText();
                    String phoneNumber = phoneNumberTextField.getText();
                    String email = emailTextField.getText();
                    String passportNumber = passportNumberTextField.getText();
                    Country passportCountry = (Country) passportCountryComboBox.getSelectedItem();
                    int day = (Integer) birthDateDaySpinner.getValue();
                    int month = (Integer) birthDateMonthSpinner.getValue();
                    int year = (Integer) birthDateYearSpinner.getValue();
                    LocalDate birthDate = LocalDate.of(year, month, day);


                    if (submitAction == SubmitAction.ADD) {

                        synchronized (airlineManagementSystem.getLock()) {
                            Pilot pilot = airlineManagementSystem.addNewPilot(licenceNumber, flightHours, firstName, lastName, phoneNumber, email, passportNumber, passportCountry, birthDate, salary);
                            if (pilot == null) {
                                JOptionPane.showMessageDialog(pilotsPanel, "Error: Pilot with the same name already exists.");
                            } else {
                                JOptionPane.showMessageDialog(pilotsPanel, "Success: New pilot(" + pilot + ") added.");
                            }
                        }
                    } else if (submitAction == SubmitAction.UPDATE) {
                        synchronized (airlineManagementSystem.getLock()) {
                            selectedPilot.setLicenseNumber(licenceNumber);
                            selectedPilot.setFlightHours(flightHours);
                            selectedPilot.setSalary(salary);
                            selectedPilot.firstName = firstName;
                            selectedPilot.lastName = lastName;
                            selectedPilot.phoneNumber = phoneNumber;
                            selectedPilot.email = email;
                            selectedPilot.passportNumber = passportNumber;
                            selectedPilot.passportCountry = passportCountry;
                            JOptionPane.showMessageDialog(pilotsPanel, "Success: Pilot("+ selectedPilot +") data updated.");
                        }
                    }

                    populateData();

                } catch (ClassCastException ex) {
                    JOptionPane.showMessageDialog(pilotsPanel, "Error: Please fill in all mandatory fields.");
                }
            }
        });
        pilotSearchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String input =  pilotSearchTextField.getText().strip();
                Pilot pilot;
                if (pilotSearchByIdCheckBox.isSelected()) {
                    try{
                        Integer id = Integer.parseInt(pilotSearchTextField.getText());
                        pilot = airlineManagementSystem.searchPilot("id", id);
                    } catch (NumberFormatException ex){
                        JOptionPane.showMessageDialog(pilotsPanel, "Error: Please enter a valid integer.");
                        return;
                    }
                } else {
                    JOptionPane.showMessageDialog(pilotsPanel, "Error: Please select one of the following searching methods available.");
                    return;
                }

                if (pilot == null) {
                    JOptionPane.showMessageDialog(pilotsPanel, "Error: No pilot exist with this id or licence number.");
                } else {
                    selectedPilot = pilot;
                    populateSelectedPilotData();
                }
            }
        });
    }
    /// Populate the edit panel attributes with the attribute values of the selected/queried object
    private void populateSelectedPilotData() {
        licenceNumberTextField.setText(String.valueOf(selectedPilot.getLicenceNumber()));
        flightHoursSpinner.setValue(selectedPilot.getFlightHours());
        salarySpinner.setValue(selectedPilot.getSalary());
        firstNameTextField.setText(selectedPilot.getFirstName());
        lastNameTextField.setText(selectedPilot.getLastName());
        birthDateDaySpinner.setValue(selectedPilot.getBirthDate().getDayOfMonth());
        birthDateMonthSpinner.setValue(selectedPilot.getBirthDate().getMonthValue());
        birthDateYearSpinner.setValue(selectedPilot.getBirthDate().getYear());
        phoneNumberTextField.setText(selectedPilot.getPhoneNumber());
        emailTextField.setText(selectedPilot.getEmail());
        passportNumberTextField.setText(selectedPilot.getPassportNumber());

        passportCountryComboBox.setSelectedItem(selectedPilot.getPassportCountry());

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

        selectedPilot = null;

        licenceNumberTextField.setText("");
        firstNameTextField.setText("");
        lastNameTextField.setText("");
        phoneNumberTextField.setText("");
        emailTextField.setText("");
        passportNumberTextField.setText("");

        flightHoursSpinner.setModel(new SpinnerNumberModel(0, 0, 999999999, 1));
        salarySpinner.setModel(new SpinnerNumberModel(0, 0, 999999999, 1));
        birthDateDaySpinner.setModel(new SpinnerNumberModel(LocalDateTime.now().getDayOfMonth(), 1, 31, 1));
        birthDateMonthSpinner.setModel(new SpinnerNumberModel(LocalDateTime.now().getMonthValue(), 1, 12, 1));
        birthDateYearSpinner.setModel(new SpinnerNumberModel(LocalDateTime.now().getYear(), 1, 9999999, 1));



        pilotsTableModel.setRowCount(0);

        try{
            List<Pilot> pilots = airlineManagementSystem.getPilots();
            Object [][] data = new Object[pilots.size()][10];
            for (int i = 0; i < pilots.size(); i++) {
                data[i][0] = pilots.get(i).getId();
                data[i][1] = pilots.get(i).getLicenceNumber();
                data[i][2] = pilots.get(i).getFlightHours();
                data[i][3] = pilots.get(i).getSalary();
                data[i][4] = pilots.get(i).getFirstName() + " " + pilots.get(i).getLastName();
                data[i][5] = pilots.get(i).getBirthDate();
                data[i][6] = pilots.get(i).getPhoneNumber();
                data[i][7] = pilots.get(i).getEmail();
                data[i][8] = pilots.get(i).getPassportNumber();
                data[i][9] = pilots.get(i).getPassportCountry();
            }

            for (Object[] row : data) pilotsTableModel.addRow(row);
        }catch (NullPointerException _){
            // Skip adding objects when there is no objects in the list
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
    }

    public JPanel getPanel() {
        return pilotsPanel;
    }
}
