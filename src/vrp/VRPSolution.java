package vrp;
import java.util.ArrayList;
import java.util.Collections;

public class VRPSolution {

    private Route[] routes;
    private Node[] nodes;

    public VRPSolution() {

        int n = Instance.getNbCustomers();

        // 客户节点数组（0 是空的，1..n 是客户）
        nodes = new Node[n + 1];
        nodes[0] = null;

        for (int i = 1; i <= n; i++) {
            nodes[i] = new Node(i, false);
            nodes[i].setRouteNumber(-1);
            nodes[i].setPrev(null);
            nodes[i].setNext(null);
        }

        routes = new Route[n];

        for (int r = 0; r < n; r++) {

            Node startDepot = new Node(0, true);
            Node endDepot   = new Node(0, true);

            // 关键：depot 属于这条 route
            startDepot.setRouteNumber(r);
            endDepot.setRouteNumber(r);

            // 空 route 的连接：start -> end
            startDepot.setPrev(null);
            startDepot.setNext(endDepot);
            endDepot.setPrev(startDepot);
            endDepot.setNext(null);

            // 用 TD1 的构造器：Route(Node start, Node end, int id)
            routes[r] = new Route(startDepot, endDepot, r);
        }

    }

    public Node getNode(int id) { return nodes[id]; }

    public Route getRoute(int id) { return routes[id]; }

    public double evaluate() {
        double total = 0;

        for (Route r : routes) {
            total += r.evaluate();
        }

        return total;
    }

    public double costAddingNode(Node n1, Node n2) {
        if (n2 == null || n2.getNext() == null) {
            return Double.POSITIVE_INFINITY;
        }

        Node next = n2.getNext();

        double d1 = Instance.getDistance(n2.getId(), n1.getId());
        double d2 = Instance.getDistance(n1.getId(), next.getId());
        double d0 = Instance.getDistance(n2.getId(), next.getId());

        return d1 + d2 - d0;
    }

    public double costRemovingNode(Node node) {
        if (node == null) return 0.0;
        if (node.getRouteNumber() == -1) return 0.0;

        Node prev = node.getPrev();
        Node next = node.getNext();
        if (prev == null || next == null) return 0.0;

        double dPrevNode = Instance.getDistance(prev.getId(), node.getId());
        double dNodeNext = Instance.getDistance(node.getId(), next.getId());
        double dPrevNext = Instance.getDistance(prev.getId(), next.getId());

        // 移除 node 后，距离减少：d(prev,node)+d(node,next)-d(prev,next)
        return dPrevNode + dNodeNext - dPrevNext;
    }
    public void removeNodeFromRoute(Node node) {
        if (node == null) return;

        int r = node.getRouteNumber();
        if (r == -1) return; // 不在任何 route

        Route route = routes[r];

        Node prev = node.getPrev();
        Node next = node.getNext();
        if (prev == null || next == null) return; // 结构异常，保守退出

        // 1) 先更新 route 指标（在断链前算清楚）
        route.decreaseDistance(costRemovingNode(node));
        route.decreaseLoad(Instance.getDemand(node.getId()));
        route.decreaseNumberCustomers(1);

        // 2) 断开并修复链表：prev -> next
        prev.setNext(next);
        next.setPrev(prev);

        // 3) 把 node 变回“游离节点”
        node.setPrev(null);
        node.setNext(null);
        node.setRouteNumber(-1);
    }


    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("Solution cost = " + evaluate() + "\n");

        for (Route r : routes) {
            sb.append(r.toString()).append("\n");
        }

