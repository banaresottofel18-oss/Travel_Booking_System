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

/**
 * Customer screen for searching and booking hotels from hotelsdb.
 */
public class hotelGUI extends JFrame implements ActionListener {

    private JLabel title, hotelIdLabel, nameLabel, locationLabel, ratingLabel;
    private JTextField txtHotelId, txtName, txtLocation;
    private JComboBox<String> cmbRating;
    private JButton btnSearch, btnBookHotel, btnBack, btnClear;
    private DefaultTableModel Model;
    private JTable Table;
    private JScrollPane Scroll;
    private String userSes;

    public hotelGUI(String userSes) {
        this.userSes = userSes;

        setTitle("Travel Booking System - Hotels");
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 1000);
        setLocationRelativeTo(null);

        title = new JLabel("Find and Book Hotels");
        title.setBounds(350, 35, 350, 45);
        title.setFont(title.getFont().deriveFont(25.0f));
        add(title);

        hotelIdLabel = new JLabel("Hotel ID:");
        hotelIdLabel.setBounds(50, 115, 70, 30);
        add(hotelIdLabel);
        txtHotelId = new JTextField();
        txtHotelId.setBounds(120, 115, 140, 30);
        add(txtHotelId);

        nameLabel = new JLabel("Hotel Name:");
        nameLabel.setBounds(285, 115, 90, 30);
        add(nameLabel);
        txtName = new JTextField();
        txtName.setBounds(375, 115, 170, 30);
        add(txtName);

        locationLabel = new JLabel("Location:");
        locationLabel.setBounds(570, 115, 70, 30);
        add(locationLabel);
        txtLocation = new JTextField();
        txtLocation.setBounds(640, 115, 130, 30);
        add(txtLocation);

        ratingLabel = new JLabel("Rating:");
        ratingLabel.setBounds(790, 115, 55, 30);
        add(ratingLabel);
        cmbRating = new JComboBox<>(new String[]{"Any", "1.0", "1.5", "2.0", "2.5",
            "3.0", "3.5", "4.0", "4.5", "5.0"});
        cmbRating.setBounds(845, 115, 90, 30);
        add(cmbRating);

        btnSearch = new JButton("Search");
        btnSearch.setBounds(360, 165, 110, 35);
        add(btnSearch);

        btnClear = new JButton("Clear Filters");
        btnClear.setBounds(490, 165, 130, 35);
        add(btnClear);

        Model = new DefaultTableModel(
                new String[]{"Hotel ID", "Hotel Name", "Location", "Rating", "Price/Night"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        Table = new JTable(Model);
        Table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Scroll = new JScrollPane(Table);
        Scroll.setBounds(50, 230, 885, 480);
        add(Scroll);

        btnBack = new JButton("Back");
        btnBack.setBounds(35, 35, 90, 35);
        add(btnBack);

        btnBookHotel = new JButton("Book Selected Hotel");
        btnBookHotel.setBounds(710, 740, 225, 40);
        add(btnBookHotel);

        btnSearch.addActionListener(this);
        btnClear.addActionListener(this);
        btnBookHotel.addActionListener(this);
        btnBack.addActionListener(this);

        // Display hotels that the admin has added through the application.
        searchHotels();
    }

    private void searchHotels() {
        Model.setRowCount(0);

        String id = txtHotelId.getText().trim();
        String name = txtName.getText().trim();
        String location = txtLocation.getText().trim();
        String rating = cmbRating.getSelectedItem().toString();

        StringBuilder sql = new StringBuilder(
                "SELECT HotelId, Name, Location, Rating, PricePerNight FROM hotelsdb WHERE 1=1");

        if (!id.isEmpty()) {
            sql.append(" AND HotelId LIKE ?");
        }
        if (!name.isEmpty()) {
            sql.append(" AND Name LIKE ?");
        }
        if (!location.isEmpty()) {
            sql.append(" AND Location LIKE ?");
        }
        if (!"Any".equals(rating)) {
            sql.append(" AND Rating = ?");
        }
        sql.append(" ORDER BY PricePerNight ASC");

        try (Connection conn = MysqlConnect.ConnectDB()) {
            if (conn == null) {
                return;
            }
            try (PreparedStatement pst = conn.prepareStatement(sql.toString())) {
                int parameter = 1;
                if (!id.isEmpty()) {
                    pst.setString(parameter++, "%" + id + "%");
                }
                if (!name.isEmpty()) {
                    pst.setString(parameter++, "%" + name + "%");
                }
                if (!location.isEmpty()) {
                    pst.setString(parameter++, "%" + location + "%");
                }
                if (!"Any".equals(rating)) {
                    pst.setDouble(parameter++, Double.parseDouble(rating));
                }

                try (ResultSet rs = pst.executeQuery()) {
                    while (rs.next()) {
                        Model.addRow(new Object[]{
                            rs.getString("HotelId"),
                            rs.getString("Name"),
                            rs.getString("Location"),
                            rs.getDouble("Rating"),
                            String.format("%,.2f", rs.getDouble("PricePerNight"))
                        });
                    }
                }
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Could not search hotels: " + ex.getMessage(),
                    "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearFilters() {
        txtHotelId.setText("");
        txtName.setText("");
        txtLocation.setText("");
        cmbRating.setSelectedIndex(0);
        searchHotels();
    }

    private void bookSelectedHotel() {
        int selectedRow = Table.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this,
                    "Please select a hotel from the table first.",
                    "No hotel selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String hotelId = Model.getValueAt(selectedRow, 0).toString();
        String hotelName = Model.getValueAt(selectedRow, 1).toString();
        String location = Model.getValueAt(selectedRow, 2).toString();
        double rating = Double.parseDouble(Model.getValueAt(selectedRow, 3).toString());
        String priceText = Model.getValueAt(selectedRow, 4).toString().replace(",", "");
        double price = Double.parseDouble(priceText);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Hotel: " + hotelName + "\nLocation: " + location
                + "\nRating: " + rating + "\nPrice per night: PHP "
                + String.format("%,.2f", price) + "\n\nContinue booking?",
                "Confirm hotel booking", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String description = "Hotel " + hotelId + ": " + hotelName
                + " in " + location + ", rating " + rating;
        String sql = "INSERT INTO bookings "
                + "(user_id, flight_id, hotel_id, package_id, total_price, description) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = MysqlConnect.ConnectDB()) {
            if (conn == null) {
                return;
            }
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
                        JOptionPane.showMessageDialog(this,
                                new Invoice(booking).generateInvoice(),
                                "Hotel booking confirmed", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(this,
                                "Hotel was booked, but the booking ID could not be retrieved.",
                                "Booking saved", JOptionPane.INFORMATION_MESSAGE);
                    }
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Could not save hotel booking: " + ex.getMessage(),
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
        }
    }
}
