import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.LinkedList;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author espin
 */
public class flightsGUI extends JFrame implements ActionListener{
    
    private JLabel flights, from, to, dep;
    private JTextField txtdep;
    private JButton btnsearch, btnbook, btnback;
    private JComboBox<String> toBox,fromBox;
    private DefaultTableModel Model;
    private JTable Table;
    private JScrollPane Scroll;
    private String user ;
    private LinkedList<Flight> show = new LinkedList<>();
    private String userSes;
   



   
    flightsGUI(String userSes) {
        this.userSes = userSes;

        setTitle("Travel Booking System");
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 1000);
        setLocationRelativeTo(null);

        flights = new JLabel(" Book your Flights!");
        flights.setBounds(350, 40, 300, 50);
        flights.setFont(flights.getFont().deriveFont(25.0f));
        add(flights);

        from = new JLabel("From:");
        from.setBounds(50, 150, 50, 30);
        add(from);

        to = new JLabel("To:");
        to.setBounds(300, 150, 40, 30);
        add(to);

        dep = new JLabel("Departure date (YYYY-MM-DD):"); 
        dep.setBounds(500, 150, 200, 30);
        add(dep);

  
        fromBox = new JComboBox<>();
        fromBox.setBounds(100, 150, 150, 30);
        add(fromBox);

        toBox = new JComboBox<>();
        toBox.setBounds(340, 150, 150, 30);
        add(toBox);

        txtdep = new JTextField();
        txtdep.setBounds(685, 150, 80, 30);
        add(txtdep);

        
        Model = new DefaultTableModel(
                new String[]{"Flight ID", "Departure", "Arrival", "Price", "Departure Date", "Departs At"}, 0);
        Table = new JTable(Model);
        Scroll = new JScrollPane(Table);
        Scroll.setBounds(50, 240, 860, 500);
        add(Scroll);

        btnsearch = new JButton("Search");
        btnsearch.setBounds(770, 150, 140, 30);
        add(btnsearch);

        btnbook = new JButton("Book Flights");
        btnbook.setBounds(770, 760, 140, 30);
        add(btnbook);

        btnback = new JButton("Back");
        btnback.setBounds(40, 40, 90, 35);
        add(btnback);

