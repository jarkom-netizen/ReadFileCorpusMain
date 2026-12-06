import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Comparator;

/**
 * Membaca seluruh file .txt dari folder koleksi (urut alami) dan membangun InvertedIndex.
 */
public class ReadDoc {

    private static final Comparator<File> NATURAL_FILE_COMPARATOR = (a, b) -> {
        int numA = extractNumber(a.getName());
        int numB = extractNumber(b.getName());
        if (numA >= 0 && numB >= 0 && numA != numB) {
            return Integer.compare(numA, numB);
        }
        return a.getName().compareToIgnoreCase(b.getName());
    };

    public InvertedIndex readDocuments(String path) {
        File folder = new File(path);
        if (!folder.exists() || !folder.isDirectory()) {
            System.out.println("Folder tidak ditemukan atau bukan direktori: " + folder.getAbsolutePath());
            return null;
        }

        File[] files = folder.listFiles((dir, name) -> name.toLowerCase().endsWith(".txt"));
        if (files == null || files.length == 0) {
            System.out.println("Tidak ada file .txt di folder: " + folder.getAbsolutePath());
            return null;
        }

        Arrays.sort(files, NATURAL_FILE_COMPARATOR);

        InvertedIndex index = new InvertedIndex();
        for (File file : files) {
            try {
                String content = Files.readString(file.toPath(), StandardCharsets.UTF_8);
                index.addRawDocument(file.getName(), content);
            } catch (IOException e) {
                System.err.println("Gagal membaca file " + file.getName() + ": " + e.getMessage());
            }
        }

        index.buildIndex();
        return index;
    }

    private static int extractNumber(String name) {
        int num = 0;
        boolean found = false;
        for (int i = 0; i < name.length(); i++) {
            char c = name.charAt(i);
            if (c >= '0' && c <= '9') {
                num = num * 10 + (c - '0');
                found = true;
            }
        }
        return found ? num : -1;
    }
}
