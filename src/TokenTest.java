import java.util.ArrayList;
import java.util.List;

/**
 * Tokenizer single-pass tanpa regex replaceAll agar hemat alokasi objek (GC-friendly).
 */
public class TokenTest {

    public List<String> tokenizeToList(String sentence) {
        List<String> tokens = new ArrayList<>();
        if (sentence == null || sentence.isEmpty()) {
            return tokens;
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < sentence.length(); i++) {
            char c = sentence.charAt(i);
            if (Character.isLetterOrDigit(c)) {
                sb.append(Character.toLowerCase(c));
            } else if (sb.length() > 0) {
                tokens.add(sb.toString());
                sb.setLength(0);
            }
        }
        if (sb.length() > 0) {
            tokens.add(sb.toString());
        }
        return tokens;
    }

    public String[] tokenize(String sentence) {
        List<String> list = tokenizeToList(sentence);
        return list.toArray(new String[0]);
    }
}
