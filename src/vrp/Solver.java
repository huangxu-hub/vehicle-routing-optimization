package vrp;

import java.io.FileWriter;
import java.io.IOException;

public class Solver {

    // 参数
    public int METHOD = 0;     // 0 = 只构造
    public int CONSTRUCT = 0;  // 0 = PPV, 1 = CW
    public int RUN = 1;

    public int OUT = 0;
    public String PATHOUT = "results.csv";

    public String PATH = "E-n22-k4.vrp.txt";

    // =============================
    // 构造方法选择
    // =============================
    public void construct(VRPSolution sol) {
        if (CONSTRUCT == 0) {
            sol.constructPPV();
        }
        else if (CONSTRUCT == 1) {
            sol.clarkeAndWright();
        }
    }

    // =============================
    // 主求解流程
    // =============================
    public void solve() {

        Instance.readFile(PATH);

        double bestCost = Double.POSITIVE_INFINITY;
        double sumCost = 0;
        long sumTime = 0;

        for (int r = 0; r < RUN; r++) {

            long start = System.currentTimeMillis();

            VRPSolution sol = new VRPSolution();
            construct(sol);

            double cost = sol.evaluate();

            long end = System.currentTimeMillis();
            long time = end - start;

            sumCost += cost;
            sumTime += time;

            if (cost < bestCost) bestCost = cost;

            System.out.println("Run " + (r+1) + " | Cost = " + cost + " | Time = " + time + " ms");
        }

        double avgCost = sumCost / RUN;
        double avgTime = (double) sumTime / RUN;

        System.out.println("\n==== FINAL RESULT ====");
        System.out.println("Instance : " + PATH);
        System.out.println("RUN = " + RUN);
        System.out.println("CONSTRUCT = " + CONSTRUCT);
        System.out.println("METHOD = " + METHOD);
        System.out.println("Avg Cost = " + avgCost);
        System.out.println("Best Cost = " + bestCost);
        System.out.println("Avg Time = " + avgTime + " ms");

        if (OUT == 1) {
            exportCSV(avgCost, bestCost, avgTime);
        }
    }

    // =============================
    // CSV 导出
    // =============================
    public void exportCSV(double avgCost, double bestCost, double avgTime) {
        try {
            FileWriter fw = new FileWriter(PATHOUT, true);

            fw.write(PATH + ";" + METHOD + ";" + CONSTRUCT + ";" + RUN + ";"
                    + avgCost + ";" + bestCost + ";" + avgTime + "\n");

            fw.close();
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }

    // =============================
    // 读取命令行参数
    // =============================
    public void readParameters(String[] args){

    for (int i =0;i<args.length;i++){

    switch (args[i]){
        case "-m":
            METHOD = Integer.parseInt(args[++i]);
            break;

        case "-c":
            CONSTRUCT = Integer.parseInt(args[++i]);
            break;

        case "-p":
            PATH = args[++i];
            break;

        case "-r":
            RUN = Integer.parseInt(args[++i]);
            break;

        case "-o":
            OUT = Integer.parseInt(args[++i]);
            break;

        case "-f":
            PATHOUT = args[++i];
            break;
    }
    }
    }
}

