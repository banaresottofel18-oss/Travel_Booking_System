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
import javax.swing.*;
import javax.swing.table.DefaultTableModel;


public class hotelGUI extends JFrame implements ActionListener {

    private JLabel title, nameLabel, locationLabel, ratingLabel;
    private JTextField txtName, txtLocation;
    private JComboBox<String> cmbRating;
    private JButton btnSearch, btnBookHotel, btnBack, btnClear, btnRefresh;
    private DefaultTableModel Model;
    private JTable Table;
    private String userSes;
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

        nameLabel = new JLabel("Hotel Name:");
        nameLabel.setBounds(50, 140, 90, 30);
        add(nameLabel);
        txtName = new JTextField();
        txtName.setBounds(140, 140, 210, 32);
        add(txtName);

        locationLabel = new JLabel("Location:");
        locationLabel.setBounds(380, 140, 90, 30);
        add(locationLabel);
        txtLocation = new JTextField();
        txtLocation.setBounds(470, 140, 210, 32);
        add(txtLocation);

        ratingLabel = new JLabel("Minimum Rating:");
        ratingLabel.setBounds(710, 140, 110, 30);
        add(ratingLabel);
        cmbRating = new JComboBox<>(new String[]{"Any", "3.0+", "3.5+", "4.0+", "4.5+", "5.0"});
        cmbRating.setBounds(820, 140, 110, 32);
        add(cmbRating);

        btnSearch = new JButton("Search Hotels");
        btnSearch.setBounds(340, 195, 145, 38);
        stylePrimaryButton(btnSearch);
        add(btnSearch);

        btnClear = new JButton("Clear Filters");
        btnClear.setBounds(500, 195, 135, 38);
        add(btnClear);

        JLabel listTitle = new JLabel("Search Results");
        listTitle.setBounds(50, 265, 300, 30);
        listTitle.setFont(new Font("Arial", Font.BOLD, 18));
        add(listTitle);

        Model = new DefaultTableModel(
                new String[]{"Hotel ID", "Hotel Name", "Location", "Rating", "Price per Night (PHP)"}, 0) {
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
        scroll.setBounds(50, 305, 880, 430);
        add(scroll);


        btnRefresh = new JButton("Refresh List");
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

    private void searchHotels() {
        Model.setRowCount(0);
        String name = txtName.getText().trim();
        String location = txtLocation.getText().trim();
        String rating = cmbRating.getSelectedItem().toString();

        if (name.isEmpty() && location.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a hotel name or location before searching.",
                    "Search Required", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        StringBuilder sql = new StringBuilder(
                "SELECT HotelId, Name, Location, Rating, PricePerNight FROM hotelsdb WHERE 1=1");
        if (!name.isEmpty()) sql.append(" AND Name LIKE ?");
        if (!location.isEmpty()) sql.append(" AND Location LIKE ?");
        if (!"Any".equals(rating)) {
            if ("5.0".equals(rating)) sql.append(" AND Rating = 5.0");
            else sql.append(" AND Rating >= ?");
        }
        sql.append(" ORDER BY PricePerNight ASC");

        try (Connection conn = MysqlConnect.ConnectDB()) {
            if (conn == null) return;
            try (PreparedStatement pst = conn.prepareStatement(sql.toString())) {
                int parameter = 1;
                if (!name.isEmpty()) pst.setString(parameter++, "%" + name + "%");
                if (!location.isEmpty()) pst.setString(parameter++, "%" + location + "%");
                if (!"Any".equals(rating) && !"5.0".equals(rating)) {
                    pst.setDouble(parameter++, Double.parseDouble(rating.replace("+", "")));
                }
                try (ResultSet rs = pst.executeQuery()) {
                    while (rs.next()) {
                        Model.addRow(new Object[]{rs.getString("HotelId"), rs.getString("Name"),
                            rs.getString("Location"), rs.getDouble("Rating"),
                            String.format("%,.2f", rs.getDouble("PricePerNight"))});
                    }
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not search hotels: " + ex.getMessage(),
                    "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearFilters() {
        txtName.setText("");
        txtLocation.setText("");
        cmbRating.setSelectedIndex(0);
        Model.setRowCount(0);
    }

    private void bookSelectedHotel() {
        int selectedRow = Table.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a hotel from the list first.",
                    "No hotel selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String hotelId = Model.getValueAt(selectedRow, 0).toString();
        String hotelName = Model.getValueAt(selectedRow, 1).toString();
        String location = Model.getValueAt(selectedRow, 2).toString();
        double rating = Double.parseDouble(Model.getValueAt(selectedRow, 3).toString());
        double price = Double.parseDouble(Model.getValueAt(selectedRow, 4).toString().replace(",", ""));

        int confirm = JOptionPane.showConfirmDialog(this,
                "Hotel: " + hotelName + "\nLocation: " + location
                + "\nRating: " + rating + "/5"
                + "\nPrice per night: PHP " + String.format("%,.2f", price)
                + "\n\nThis booking currently covers one night. Continue?",
                "Confirm Hotel Booking", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        String description = "Hotel " + hotelId + ": " + hotelName
                + " in " + location + ", rating " + rating;
        String sql = "INSERT INTO bookings (user_id, flight_id, hotel_id, package_id, total_price, description) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = MysqlConnect.ConnectDB()) {
            if (conn == null) return;
            try (PreparedStatement pst = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                pst.setString(1, userSes);
                pst.setNull(2, java.sql.Types.VARCHAR);
                pst.setString(3, hotelId);
                pst.setNull(4, java.sql.Types.VARCHAR);
                pst.setDouble(5, price);
                pst.setString(6, description);
                pst.executeUpdate();

                try (ResultSet keys = pst.getGeneratedKeys()) {
                    if (keys.next()) {
                        int bookingId = keys.getInt(1);
                        Booking booking = new Booking(bookingId, userSes, null, hotelId,
                                null, price, description, new Timestamp(System.currentTimeMillis()).toString());
                        JOptionPane.showMessageDialog(this, new Invoice(booking).generateInvoice(),
                                "Hotel Booking Confirmed", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(this, "Your booking was saved.",
                                "Booking Confirmed", JOptionPane.INFORMATION_MESSAGE);
                    }
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not save hotel booking: " + ex.getMessage(),
                    "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnBack) {
            new dashboardGUI(userSes).setVisible(true);
            dispose();
        } else if (e.getSource() == btnSearch) {
            searchHotels();
        } else if (e.getSource() == btnClear) {
            clearFilters();
        } else if (e.getSource() == btnBookHotel) {
            bookSelectedHotel();
        } else if (e.getSource() == btnRefresh) {
            searchHotels();
        }
    }
}
