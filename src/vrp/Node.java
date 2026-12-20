package vrp;

public class Node {

    private int id;
    private boolean isDepot;

    private Node prev;
    private Node next;

    private int routeNumber;

    public Node(int id, boolean isDepot) {
        this.id = id;
        this.isDepot = isDepot;
        this.prev = null;
        this.next = null;
        this.routeNumber = -1;
    }

    public int getId() { return id; }
    public boolean isDepot() { return isDepot; }

    public Node getPrev() { return prev; }
    public Node getNext() { return next; }

    public void setPrev(Node p) { this.prev = p; }
    public void setNext(Node n) { this.next = n; }

    public int getRouteNumber() { return routeNumber; }
    public void setRouteNumber(int r) { this.routeNumber = r; }
}
