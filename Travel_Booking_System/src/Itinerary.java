public class Itinerary {

    private Booking booking;

    public Itinerary(Booking booking) {
        this.booking = booking;
    }

    public String generateItinerary() {

        StringBuilder itinerary = new StringBuilder();

        String type = booking.getType();
        String description = booking.getDescription();

        if (description == null) {
            description = "";
        }

        itinerary.append("========================================\n");
        itinerary.append("             TRAVEL ITINERARY\n");
        itinerary.append("========================================\n\n");

        itinerary.append("BOOKING INFORMATION\n");
        itinerary.append("----------------------------------------\n");
        itinerary.append("Booking ID: ").append(booking.getBookingId()).append("\n");
        itinerary.append("Customer ID: ").append(booking.getUserId()).append("\n");
        itinerary.append("Booking Type: ").append(type).append("\n");
        itinerary.append("Booking Date: ")
                .append(booking.getBookingDate() == null
                        ? "Not available" : booking.getBookingDate())
                .append("\n\n");

        if ("Flight".equals(type)) {

            itinerary.append("FLIGHT DETAILS\n");
            itinerary.append("----------------------------------------\n");

            itinerary.append("Flight ID: ")
                    .append(booking.getFlightId()).append("\n");

            String flightDetails = description;

            int colon = flightDetails.indexOf(":");

            if (colon != -1) {
                flightDetails = flightDetails.substring(colon + 1).trim();
            }

            String[] parts = flightDetails.split(",", 3);

            if (parts.length > 0) {
                itinerary.append("Route: ")
                        .append(parts[0].trim()).append("\n");
            }

            if (parts.length > 1) {
                itinerary.append("Departure Date: ")
                        .append(parts[1].trim()).append("\n");
            }

            if (parts.length > 2) {
                itinerary.append("Departure Time: ")
                        .append(parts[2].replace("departs", "").trim())
                        .append("\n");
            }
        }

        else if ("Hotel".equals(type)) {

            itinerary.append("HOTEL DETAILS\n");
            itinerary.append("----------------------------------------\n");

            itinerary.append("Hotel ID: ")
                    .append(booking.getHotelId()).append("\n");

            itinerary.append("Hotel Name: ")
                    .append(getHotelName(description)).append("\n");

            itinerary.append("Location: ")
                    .append(getDetail(description, " in ", ";"))
                    .append("\n");

            itinerary.append("Check-in Date: ")
                    .append(getDetail(description, "Check-in: ", ";"))
                    .append("\n");

            itinerary.append("Check-out Date: ")
                    .append(getDetail(description, "Check-out: ", ";"))
                    .append("\n");

            itinerary.append("Number of Nights: ")
                    .append(getDetail(description, "Nights: ", ";"))
                    .append("\n");

            itinerary.append("Number of Guests: ")
                    .append(getDetail(description, "Guests: ", ";"))
                    .append("\n");
        }

        else if ("Package".equals(type)) {

            itinerary.append("PACKAGE DETAILS\n");
            itinerary.append("----------------------------------------\n");

            itinerary.append("Package ID: ")
                    .append(booking.getPackageId()).append("\n");

            itinerary.append("Package Name: ")
                    .append(getPackageName(description)).append("\n");

            itinerary.append("Origin: ")
                    .append(getPackageOrigin(description)).append("\n");

            itinerary.append("Destination: ")
                    .append(getPackageDestination(description)).append("\n");

            itinerary.append("Features: ")
                    .append(getPackageFeatures(description)).append("\n");

            itinerary.append("\nTravel Schedule: Not specified\n");
        }

        itinerary.append("\n========================================\n");
        itinerary.append("TOTAL PRICE: PHP ")
                .append(String.format("%,.2f", booking.getTotalPrice()))
                .append("\n");
        itinerary.append("========================================\n\n");

        itinerary.append("Thank you for booking with us!\n");
        itinerary.append("Have a safe and wonderful trip!");

        return itinerary.toString();
    }

    private String getHotelName(String description) {

        int start = description.indexOf(": ");
        int end = description.indexOf(" in ");

        if (start == -1 || end == -1 || end <= start) {
            return "Not available";
        }

        return description.substring(start + 2, end).trim();
    }

    private String getDetail(String description, String label, String delimiter) {

        int start = description.indexOf(label);

        if (start == -1) {
            return "Not available";
        }

        start += label.length();

        int end = description.indexOf(delimiter, start);

        if (end == -1) {
            end = description.length();
        }

        return description.substring(start, end).trim();
    }

    private String getPackageName(String description) {

        int start = description.indexOf(": ");
        int end = description.indexOf(",");

        if (start == -1 || end == -1 || end <= start) {
            return "Not available";
        }

        return description.substring(start + 2, end).trim();
    }

    private String getPackageOrigin(String description) {

        int start = description.indexOf(", ");
        int end = description.indexOf(" to ");

        if (start == -1 || end == -1 || end <= start) {
            return "Not available";
        }

        return description.substring(start + 2, end).trim();
    }

    private String getPackageDestination(String description) {

        int start = description.indexOf(" to ");
        int end = description.indexOf(", Features:");

        if (start == -1 || end == -1 || end <= start) {
            return "Not available";
        }

        return description.substring(start + 4, end).trim();
    }

    private String getPackageFeatures(String description) {

        String label = "Features:";
        int start = description.indexOf(label);

        if (start == -1) {
            return "Not available";
        }

        return description.substring(start + label.length()).trim();
    }
}
