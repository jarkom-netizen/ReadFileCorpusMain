import java.util.Comparator;

/**
 * Model hasil pencarian terenkapsulasi untuk satu dokumen.
 */
public class SearchResult {

    /** Urutan peringkat: matchedTerms desc -> totalTf desc -> docId asc. */
    public static final Comparator<SearchResult> RANK_COMPARATOR = (a, b) -> {
        if (a.matchedTerms != b.matchedTerms) {
            return Integer.compare(b.matchedTerms, a.matchedTerms);
        }
        if (a.totalTf != b.totalTf) {
            return Integer.compare(b.totalTf, a.totalTf);
        }
        return Integer.compare(a.docId, b.docId);
    };

    private final int docId;
    private final String documentName;
    private final int matchedTerms;
    private final int totalTf;

    public SearchResult(int docId, String documentName, int matchedTerms, int totalTf) {
        this.docId = docId;
        this.documentName = documentName;
        this.matchedTerms = matchedTerms;
        this.totalTf = totalTf;
    }

    public int getDocId() {
        return docId;
    }

    public String getDocumentName() {
        return documentName;
    }

    public int getMatchedTerms() {
        return matchedTerms;
    }

    public int getTotalTf() {
        return totalTf;
    }
}
