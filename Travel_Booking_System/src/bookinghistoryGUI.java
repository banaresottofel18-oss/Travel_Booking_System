import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.util.*;
import javax.swing.*;
import java.sql.*;

public class bookinghistoryGUI extends JFrame implements ActionListener {
 
    private JLabel history, flights, hotels, packages;
    private JPanel flightPanel, hotelPanel, packagePanel;
    private JButton btnback, btnview, btnitinerary, btndel, btnupdate;
    private DefaultListModel<String> flightModel;
    private DefaultListModel<String> hotelModel;
    private DefaultListModel<String> packageModel;
    private JList<String> flightList;
    private JList<String> hotelList;
    private JList<String> packageList;
    private String userSes;
    private BookingHistory bookingHistory;
    private ArrayList<Booking> bookings;
    
    bookinghistoryGUI(String userSes){
        this.userSes = userSes;
        bookingHistory = new BookingHistory();
        bookings = bookingHistory.getBookings(userSes);
        
        setTitle("Travel Booking History");
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000,1000);
        setLocationRelativeTo(null);
        
        history = new JLabel ("Booking History");
        history.setBounds(370, 40, 300, 50);
        history.setFont(history.getFont().deriveFont(25.0f));
        add(history);
        
        flights = new JLabel("Flights");
        flights.setBounds(190, 120, 150, 40);
        flights.setFont(flights.getFont().deriveFont(18.0f));
        add(flights);
        
        hotels = new JLabel("Hotels");
        hotels.setBounds(470, 120, 150, 40);
        hotels.setFont(hotels.getFont().deriveFont(18.0f));
        add(hotels);
        
        packages = new JLabel("Packages");
        packages.setBounds(750, 120, 150, 40);
        packages.setFont(packages.getFont().deriveFont(18.0f));
        add(packages);
        
        flightPanel = new JPanel();
        flightPanel.setLayout(null);
        flightPanel.setBounds(50, 165, 270, 500);
        flightPanel.setBorder(BorderFactory.createTitledBorder("Flight Bookings"));
        add(flightPanel);
        
        hotelPanel = new JPanel();
        hotelPanel.setLayout(null);
        hotelPanel.setBounds(330, 165, 270, 500);
        hotelPanel.setBorder(BorderFactory.createTitledBorder("Hotel Bookings"));
        add(hotelPanel);
        
        packagePanel = new JPanel();
        packagePanel.setLayout(null);
        packagePanel.setBounds(610, 165, 270, 500);
        packagePanel.setBorder(BorderFactory.createTitledBorder("Package Bookings"));
        add(packagePanel);
        
        btnback = new JButton("Back");
        btnback.setBounds(50, 40, 90, 35);
        add(btnback);
        
        btnview = new JButton("View Invoice");
        btnview.setBounds(700, 720, 150, 40);
        add(btnview);
        
        btnitinerary = new JButton("View Itinerary");
        btnitinerary.setBounds(520, 720, 150, 40);
        add(btnitinerary);
        
        btndel = new JButton("delete");
        btndel.setBounds(320, 720, 150, 40);
        add(btndel);
        
        btnupdate = new JButton("update");
        btnupdate.setBounds(140, 720, 150, 40);
        add(btnupdate);
        
        flightModel = new DefaultListModel<>();
        flightList = new JList<>(flightModel);
        flightList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        JScrollPane flightScroll = new JScrollPane(flightList);
        flightScroll.setBounds(10, 25, 250, 460);
        flightPanel.add(flightScroll);
        
        
        hotelModel = new DefaultListModel<>();
        hotelList = new JList<>(hotelModel);
        hotelList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
       
        JScrollPane hotelScroll = new JScrollPane(hotelList);
        hotelScroll.setBounds(10, 25, 250, 460);
        hotelPanel.add(hotelScroll);
        
        packageModel = new DefaultListModel<>();
        packageList = new JList<>(packageModel);
        packageList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        JScrollPane packageScroll = new JScrollPane(packageList);
        packageScroll.setBounds(10, 25, 250, 460);
        packagePanel.add(packageScroll);
        
