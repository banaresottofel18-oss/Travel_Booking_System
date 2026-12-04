
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class AddPackageGUI extends JFrame implements ActionListener {

    private JLabel title, lblid, lblname, lblfrom, lblto, lblprice, lblfeatures;
    private JTextField txtid, txtname, txtfrom, txtto, txtprice, txtfeatures;
    private JButton btnadd, btnback;
    private DefaultTableModel Model;
    private JTable Table;
    private JScrollPane Scroll;
    private String userSes;

    public AddPackageGUI(String userSes) {
        this.userSes = userSes;

        setTitle("Travel Booking System - Add Package");
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 1000);
        setLocationRelativeTo(null);

        title = new JLabel("Add Package");
        title.setBounds(420, 40, 300, 50);
        title.setFont(title.getFont().deriveFont(25.0f));
        add(title);

        lblid = new JLabel("Package ID:");
        lblid.setBounds(50, 130, 80, 30);
        add(lblid);

        txtid = new JTextField();
        txtid.setBounds(130, 130, 90, 30);
        add(txtid);

        lblname = new JLabel("Name:");
        lblname.setBounds(240, 130, 50, 30);
        add(lblname);

        txtname = new JTextField();
        txtname.setBounds(290, 130, 150, 30);
        add(txtname);

        lblfrom = new JLabel("From:");
        lblfrom.setBounds(460, 130, 40, 30);
        add(lblfrom);

        txtfrom = new JTextField();
        txtfrom.setBounds(505, 130, 130, 30);
        add(txtfrom);

        lblto = new JLabel("To:");
        lblto.setBounds(655, 130, 30, 30);
        add(lblto);

        txtto = new JTextField();
        txtto.setBounds(690, 130, 130, 30);
        add(txtto);

        lblprice = new JLabel("Price:");
        lblprice.setBounds(50, 180, 50, 30);
        add(lblprice);

        txtprice = new JTextField();
        txtprice.setBounds(105, 180, 115, 30);
        add(txtprice);

        lblfeatures = new JLabel("Features:");
        lblfeatures.setBounds(240, 180, 60, 30);
        add(lblfeatures);

        txtfeatures = new JTextField();
        txtfeatures.setBounds(305, 180, 400, 30);
        add(txtfeatures);

        btnadd = new JButton("Add Package");
        btnadd.setBounds(760, 180, 150, 30);
        add(btnadd);

        btnback = new JButton("Back");
        btnback.setBounds(40, 40, 90, 35);
        add(btnback);

        Model = new DefaultTableModel(
            new String[]{"Package ID", "Package Name", "Origin",
                "Destination", "Price", "Features"}, 0
        );

        Table = new JTable(Model);
        Scroll = new JScrollPane(Table);
        Scroll.setBounds(50, 240, 860, 500);
        add(Scroll);

       btnadd.addActionListener(this);
       btnback.addActionListener(this);
        Design.apply(this);

        if (userSes == null || !userSes.equalsIgnoreCase("admin")) {
        JOptionPane.showMessageDialog(this,
            "Access denied! Only the admin can add packages.",
            "Access Denied",
            JOptionPane.ERROR_MESSAGE);

        new dashboardGUI(userSes).setVisible(true);
        dispose();
        return;
}

        Model.setRowCount(0);
        Connection loadConn = MysqlConnect.ConnectDB();
        if (loadConn == null) {
            JOptionPane.showMessageDialog(this, "Database connection failed!");
        } else {
            try {
                PreparedStatement loadPst = loadConn.prepareStatement(
                        "SELECT PackageId, Name, Origin, Destination, Price, Features FROM packagesdb");
                ResultSet loadRs = loadPst.executeQuery();
                while (loadRs.next()) {
                    Model.addRow(new Object[]{
                        loadRs.getString("PackageId"), loadRs.getString("Name"),
                        loadRs.getString("Origin"), loadRs.getString("Destination"),
                        loadRs.getString("Price"), loadRs.getString("Features")});
                }
                loadConn.close();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Could not load packages: " + ex.getMessage());
            }
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == btnback) {
            new dashboardGUI(userSes).setVisible(true);
            dispose();
        }

        else if (e.getSource() == btnadd) {


            String id = txtid.getText().trim();
            String name = txtname.getText().trim();
            String from = txtfrom.getText().trim();
            String to = txtto.getText().trim();
            String priceText = txtprice.getText().trim();
            String features = txtfeatures.getText().trim();

            if (id.isEmpty() || name.isEmpty() ||
                from.isEmpty() || to.isEmpty() ||
                priceText.isEmpty() || features.isEmpty()) {

                JOptionPane.showMessageDialog(this,
                    "Please fill in every field first!");
                return;
            }

            if (from.equalsIgnoreCase(to)) {
                JOptionPane.showMessageDialog(this,
                    "From and To must be different cities!");
                return;
            }

            double price;

            try {
                price = Double.parseDouble(priceText);

                if (price <= 0) {
                    JOptionPane.showMessageDialog(this,
                        "Price must be greater than 0!");
                    return;
                }

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                    "Invalid price! Please enter a valid number.");
                return;
            }

            Connection conn = MysqlConnect.ConnectDB();

            if (conn == null) {
                JOptionPane.showMessageDialog(this,
                    "Database connection failed!");
                return;
            }

            try {
                String sql = "INSERT INTO packagesdb "
                    + "(PackageId, Name, Origin, Destination, Price, Features) "
                    + "VALUES (?, ?, ?, ?, ?, ?)";

                PreparedStatement pst = conn.prepareStatement(sql);

                pst.setString(1, id);
                pst.setString(2, name);
                pst.setString(3, from);
                pst.setString(4, to);
                pst.setDouble(5, price);
                pst.setString(6, features);

                int result = pst.executeUpdate();

                pst.close();
                conn.close();

                if (result > 0) {
                    JOptionPane.showMessageDialog(this,
                        "Package successfully added!");

                    txtid.setText("");
                    txtname.setText("");
                    txtfrom.setText("");
                    txtto.setText("");
                    txtprice.setText("");
                    txtfeatures.setText("");

                    Model.setRowCount(0);
                    Connection loadConn = MysqlConnect.ConnectDB();
                    if (loadConn == null) {
                        JOptionPane.showMessageDialog(this, "Database connection failed!");
                    } else {
                        try {
                            PreparedStatement loadPst = loadConn.prepareStatement(
                                    "SELECT PackageId, Name, Origin, Destination, Price, Features FROM packagesdb");
                            ResultSet loadRs = loadPst.executeQuery();
                            while (loadRs.next()) {
                                Model.addRow(new Object[]{
                                    loadRs.getString("PackageId"), loadRs.getString("Name"),
                                    loadRs.getString("Origin"), loadRs.getString("Destination"),
                                    loadRs.getString("Price"), loadRs.getString("Features")});
                            }
                            loadConn.close();
                        } catch (SQLException ex) {
                            JOptionPane.showMessageDialog(this, "Could not load packages: " + ex.getMessage());
                        }
                    }
                }

            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this,
                    "Could not add package:\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
