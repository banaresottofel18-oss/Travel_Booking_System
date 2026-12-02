import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author leyco
 */
public class HotelGUI extends JFrame implements ActionListener{

    private static final double BASE_RATE_PER_NIGHT = 2500.0;

    private final JLabel hotels;
    private final JLabel hotelIdLabel;
    private final JLabel nameLabel;
    private final JLabel locationLabel;
    private final JLabel ratingLabel;
    
    private final JComboBox<String> cmbHotelId;
    private final JComboBox<String> cmbName;
    private final JComboBox<String> cmbLocation;
    private final JComboBox<String> cmbRating;
    
    private final JButton btnSearch;
    private final JButton btnBookHotel;
    private final JButton btnBack;
    
    private final JPanel hotelPanel;
    private final DefaultListModel<String> hotelListModel;
    private final JList<String> hotelList;

    // Admin-only components
    private final JPanel adminPanel;
    private final JLabel lblAdminStatus;
    private final JButton btnOpenAddHotelDialog;
    private final JButton btnDeleteHotel;

    private final String userSes;
    private final List<String[]> hotelsData = new ArrayList<>();

    public HotelGUI(String userSes){
        this.userSes = userSes;
        seedInitialHotels();
        
        setTitle ("Travel Booking System - Session: " + userSes);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);        
        setSize(1000, 1000);

        hotels = new JLabel("Hotels");
        hotels.setBounds(430, 30, 150, 40);
        hotels.setFont(hotels.getFont().deriveFont(25.0f));
        add(hotels);

        hotelIdLabel = new JLabel("Hotel ID:");
        hotelIdLabel.setBounds(80, 110, 65, 25);
        add(hotelIdLabel);

        nameLabel = new JLabel("Name:");
        nameLabel.setBounds(280, 110, 50, 25);
        add(nameLabel);

        locationLabel = new JLabel("Location:");
        locationLabel.setBounds(515, 110, 65, 25);
        add(locationLabel);

        ratingLabel = new JLabel("Rating:");
        ratingLabel.setBounds(725, 110, 50, 25);
        add(ratingLabel);
        
        cmbHotelId = new JComboBox<>();
        cmbHotelId.setBounds(145, 110, 110, 25);
        add(cmbHotelId);

        cmbName = new JComboBox<>();
        cmbName.setBounds(330, 110, 160, 25);
        add(cmbName);

        cmbLocation = new JComboBox<>();
        cmbLocation.setBounds(580, 110, 120, 25);
        add(cmbLocation);

        cmbRating = new JComboBox<>();
        cmbRating.setBounds(775, 110, 90, 25);
        add(cmbRating);

        refreshFilterComboBoxes();

        btnSearch = new JButton("Search");
        btnSearch.setBounds(430, 155, 100, 30);
        btnSearch.addActionListener(this);
        add(btnSearch);

        btnBack = new JButton("Back");
        btnBack.setBounds(20, 20, 80, 30);
        btnBack.addActionListener(this);
        add(btnBack);

        hotelPanel = new JPanel();
        hotelPanel.setBounds(80, 210, 820, 350);
        hotelPanel.setBorder(BorderFactory.createTitledBorder("Available Hotels"));
        hotelPanel.setLayout(null);

        JLabel lblHotelId = new JLabel("Hotel ID");
        lblHotelId.setBounds(10, 5, 70, 20);
        hotelPanel.add(lblHotelId);

        JLabel lblName = new JLabel("Name");
        lblName.setBounds(90, 5, 110, 20);
        hotelPanel.add(lblName);

        JLabel lblLocation = new JLabel("Location");
        lblLocation.setBounds(210, 5, 90, 20);
        hotelPanel.add(lblLocation);

        JLabel lblRating = new JLabel("Rating");
        lblRating.setBounds(10, 5, 70, 20);
        hotelPanel.add(lblRating);
        
        hotelListModel = new DefaultListModel<>();
        hotelList = new JList<>(hotelListModel);
        JScrollPane scrollPane = new JScrollPane(hotelList);
        scrollPane.setBounds(10, 30, 370, 170);
        hotelPanel.add(scrollPane);
        
