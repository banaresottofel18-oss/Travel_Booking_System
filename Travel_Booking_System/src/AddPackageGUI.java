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

        setTitle("Travel Booking System");
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 1000);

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
                new String[]{"Package ID", "Package Name", "Origin", "Destination", "Price", "Features"}, 0);
        Table = new JTable(Model);
        Scroll = new JScrollPane(Table);
        Scroll.setBounds(50, 240, 860, 500);
        add(Scroll);

        btnadd.addActionListener(this);
        btnback.addActionListener(this);

        Connection conn = MysqlConnect.ConnectDB();
        if (conn != null) {
            try {
                PreparedStatement pst = conn.prepareStatement(
                        "SELECT PackageId, Name, Origin, Destination, Price, Features FROM packagesdb");
                ResultSet rs = pst.executeQuery();
                while (rs.next()) {
                    Model.addRow(new Object[]{
                        rs.getString("PackageId"), rs.getString("Name"), rs.getString("Origin"),
                        rs.getString("Destination"), rs.getString("Price"), rs.getString("Features")
                    });
                }
                conn.close();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Could not load packages: " + ex.getMessage(),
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
            String from = txtfrom.getText().trim();
            String to = txtto.getText().trim();
            String features = txtfeatures.getText().trim();

            if (id.isEmpty() || name.isEmpty() || from.isEmpty() || to.isEmpty()
                    || txtprice.getText().trim().isEmpty() || features.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in every field first",
                        "Error Message", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (from.equalsIgnoreCase(to)) {
                JOptionPane.showMessageDialog(this, "From and To must be different cities",
                        "Error Message", JOptionPane.ERROR_MESSAGE);
                return;
            }

            double price;
            try {
                price = Double.parseDouble(txtprice.getText().trim());
                if (price <= 0) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Price must be a number greater than 0",
                        "Error Message", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Connection conn = MysqlConnect.ConnectDB();
            if (conn == null) {
                return;
            }
            try {
                String sql = "INSERT INTO packagesdb (PackageId, Name, Origin, Destination, Price, Features) "
                        + "VALUES (?, ?, ?, ?, ?, ?)";
                PreparedStatement pst = conn.prepareStatement(sql);
                pst.setString(1, id);
                pst.setString(2, name);
                pst.setString(3, from);
                pst.setString(4, to);
                pst.setDouble(5, price);
                pst.setString(6, features);
                pst.executeUpdate();
                conn.close();

                JOptionPane.showMessageDialog(this, "Package " + id + " added!");
                txtid.setText("");
                txtname.setText("");
                txtfrom.setText("");
                txtto.setText("");
                txtprice.setText("");
                txtfeatures.setText("");
                Model.addRow(new Object[]{id, name, from, to, String.format("%.2f", price), features});
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this,
                        "Could not add the package (is that Package ID already used?): " + ex.getMessage(),
                        "Database error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}