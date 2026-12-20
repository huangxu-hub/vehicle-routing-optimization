package vrp;

public class Route {

    private int id;
    private Node startDepot;
    private Node endDepot;

    private double load;
    private double distance;
    private int numberCustomers;

    public Route(int id) {
        this.id = id;

        // 创建两个仓库节点（起点和终点）
        this.startDepot = new Node(0, true);
        this.endDepot = new Node(0, true);

        // 链接：startDepot → endDepot
        startDepot.setNext(endDepot);
        endDepot.setPrev(startDepot);

        load = 0;
        distance = 0;
        numberCustomers = 0;
    }

    public Node getStartDepot() { return startDepot; }
    public Node getEndDepot()   { return endDepot; }

    public double evaluate() {
        double d = 0;
        Node curr = startDepot;

        while (curr.getNext() != null) {
            Node nxt = curr.getNext();
            d += Instance.getDistance(curr.getId(), nxt.getId());
            curr = nxt;
        }

        distance = d;
        return d;
    }

    public boolean isAddable(Node node) {
        if (node.isDepot()) return true;
        return load + Instance.getDemand(node.getId()) <= Instance.getCapacity();
    }

    public void addNodeAfter(Node newNode, Node pos) {
        Node nxt = pos.getNext();

        pos.setNext(newNode);
        newNode.setPrev(pos);

        newNode.setNext(nxt);
        nxt.setPrev(newNode);

        newNode.setRouteNumber(id);

        if (!newNode.isDepot()) {
            load += Instance.getDemand(newNode.getId());
            numberCustomers++;
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("Route " + id + ": ");

        Node c = startDepot;
        while (c != null) {
            sb.append(c.getId()).append(" ");
            if (c == endDepot) break;
            c = c.getNext();
        }

        return sb.toString();
    }
    public int getId() {
        return id;
    }
    public void increaseNumberCustomers(int delta) {
        numberCustomers += delta;
    }
    public void increaseLoad(int delta) {
        load += delta;
    }
    public void increaseDistance(double delta) {
        distance += delta;
    }
    public Route(Node start, Node end, int id) {
        this.id = id;
        this.startDepot = start;
        this.endDepot = end;

        this.load = 0;
        this.distance = 0.0;
        this.numberCustomers = 0;

        // 可选：确保 depot 连好了（即使外面已连）
        this.startDepot.setNext(this.endDepot);
        this.endDepot.setPrev(this.startDepot);
    }
    public void decreaseNumberCustomers(int delta) {
        numberCustomers -= delta;
    }

    public void decreaseLoad(int delta) {
        load -= delta;
    }

    public void decreaseDistance(double delta) {
        distance -= delta;
    }
    public void resetStats() {
        load = 0;
        distance = 0;
        numberCustomers = 0;
    }
    public void reverse() {
        Node current = startDepot.getNext();
        Node prev = endDepot;

        while (current != endDepot) {
            Node next = current.getNext();

            current.setNext(prev);
            current.setPrev(next);

            prev = current;
            current = next;
        }

        // 重连 depot
        startDepot.setNext(prev);
        prev.setPrev(startDepot);

        endDepot.setPrev(startDepot.getNext());
        startDepot.getNext().setNext(endDepot);
    }
    public double getLoad() {
        return load;
    }

    public int getNumberCustomers() {
        return numberCustomers;
    }




}