        add(hotelPanel);
        }

        btnBookHotel = new JButton("Book Hotel");
        btnBookHotel.setBounds(30, 385, 130, 30);
        btnBookHotel.addActionListener(this);
        add(btnBookHotel);

        // --- Admin-only section ---
        adminPanel = new JPanel();
        adminPanel.setBounds(80, 635, 820, 110);
        adminPanel.setBorder(BorderFactory.createTitledBorder("Admin Only Controls"));
        adminPanel.setLayout(null);

        lblAdminStatus = new JLabel("Admin tools: Add a new hotel or remove a selected hotel.");
        lblAdminStatus.setBounds(20, 25, 500, 25);
        adminPanel.add(lblAdminStatus);

        btnOpenAddHotelDialog = new JButton("Add Hotel (ID, Name, Location, Rating)");
        btnOpenAddHotelDialog.setBounds(20, 58, 275, 34);
        btnOpenAddHotelDialog.addActionListener(this);
        adminPanel.add(btnOpenAddHotelDialog);

        btnDeleteHotel = new JButton("Delete Selected Hotel");
        btnDeleteHotel.setBounds(310, 58, 175, 34);
        btnDeleteHotel.addActionListener(this);
        adminPanel.add(btnDeleteHotel);

        add(adminPanel);
        applyRolePermissions();
    private boolean isAdmin() {
        return userSes != null && userSes.equalsIgnoreCase("Admin");
    }

    private void applyRolePermissions() {
        boolean admin = isAdmin();
        adminPanel.setVisible(admin);
        btnOpenAddHotelDialog.setEnabled(admin);
        btnDeleteHotel.setEnabled(admin);
    }

        private void seedInitialHotels() {
        hotelsData.add(new String[]{"HT001", "Grand Hotel", "Manila", "4.5"});
        hotelsData.add(new String[]{"HT002", "Beach Resort", "Cebu", "4.7"});
        hotelsData.add(new String[]{"HT003", "City Inn", "Davao", "4.2"});
        hotelsData.add(new String[]{"HT004", "Mountain View", "Boracay", "4.0"});
        hotelsData.add(new String[]{"HT005", "Sunset Lodge", "Palawan", "5.0"});
        hotelsData.add(new String[]{"HT006", "Apricot Avenue", "San Pedro", "1.0"});
        hotelsData.add(new String[]{"HT007", "Lucius Drive", "Manila", "3.7"});
        hotelsData.add(new String[]{"HT008", "Sampaguita Resort", "Davao", "1.6"});
        hotelsData.add(new String[]{"HT009", "Lopez Corner", "Cebu", "5.0"});
        hotelsData.add(new String[]{"HT010", "Maria's Staycation", "Palawan", "2.0"});
    }

    private void refreshFilterComboBoxes() {
        String prevId = (String) cmbHotelId.getSelectedItem();
        String prevName = (String) cmbName.getSelectedItem();
        String prevLoc = (String) cmbLocation.getSelectedItem();
        String prevRate = (String) cmbRating.getSelectedItem();

        cmbHotelId.removeAllItems();
        cmbName.removeAllItems();
        cmbLocation.removeAllItems();
        cmbRating.removeAllItems();

        cmbHotelId.addItem("");
        cmbName.addItem("");
        cmbLocation.addItem("");
        cmbRating.addItem("");

        for (String[] hotel : hotelsData) {
            addUniqueItem(cmbHotelId, hotel[0]);
            addUniqueItem(cmbName, hotel[1]);
            addUniqueItem(cmbLocation, hotel[2]);
            addUniqueItem(cmbRating, hotel[3]);
        }

        cmbHotelId.setSelectedItem(prevId != null ? prevId : "");
        cmbName.setSelectedItem(prevName != null ? prevName : "");
        cmbLocation.setSelectedItem(prevLoc != null ? prevLoc : "");
        cmbRating.setSelectedItem(prevRate != null ? prevRate : "");
    }

    private void addUniqueItem(JComboBox<String> box, String value) {
        for (int i = 0; i < box.getItemCount(); i++) {
            if (value.equals(box.getItemAt(i))) {
                return;
            }
        }
        box.addItem(value);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnSearch) {
            searchHotels();
        }else if (e.getSource() == btnBookHotel) {           
            openBookingDialog();
        } else if (e.getSource() == btnOpenAddHotelDialog) {
            openAddHotelDialog();
        } else if (e.getSource() == btnDeleteHotel) {
            deleteSelectedHotelAsAdmin();
        }else if (e.getSource() == btnBack) {
            dispose();
        }
    }
    private void openAddHotelDialog() {
        if (!isAdmin()) {
            JOptionPane.showMessageDialog(
                this,
                "Access denied: Only Admin users can add hotels.",
                "Unauthorized",
                JOptionPane.ERROR_MESSAGE
            );
            return;
        }
        JDialog dialog = new JDialog(this, "Add Hotel (Admin Only)", true);
        dialog.setLayout(null);
        dialog.setSize(420, 285);
        dialog.setLocationRelativeTo(this);

        JLabel lblId = new JLabel("Hotel ID:");
        lblId.setBounds(25, 25, 100, 25);
        dialog.add(lblId);

        JTextField txtId = new JTextField();
        txtId.setBounds(135, 25, 230, 25);
        dialog.add(txtId);

        JLabel lblName = new JLabel("Name:");
        lblName.setBounds(25, 65, 100, 25);
        dialog.add(lblName);

        JTextField txtName = new JTextField();
        txtName.setBounds(135, 65, 230, 25);
        dialog.add(txtName);

        JLabel lblLocation = new JLabel("Location:");
        lblLocation.setBounds(25, 105, 100, 25);
        dialog.add(lblLocation);

        JTextField txtLocation = new JTextField();
        txtLocation.setBounds(135, 105, 230, 25);
        dialog.add(txtLocation);

        JLabel lblRating = new JLabel("Rating (0.0-5.0):");
        lblRating.setBounds(25, 145, 110, 25);
        dialog.add(lblRating);

        JTextField txtRating = new JTextField();
        txtRating.setBounds(135, 145, 230, 25);
        dialog.add(txtRating);

        JButton btnSave = new JButton("Save Hotel");
        btnSave.setBounds(135, 195, 115, 32);
        dialog.add(btnSave);

        JButton btnCancel = new JButton("Cancel");
        btnCancel.setBounds(265, 195, 100, 32);
        dialog.add(btnCancel);

       btnSave.addActionListener(ev -> {
            if (!isAdmin()) {
                JOptionPane.showMessageDialog(dialog, "Admin privileges required.", "Unauthorized", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String id = txtId.getText().trim();
            String name = txtName.getText().trim();
            String location = txtLocation.getText().trim();
            String ratingText = txtRating.getText().trim();

            if (id.isEmpty() || name.isEmpty() || location.isEmpty() || ratingText.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please fill in Hotel ID, Name, Location, and Rating.", "Missing Fields", JOptionPane.WARNING_MESSAGE);
                return;
            }

            double rating;
            try {
                rating = Double.parseDouble(ratingText);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Rating must be a valid number (e.g., 4.5).", "Invalid Rating", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (rating < 0.0 || rating > 5.0) {
                JOptionPane.showMessageDialog(dialog, "Rating must be between 0.0 and 5.0.", "Invalid Rating", JOptionPane.WARNING_MESSAGE);
                return;
            }

            for (String[] hotel : hotelsData) {
                if (hotel[0].equalsIgnoreCase(id)) {
                    JOptionPane.showMessageDialog(dialog, "Hotel ID " + id + " already exists.", "Duplicate ID", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            }
            String formattedRating = String.format("%.1f", rating);
            hotelsData.add(new String[]{id, name, location, formattedRating});
            refreshFilterComboBoxes();
            dialog.dispose();

            JOptionPane.showMessageDialog(
                this,
                "Hotel added:\nID: " + id + "\nName: " + name + "\nLocation: " + location + "\nRating: " + formattedRating,
                "Hotel Added",
                JOptionPane.INFORMATION_MESSAGE
            );
        });

        btnCancel.addActionListener(ev -> dialog.dispose());
        dialog.setVisible(true);
    }

    private void openBookingDialog() {
        String selected = hotelList.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(
                this,
                "Please select a hotel from the Available Hotels list first.",
                "No Hotel Selected",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String hotelId = selected.trim().split("\\s+")[0];
        String[] matchedHotel = findHotelById(hotelId);
        String hotelDisplay = (matchedHotel != null)
            ? matchedHotel[0] + " - " + matchedHotel[1] + " (" + matchedHotel[2] + ")"
            : selected.trim();

        JDialog dialog = new JDialog(this, "Booking Details", true);
        dialog.setLayout(null);
        dialog.setSize(440, 290);
        dialog.setLocationRelativeTo(this);

        JLabel lblHotel = new JLabel("Hotel: " + hotelDisplay);
        lblHotel.setBounds(25, 20, 380, 25);
        dialog.add(lblHotel);

        JLabel lblGuest = new JLabel("Guest Name:");
        lblGuest.setBounds(25, 60, 110, 25);
        dialog.add(lblGuest);

        JTextField txtGuestName = new JTextField(userSes != null ? userSes : "");
        txtGuestName.setBounds(145, 60, 240, 25);
        dialog.add(txtGuestName);

        JLabel lblCheckIn = new JLabel("Check-In Date:");
        lblCheckIn.setBounds(25, 100, 110, 25);
        dialog.add(lblCheckIn);

        JTextField txtCheckIn = new JTextField(LocalDate.now().plusDays(1).toString());
        txtCheckIn.setBounds(145, 100, 140, 25);
        dialog.add(txtCheckIn);

        JLabel lblDateHint = new JLabel("(YYYY-MM-DD)");
        lblDateHint.setBounds(295, 100, 100, 25);
        dialog.add(lblDateHint);

        JLabel lblNights = new JLabel("Nights:");
        lblNights.setBounds(25, 140, 110, 25);
        dialog.add(lblNights);

        JSpinner spnNights = new JSpinner(new SpinnerNumberModel(1, 1, 60, 1));
        spnNights.setBounds(145, 140, 80, 25);
        dialog.add(spnNights);

        JButton btnConfirm = new JButton("Confirm Booking");
        btnConfirm.setBounds(110, 195, 145, 32);
        dialog.add(btnConfirm);

        JButton btnCancel = new JButton("Cancel");
        btnCancel.setBounds(270, 195, 100, 32);
        dialog.add(btnCancel);

        btnConfirm.addActionListener(ev -> {
            String guestName = txtGuestName.getText().trim();
            String checkInText = txtCheckIn.getText().trim();
            int nights = (Integer) spnNights.getValue();

            if (guestName.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please enter a guest name.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            LocalDate checkInDate;
            try {
                checkInDate = LocalDate.parse(checkInText);
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(dialog, "Enter a valid date in YYYY-MM-DD format.", "Invalid Date", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (checkInDate.isBefore(LocalDate.now())) {
                JOptionPane.showMessageDialog(dialog, "Check-in date cannot be in the past.", "Invalid Date", JOptionPane.WARNING_MESSAGE);
                return;
            }

            LocalDate checkOutDate = checkInDate.plusDays(nights);
            double totalCost = nights * BASE_RATE_PER_NIGHT;

            dialog.dispose();
            JOptionPane.showMessageDialog(
                this,
                "Booking Confirmed!\n\n" +
                "Hotel: " + hotelDisplay + "\n" +
                "Guest Name: " + guestName + "\n" +
                "Check-In: " + checkInDate + "\n" +
                "Check-Out: " + checkOutDate + "\n" +
                "Nights: " + nights + "\n" +
                "Estimated Total: ₱" + String.format("%,.2f", totalCost),
                "Booking Receipt",
                JOptionPane.INFORMATION_MESSAGE
            );
        });

        btnCancel.addActionListener(ev -> dialog.dispose());
        dialog.setVisible(true);
    }

    private String[] findHotelById(String hotelId) {
        for (String[] hotel : hotelsData) {
            if (hotel[0].equalsIgnoreCase(hotelId)) {
                return hotel;
            }
        }
        return null;
    }

    private void deleteSelectedHotelAsAdmin() {
        if (!isAdmin()) {
            JOptionPane.showMessageDialog(this, "Access denied: Admin privileges required.", "Unauthorized", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String selected = hotelList.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Select a hotel in the Available Hotels list to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String hotelId = selected.trim().split("\\s+")[0];
        boolean removed = hotelsData.removeIf(h -> h[0].equalsIgnoreCase(hotelId));

        if (removed) {
            hotelListModel.removeElement(selected);
            refreshFilterComboBoxes();
            JOptionPane.showMessageDialog(this, "Removed hotel " + hotelId + ".", "Deleted", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    private void searchHotels() {
        String selectedId = (String) cmbHotelId.getSelectedItem();
        String selectedName = (String) cmbName.getSelectedItem();
        String selectedLoc = (String) cmbLocation.getSelectedItem();
        String selectedRate = (String) cmbRating.getSelectedItem();

        hotelListModel.clear();

        boolean allEmpty =
            (selectedId == null || selectedId.isEmpty()) &&
            (selectedName == null || selectedName.isEmpty()) &&
            (selectedLoc == null || selectedLoc.isEmpty()) &&
            (selectedRate == null || selectedRate.isEmpty());

        if (allEmpty) {
            JOptionPane.showMessageDialog(this, "Please select at least one search filter!", "Notice", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        for (String[] hotel : hotelsData) {
            boolean match = true;
            if (selectedId != null && !selectedId.isEmpty() && !hotel[0].equals(selectedId)) match = false;
            if (selectedName != null && !selectedName.isEmpty() && !hotel[1].equals(selectedName)) match = false;
            if (selectedLoc != null && !selectedLoc.isEmpty() && !hotel[2].equals(selectedLoc)) match = false;
            if (selectedRate != null && !selectedRate.isEmpty() && !hotel[3].equals(selectedRate)) match = false;

            if (match) {
                hotelListModel.addElement(
                    hotel[0] + "    " +
                    String.format("%-15s", hotel[1]) +
                    String.format("%-12s", hotel[2]) +
                    " ⭐ " + hotel[3]
                );
            }
        }

        if (hotelListModel.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hotels match your search criteria.", "No Results", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, hotelListModel.size() + " hotel(s) found!", "Search Results", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            hashhh3 frame = new hashhh3("Admin");
            frame.setVisible(true);
            frame.setLocationRelativeTo(null);
        });
    }
}

  
