import java.util.LinkedList;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author Ottofel
 */
public class PackageSorter {

    public static final String PRICE_LOW_HIGH = "Price: Low to High";
    public static final String PRICE_HIGH_LOW = "Price: High to Low";
    public static final String FEATURES_MOST_FIRST = "Features: Most to Fewest";
    public static final String FEATURES_A_Z = "Features: A to Z";

    public static final String[] OPTIONS = {
        PRICE_LOW_HIGH, PRICE_HIGH_LOW, FEATURES_MOST_FIRST, FEATURES_A_Z
    };


    public static int countFeatures(String features) {
    if (features == null || features.trim().isEmpty()) {
        return 0;
    }

    String[] items = features.split("[,;]");
    int count = 0;

    for (String item : items) {
        if (!item.trim().isEmpty()) {
            count++;
        }
    }

    return count;
}

    
    private static int compare(TravelPackage a, TravelPackage b, String order) {
        int result;

        if (PRICE_HIGH_LOW.equals(order)) {
            result = Double.compare(b.getPrice(), a.getPrice());
        } else if (FEATURES_MOST_FIRST.equals(order)) {
            result = countFeatures(b.getFeatures()) - countFeatures(a.getFeatures());
        } else if (FEATURES_A_Z.equals(order)) {
            result = safe(a.getFeatures()).compareToIgnoreCase(safe(b.getFeatures()));
        } else { // PRICE_LOW_HIGH (default)
            result = Double.compare(a.getPrice(), b.getPrice());
        }

    
        if (result == 0) {
            result = Double.compare(a.getPrice(), b.getPrice());
        }
        if (result == 0) {
            result = a.getName().compareToIgnoreCase(b.getName());
        }
        return result;
    }

    private static String safe(String s) {
        return s == null ? "" : s;
    }


    public static LinkedList<TravelPackage> bubbleSort(LinkedList<TravelPackage> packages, String order) {
        TravelPackage[] arr = packages.toArray(new TravelPackage[0]);
        int n = arr.length;

        boolean swapped;
        for (int pass = 0; pass < n - 1; pass++) {
            swapped = false;
            for (int i = 0; i < n - 1 - pass; i++) {
                if (compare(arr[i], arr[i + 1], order) > 0) {
                    TravelPackage temp = arr[i];
                    arr[i] = arr[i + 1];
                    arr[i + 1] = temp;
                    swapped = true;
                }
            }
            if (!swapped) {
                break; 
            }
        }

        LinkedList<TravelPackage> sorted = new LinkedList<>();
        for (TravelPackage p : arr) {
            sorted.add(p);
        }
        return sorted;
    }
}
