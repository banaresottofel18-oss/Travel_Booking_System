import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class hotelGUI extends JFrame implements ActionListener {

    private JLabel title, locationLabel, checkInLabel, checkOutLabel, guestsLabel;
    private JComboBox<String> cmbLocation;
    private JTextField txtCheckIn, txtCheckOut;
    private JSpinner spnGuests;
    private JButton btnSearch, btnBookHotel, btnBack, btnClear, btnRefresh;
    private DefaultTableModel Model;
    private JTable Table;
    private String userSes;
    private int searchedNights;
    private int searchedGuests;
    private LocalDate searchedCheckIn;
    private LocalDate searchedCheckOut;
    private final Color skyBlue = new Color(190, 220, 240);

    public hotelGUI(String userSes) {
        this.userSes = userSes;

        setTitle("Travel Booking System - Find Hotels");
        setLayout(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1000, 1000);
        setLocationRelativeTo(null);

        btnBack = new JButton("Back to Dashboard");
        btnBack.setBounds(35, 30, 155, 35);
        add(btnBack);

        title = new JLabel("Find and Book Hotels");
        title.setBounds(355, 30, 350, 45);
        title.setFont(new Font("Arial", Font.BOLD, 25));
        add(title);

        locationLabel = new JLabel("Location:");
        locationLabel.setBounds(50, 140, 100, 30);
        add(locationLabel);

        cmbLocation = new JComboBox<>();
        cmbLocation.setBounds(155, 140, 300, 32);
        cmbLocation.setMaximumRowCount(8);
        add(cmbLocation);

        loadLocations();

        checkInLabel = new JLabel("Check-in Date (YYYY-MM-DD):"); 
        checkInLabel.setBounds(50, 190, 210, 30); 
        add(checkInLabel);

        txtCheckIn = new JTextField();      // date ng calendar ngayon example 2026-12-04
        txtCheckIn.setBounds(260, 190, 195, 32);
        add(txtCheckIn);

        checkOutLabel = new JLabel("Check-out Date (YYYY-MM-DD):");
        checkOutLabel.setBounds(500, 190, 220, 30);
        add(checkOutLabel);

        txtCheckOut = new JTextField();     // date ng calendar bukas example 2026-12-05
        txtCheckOut.setBounds(720, 190, 210, 32);
        add(txtCheckOut);

        guestsLabel = new JLabel("Guests:");
        guestsLabel.setBounds(50, 240, 100, 30);
        add(guestsLabel);

        spnGuests = new JSpinner(
                new SpinnerNumberModel(1, 1, 10, 1));

        spnGuests.setBounds(155, 240, 100, 32);

        ((JSpinner.DefaultEditor) spnGuests.getEditor())
                .getTextField().setEditable(false);

        add(spnGuests);

        btnSearch = new JButton("Search Hotels");
        btnSearch.setBounds(320, 238, 145, 38);
        stylePrimaryButton(btnSearch);
        add(btnSearch);

        btnClear = new JButton("Clear Details");
        btnClear.setBounds(490, 238, 135, 38);
        add(btnClear);

        JLabel listTitle = new JLabel("Search Results");
        listTitle.setBounds(50, 315, 300, 30);
        listTitle.setFont(new Font("Arial", Font.BOLD, 18));
        add(listTitle);

        Model = new DefaultTableModel(
                new String[]{
                    "Hotel ID",
                    "Hotel Name",
                    "Location",
                    "Rating",
                    "Price per Night (PHP)"
                }, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        Table = new JTable(Model);
        Table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Table.setRowHeight(27);
        Table.getTableHeader().setReorderingAllowed(false);

        JScrollPane scroll = new JScrollPane(Table);
        scroll.setBounds(50, 355, 880, 380);
        add(scroll);

        btnRefresh = new JButton("Search Again");
        btnRefresh.setBounds(575, 795, 145, 40);
        add(btnRefresh);

        btnBookHotel = new JButton("Book Selected Hotel");
        btnBookHotel.setBounds(735, 795, 195, 40);
        stylePrimaryButton(btnBookHotel);
        add(btnBookHotel);

        btnSearch.addActionListener(this);
        btnClear.addActionListener(this);
        btnBookHotel.addActionListener(this);
        btnBack.addActionListener(this);
        btnRefresh.addActionListener(this);
    }

    private void stylePrimaryButton(JButton button) {
        button.setBackground(skyBlue);
        button.setFocusPainted(false);
        button.setFont(new Font("Arial", Font.BOLD, 13));
    }

    private void loadLocations() {

        Object selectedLocation = cmbLocation.getSelectedItem();
        String previousLocation = selectedLocation == null
                ? null : selectedLocation.toString();

        cmbLocation.removeAllItems();

        String sql = "SELECT DISTINCT Location FROM hotelsdb "
                + "WHERE Location IS NOT NULL AND TRIM(Location) <> '' "
                + "ORDER BY Location ASC";

        try (Connection conn = MysqlConnect.ConnectDB()) {

            if (conn == null) {
                return;
            }

            try (PreparedStatement pst = conn.prepareStatement(sql);
                    ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {
                    cmbLocation.addItem(rs.getString("Location"));
                }
            }

            // Keep the previous choice if it is still available.
            if (previousLocation != null) {
                cmbLocation.setSelectedItem(previousLocation);
            } else {
                // Do not automatically select the first location.
                cmbLocation.setSelectedIndex(-1);
            }

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not load hotel locations: " + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private boolean validateStayDetails() {

        String checkInText = txtCheckIn.getText().trim();
        String checkOutText = txtCheckOut.getText().trim();

        if (cmbLocation.getItemCount() == 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "There are no hotel locations available yet. Please try again after the admin adds a hotel.",
                    "No Locations Available",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return false;
        }

        if (cmbLocation.getSelectedItem() == null
                || checkInText.isEmpty() || checkOutText.isEmpty()) {

            String missing = "Please complete all stay details:\n";

            if (cmbLocation.getSelectedItem() == null) {
                missing += "- Location\n";
            }

            if (checkInText.isEmpty()) {
                missing += "- Check-in date\n";
            }

            if (checkOutText.isEmpty()) {
                missing += "- Check-out date\n";
            }

            JOptionPane.showMessageDialog(
                    this,
                    missing,
                    "Incomplete Details",
                    JOptionPane.WARNING_MESSAGE
            );

            return false;
        }

        try {
            searchedCheckIn = LocalDate.parse(checkInText);
            searchedCheckOut = LocalDate.parse(checkOutText);

        } catch (DateTimeParseException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter dates in YYYY-MM-DD format (example: 2026-12-10).",
                    "Invalid Date",
                    JOptionPane.WARNING_MESSAGE
            );

            return false;
        }

        if (searchedCheckIn.isBefore(LocalDate.now())) {

            JOptionPane.showMessageDialog(
                    this,
                    "Check-in date cannot be in the past.",
                    "Invalid Check-in Date",
                    JOptionPane.WARNING_MESSAGE
            );

            return false;
        }

        if (!searchedCheckOut.isAfter(searchedCheckIn)) {

            JOptionPane.showMessageDialog(
                    this,
                    "Check-out date must be later than check-in date.",
                    "Invalid Date Range",
                    JOptionPane.WARNING_MESSAGE
            );

            return false;
        }

        searchedGuests = (int) spnGuests.getValue();

        searchedNights = (int) java.time.temporal.ChronoUnit.DAYS.between(
                searchedCheckIn, searchedCheckOut);

        return true;
    }

    private void searchHotels() {

        Model.setRowCount(0);

        loadLocations();

        if (!validateStayDetails()) {
            return;
        }

        String selectedLocation = cmbLocation.getSelectedItem().toString();

        String sql = "SELECT HotelId, Name, Location, Rating, PricePerNight "
                + "FROM hotelsdb WHERE Location = ? ORDER BY PricePerNight ASC";

        try (Connection conn = MysqlConnect.ConnectDB()) {

            if (conn == null) {
                return;
            }

            try (PreparedStatement pst = conn.prepareStatement(sql)) {

                pst.setString(1, selectedLocation);

                try (ResultSet rs = pst.executeQuery()) {

                    while (rs.next()) {

                        Model.addRow(new Object[]{
                            rs.getString("HotelId"),
                            rs.getString("Name"),
                            rs.getString("Location"),
                            rs.getDouble("Rating"),
                            String.format("%,.2f",
                                    rs.getDouble("PricePerNight"))
                        });
                    }
                }
            }

            if (Model.getRowCount() == 0) {

                JOptionPane.showMessageDialog(
                        this,
                        "No hotels were found in "
                        + selectedLocation + ".",
                        "No Hotels Found",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not search hotels: " + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void clearDetails() {

        if (cmbLocation.getSelectedItem() == null
                && txtCheckIn.getText().trim().isEmpty()
                && txtCheckOut.getText().trim().isEmpty()
                && (int) spnGuests.getValue() == 1
                && Model.getRowCount() == 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "There are no details to clear.",
                    "Nothing to Clear",
                    JOptionPane.INFORMATION_MESSAGE
            );

            return;
        }

        cmbLocation.setSelectedIndex(-1);
        txtCheckIn.setText("");
        txtCheckOut.setText("");
        spnGuests.setValue(1);

        Model.setRowCount(0);
        Table.clearSelection();

        cmbLocation.requestFocus();
    }

    private void bookSelectedHotel() {

        int selectedRow = Table.getSelectedRow();

        if (selectedRow < 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a hotel from the search results first.",
                    "No Hotel Selected",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        if (!validateStayDetails()) {
            return;
        }

        String hotelId = Model.getValueAt(selectedRow, 0).toString();
        String hotelName = Model.getValueAt(selectedRow, 1).toString();
        String hotelLocation = Model.getValueAt(selectedRow, 2).toString();

        double rating = Double.parseDouble(
                Model.getValueAt(selectedRow, 3).toString());

        double pricePerNight = Double.parseDouble(
                Model.getValueAt(selectedRow, 4).toString().replace(",", ""));

        double totalPrice = pricePerNight * searchedNights;

        String summary = "Hotel: " + hotelName
                + "\nLocation: " + hotelLocation
                + "\nRating: " + rating + "/5"
                + "\nCheck-in: " + searchedCheckIn
                + "\nCheck-out: " + searchedCheckOut
                + "\nNights: " + searchedNights
                + "\nGuests: " + searchedGuests
                + "\nPrice per night: PHP "
                + String.format("%,.2f", pricePerNight)
                + "\nEstimated total: PHP "
                + String.format("%,.2f", totalPrice)
                + "\n\nDo you want to confirm this booking?";

        int confirm = JOptionPane.showConfirmDialog(
                this,
                summary,
                "Confirm Hotel Booking",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String description = "Hotel " + hotelId + ": " + hotelName
                + " in " + hotelLocation
                + "; Check-in: " + searchedCheckIn
                + "; Check-out: " + searchedCheckOut
                + "; Nights: " + searchedNights
                + "; Guests: " + searchedGuests;

        String sql = "INSERT INTO bookings "
                + "(user_id, flight_id, hotel_id, package_id, total_price, description) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = MysqlConnect.ConnectDB()) {

            if (conn == null) {
                return;
            }

            try (PreparedStatement pst = conn.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS)) {

                pst.setString(1, userSes);
                pst.setNull(2, java.sql.Types.VARCHAR);
                pst.setString(3, hotelId);
                pst.setNull(4, java.sql.Types.VARCHAR);
                pst.setDouble(5, totalPrice);
                pst.setString(6, description);

                pst.executeUpdate();

                try (ResultSet keys = pst.getGeneratedKeys()) {

                    if (keys.next()) {

                        int bookingId = keys.getInt(1);

                        Booking booking = new Booking(
                                bookingId,
                                userSes,
                                null,
                                hotelId,
                                null,
                                totalPrice,
                                description,
                                new Timestamp(System.currentTimeMillis()).toString()
                        );

                        JOptionPane.showMessageDialog(
                                this,
                                new Invoice(booking).generateInvoice(),
                                "Hotel Booking Confirmed",
                                JOptionPane.INFORMATION_MESSAGE
                        );

                    } else {

                        JOptionPane.showMessageDialog(
                                this,
                                "Your booking was saved.\n" + summary,
                                "Booking Confirmed",
                                JOptionPane.INFORMATION_MESSAGE
                        );
                    }
                }
            }

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not save hotel booking: " + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == btnBack) {

            new dashboardGUI(userSes).setVisible(true);
            dispose();

        } else if (e.getSource() == btnSearch || e.getSource() == btnRefresh) {

            searchHotels();

        } else if (e.getSource() == btnClear) {

            clearDetails();

        } else if (e.getSource() == btnBookHotel) {

            bookSelectedHotel();
        }
    }
}
