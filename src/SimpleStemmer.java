import java.util.Collections;
import java.util.Set;

/**
 * Stemmer Bahasa Indonesia berbasis aturan (disederhanakan dari Nazief-Adriani)
 * yang divalidasi terhadap kamus kata dari koleksi dokumen.
 */
public class SimpleStemmer {

    private static final int MIN_ROOT_LENGTH = 4;
    private static final String[] PARTICLES = {"", "lah", "kah", "pun"};
    private static final String[] PRONOUNS = {"", "nya", "ku", "mu"};
    private static final String[] DERIVATIONAL_SUFFIXES = {"", "kan", "an", "i"};
    private static final String[][] PREFIX_RULES = {
        {"meng", "", "k"}, {"meny", "s"}, {"men", "", "t"}, {"mem", "", "p"}, {"me", ""},
        {"peng", "", "k"}, {"peny", "s"}, {"pen", "", "t"}, {"pem", "", "p"}, {"per", ""}, {"pe", ""},
        {"ber", ""}, {"ter", ""}, {"di", ""}, {"se", ""}, {"ke", ""}
    };

    private Set<String> dictionary = Collections.emptySet();

    public void setDictionary(Set<String> dictionary) {
        this.dictionary = (dictionary == null) ? Collections.emptySet() : dictionary;
    }

    public String stem(String word) {
        if (word == null || word.length() <= MIN_ROOT_LENGTH || containsDigit(word)) {
            return word;
        }

        String best = null;
        for (String p : PARTICLES) {
            String s1 = stripSuffix(word, p);
            if (s1 == null) continue;
            for (String pr : PRONOUNS) {
                String s2 = stripSuffix(s1, pr);
                if (s2 == null) continue;
                for (String ds : DERIVATIONAL_SUFFIXES) {
                    String s3 = stripSuffix(s2, ds);
                    if (s3 == null) continue;
                    best = evaluatePrefixes(word, s3, best);
                }
            }
        }
        return best == null ? word : best;
    }

    private String stripSuffix(String w, String suffix) {
        if (suffix.isEmpty()) {
            return w;
        }
        if (w.endsWith(suffix) && w.length() - suffix.length() >= MIN_ROOT_LENGTH) {
            return w.substring(0, w.length() - suffix.length());
        }
        return null;
    }

    private String evaluatePrefixes(String original, String base, String currentBest) {
        String best = pickShorterValid(original, base, currentBest);
        for (String[] rule : PREFIX_RULES) {
            String prefix = rule[0];
            if (!base.startsWith(prefix)) continue;
            String remainder = base.substring(prefix.length());
            for (int i = 1; i < rule.length; i++) {
                String candidate = rule[i].isEmpty() ? remainder : rule[i] + remainder;
                best = pickShorterValid(original, candidate, best);
            }
        }
        return best;
    }

    private String pickShorterValid(String original, String candidate, String currentBest) {
        if (candidate.equals(original) || candidate.length() < MIN_ROOT_LENGTH || !dictionary.contains(candidate)) {
            return currentBest;
        }
        if (currentBest == null || candidate.length() < currentBest.length()) {
            return candidate;
        }
        return currentBest;
    }

    private static boolean containsDigit(String word) {
        for (int i = 0; i < word.length(); i++) {
            if (Character.isDigit(word.charAt(i))) {
                return true;
            }
        }
        return false;
    }
}
