import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Penyedia daftar stopword Bahasa Indonesia dan Bahasa Inggris (lookup O(1)).
 */
public class StopWordFilter {

    private static final Set<String> STOP_WORDS;

    static {
        Set<String> words = new HashSet<>();
        String[] id = {
            "yang", "dan", "di", "ke", "dari", "ini", "itu", "untuk", "pada", "dengan", "adalah",
            "dalam", "juga", "atau", "ada", "oleh", "akan", "sebagai", "dapat", "para", "tidak", "saya",
            "kami", "kita", "anda", "mereka", "dia", "ia", "sudah", "telah", "bisa", "karena", "agar",
            "serta", "bahwa", "sebuah", "suatu", "lebih", "sangat", "saat", "jika", "namun", "tetapi",
            "hanya", "setiap", "antara", "setelah", "sebelum", "tersebut", "yaitu", "yakni", "pun"
        };
        String[] en = {
            "the", "a", "an", "and", "or", "of", "to", "in", "on", "at", "for", "with", "by", "from",
            "is", "are", "was", "were", "be", "been", "it", "its", "this", "that", "these", "those", "as",
            "not", "but", "if", "so", "than", "then", "there", "their", "they", "we", "you", "he", "she",
            "which", "who", "has", "have", "had", "can", "will", "would", "may", "also"
        };
        Collections.addAll(words, id);
        Collections.addAll(words, en);
        STOP_WORDS = Collections.unmodifiableSet(words);
    }

    public boolean isStopWord(String token) {
        return STOP_WORDS.contains(token);
    }
}