        btnback.addActionListener(this);
        btnview.addActionListener(this);
        btnitinerary.addActionListener(this);
        btndel.addActionListener(this);
        btnupdate.addActionListener(this);
        setupListSelection();
        Design.apply(this);
        refreshLists();
    }
    private void setupListSelection() {

    flightList.addListSelectionListener(e -> {
        if (!e.getValueIsAdjusting() && flightList.getSelectedValue() != null) {
            hotelList.clearSelection();
            packageList.clearSelection();
        }
    });

    hotelList.addListSelectionListener(e -> {
        if (!e.getValueIsAdjusting() && hotelList.getSelectedValue() != null) {
            flightList.clearSelection();
            packageList.clearSelection();
        }
    });

    packageList.addListSelectionListener(e -> {
        if (!e.getValueIsAdjusting() && packageList.getSelectedValue() != null) {
            flightList.clearSelection();
            hotelList.clearSelection();
        }
    });
}   
    private String formatBooking(Booking booking) {
        return "#" + booking.getBookingId()
            + " | " + booking.getDescription()
            + " | Price: " + booking.getTotalPrice()
            + " | Date: " + booking.getBookingDate();
    }

    private void refreshLists() {
        bookings = bookingHistory.getBookings(userSes);
        flightModel.clear();
        hotelModel.clear();
        packageModel.clear();

        for (Booking booking : bookings) {

        String bookingInfo = "#" + booking.getBookingId()
            + " | " + booking.getDescription()
            + " | Price: " + booking.getTotalPrice()
            + " | Date: " + booking.getBookingDate();

        if (booking.getPackageId() != null && !booking.getPackageId().isEmpty()) {
        packageModel.addElement(bookingInfo);
        } else if (booking.getHotelId() != null && !booking.getHotelId().isEmpty()) {
        hotelModel.addElement(bookingInfo);
        } else if (booking.getFlightId() != null && !booking.getFlightId().isEmpty()) {
        flightModel.addElement(bookingInfo);
    }
        }
    }

    private Booking getSelectedBooking() {
        String selectedValue = flightList.getSelectedValue();
        if (selectedValue == null) selectedValue = hotelList.getSelectedValue();
        if (selectedValue == null) selectedValue = packageList.getSelectedValue();
        if (selectedValue == null) return null;

        for (Booking booking : bookings) {
            if (formatBooking(booking).equals(selectedValue)) return booking;
        }
        return null;
    }

    private void handleDeleteUpdate(ActionEvent e) {
        if (e.getSource() != btndel && e.getSource() != btnupdate) return;

        if (bookings.isEmpty()) {
            JOptionPane.showMessageDialog(this, "You don't have any booking records yet.");
            return;
        }

        Booking selected = getSelectedBooking();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Please select a booking first.");
            return;
        }

        if (e.getSource() == btndel) {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Delete booking #" + selected.getBookingId() + "?",
                    "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;

            if (bookingHistory.deleteBooking(selected.getBookingId(), userSes)) {
                refreshLists();
                JOptionPane.showMessageDialog(this, "Booking deleted.");
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete booking.");
            }
        } else {
            String newDesc = (String) JOptionPane.showInputDialog(this,
                    "Edit booking description:", "Update Booking",
                    JOptionPane.PLAIN_MESSAGE, null, null, selected.getDescription());
            if (newDesc == null) return;
            newDesc = newDesc.trim();
            if (newDesc.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Description cannot be empty.");
                return;
            }

            if (bookingHistory.updateDescription(selected.getBookingId(), userSes, newDesc)) {
                refreshLists();
                JOptionPane.showMessageDialog(this, "Booking updated.");
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update booking.");
            }
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        handleDeleteUpdate(e);
    
            if (e.getSource() == btnback) {
            new dashboardGUI(userSes).setVisible(true);
            dispose();
        }

        if (e.getSource() == btnview) {

            if (bookings.isEmpty()) {
        JOptionPane.showMessageDialog(this, "You don't have any booking records yet.");
        return;
        }

         String selectedValue = null;

        if (flightList.getSelectedValue() != null) {
        selectedValue = flightList.getSelectedValue();
        } else if (hotelList.getSelectedValue() != null) {
        selectedValue = hotelList.getSelectedValue();
        } else if (packageList.getSelectedValue() != null) {
        selectedValue = packageList.getSelectedValue();
        }

        if (selectedValue == null) {
        JOptionPane.showMessageDialog(this, "Please select a booking first.");
        return;
        }

        Booking selectedBooking = null;

        for (Booking booking : bookings) {

        String bookingInfo = "#" + booking.getBookingId()
                + " | " + booking.getDescription()
                + " | Price: " + booking.getTotalPrice()
                + " | Date: " + booking.getBookingDate();

        if (bookingInfo.equals(selectedValue)) {
            selectedBooking = booking;
            break;
        }
        }

        if (selectedBooking != null) {

        Invoice invoice = new Invoice(selectedBooking);

        JOptionPane.showMessageDialog(this, invoice.generateInvoice(), "Booking Invoice",JOptionPane.INFORMATION_MESSAGE
        );
    }
        }
                if (e.getSource() == btnitinerary) {

            if (bookings.isEmpty()) {
                JOptionPane.showMessageDialog(this, "You don't have any booking records yet.");
                return;
            }

            String selectedValue = null;

            if (flightList.getSelectedValue() != null) {
                selectedValue = flightList.getSelectedValue();
            } else if (hotelList.getSelectedValue() != null) {
                selectedValue = hotelList.getSelectedValue();
            } else if (packageList.getSelectedValue() != null) {
                selectedValue = packageList.getSelectedValue();
            }

            if (selectedValue == null) {
                JOptionPane.showMessageDialog(this, "Please select a booking first.");
                return;
            }

            Booking selectedBooking = null;

            for (Booking booking : bookings) {

                String bookingInfo = "#" + booking.getBookingId()
                        + " | " + booking.getDescription()
                        + " | Price: " + booking.getTotalPrice()
                        + " | Date: " + booking.getBookingDate();

                if (bookingInfo.equals(selectedValue)) {
                    selectedBooking = booking;
                    break;
                }
            }

            if (selectedBooking != null) {

                Itinerary itinerary = new Itinerary(selectedBooking);

                JOptionPane.showMessageDialog(
                        this,
                        itinerary.generateItinerary(),
                        "Travel Itinerary",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
        }
        }
    }
