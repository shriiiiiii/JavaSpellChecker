// ===== Part by: SIDDHARTH (Dictionary Loading + Sorting) =====
// Syllabus: MCAL11 Module 1 - Shell Sort
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

public class DictionaryLoader {

    // Reads the file, stores every word in the hash table,
    // and returns all words as a sorted array (needed for Binary Search).
    public static String[] load(String fileName, CustomHashTable dictionary) {
        ArrayList<String> list = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = br.readLine()) != null) {
                String word = line.trim().toLowerCase();
                if (!word.isEmpty()) {
                    dictionary.insert(word);
                    list.add(word);
                }
            }
        } catch (IOException e) {
            System.out.println("Could not read " + fileName + ". Keep it in the same folder as the program.");
        }

        String[] words = list.toArray(new String[0]);
        shellSort(words);
        return words;
    }

    // Shell Sort: insertion sort on elements that are 'gap' apart, gap keeps shrinking to 1
    private static void shellSort(String[] a) {
        for (int gap = a.length / 2; gap > 0; gap /= 2) {
            for (int i = gap; i < a.length; i++) {
                String temp = a[i];
                int j = i;
                while (j >= gap && a[j - gap].compareTo(temp) > 0) {
                    a[j] = a[j - gap];
                    j -= gap;
                }
                a[j] = temp;
            }
        }
    }
}
