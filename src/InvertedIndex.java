import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * Inverted Index dengan Boolean Retrieval (AND/OR), Binary Search, Ranking, Stopword & Stemming.
 */
public class InvertedIndex {

    /** Pembungkus hasil pencarian beserta daftar term query yang telah diproses. */
    public static class SearchResponse {
        private final List<String> processedTerms;
        private final List<SearchResult> results;

        public SearchResponse(List<String> processedTerms, List<SearchResult> results) {
            this.processedTerms = Collections.unmodifiableList(processedTerms);
            this.results = Collections.unmodifiableList(results);
        }

        public List<String> getProcessedTerms() {
            return processedTerms;
        }

        public List<SearchResult> getResults() {
            return results;
        }
    }

    private final HashMap<String, ArrayList<Posting>> index = new HashMap<>();
    private final ArrayList<String> docNames = new ArrayList<>();
    private final ArrayList<String> docContents = new ArrayList<>();

    private final TokenTest tokenizer = new TokenTest();
    private final StopWordFilter stopWordFilter = new StopWordFilter();
    private final SimpleStemmer stemmer = new SimpleStemmer();

    private boolean useStopWord = true;
    private boolean useStemming = true;

    public boolean isUseStopWord() {
        return useStopWord;
    }

    public boolean isUseStemming() {
        return useStemming;
    }

    public void setUseStopWord(boolean useStopWord) {
        this.useStopWord = useStopWord;
        buildIndex();
    }

    public void setUseStemming(boolean useStemming) {
        this.useStemming = useStemming;
        buildIndex();
    }

    public int getDocumentCount() {
        return docNames.size();
    }

    public int getTermCount() {
        return index.size();
    }

    public void addRawDocument(String documentName, String content) {
        docNames.add(documentName);
        docContents.add(content);
    }

    /** Membangun atau membangun ulang Inverted Index dari dokumen mentah (single-pass tokenization). */
    public void buildIndex() {
        index.clear();
        if (docContents.isEmpty()) {
            return;
        }

        List<List<String>> allRawTokens = new ArrayList<>(docContents.size());
        Set<String> dictionary = new HashSet<>();

        for (String content : docContents) {
            List<String> tokens = tokenizer.tokenizeToList(content);
            allRawTokens.add(tokens);
            dictionary.addAll(tokens);
        }
        stemmer.setDictionary(dictionary);

        for (int docId = 0; docId < allRawTokens.size(); docId++) {
            String docName = docNames.get(docId);
            List<String> processed = preprocessTokens(allRawTokens.get(docId));
            HashMap<String, Integer> tfMap = new HashMap<>();
            for (String term : processed) {
                tfMap.put(term, tfMap.getOrDefault(term, 0) + 1);
            }
            for (HashMap.Entry<String, Integer> entry : tfMap.entrySet()) {
                index.computeIfAbsent(entry.getKey(), k -> new ArrayList<>())
                     .add(new Posting(docId, docName, entry.getValue()));
            }
        }
    }

    private List<String> preprocessTokens(List<String> rawTokens) {
        List<String> out = new ArrayList<>(rawTokens.size());
        for (String tok : rawTokens) {
            if (useStopWord && stopWordFilter.isStopWord(tok)) {
                continue;
            }
            if (useStemming) {
                tok = stemmer.stem(tok);
            }
            if (!tok.isEmpty()) {
                out.add(tok);
            }
        }
        return out;
    }

