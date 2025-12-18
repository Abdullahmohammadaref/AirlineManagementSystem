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
 * Panel for managing passengers
 */
public class Passengers {
    private JPanel bookingsPanel;
    private JButton backButton;
    private JButton deleteBookingButton;
    private JButton addNewBookingButton;
    private JTable bookingsTabel;
    private JSplitPane bookingsSplitPane;
    private JPanel bookingEditPanel;
    private JLabel bookingLabel;
    private JComboBox flightInstanceComboBox;
    private JSpinner pricePaidSpinner;
    private JComboBox seatComboBox;
    private JTextField bookingReferenceTextField;
    private JComboBox fareComboBox;
    private JButton addNewPassengerButton;
    private JButton deletePassengerButton;
    private JTable passengersTable;
    private JTextField firstNameTextField;
    private JTextField lastNameTextField;
    private JSpinner birthDateDaySpinner;
    private JSpinner birthDateMonthSpinner;
    private JSpinner birthDateYearSpinner;
    private JTextField phoneNumberTextField;
    private JTextField emailTextField;
    private JTextField passportNumberTextField;
    private JButton passengerSubmitButton;
    private JPanel passengersPanel;
    private JSplitPane passengersSplitPane;
    private JPanel passengerEditPanel;
    private JLabel passengerLabel;
    private JButton bookingSubmitButton;
    private JComboBox passportCountryComboBox;
    private JButton passengerSearchButton;
    private JTextField passengerSearchTextField;
    private JCheckBox passengerSearchByIdCheckBox;
    private JButton bookingSearchButton;
    private JTextField bookingSearchTextField;
    private JCheckBox bookingSearchByIdCheckBox;
    private JCheckBox bookingSearchBybookingReferenceCheckBox;
    private JComboBox flightComboBox;

    private final DefaultTableModel passengersTableModel = new DefaultTableModel(new String[]{"id", "Name", "Birth date", "Phone number", "Email", "Passport number", "Passport country"}, 0);
    private SubmitAction passengerSubmitAction;
    private int selectedPassengerRow;
    private final DefaultTableModel bookingsTableModel = new DefaultTableModel(new String[]{"id", "Booking reference (PNR)", "Passenger", "Flight instance", "Fare", "Seat", "Price paid"}, 0);
    private SubmitAction bookingSubmitAction;
    private int selectedBookingRow;

    private Passenger selectedPassenger;
    private Booking selectedBooking;
    private final AirlineManagementSystem airlineManagementSystem;

