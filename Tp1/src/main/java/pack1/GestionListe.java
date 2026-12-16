package pack1;

import java.util.ArrayList;

public class GestionListe {

    public void retirerDoublons(ArrayList<Integer> liste) {
        for (int i = 0; i < liste.size(); i++) {
            for (int j = i + 1; j < liste.size(); j++) {
                if (liste.get(i).equals(liste.get(j))) {
                    liste.remove(j);
                    j--;
                }
            }
        }
    }
}
