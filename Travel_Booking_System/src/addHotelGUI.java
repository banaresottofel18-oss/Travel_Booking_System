import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class addHotelGUI extends JFrame implements ActionListener {

    private JLabel title, lblid, lblname, lbllocation, lblrating, lblprice;
    private JTextField txtid, txtname, txtlocation, txtrating, txtprice;
    private JButton btnadd, btnback, btnclear, btnrefresh;
    private DefaultTableModel Model;
    private JTable Table;
    private String userSes;

    private final Color skyBlue = new Color(190, 220, 240);

    public addHotelGUI(String userSes) {
        this.userSes = userSes;

        if (!"admin".equalsIgnoreCase(userSes)) {
            JOptionPane.showMessageDialog(null, "Only the admin can manage hotels.",
                    "Access denied", JOptionPane.ERROR_MESSAGE);
            dispose();
            return;
        }

        setTitle("Travel Booking System - Manage Hotels");
        setLayout(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1000, 1000);
        setLocationRelativeTo(null);

        btnback = new JButton("Back to Dashboard");
        btnback.setBounds(35, 30, 155, 35);
        add(btnback);

        title = new JLabel("Manage Hotels");
        title.setBounds(385, 30, 300, 45);
        title.setFont(new Font("Arial", Font.BOLD, 25));
        add(title);

        lblid = new JLabel("Hotel ID:");
        lblid.setBounds(50, 140, 90, 30);
        add(lblid);
        txtid = new JTextField();
        txtid.setBounds(140, 140, 160, 32);
        add(txtid);

        lblname = new JLabel("Hotel Name:");
        lblname.setBounds(335, 140, 95, 30);
        add(lblname);
        txtname = new JTextField();
        txtname.setBounds(430, 140, 200, 32);
        add(txtname);

        lbllocation = new JLabel("Location:");
        lbllocation.setBounds(665, 140, 75, 30);
        add(lbllocation);
        txtlocation = new JTextField();
        txtlocation.setBounds(740, 140, 190, 32);
        add(txtlocation);

        lblrating = new JLabel("Rating (0-5):");
        lblrating.setBounds(50, 195, 100, 30);
        add(lblrating);
        txtrating = new JTextField();
        txtrating.setBounds(150, 195, 150, 32);
        add(txtrating);

        lblprice = new JLabel("Price per night (PHP):");
        lblprice.setBounds(335, 195, 150, 30);
        add(lblprice);
        txtprice = new JTextField();
        txtprice.setBounds(485, 195, 145, 32);
        add(txtprice);

        btnadd = new JButton("Add Hotel");
        btnadd.setBounds(665, 193, 125, 36);
        btnadd.setBackground(skyBlue);
        btnadd.setFocusPainted(false);
        btnadd.setFont(new Font("Arial", Font.BOLD, 13));
        add(btnadd);

        btnclear = new JButton("Clear Fields");
        btnclear.setBounds(805, 193, 125, 36);
        add(btnclear);

        JLabel listTitle = new JLabel("Hotels in the System");
        listTitle.setBounds(50, 265, 300, 30);
        listTitle.setFont(new Font("Arial", Font.BOLD, 18));
        add(listTitle);

        Model = new DefaultTableModel(
                new String[]{"Hotel ID", "Hotel Name", "Location", "Rating", "Price per Night (PHP)"}, 0);
        Table = new JTable(Model);
        Table.setDefaultEditor(Object.class, null);   // cells are read-only
        Table.setRowHeight(26);
        Table.getTableHeader().setReorderingAllowed(false);
        JScrollPane scroll = new JScrollPane(Table);
        scroll.setBounds(50, 305, 880, 430);
        add(scroll);

        btnrefresh = new JButton("Refresh List");
        btnrefresh.setBounds(785, 755, 145, 38);
        add(btnrefresh);

        btnadd.addActionListener(this);
        btnclear.addActionListener(this);
        btnback.addActionListener(this);
        btnrefresh.addActionListener(this);

       
        Model.setRowCount(0);
        Connection loadConn = MysqlConnect.ConnectDB();
        if (loadConn != null) {
            try {
                PreparedStatement loadPst = loadConn.prepareStatement(
                        "SELECT HotelId, Name, Location, Rating, PricePerNight FROM hotelsdb ORDER BY HotelId");
                ResultSet loadRs = loadPst.executeQuery();
                while (loadRs.next()) {
                    Model.addRow(new Object[]{loadRs.getString("HotelId"), loadRs.getString("Name"),
                        loadRs.getString("Location"), loadRs.getDouble("Rating"),
                        String.format("%,.2f", loadRs.getDouble("PricePerNight"))});
                }
                loadConn.close();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Could not load hotels: " + ex.getMessage(),
                        "Database error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnback) {
            new dashboardGUI(userSes).setVisible(true);
            dispose();
        } else if (e.getSource() == btnadd) {
            String id = txtid.getText().trim();
            String name = txtname.getText().trim();
            String location = txtlocation.getText().trim();
            String ratingText = txtrating.getText().trim();
            String priceText = txtprice.getText().trim().replace(",", "");

            if (id.isEmpty() || name.isEmpty() || location.isEmpty()
                    || ratingText.isEmpty() || priceText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please complete all hotel details.",
                        "Missing information", JOptionPane.WARNING_MESSAGE);
                return;
            }

            double rating;
            double price;
            try {
                rating = Double.parseDouble(ratingText);
                price = Double.parseDouble(priceText);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Rating and price must be numbers.",
                        "Invalid input", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (rating < 0 || rating > 5) {
                JOptionPane.showMessageDialog(this, "Rating must be between 0 and 5.",
                        "Invalid rating", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (price <= 0) {
                JOptionPane.showMessageDialog(this, "Price per night must be greater than zero.",
                        "Invalid price", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String sql = "INSERT INTO hotelsdb (HotelId, Name, Location, Rating, PricePerNight) VALUES (?, ?, ?, ?, ?)";
            Connection conn = MysqlConnect.ConnectDB();
            if (conn == null) {
                return;
            }
            try {
                PreparedStatement pst = conn.prepareStatement(sql);
                pst.setString(1, id);
                pst.setString(2, name);
                pst.setString(3, location);
                pst.setDouble(4, rating);
                pst.setDouble(5, price);
                pst.executeUpdate();
                conn.close();
                JOptionPane.showMessageDialog(this, "Hotel added successfully.",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                txtid.setText("");
                txtname.setText("");
                txtlocation.setText("");
                txtrating.setText("");
                txtprice.setText("");
                txtid.requestFocus();
                Model.setRowCount(0);
                Connection loadConn = MysqlConnect.ConnectDB();
                if (loadConn != null) {
                    try {
                        PreparedStatement loadPst = loadConn.prepareStatement(
                                "SELECT HotelId, Name, Location, Rating, PricePerNight FROM hotelsdb ORDER BY HotelId");
                        ResultSet loadRs = loadPst.executeQuery();
                        while (loadRs.next()) {
                            Model.addRow(new Object[]{loadRs.getString("HotelId"), loadRs.getString("Name"),
                                loadRs.getString("Location"), loadRs.getDouble("Rating"),
                                String.format("%,.2f", loadRs.getDouble("PricePerNight"))});
                        }
                        loadConn.close();
                    } catch (SQLException ex) {
                        JOptionPane.showMessageDialog(this, "Could not load hotels: " + ex.getMessage(),
                                "Database error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this,
                        "Could not add hotel. Make sure the Hotel ID is unique.\n" + ex.getMessage(),
                        "Database error", JOptionPane.ERROR_MESSAGE);
            }
        } else if (e.getSource() == btnclear) {
            txtid.setText("");
            txtname.setText("");
            txtlocation.setText("");
            txtrating.setText("");
            txtprice.setText("");
            txtid.requestFocus();
        } else if (e.getSource() == btnrefresh) {
            Model.setRowCount(0);
            Connection loadConn = MysqlConnect.ConnectDB();
            if (loadConn != null) {
                try {
                    PreparedStatement loadPst = loadConn.prepareStatement(
                            "SELECT HotelId, Name, Location, Rating, PricePerNight FROM hotelsdb ORDER BY HotelId");
                    ResultSet loadRs = loadPst.executeQuery();
                    while (loadRs.next()) {
                        Model.addRow(new Object[]{loadRs.getString("HotelId"), loadRs.getString("Name"),
                            loadRs.getString("Location"), loadRs.getDouble("Rating"),
                            String.format("%,.2f", loadRs.getDouble("PricePerNight"))});
                    }
                    loadConn.close();
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this, "Could not load hotels: " + ex.getMessage(),
                            "Database error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }
}
