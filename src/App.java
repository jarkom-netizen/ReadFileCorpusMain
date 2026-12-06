import java.util.List;
import java.util.Scanner;

public class App {

    public static void main(String[] args) {
        String folder = args.length > 0 ? args[0] : "Koleksi";
        ReadDoc reader = new ReadDoc();
        InvertedIndex invertedIndex = reader.readDocuments(folder);

        if (invertedIndex == null) {
            System.out.println("Gagal membangun Inverted Index.");
            return;
        }

        System.out.println("===== SISTEM PEMEROLEHAN INFORMASI =====");
        System.out.println("Dokumen dimuat: " + invertedIndex.getDocumentCount()
                + ", term unik: " + invertedIndex.getTermCount());

        try (Scanner input = new Scanner(System.in)) {
            while (true) {
                System.out.println();
                System.out.println("MENU:");
                System.out.println("1. Cari dokumen (1 atau lebih keyword)");
                System.out.println("2. Stopword : " + (invertedIndex.isUseStopWord() ? "AKTIF" : "NONAKTIF"));
                System.out.println("3. Stemming : " + (invertedIndex.isUseStemming() ? "AKTIF" : "NONAKTIF"));
                System.out.println("4. Tampilkan isi Inverted Index");
                System.out.println("0. Keluar");
                System.out.print("Pilihan: ");
                String pilihan = input.nextLine().trim();

                switch (pilihan) {
                    case "1":
                        runSearch(input, invertedIndex);
                        break;
                    case "2":
                        invertedIndex.setUseStopWord(!invertedIndex.isUseStopWord());
                        System.out.println("Index dibangun ulang. Term unik: " + invertedIndex.getTermCount());
                        break;
                    case "3":
                        invertedIndex.setUseStemming(!invertedIndex.isUseStemming());
                        System.out.println("Index dibangun ulang. Term unik: " + invertedIndex.getTermCount());
                        break;
                    case "4":
                        invertedIndex.displayIndex();
                        break;
                    case "0":
                        System.out.println("Program selesai.");
                        return;
                    default:
                        System.out.println("Pilihan tidak dikenal.");
                }
            }
        }
    }

    private static void runSearch(Scanner input, InvertedIndex invertedIndex) {
        System.out.print("Masukkan keyword (pisahkan spasi): ");
        String query = input.nextLine().trim();
        if (query.isEmpty()) {
            System.out.println("Keyword tidak boleh kosong.");
            return;
        }

        boolean andMode = true;
        if (query.split("\\s+").length > 1) {
            System.out.print("Mode: 1) AND (semua keyword)  2) OR (salah satu) [1/2]: ");
            andMode = !input.nextLine().trim().equals("2");
        }

        InvertedIndex.SearchResponse response = invertedIndex.search(query, andMode);
        List<String> terms = response.getProcessedTerms();
        System.out.println("Keyword diproses : " + terms);

        if (terms.isEmpty()) {
            System.out.println("Semua kata termasuk stopword, tidak ada yang dicari.");
            return;
        }

        List<SearchResult> results = response.getResults();
        System.out.println("Mode             : " + (andMode ? "AND" : "OR"));
        if (results.isEmpty()) {
            System.out.println("Tidak ditemukan dokumen yang sesuai.");
            return;
        }

        System.out.println("Ditemukan " + results.size() + " dokumen (urut peringkat):");
        int rank = 1;
        for (SearchResult r : results) {
            System.out.printf("%2d. %-15s cocok: %d/%d, total TF: %d%n",
                    rank++, r.getDocumentName(), r.getMatchedTerms(), terms.size(), r.getTotalTf());
        }
    }
}
