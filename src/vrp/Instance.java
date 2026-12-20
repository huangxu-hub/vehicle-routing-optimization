package vrp;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class Instance {

    private static int nbCustomers;
    private static int capacity;

    private static int[] demands;
    private static double[] x;
    private static double[] y;

    private static double[][] distance;

    public static void readFile(String file) {
        try {
            BufferedReader br = new BufferedReader(new FileReader(file));

            String line;
            boolean coordSection = false;
            boolean demandSection = false;

            int dimension = 0;

            while ((line = br.readLine()) != null) {

                line = line.trim();

                if (line.startsWith("DIMENSION")) {
                    String[] split = line.split(":");
                    dimension = Integer.parseInt(split[1].trim());
                    nbCustomers = dimension - 1;

                    x = new double[dimension];
                    y = new double[dimension];
                    demands = new int[dimension];

                } else if (line.startsWith("CAPACITY")) {
                    String[] split = line.split(":");
                    capacity = Integer.parseInt(split[1].trim());

                } else if (line.equals("NODE_COORD_SECTION")) {
                    coordSection = true;
                    demandSection = false;

                } else if (line.equals("DEMAND_SECTION")) {
                    coordSection = false;
                    demandSection = true;

                } else if (line.equals("DEPOT_SECTION")) {
                    coordSection = false;
                    demandSection = false;

                } else if (coordSection) {
                    String[] sp = line.split("\\s+");
                    int id = Integer.parseInt(sp[0]);
                    x[id - 1] = Double.parseDouble(sp[1]);
                    y[id - 1] = Double.parseDouble(sp[2]);

                } else if (demandSection) {
                    String[] sp = line.split("\\s+");
                    int id = Integer.parseInt(sp[0]);
                    demands[id - 1] = Integer.parseInt(sp[1]);
                }
            }

            br.close();

            distance = new double[dimension][dimension];
            for (int i = 0; i < dimension; i++) {
                for (int j = 0; j < dimension; j++) {
                    double dx = x[i] - x[j];
                    double dy = y[i] - y[j];
                    distance[i][j] = Math.sqrt(dx * dx + dy * dy);
                }
            }

            System.out.println("Instance loaded successfully!");

        } catch (IOException e) {
            System.out.println("Error reading file: " + e);
        }
    }

    public static int getNbCustomers() { return nbCustomers; }
    public static int getCapacity() { return capacity; }
    public static int getDemand(int id) { return demands[id]; }
    public static double getDistance(int i, int j) { return distance[i][j]; }
}
