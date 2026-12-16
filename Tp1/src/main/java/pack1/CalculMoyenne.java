package pack1;

import java.util.List;

public class CalculMoyenne {

    public static double calculeMoyenne(List<Integer> liste) {
        if (liste == null || liste.size() == 0) {
            return 0;
        }

        int somme = 0;
        for (int nombre : liste) {
            somme += nombre;
        }
        return (double) somme / liste.size();
    }
}
