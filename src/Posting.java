/**
 * Merepresentasikan satu entri posting list (dokumen + frekuensi kemunculan term).
 */
public class Posting {

    private final int docId;
    private final String documentName;
    private final int frequency;

    public Posting(int docId, String documentName, int frequency) {
        this.docId = docId;
        this.documentName = documentName;
        this.frequency = frequency;
    }

    public int getDocId() {
        return docId;
    }

    public String getDocumentName() {
        return documentName;
    }

    public int getFrequency() {
        return frequency;
    }
}
