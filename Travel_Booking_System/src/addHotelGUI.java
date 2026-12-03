import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/**
 * Admin screen for adding hotels to hotelsdb.
 */
public class addHotelGUI extends JFrame implements ActionListener {

    private JLabel title, lblid, lblname, lbllocation, lblrating, lblprice;
    private JTextField txtid, txtname, txtlocation, txtrating, txtprice;
    private JButton btnadd, btnback, btnclear;
    private DefaultTableModel Model;
    private JTable Table;
    private JScrollPane Scroll;
    private String userSes;

    public addHotelGUI(String userSes) {
        this.userSes = userSes;

        if (!"admin".equalsIgnoreCase(userSes)) {
            JOptionPane.showMessageDialog(null,
                    "Only the admin can add hotels.", "Access denied",
                    JOptionPane.ERROR_MESSAGE);
            dispose();
            return;
        }

        setTitle("Travel Booking System - Add Hotel");
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 1000);
        setLocationRelativeTo(null);

        title = new JLabel("Add Hotel");
        title.setBounds(420, 40, 300, 50);
        title.setFont(title.getFont().deriveFont(25.0f));
        add(title);

        lblid = new JLabel("Hotel ID:");
        lblid.setBounds(50, 130, 80, 30);
        add(lblid);
        txtid = new JTextField();
        txtid.setBounds(130, 130, 150, 30);
        add(txtid);

        lblname = new JLabel("Hotel Name:");
        lblname.setBounds(320, 130, 90, 30);
        add(lblname);
        txtname = new JTextField();
        txtname.setBounds(410, 130, 200, 30);
        add(txtname);

        lbllocation = new JLabel("Location:");
        lbllocation.setBounds(650, 130, 70, 30);
        add(lbllocation);
        txtlocation = new JTextField();
        txtlocation.setBounds(720, 130, 180, 30);
        add(txtlocation);

        lblrating = new JLabel("Rating (0-5):");
        lblrating.setBounds(50, 185, 90, 30);
        add(lblrating);
        txtrating = new JTextField();
        txtrating.setBounds(145, 185, 135, 30);
        add(txtrating);

        lblprice = new JLabel("Price/Night:");
        lblprice.setBounds(320, 185, 90, 30);
        add(lblprice);
        txtprice = new JTextField();
        txtprice.setBounds(410, 185, 200, 30);
        add(txtprice);

        btnadd = new JButton("Add Hotel");
        btnadd.setBounds(650, 185, 120, 35);
        add(btnadd);

        btnclear = new JButton("Clear");
        btnclear.setBounds(785, 185, 115, 35);
        add(btnclear);

        btnback = new JButton("Back");
        btnback.setBounds(40, 40, 90, 35);
        add(btnback);

        Model = new DefaultTableModel(
                new String[]{"Hotel ID", "Hotel Name", "Location", "Rating", "Price/Night"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        Table = new JTable(Model);
        Scroll = new JScrollPane(Table);
        Scroll.setBounds(50, 260, 860, 500);
        add(Scroll);

        btnadd.addActionListener(this);
        btnclear.addActionListener(this);
        btnback.addActionListener(this);

        loadHotels();
    }

    private void loadHotels() {
        Model.setRowCount(0);
        String sql = "SELECT HotelId, Name, Location, Rating, PricePerNight "
                + "FROM hotelsdb ORDER BY HotelId";

        try (Connection conn = MysqlConnect.ConnectDB()) {
            if (conn == null) {
                return;
            }
            try (PreparedStatement pst = conn.prepareStatement(sql);
                 ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    Model.addRow(new Object[]{
                        rs.getString("HotelId"),
                        rs.getString("Name"),
                        rs.getString("Location"),
                        rs.getDouble("Rating"),
                        String.format("%.2f", rs.getDouble("PricePerNight"))
                    });
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Could not load hotels: " + ex.getMessage(),
                    "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addHotel() {
        String id = txtid.getText().trim();
        String name = txtname.getText().trim();
        String location = txtlocation.getText().trim();
        String ratingText = txtrating.getText().trim();
        String priceText = txtprice.getText().trim();

        if (id.isEmpty() || name.isEmpty() || location.isEmpty()
                || ratingText.isEmpty() || priceText.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please fill in every field first.", "Missing information",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        double rating;
        double price;
        try {
            rating = Double.parseDouble(ratingText);
            price = Double.parseDouble(priceText);
            if (rating < 0 || rating > 5) {
                JOptionPane.showMessageDialog(this,
                        "Rating must be from 0 to 5.", "Invalid rating",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (price <= 0) {
                JOptionPane.showMessageDialog(this,
                        "Price per night must be greater than 0.", "Invalid price",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Rating and price must be valid numbers.", "Invalid input",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        String sql = "INSERT INTO hotelsdb (HotelId, Name, Location, Rating, PricePerNight) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = MysqlConnect.ConnectDB()) {
            if (conn == null) {
                return;
            }
            try (PreparedStatement pst = conn.prepareStatement(sql)) {
                pst.setString(1, id);
                pst.setString(2, name);
                pst.setString(3, location);
                pst.setDouble(4, rating);
                pst.setDouble(5, price);
                pst.executeUpdate();
            }

            JOptionPane.showMessageDialog(this,
                    "Hotel " + id + " was added successfully.",
                    "Hotel added", JOptionPane.INFORMATION_MESSAGE);
            clearFields();
            loadHotels();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Could not add hotel. Check whether the Hotel ID is already used.\n"
                    + ex.getMessage(), "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearFields() {
        txtid.setText("");
        txtname.setText("");
        txtlocation.setText("");
        txtrating.setText("");
        txtprice.setText("");
        txtid.requestFocus();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnback) {
            new dashboardGUI(userSes).setVisible(true);
            dispose();
        } else if (e.getSource() == btnadd) {
            addHotel();
        } else if (e.getSource() == btnclear) {
            clearFields();
        }
    }
}
