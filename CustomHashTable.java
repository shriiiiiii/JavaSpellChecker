// ===== Part by: SHRIKANTH (Hash Table) =====
// Syllabus: MCAL11 Module 2 - Modulo Division hashing + Linear Probe
public class CustomHashTable {
    private static final int SIZE = 500009;   // prime number, bigger than the ~370,000 words
    private String[] table = new String[SIZE];

    // Modulo Division hash: word -> number between 0 and SIZE-1
    private int hash(String word) {
        int key = 0;
        for (int i = 0; i < word.length(); i++) {
            key = (key * 31 + word.charAt(i)) % SIZE;
        }
        return key;
    }

    // Insert using Linear Probe (if slot is taken, try the next slot)
    public void insert(String word) {
        int index = hash(word);
        while (table[index] != null) {
            if (table[index].equals(word)) return;   // already present
            index = (index + 1) % SIZE;
        }
        table[index] = word;
    }

    // Search using Linear Probe (stop at the first empty slot)
    public boolean contains(String word) {
        int index = hash(word);
        while (table[index] != null) {
            if (table[index].equals(word)) return true;
            index = (index + 1) % SIZE;
        }
        return false;
    }
}