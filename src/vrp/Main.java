package vrp;

public class Main {

    public static void main(String[] args) {

        // ⭐ 1. 读取实例（必须在最前面）
        Instance.readFile("E-n22-k4.vrp.txt");

        // 2. 创建解
        VRPSolution sol = new VRPSolution();

        // 3. 初始解（TD3 / TD4）
        sol.clarkeAndWright();

        // 4. 局部搜索（TD5）
        sol.localSearch();

        // 5. 输出结果
        System.out.println(sol);
        System.out.println("Cost = " + sol.evaluate());
        System.out.println("Check = " + sol.check());
    }
}