    public Passengers(AirlineManagementSystem airlineManagementSystem) {

        this.airlineManagementSystem = airlineManagementSystem;

        passengersTable.setModel(passengersTableModel);
        bookingsTabel.setModel(bookingsTableModel);

        populateData();

        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                airlineManagementSystem.setPreviousPanel();
            }
        });
        /// ////////////// Passenger //////////////////////////////
        addNewPassengerButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                passengerLabel.setText("Add New");
                passengerSubmitButton.setText("Add New");
                passengerEditPanel.setVisible(true);
                bookingsPanel.setVisible(false);

                firstNameTextField.setText("");
                lastNameTextField.setText("");
                phoneNumberTextField.setText("");
                emailTextField.setText("");
                passportNumberTextField.setText("");
                birthDateDaySpinner.setModel(new SpinnerNumberModel(LocalDateTime.now().getDayOfMonth(), 1, 31, 1));
                birthDateMonthSpinner.setModel(new SpinnerNumberModel(LocalDateTime.now().getMonthValue(), 1, 12, 1));
                birthDateYearSpinner.setModel(new SpinnerNumberModel(LocalDateTime.now().getYear(), 1, 9999999, 1));
                passportCountryComboBox.setSelectedItem("select");

                passengersSplitPane.setDividerLocation(0.5);
                deletePassengerButton.setEnabled(false);
                passengerSubmitAction = SubmitAction.ADD;
                selectedPassenger = null;
            }
        });
        deletePassengerButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                passengersTableModel.removeRow(selectedPassengerRow);
                Passenger deltePassenger = airlineManagementSystem.removePassenger(selectedPassenger);
                JOptionPane.showMessageDialog(passengersPanel, "Success: Passenger(" + deltePassenger + ") deleted successfully.");
                populateData();
            }
        });
        passengersTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                super.mouseClicked(e);
                selectedPassengerRow = passengersTable.getSelectedRow();
                selectedPassenger = airlineManagementSystem.getPassengers().get(selectedPassengerRow);
                populateSelectedPassengerData();
            }
        });

        passengerSubmitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    String firstName = firstNameTextField.getText().trim();
                    String lastName = lastNameTextField.getText().trim();
                    String phoneNumber = phoneNumberTextField.getText().trim();
                    String email = emailTextField.getText().trim();
                    String passportNumber = passportNumberTextField.getText().trim();
                    int birthDay = (int) birthDateDaySpinner.getValue();
                    int birthMonth = (int) birthDateMonthSpinner.getValue();
                    int birthYear = (int) birthDateYearSpinner.getValue();
                    LocalDate birthDate = LocalDate.of(birthYear, birthMonth, birthDay);

                    if( firstName.isEmpty() || lastName.isEmpty() || phoneNumber.isEmpty() || email.isEmpty() || passportNumber.isEmpty()) {
                        JOptionPane.showMessageDialog(passengersPanel, "Error: Please fill in all mandatory fields.");
                        return;
                    }

                    Country passportCountry = (Country) passportCountryComboBox.getSelectedItem();

                    if( passportCountry == null || passportCountryComboBox.getSelectedItem().equals("select")) {
                        JOptionPane.showMessageDialog(passengersPanel, "Error: Please fill in all mandatory fields.");
                        return;
                    }

                    if(passengerSubmitAction == SubmitAction.ADD) {
                        synchronized (airlineManagementSystem.getLock()) {
                            Passenger passenger = airlineManagementSystem.addNewPassenger(firstName, lastName, phoneNumber, email, passportNumber, passportCountry, birthDate);
                            JOptionPane.showMessageDialog(passengersPanel, "Success: New passenger(" + passenger + ") added.");
                        }
                    } else if(passengerSubmitAction == SubmitAction.UPDATE) {
                        synchronized (airlineManagementSystem.getLock()) {
                            Passenger passenger = airlineManagementSystem.getPassengers().get(selectedPassengerRow);
                            passenger.setFirstName(firstName);
                            passenger.setLastName(lastName);
                            passenger.setPhoneNumber(phoneNumber);
                            passenger.setEmail(email);
                            passenger.setPassportNumber(passportNumber);
                            passenger.setPassportCountry(passportCountry);
                            passenger.setBirthDate(birthDate);
                            JOptionPane.showMessageDialog(passengersPanel, "Success: passenger(" + passenger + ") data updated.");
                        }
                    }
                    populateData();
                } catch (ClassCastException ex) {
                    JOptionPane.showMessageDialog(passengersPanel, "Error: Please fill in all mandatory fields.");
                }
            }
        });
        /// /////////////// Booking ////////////////////////////////////////
        addNewBookingButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                bookingLabel.setText("Add New");
                bookingSubmitButton.setText("Add New");
                bookingEditPanel.setVisible(true);

                bookingReferenceTextField.setText("");

                fareComboBox.setSelectedItem("select");
                seatComboBox.setSelectedItem("select");
                pricePaidSpinner.setModel(new SpinnerNumberModel(0.0, 0.0, 99999999, 0.01));

                bookingsSplitPane.setDividerLocation(0.5);
                deleteBookingButton.setEnabled(false);
                bookingSubmitAction = SubmitAction.ADD;
                selectedBooking = null;

                flightComboBox.removeAllItems();
                flightComboBox.addItem("select");
                flightComboBox.setSelectedItem("select");
                try {
                    for (CommercialFlight commercialflight : airlineManagementSystem.getCommercialFlights()) {
                        flightComboBox.addItem(commercialflight);
                    }
                } catch (ClassCastException ex) {
                    // Ignore invalid selection
                }


            }
        });
        deleteBookingButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                bookingsTableModel.removeRow(selectedBookingRow);
                Booking deletedBooking = selectedPassenger.removeBooking(selectedBooking);
                JOptionPane.showMessageDialog(bookingsPanel, "Success: Deleted(" + deletedBooking + ") deleted successfully.");
                populateData();
            }
        });
        flightInstanceComboBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                fareComboBox.removeAllItems();
                fareComboBox.addItem("select");
                fareComboBox.setSelectedItem("select");
                try {
                    CommercialFlightInstance selectedFlightInstance = (CommercialFlightInstance) flightInstanceComboBox.getSelectedItem();
                    for (Fare fare : selectedFlightInstance.getFares()) {
                            fareComboBox.addItem(fare);
                    }
                } catch (ClassCastException | NullPointerException ex) {
                    // Ignore invalid selection
                }
            }
        });

        fareComboBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                seatComboBox.removeAllItems();
                seatComboBox.addItem("select");
                seatComboBox.setSelectedItem("select");
                try {
                    Fare selectedFare = (Fare) fareComboBox.getSelectedItem();
                    for (Seat seat : selectedFare.getCabin().getSeats()) {
                        seatComboBox.addItem(seat);
                    }
                } catch (ClassCastException | NullPointerException ex) {
                    // Ignore invalid selection
                }
            }
        });

        bookingsTabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                super.mouseClicked(e);
                selectedBookingRow = bookingsTabel.getSelectedRow();
                selectedBooking = selectedPassenger.getBookings().get(selectedBookingRow);
                populateSelectedBookingData();
            }
        });
        bookingSubmitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    String bookingReference = bookingReferenceTextField.getText().strip();
                    Double pricePaid = (Double) pricePaidSpinner.getValue();


                    if( bookingReference.isEmpty()) {
                        JOptionPane.showMessageDialog(bookingsPanel, "Error: Please fill in all mandatory fields.");
                        return;
                    }

                    CommercialFlightInstance flightInstance = (CommercialFlightInstance) flightInstanceComboBox.getSelectedItem();
                    Fare fare = (Fare) fareComboBox.getSelectedItem();
                    Seat seat = (Seat) seatComboBox.getSelectedItem();
                    if(flightInstance == null || flightInstanceComboBox.getSelectedItem().equals("select") || fare == null || fareComboBox.getSelectedItem().equals("select") || seat == null || seatComboBox.getSelectedItem().equals("select")) {
                        JOptionPane.showMessageDialog(bookingsPanel, "Error: Please fill in all mandatory fields.");
                        return;
                    }



                    if(bookingSubmitAction == SubmitAction.ADD) {
                        synchronized (airlineManagementSystem.getLock()) {
                            Booking booking = selectedPassenger.addBooking(bookingReference, flightInstance, fare, seat, pricePaid);
                            if (booking == null) {
                                JOptionPane.showMessageDialog(bookingsPanel, "Error: booking with the same bookingReference number already exists.");
                            } else {
                                JOptionPane.showMessageDialog(bookingsPanel, "Success: New booking(" + booking + ") added.");
                            }
                        }
                    } else if(bookingSubmitAction == SubmitAction.UPDATE) {
                        synchronized (airlineManagementSystem.getLock()) {
                            Booking bookingSearchBookingReference = selectedPassenger.searchBooking("bookingReference", bookingReference);
                            if (bookingSearchBookingReference == null || bookingSearchBookingReference.equals(selectedBooking)) {
                                selectedBooking.setCommercialFlightInstance(flightInstance);
                                selectedBooking.setFare(fare);
                                selectedBooking.setCurrentSeat(seat);
                                selectedBooking.setBookingReference(bookingReference);
                                selectedBooking.setPricePaid(pricePaid);
                                JOptionPane.showMessageDialog(bookingsPanel, "Success: Booking("+ selectedBooking +") data updated.");
                            } else {
                                JOptionPane.showMessageDialog(bookingsPanel, "Error: Booking with the same bookingReference number already exists.");
                            }
                        }


                        JOptionPane.showMessageDialog(bookingsPanel, "Booking data updated.");
                    }
                    populateData();
                } catch (ClassCastException ex) {
                    JOptionPane.showMessageDialog(bookingsPanel, "Error: Please fill in all mandatory fields.");
                }
            }
        });
        passengerSearchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String input =  passengerSearchTextField.getText().strip();
                Passenger passenger;
                if (passengerSearchByIdCheckBox.isSelected()) {
                    try{
                        Integer id = Integer.parseInt(passengerSearchTextField.getText());
                        passenger = airlineManagementSystem.searchPassenger("id", id);
                    } catch (NumberFormatException ex){
                        JOptionPane.showMessageDialog(passengersPanel, "Error: Please enter a valid integer.");
                        return;
                    }
                } else {
                    JOptionPane.showMessageDialog(passengersPanel, "Error: Please select one of the following searching methods available.");
                    return;
                }

                if (passenger == null) {
                    JOptionPane.showMessageDialog(passengersPanel, "Error: No passenger exist with this id.");
                } else {
                    selectedPassenger = passenger;
                    populateSelectedPassengerData();
                }
            }
        });
        bookingSearchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String input =  bookingSearchTextField.getText().strip();
                Booking booking;
                if (bookingSearchByIdCheckBox.isSelected()) {
                    try{
                        Integer id = Integer.parseInt(bookingSearchTextField.getText());
                        booking = selectedPassenger.searchBooking("id", id);
                    } catch (NumberFormatException ex){
                        JOptionPane.showMessageDialog(bookingsPanel, "Error: Please enter a valid integer.");
                        return;
                    }
                } else if (bookingSearchBybookingReferenceCheckBox.isSelected()) {
                    booking = selectedPassenger.searchBooking("bookingReference", input);
                } else {
                    JOptionPane.showMessageDialog(bookingsPanel, "Error: Please select one of the following searching methods available.");
                    return;
                }

                if (booking == null) {
                    JOptionPane.showMessageDialog(bookingsPanel, "Error: No booking exist with this id or bookingReference number exists in this Passenger("+selectedPassenger+").");
                } else {
                    selectedBooking = booking;
                    populateSelectedBookingData();
                }
            }
        });
        bookingSearchByIdCheckBox.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                super.mouseClicked(e);
                bookingSearchBybookingReferenceCheckBox.setSelected(false);
            }
        });
        bookingSearchBybookingReferenceCheckBox.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                super.mouseClicked(e);
                bookingSearchByIdCheckBox.setSelected(false);
            }
        });
        flightComboBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                flightInstanceComboBox.removeAllItems();
                flightInstanceComboBox.addItem("select");
                flightInstanceComboBox.setSelectedItem("select");
                try {
                    CommercialFlight selectedCommercialFlight = (CommercialFlight) flightComboBox.getSelectedItem();
                    for (CommercialFlightInstance commercialFlightInstance : selectedCommercialFlight.getFlightInstances()) {
                        flightInstanceComboBox.addItem(commercialFlightInstance);
                    }
                } catch (ClassCastException | NullPointerException ex) {
                    // Ignore invalid selection
                }
            }
        });
    }
    /// Populate the edit panel attributes with the attribute values of the selected/queried object
    private void populateSelectedBookingData() {
        bookingReferenceTextField.setText(selectedBooking.getBookingReference());

        flightComboBox.removeAllItems();
        flightComboBox.addItem("select");
        flightComboBox.setSelectedItem("select");
        try {
            for (CommercialFlight commercialflight : airlineManagementSystem.getCommercialFlights()) {
                flightComboBox.addItem(commercialflight);
            }
        } catch (ClassCastException ex) {
            // Ignore invalid selection
        }
        flightComboBox.setSelectedItem(selectedBooking.getCommercialFlightInstance().getCommercialFlight());
        
        flightInstanceComboBox.setSelectedItem(selectedBooking.getCommercialFlightInstance());
        fareComboBox.setSelectedItem(selectedBooking.getFare());
        seatComboBox.setSelectedItem(selectedBooking.getCurrentSeat());
        pricePaidSpinner.setValue(selectedBooking.getPricePaid());

        bookingLabel.setText("Update");
        bookingSubmitButton.setText("Update");
        bookingEditPanel.setVisible(true);
        deleteBookingButton.setEnabled(true);
        bookingsSplitPane.setDividerLocation(0.5);
        bookingSubmitAction = SubmitAction.UPDATE;
    }
    private void populateSelectedPassengerData() {
        firstNameTextField.setText(selectedPassenger.getFirstName());
        lastNameTextField.setText(selectedPassenger.getLastName());
        phoneNumberTextField.setText(selectedPassenger.getPhoneNumber());
        emailTextField.setText(selectedPassenger.getEmail());
        passportNumberTextField.setText(selectedPassenger.getPassportNumber());
        passportCountryComboBox.setSelectedItem(selectedPassenger.getPassportCountry());
        birthDateDaySpinner.setValue(selectedPassenger.getBirthDate().getDayOfMonth());
        birthDateMonthSpinner.setValue(selectedPassenger.getBirthDate().getMonthValue());
        birthDateYearSpinner.setValue(selectedPassenger.getBirthDate().getYear());


        passengerLabel.setText("Update");
        passengerSubmitButton.setText("Update");
        deletePassengerButton.setEnabled(true);
        passengerEditPanel.setVisible(true);
        bookingsPanel.setVisible(true);
        passengersSplitPane.setDividerLocation(0.5);
        passengerSubmitAction = SubmitAction.UPDATE;

        bookingsTableModel.setRowCount(0);

        Object [][] data = new Object[selectedPassenger.getBookings().size()][7];
        for (int i = 0; i < selectedPassenger.getBookings().size(); i++) {
            data[i][0] = selectedPassenger.getBookings().get(i).getId();
            data[i][1] = selectedPassenger.getBookings().get(i).getBookingReference();
            data[i][2] = selectedPassenger.getBookings().get(i).getPassenger().getFirstName() + " " + selectedPassenger.getBookings().get(i).getPassenger().getLastName();
            data[i][3] = selectedPassenger.getBookings().get(i).getCommercialFlightInstance().getCommercialFlight().getNumber() + " - " + selectedPassenger.getBookings().get(i).getCommercialFlightInstance().getDepartureDateTime().toLocalDate().toString() + " " + selectedPassenger.getBookings().get(i).getCommercialFlightInstance().getDepartureDateTime().toLocalTime().toString() + " -> " + selectedPassenger.getBookings().get(i).getCommercialFlightInstance().getArrivalDateTime().toLocalDate().toString() + " " + selectedPassenger.getBookings().get(i).getCommercialFlightInstance().getArrivalDateTime().toLocalTime().toString();
            data[i][4] = selectedPassenger.getBookings().get(i).getFare().getName();
            data[i][5] = selectedPassenger.getBookings().get(i).getCurrentSeat().getRow().toString() + selectedPassenger.getBookings().get(i).getCurrentSeat().getColumn();
            data[i][6] = "$" + selectedPassenger.getBookings().get(i).getPricePaid();

        }
        for (Object[] row : data) bookingsTableModel.addRow(row);
    }

    /// Resets the panel attributes values and refreshes displayed data
    public void populateData() {
        deletePassengerButton.setEnabled(false);
        deleteBookingButton.setEnabled(false);



        passengerEditPanel.setVisible(false);
        bookingsPanel.setVisible(false);
        bookingEditPanel.setVisible(false);


        passengerSubmitAction = SubmitAction.NONE;
        bookingSubmitAction = SubmitAction.NONE;


        selectedPassenger = null;
        selectedBooking = null;


        firstNameTextField.setText("");
        lastNameTextField.setText("");
        phoneNumberTextField.setText("");
        emailTextField.setText("");
        passportNumberTextField.setText("");
        bookingReferenceTextField.setText("");
        birthDateDaySpinner.setModel(new SpinnerNumberModel(LocalDateTime.now().getDayOfMonth(), 1, 31, 1));
        birthDateMonthSpinner.setModel(new SpinnerNumberModel(LocalDateTime.now().getMonthValue(), 1, 12, 1));
        birthDateYearSpinner.setModel(new SpinnerNumberModel(LocalDateTime.now().getYear(), 1, 9999999, 1));
        pricePaidSpinner.setModel(new SpinnerNumberModel(0.0, 0.0, 99999999, 0.01));


        passengersTableModel.setRowCount(0);
        try{
            List<Passenger> passengers = airlineManagementSystem.getPassengers();
            Object [][] data = new Object[passengers.size()][7];
            for (int i = 0; i < passengers.size(); i++) {
                data[i][0] = passengers.get(i).getId();
                data[i][1] = passengers.get(i).getFirstName() + " " + passengers.get(i).getLastName();
                data[i][2] = passengers.get(i).getBirthDate().toString();
                data[i][3] = passengers.get(i).getPhoneNumber();
                data[i][4] = passengers.get(i).getEmail();
                data[i][5] = passengers.get(i).getPassportNumber();
                data[i][6] = passengers.get(i).getPassportCountry().getName();
            }

            for (Object[] row : data) passengersTableModel.addRow(row);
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

    public JPanel getPassengersPanel() {
        return passengersPanel;
    }
}
