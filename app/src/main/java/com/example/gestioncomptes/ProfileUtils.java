package com.example.gestioncomptes;

import java.util.Locale;

/**
 * Pure formatting and validation helpers for user profile display and editing.
 */
public final class ProfileUtils {

    public static final int MIN_PASSWORD_LENGTH = 8;

    private ProfileUtils() { }

    public static String obtenirInitiales(String prenom, String nom) {
        StringBuilder initiales = new StringBuilder();
        ajouterInitiale(initiales, prenom);
        ajouterInitiale(initiales, nom);
        return initiales.length() > 0 ? initiales.toString() : "?";
    }

    public static String formaterNomComplet(String prenom, String nom) {
        String p = nettoyer(prenom);
        String n = nettoyer(nom);
        if (p.isEmpty()) return n;
        if (n.isEmpty()) return p;
        return p + " " + n;
    }

    public static boolean estMotDePasseValide(String motDePasse) {
        return motDePasse != null && motDePasse.length() >= MIN_PASSWORD_LENGTH;
    }

    public static boolean motsDePasseIdentiques(String motDePasse, String confirmation) {
        return motDePasse != null && motDePasse.equals(confirmation);
    }

    private static void ajouterInitiale(StringBuilder cible, String texte) {
        String propre = nettoyer(texte);
        if (!propre.isEmpty()) {
            cible.append(propre.substring(0, 1).toUpperCase(Locale.getDefault()));
        }
    }

    private static String nettoyer(String valeur) {
        return valeur == null ? "" : valeur.trim();
    }
}
