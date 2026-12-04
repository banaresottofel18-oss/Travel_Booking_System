import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedList;

public class packageGUI extends JFrame implements ActionListener {

    private JLabel packages, from, to;
    private JComboBox<String> fromBox, toBox, sortBox;
    private JLabel sortLabel;
    private JButton btnSearch, btnBookPackage, btnBack;
    private JPanel packagePanel;
    private DefaultTableModel Model;
    private JTable Table;
    private JScrollPane Scroll;
    private LinkedList<TravelPackage> show = new LinkedList<>();
    private String userSes;

    private static final String ALL = "All";

    public packageGUI(String userSes) {
        this.userSes = userSes;

        setTitle("Travel Booking System");
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 1000);
        setLocationRelativeTo(null);

        packages = new JLabel(" Book you Packages!");
        packages.setBounds(350, 40, 300, 50);
        packages.setFont(packages.getFont().deriveFont(25.0f));
        add(packages);

        from = new JLabel("From:");
        from.setBounds(80, 110, 50, 25);
        add(from);

        fromBox = new JComboBox<>();
        fromBox.setBounds(130, 110, 160, 25);
        add(fromBox);

        to = new JLabel("To:");
        to.setBounds(330, 110, 30, 25);
        add(to);

        toBox = new JComboBox<>();
        toBox.setBounds(360, 110, 160, 25);
        add(toBox);

        sortLabel = new JLabel("Sort by:");
        sortLabel.setBounds(560, 110, 60, 25);
        add(sortLabel);

        sortBox = new JComboBox<>(PackageSorter.OPTIONS);
        sortBox.setBounds(620, 110, 200, 25);
        sortBox.addActionListener(this);
        add(sortBox);

        btnSearch = new JButton("Search");
        btnSearch.setBounds(430, 155,100, 30);
        btnSearch.addActionListener(this);
        add(btnSearch);

        btnBack = new JButton("Back");
        btnBack.setBounds(20, 20, 80, 30);
        btnBack.addActionListener(this);
        add(btnBack);

        packagePanel = new JPanel();
        packagePanel.setBounds(80, 210, 820, 350);
        packagePanel.setBorder(BorderFactory.createTitledBorder("Available Packages"));
        packagePanel.setLayout(null);

        Model = new DefaultTableModel(
                new String[]{"Package Name", "Origin", "Destination", "Price", "Features"}, 0);
        Table = new JTable(Model);
        Table.setDefaultEditor(Object.class, null); 
        Scroll = new JScrollPane(Table);
        Scroll.setBounds(15, 25, 790, 310);
        packagePanel.add(Scroll);

        add(packagePanel);

        btnBookPackage = new JButton("Book Package");
        btnBookPackage.setBounds(770, 580, 130, 35);
        btnBookPackage.addActionListener(this);
        add(btnBookPackage);

     
        fromBox.addItem(ALL);
        toBox.addItem(ALL);

        Connection conn = MysqlConnect.ConnectDB();
        if (conn == null) {
            return;
        }
        try {
            PreparedStatement pst = conn.prepareStatement(
                    "SELECT DISTINCT Origin FROM packagesdb ORDER BY Origin");
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                fromBox.addItem(rs.getString("Origin"));
            }

            pst = conn.prepareStatement(
                    "SELECT DISTINCT Destination FROM packagesdb ORDER BY Destination");
            rs = pst.executeQuery();
            while (rs.next()) {
                toBox.addItem(rs.getString("Destination"));
            }
            conn.close();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not load cities: " + ex.getMessage(),
                    "Database error", JOptionPane.ERROR_MESSAGE);
        }
        }



 


    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == sortBox) {
           
            if (!show.isEmpty()) {
                show = PackageSorter.bubbleSort(show, (String) sortBox.getSelectedItem());
                Model.setRowCount(0);
                for (TravelPackage p : show) {
                    Model.addRow(new Object[]{p.getName(), p.getOrigin(),
                        p.getDestination(), String.format("%,.2f", p.getPrice()), p.getFeatures()});
                }
            }
        } else if (e.getSource() == btnSearch) {
            String origin = fromBox.getSelectedItem() == null ? ALL : fromBox.getSelectedItem().toString();
            String destination = toBox.getSelectedItem() == null ? ALL : toBox.getSelectedItem().toString();

            Model.setRowCount(0);
            show.clear();

            Connection conn = MysqlConnect.ConnectDB();
            if (conn == null) {
                return;
            }
            try {
                StringBuilder sql = new StringBuilder(
                        "SELECT PackageId, Name, Origin, Destination, Price, Features FROM packagesdb WHERE 1=1");
                if (!ALL.equals(origin)) {
                    sql.append(" AND Origin = ?");
                }
                if (!ALL.equals(destination)) {
                    sql.append(" AND Destination = ?");
                }

                PreparedStatement pst = conn.prepareStatement(sql.toString());
                int i = 1;
                if (!ALL.equals(origin)) {
                    pst.setString(i++, origin);
                }
                if (!ALL.equals(destination)) {
                    pst.setString(i++, destination);
                }
                ResultSet rs = pst.executeQuery();

                PackageTree tree = new PackageTree();
                while (rs.next()) {
                    tree.add(new TravelPackage(rs.getString("PackageId"), rs.getString("Name"),
                            rs.getString("Origin"), rs.getString("Destination"),
                            rs.getDouble("Price"), rs.getString("Features")));
                }
                conn.close();

         
                show = PackageSorter.bubbleSort(tree.inOrder(), (String) sortBox.getSelectedItem());

                for (TravelPackage p : show) {
                    Model.addRow(new Object[]{p.getName(), p.getOrigin(),
                        p.getDestination(), String.format("%,.2f", p.getPrice()), p.getFeatures()});
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Could not load packages: " + ex.getMessage(),
                        "Database error", JOptionPane.ERROR_MESSAGE);
            }
    
            if (show.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No packages match your search criteria.",
                        "No Results", JOptionPane.INFORMATION_MESSAGE);
            }
        } else if (e.getSource() == btnBookPackage) {
            int row = Table.getSelectedRow();
            if (row < 0 || row >= show.size()) {
                JOptionPane.showMessageDialog(this, "Select a package first before booking",
                        "Error Message", JOptionPane.ERROR_MESSAGE);
                return;
            }
            TravelPackage p = show.get(row);

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Book package " + p.getName() + "\nPrice: PHP " + String.format("%,.2f", p.getPrice()) + "?",
                    "Confirm booking", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }

            Booking booking = new Booking(userSes, null, null, p.getPackageId(), p.getPrice(),
                    "Package " + p.getPackageId() + ": " + p.getName() + ", " + p.getOrigin()
                    + " to " + p.getDestination() + ", Features: " + p.getFeatures());

            Connection conn = MysqlConnect.ConnectDB();
            if (conn == null) {
                return;
            }
            try {
                String sql = "INSERT INTO bookings (user_id, flight_id, hotel_id, package_id, total_price, description) "
                        + "VALUES (?, ?, ?, ?, ?, ?)";
                PreparedStatement pst = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                pst.setString(1, booking.getUserId());
                pst.setString(2, null);
                pst.setString(3, null);
                pst.setString(4, booking.getPackageId());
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

                JOptionPane.showMessageDialog(this, "Package booked!\n\n" + new Invoice(booking).generateInvoice(),
                        "Booking confirmed", JOptionPane.INFORMATION_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Could not save your booking: " + ex.getMessage(),
                        "Database error", JOptionPane.ERROR_MESSAGE);
            }
            } else if (e.getSource() == btnBack) {
            new dashboardGUI(userSes).setVisible(true);
            dispose();
        }
    }


}