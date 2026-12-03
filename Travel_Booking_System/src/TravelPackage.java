public class TravelPackage {

    private String packageId;
    private String name;
    private String origin;
    private String destination;
    private double price;
    private String features;

    public TravelPackage(String packageId, String name,
            String origin, String destination,
            double price, String features) {

        this.packageId = packageId;
        this.name = name;
        this.origin = origin;
        this.destination = destination;
        this.price = price;
        this.features = features;
    }

    public String getPackageId() {
        return packageId;
    }

    public String getName() {
        return name;
    }

    public String getOrigin() {
        return origin;
    }

    public String getDestination() {
        return destination;
    }

    public double getPrice() {
        return price;
    }

    public String getFeatures() {
        return features;
    }

    @Override
    public String toString() {
        return name + " (" + origin + " to " + destination + ")";
    }
}
