package pack1;

public class Counter {
    private int count;

    public Counter() {
        this.count = 0;
    }

    public void increment() {
        count++;
    }

    public void decrement() {
        count--;
    }

    // Méthodes supplémentaires (Exercice 4, partie 2)
    public void increment(int nbr) {
        count = count + nbr;
    }

    public void decrement(int nbr) {
        count = count - nbr;
    }

    public int getCount() {
        return count;
    }
}
