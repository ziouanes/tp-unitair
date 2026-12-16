package pack1;

public class Calcul {

    public static final String MAIGREUR = "Insuffisance pondérale (maigreur)";
    public static final String NORMAL = "Corpulence normale";
    public static final String SURPOIDS = "Surpoids";
    public static final String OBESITE_MODEREE = "Obésité modérée";
    public static final String OBESITE_SEVERE = "Obésité sévère";
    public static final String OBESITE_MORBIDE = "Obésité morbide ou massive";

    /** IMC = poids / (taille * taille) */
    public static double valeurIMC(Personne p) {
        if (p == null) {
            throw new IllegalArgumentException("La personne ne doit pas être null");
        }
        if (p.getTaille() <= 0 || p.getPoids() <= 0) {
            throw new IllegalArgumentException("Le poids et la taille doivent être positifs");
        }
        return p.getPoids() / (p.getTaille() * p.getTaille());
    }

    /** Calcule l'IMC et retourne son interprétation (d'après l'OMS). */
    public static String calculIMC(Personne p) {
        double imc = valeurIMC(p);

        if (imc < 18.5) {
            return MAIGREUR;
        } else if (imc < 25) {
            return NORMAL;
        } else if (imc < 30) {
            return SURPOIDS;
        } else if (imc < 35) {
            return OBESITE_MODEREE;
        } else if (imc < 40) {
            return OBESITE_SEVERE;
        } else {
            return OBESITE_MORBIDE;
        }
    }
}