    /** Pencarian Boolean (AND / OR) + ranking berdasarkan kecocokan term dan total TF. */
    public SearchResponse search(String query, boolean andMode) {
        List<String> rawQueryTokens = tokenizer.tokenizeToList(query);
        Set<String> uniqueTerms = new LinkedHashSet<>(preprocessTokens(rawQueryTokens));
        List<String> terms = new ArrayList<>(uniqueTerms);

        if (terms.isEmpty()) {
            return new SearchResponse(terms, Collections.emptyList());
        }

        List<Integer> candidateIds = andMode ? searchAnd(terms) : searchOr(terms);
        List<SearchResult> results = new ArrayList<>(candidateIds.size());

        for (int docId : candidateIds) {
            int matched = 0;
            int totalTf = 0;
            for (String term : terms) {
                Posting p = findPosting(getPostingList(term), docId);
                if (p != null) {
                    matched++;
                    totalTf += p.getFrequency();
                }
            }
            results.add(new SearchResult(docId, docNames.get(docId), matched, totalTf));
        }

        results.sort(SearchResult.RANK_COMPARATOR);
        return new SearchResponse(terms, results);
    }

    private List<Integer> searchAnd(List<String> terms) {
        List<String> ordered = new ArrayList<>(terms);
        ordered.sort(Comparator.comparingInt(t -> getPostingList(t).size()));

        List<Integer> candidates = extractDocIds(getPostingList(ordered.get(0)));
        for (int i = 1; i < ordered.size() && !candidates.isEmpty(); i++) {
            candidates = intersect(candidates, getPostingList(ordered.get(i)));
        }
        return candidates;
    }

    private List<Integer> searchOr(List<String> terms) {
        List<Integer> candidates = extractDocIds(getPostingList(terms.get(0)));
        for (int i = 1; i < terms.size(); i++) {
            candidates = union(candidates, getPostingList(terms.get(i)));
        }
        return candidates;
    }

    private List<Posting> getPostingList(String term) {
        ArrayList<Posting> list = index.get(term);
        return list == null ? Collections.emptyList() : list;
    }

    private static List<Integer> extractDocIds(List<Posting> postings) {
        List<Integer> ids = new ArrayList<>(postings.size());
        for (Posting p : postings) {
            ids.add(p.getDocId());
        }
        return ids;
    }

    /** Two-pointer intersection O(m + n) pada posting list terurut docId. */
    private static List<Integer> intersect(List<Integer> a, List<Posting> b) {
        List<Integer> res = new ArrayList<>();
        int i = 0, j = 0;
        while (i < a.size() && j < b.size()) {
            int x = a.get(i);
            int y = b.get(j).getDocId();
            if (x == y) {
                res.add(x);
                i++;
                j++;
            } else if (x < y) {
                i++;
            } else {
                j++;
            }
        }
        return res;
    }

    /** Two-pointer union O(m + n) tanpa duplikat. */
    private static List<Integer> union(List<Integer> a, List<Posting> b) {
        List<Integer> res = new ArrayList<>(a.size() + b.size());
        int i = 0, j = 0;
        while (i < a.size() && j < b.size()) {
            int x = a.get(i);
            int y = b.get(j).getDocId();
            if (x == y) {
                res.add(x);
                i++;
                j++;
            } else if (x < y) {
                res.add(x);
                i++;
            } else {
                res.add(y);
                j++;
            }
        }
        while (i < a.size()) res.add(a.get(i++));
        while (j < b.size()) res.add(b.get(j++).getDocId());
        return res;
    }

    /** Binary search O(log n) pada posting list terurut docId. */
    private static Posting findPosting(List<Posting> postings, int targetDocId) {
        int low = 0, high = postings.size() - 1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            Posting p = postings.get(mid);
            int id = p.getDocId();
            if (id == targetDocId) return p;
            if (id < targetDocId) low = mid + 1;
            else high = mid - 1;
        }
        return null;
    }

    public void displayIndex() {
        System.out.println("\n===== INVERTED INDEX =====");
        for (String term : new TreeSet<>(index.keySet())) {
            StringBuilder sb = new StringBuilder();
            sb.append(String.format("%-20s -> ", term));
            for (Posting posting : index.get(term)) {
                sb.append("(").append(posting.getDocumentName())
                  .append(", TF=").append(posting.getFrequency()).append(") ");
            }
            System.out.println(sb.toString().trim());
        }
        System.out.println("Total term unik: " + index.size() + ", total dokumen: " + docNames.size());
    }
}
