package ml.univ.moviefinder.util;

// 5.1 : logique de mise en forme isolée, sans dépendance Android (testable sur la JVM)
public final class MovieFormatter {
    private MovieFormatter() { }

    // OMDb renvoie "N/A" pour une valeur absente : on affiche « Non renseigné »
    public static String valueOrDefault(String value) {
        if (value == null) return "Non renseigné";
        String v = value.trim();
        return (v.isEmpty() || v.equalsIgnoreCase("N/A")) ? "Non renseigné" : v;
    }

    public static boolean hasPoster(String url) {
        return url != null && url.startsWith("http");
    }
}
