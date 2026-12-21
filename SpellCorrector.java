import java.util.ArrayList;

public class SpellCorrector {
    private String[] words;

    public SpellCorrector(String[] words) {
        this.words = words;
    }

    private int findStart(String prefix) {
        int low = 0;
        int high = words.length;

        while (low < high) {
            int mid = low + (high - low) / 2; 
            if (words[mid].compareTo(prefix) < 0) {
                low = mid + 1;
            } else {
                high = mid;
            }
        }
        return low;
    }

    private boolean isClose(String a, String b) {
        int lenA = a.length();
        int lenB = b.length();

        if (Math.abs(lenA - lenB) > 1) {
            return false;
        }

        if (lenA == lenB) {
            int diff = 0;
            int firstDiff = -1;
            int secondDiff = -1;

            for (int i = 0; i < lenA; i++) {
                if (a.charAt(i) != b.charAt(i)) {
                    diff++;
                    if (diff == 1) {
                        firstDiff = i;
                    } else if (diff == 2) {
                        secondDiff = i;
                    } else {
                        return false;
                    }
                }
            }

            if (diff == 1) {
                return true;
            }
            if (diff == 2) {
                return (secondDiff == firstDiff + 1)
                        && (a.charAt(firstDiff) == b.charAt(secondDiff))
                        && (a.charAt(secondDiff) == b.charAt(firstDiff));
            }
            return false;
        }

        String shorter = (lenA < lenB) ? a : b;
        String longer = (lenA < lenB) ? b : a;

        int i = 0;
        int j = 0;
        boolean skipped = false;

        while (i < shorter.length() && j < longer.length()) {
            if (shorter.charAt(i) == longer.charAt(j)) {
                i++;
                j++;
            } else {
                if (skipped) {
                    return false;
                }
                skipped = true;
                j++;
            }
        }
        return true;
    }

    public ArrayList<String> getSuggestions(String typed, int limit) {
        ArrayList<String> result = new ArrayList<>();
        if (typed == null || typed.isBlank() || words == null || words.length == 0) {
            return result;
        }
        typed = typed.toLowerCase().trim();
        if (!Character.isLetter(typed.charAt(0))) {
            return result;
        }

        char firstChar = typed.charAt(0);
        int start = findStart(String.valueOf(firstChar));

        for (int i = start; i < words.length; i++) {
            String word = words[i];
            if (word.charAt(0) != firstChar) {
                break;
            }
            if (isClose(typed, word)) {
                result.add(word);
                if (result.size() == limit) {
                    break;
                }
            }
        }
        return result;
    }
}