        return sb.toString();
    }
    public void addNodeAfterNode(Node n1, Node n2) {

        // n2 不在任何 Route 中 → 不做
        if (n2 == null || n2.getRouteNumber() == -1) {
            return;
        }

        Route route = routes[n2.getRouteNumber()];

        // 如果 n1 已经在某条 Route 中，先移除
        // if (n1.getRouteNumber() != -1) {
//     removeNodeFromRoute(n1);
// }

        Node next = n2.getNext();

        // 链接指针
        n2.setNext(n1);
        n1.setPrev(n2);
        n1.setNext(next);
        next.setPrev(n1);

        // 更新 n1 的 route
        n1.setRouteNumber(route.getId());

        // 更新 Route 信息
        route.increaseNumberCustomers(1);
        route.increaseLoad(Instance.getDemand(n1.getId()));
        route.increaseDistance(costAddingNode(n1, n2));
    }
    public void constructPPV() {
        resetEmptySolution();

        int n = Instance.getNbCustomers();
        boolean[] unassigned = new boolean[n + 1];
        int remaining = 0;

        for (int id = 1; id <= n; id++) {
            unassigned[id] = true;
            remaining++;
        }

        // 对每一辆车构造一条 route
        for (int r = 0; r < routes.length && remaining > 0; r++) {
            Route route = routes[r];
            Node current = route.getStartDepot();

            while (true) {
                int nextId = nearestFeasibleCustomer(current.getId(), unassigned, route);
                if (nextId == -1) break;

                Node customer = nodes[nextId];

                // 插到 endDepot 前面（追加到末尾）
                route.addNodeAfter(customer, route.getEndDepot().getPrev());

                unassigned[nextId] = false;
                remaining--;
                current = customer;
            }
        }
    }
    public void resetEmptySolution() {
        int n = Instance.getNbCustomers();

        // 把所有客户从任何 route 里移除
        for (int id = 1; id <= n; id++) {
            Node node = nodes[id];
            if (node != null && node.getRouteNumber() != -1) {
                removeNodeFromRoute(node);
            }
            if (node != null) {
                node.setPrev(null);
                node.setNext(null);
                node.setRouteNumber(-1);
            }
        }

        // 重置每条 route 为 depot -> depot
        for (Route r : routes) {
            Node s = r.getStartDepot();
            Node e = r.getEndDepot();
            s.setNext(e);
            e.setPrev(s);
            r.resetStats();   // 下面我会让你加这个
        }
    }
    private int nearestFeasibleCustomer(int currentId, boolean[] unassigned, Route route) {
        int bestId = -1;
        double bestD = Double.POSITIVE_INFINITY;

        int n = Instance.getNbCustomers();
        for (int id = 1; id <= n; id++) {
            if (!unassigned[id]) continue;

            Node candidate = nodes[id];

            // 容量约束
            if (!route.isAddable(candidate)) continue;

            double d = Instance.getDistance(currentId, id);
            if (d < bestD) {
                bestD = d;
                bestId = id;
            }
        }
        return bestId;
    }
    public boolean check() {
        int n = Instance.getNbCustomers();
        boolean[] seen = new boolean[n + 1];

        // 每个客户只能出现一次
        for (Route r : routes) {
            Node cur = r.getStartDepot();
            while (cur != null) {
                if (!cur.isDepot()) {
                    int id = cur.getId();
                    if (seen[id]) {
                        System.out.println("Client " + id + " appears multiple times.");
                        return false;
                    }
                    seen[id] = true;
                }
                if (cur == r.getEndDepot()) break;
                cur = cur.getNext();
            }
        }

        // 每个客户都必须被访问
        for (int i = 1; i <= n; i++) {
            if (!seen[i]) {
                System.out.println("Client " + i + " is not visited.");
                return false;
            }
        }

        return true;
    }
    public void mergeRoute(Route r1, Route r2) {

        Node last1 = r1.getEndDepot().getPrev();
        Node first2 = r2.getStartDepot().getNext();

        // 连接 last1 -> first2
        last1.setNext(first2);
        first2.setPrev(last1);

        // 连接 r2 的最后客户 -> r1 的 endDepot
        Node last2 = r2.getEndDepot().getPrev();
        last2.setNext(r1.getEndDepot());
        r1.getEndDepot().setPrev(last2);

        // 更新 r2 所有节点的 routeNumber
        Node cur = first2;
        while (cur != null && cur != r2.getEndDepot()) {
            cur.setRouteNumber(r1.getId());
            cur = cur.getNext();
        }



        // 更新统计量
        r1.increaseLoad((int) r2.getLoad());
        r1.increaseNumberCustomers(r2.getNumberCustomers());
        r1.increaseDistance(
                Instance.getDistance(last1.getId(), first2.getId())
                        - Instance.getDistance(last1.getId(), 0)
                        - Instance.getDistance(0, first2.getId())
        );


        // 清空 r2
        r2.getStartDepot().setNext(r2.getEndDepot());
        r2.getEndDepot().setPrev(r2.getStartDepot());
        r2.resetStats();
    }
    public void clarkeAndWright() {

        resetEmptySolution();

        int n = Instance.getNbCustomers();
        int k = routes.length;

        // 1) 每个客户一条 route：0-i-0
        for (int i = 1; i <= n; i++) {
            Node c = nodes[i];
            Route r = routes[i - 1];

            // 手动指定 c 属于 r
            c.setRouteNumber(r.getId());
            r.addNodeAfter(c, r.getStartDepot());
        }

        // 2) 计算 savings
        ArrayList<Saving> savings = new ArrayList<>();

        for (int i = 1; i <= n; i++) {
            for (int j = i + 1; j <= n; j++) {
                double s = Instance.getDistance(0, i)
                        + Instance.getDistance(0, j)
                        - Instance.getDistance(i, j);
                savings.add(new Saving(i, j, s));
            }
        }

        // 3) 按 gain 降序排序
        Collections.sort(savings);

        // 4) 依次尝试合并
        for (Saving s : savings) {

            Node ni = nodes[s.i];
            Node nj = nodes[s.j];

            int ri = ni.getRouteNumber();
            int rj = nj.getRouteNumber();

            if (ri == rj) continue;

            Route routeI = routes[ri];
            Route routeJ = routes[rj];

            // 容量约束
            if (routeI.getLoad() + routeJ.getLoad() > Instance.getCapacity())
                continue;

            boolean iFirst = (ni.getPrev() == routeI.getStartDepot());
            boolean iLast  = (ni.getNext() == routeI.getEndDepot());
            boolean jFirst = (nj.getPrev() == routeJ.getStartDepot());
            boolean jLast  = (nj.getNext() == routeJ.getEndDepot());

            if (iLast && jFirst) {
                mergeRoute(routeI, routeJ);
            }
            else if (jLast && iFirst) {
                mergeRoute(routeJ, routeI);
            }
            else if (iFirst && jFirst) {
                routeI.reverse();
                mergeRoute(routeI, routeJ);
            }
            else if (iLast && jLast) {
                routeJ.reverse();
                mergeRoute(routeI, routeJ);
            }
        }
    }

    public void localSearch() {

        boolean improved = true;
        int iter = 0;
 
        while (improved) {
            iter++;
            System.out.println("LocalSearch iteration " + iter);

            improved = firstImprovementExchange();
        }
    }


    private boolean firstImprovementExchange() {

        for (Route r1 : routes) {
            for (Node i = r1.getStartDepot().getNext();
                 i != r1.getEndDepot();
                 i = i.getNext()) {

                for (Route r2 : routes) {
                    for (Node j = r2.getStartDepot().getNext();
                         j != r2.getEndDepot();
                         j = j.getNext()) {

                        if (i == j) continue;

                        if (!feasibleExchange(i, j)) continue;

                        double delta = evaluateExchange(i, j);

                        if (delta < -1e-6) {
                            applyExchange(i, j);
                            return true;   // ⭐ First Improvement
                        }
                    }
                }
            }
        }
        return false;
    }

    private boolean feasibleExchange(Node i, Node j) {

        Route r1 = routes[i.getRouteNumber()];
        Route r2 = routes[j.getRouteNumber()];

        // 同一条路线，交换一定可行
        if (r1 == r2) return true;

        int di = Instance.getDemand(i.getId());
        int dj = Instance.getDemand(j.getId());

        // 容量约束
        return r1.getLoad() - di + dj <= Instance.getCapacity()
                && r2.getLoad() - dj + di <= Instance.getCapacity();
    }


    private void applyExchange(Node i, Node j) {

        Node ip = i.getPrev();
        Node in = i.getNext();
        Node jp = j.getPrev();
        Node jn = j.getNext();

        // 重新连链表
        ip.setNext(j);
        j.setPrev(ip);

        j.setNext(in);
        in.setPrev(j);

        jp.setNext(i);
        i.setPrev(jp);

        i.setNext(jn);
        jn.setPrev(i);

        // 交换 route 编号
        int ri = i.getRouteNumber();
        int rj = j.getRouteNumber();

        i.setRouteNumber(rj);
        j.setRouteNumber(ri);

        // 更新统计量（最稳妥）
        routes[ri].evaluate();
        routes[rj].evaluate();
    }

    private double evaluateExchange(Node i, Node j) {

        Node ip = i.getPrev();
        Node in = i.getNext();
        Node jp = j.getPrev();
        Node jn = j.getNext();

        double before =
                Instance.getDistance(ip.getId(), i.getId()) +
                        Instance.getDistance(i.getId(), in.getId()) +
                        Instance.getDistance(jp.getId(), j.getId()) +
                        Instance.getDistance(j.getId(), jn.getId());

        double after =
                Instance.getDistance(ip.getId(), j.getId()) +
                        Instance.getDistance(j.getId(), in.getId()) +
                        Instance.getDistance(jp.getId(), i.getId()) +
                        Instance.getDistance(i.getId(), jn.getId());

        return after - before;
    }




}
