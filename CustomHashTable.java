
public class CustomHashTable {
    private static final int SIZE = 500009;   
    private String[] table = new String[SIZE];

    private int hash(String word) {
        int key = 0;
        for (int i = 0; i < word.length(); i++) {
            key = (key * 31 + word.charAt(i)) % SIZE;
        }
        return key;
    }

    public void insert(String word) {
        int index = hash(word);
        while (table[index] != null) {
            if (table[index].equals(word)) return;   
            index = (index + 1) % SIZE;
        }
        table[index] = word;
    }

    public boolean contains(String word) {
        int index = hash(word);
        while (table[index] != null) {
            if (table[index].equals(word)) return true;
            index = (index + 1) % SIZE;
        }
        return false;
    }
}