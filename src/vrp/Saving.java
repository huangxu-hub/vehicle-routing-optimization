package vrp;

public class Saving implements Comparable<Saving> {

    public int i;
    public int j;
    public double gain;

    public Saving(int i, int j, double gain) {
        this.i = i;
        this.j = j;
        this.gain = gain;
    }

    @Override
    public int compareTo(Saving other) {
        return -Double.compare(this.gain, other.gain);// 降序排序
    }
}
