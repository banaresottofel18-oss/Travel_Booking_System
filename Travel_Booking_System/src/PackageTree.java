import java.util.LinkedList;

public class PackageTree {

    private class Node {
        TravelPackage data;
        Node left;
        Node right;

        Node(TravelPackage data) {
            this.data = data;
        }
    }

    private Node root;

    public void add(TravelPackage p) {
        root = insert(root, p);
    }

    private Node insert(Node current, TravelPackage p) {

        if (current == null) {
            return new Node(p);
        }

        int compare = p.getPackageId().compareToIgnoreCase(
                current.data.getPackageId());

        if (compare < 0) {
            current.left = insert(current.left, p);
        } else if (compare > 0) {
            current.right = insert(current.right, p);
        }

        return current;
    }

    public LinkedList<TravelPackage> inOrder() {
        LinkedList<TravelPackage> list = new LinkedList<>();
        traverse(root, list);
        return list;
    }

    private void traverse(Node current,
            LinkedList<TravelPackage> list) {

        if (current != null) {
            traverse(current.left, list);
            list.add(current.data);
            traverse(current.right, list);
        }
    }
}