        btnsearch.addActionListener(this);
        btnbook.addActionListener(this);
        btnback.addActionListener(this);
        Design.apply(this);

      
        Connection conn = MysqlConnect.ConnectDB();
        if (conn != null) {
            try {
                PreparedStatement pst = conn.prepareStatement(
                        "SELECT Departure AS city FROM flightsdb UNION SELECT Arrival FROM flightsdb ORDER BY city");
                ResultSet rs = pst.executeQuery();
                while (rs.next()) {
                    fromBox.addItem(rs.getString("city"));
                    toBox.addItem(rs.getString("city"));
                }
                conn.close();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Could not load cities: " + ex.getMessage(),
                        "Database error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == btnback) {
            new dashboardGUI(userSes).setVisible(true);
            dispose();

        } else if (e.getSource() == btnsearch) {

            if (fromBox.getSelectedItem() == null || toBox.getSelectedItem() == null) {
                JOptionPane.showMessageDialog(this,
                        "There are no flights yet. The admin has to add flights first.",
                        "Error Message", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String origin = fromBox.getSelectedItem().toString();
            String destination = toBox.getSelectedItem().toString();
            String depText = txtdep.getText().trim();
            LocalDate depDate = null;
            try {
                if (!depText.isEmpty()) {
                    depDate = LocalDate.parse(depText); 
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Departure date must look like 2026-12-09 (YYYY-MM-DD)",
                        "Error Message", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (origin.equalsIgnoreCase(destination)) {
                JOptionPane.showMessageDialog(this, "Departure and arrival cities must be different.",
                        "Error Message", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Model.setRowCount(0);
            show.clear();

            Connection conn = MysqlConnect.ConnectDB();
            if (conn == null) {
                return;
            }
            try {
                
                String sql = "SELECT FlightId, Departure, Arrival, Price, DepartureDate, DepartureTime "
                        + "FROM flightsdb WHERE Departure = ? AND Arrival = ?"
                        + (depDate != null ? " AND DepartureDate = ?" : "");
                PreparedStatement pst = conn.prepareStatement(sql);
                int idx = 1;
                pst.setString(idx++, origin);
                pst.setString(idx++, destination);
                if (depDate != null) {
                    pst.setDate(idx++, java.sql.Date.valueOf(depDate));
                }
                ResultSet rs = pst.executeQuery();

               
                flightTree tree = new flightTree();
                while (rs.next()) {
                    LocalTime time = null;
                    String t = rs.getString("DepartureTime");
                    if (t != null && !t.trim().isEmpty()) {
                        time = LocalTime.parse(t.trim());
                    }
                    tree.add(new Flight(rs.getString("FlightId"), rs.getString("Departure"),
                            rs.getString("Arrival"), rs.getDouble("Price"),
                            rs.getDate("DepartureDate").toLocalDate(), time));
                }
                conn.close();

                show = tree.inOrder();   

                for (Flight f : show) {
                    Model.addRow(new Object[]{f.getFlightId(), f.getDeparture(), f.getArrival(),
                        String.format("%,.2f", f.getPrice()), f.getDepartureDate().toString(), f.getDepartureTimeText()});
                }
                if (show.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "No Available Flights!.");
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Could not load flights: " + ex.getMessage(),
                        "Database error", JOptionPane.ERROR_MESSAGE);
            }

        } else if (e.getSource() == btnbook) {

            int row = Table.getSelectedRow();
            if (row < 0 || row >= show.size()) {
                JOptionPane.showMessageDialog(this, "Select a flight first before booking",
                        "Error Message", JOptionPane.ERROR_MESSAGE);
                return;
            }
            Flight f = show.get(row);

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Book flight " + f + "\nPrice: PHP " + String.format("%,.2f", f.getPrice()) + "?",
                    "Confirm booking", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }

            Booking booking = new Booking(userSes, f.getFlightId(), null, null, f.getPrice(),
                    "Flight " + f.getFlightId() + ": " + f.getDeparture() + " to " + f.getArrival()
                    + ", " + f.getDepartureDate() + ", departs " + f.getDepartureTimeText());

            Connection conn = MysqlConnect.ConnectDB();
            if (conn == null) {
                return;
            }
            try {
                String sql = "INSERT INTO bookings (user_id, flight_id, hotel_id, package_id, total_price, description) "
                        + "VALUES (?, ?, ?, ?, ?, ?)";
                PreparedStatement pst = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                pst.setString(1, booking.getUserId());
                pst.setString(2, booking.getFlightId());
                pst.setString(3, null);
                pst.setString(4, null);
                pst.setDouble(5, booking.getTotalPrice());
                pst.setString(6, booking.getDescription());
                pst.executeUpdate();

               ResultSet keys = pst.getGeneratedKeys();

               if (keys.next()) {
                    booking.setBookingId(keys.getInt(1));
               }

                String dateSql = "SELECT booking_date FROM bookings WHERE booking_id = ?";
                PreparedStatement datePst = conn.prepareStatement(dateSql);
                datePst.setInt(1, booking.getBookingId());

                ResultSet dateRs = datePst.executeQuery();

                if (dateRs.next()) {
                  booking.setBookingDate(dateRs.getTimestamp("booking_date").toString());
               }

                dateRs.close();
                datePst.close();
                keys.close();
                pst.close();
                conn.close();

                JOptionPane.showMessageDialog(this, "Flight booked!\n\n" + new Invoice(booking).generateInvoice(),
                        "Booking confirmed", JOptionPane.INFORMATION_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Could not save your booking: " + ex.getMessage(),
                        "Database error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}