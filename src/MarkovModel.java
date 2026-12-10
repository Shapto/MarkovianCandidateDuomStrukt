import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.TreeMap;

public class MarkovModel {
    public String text; //s
    public int order; //k
    public double alphabetSize;
    private final TreeMap<String, Integer> substringCounts = new TreeMap<>(Comparator.comparingInt(String::length).thenComparing(Comparator.naturalOrder()));

    public MarkovModel(int k, String s){
        this.text = s;
        this.order = k;
        countSubstrings();
        this.alphabetSize = calculateAlphabetSize();
    }

    public int calculateAlphabetSize(){
        HashSet<Character> seenCharacters = new HashSet<>();
        for (int index = 0; index < text.length(); index++) {
            seenCharacters.add(text.charAt(index));
        }
        return seenCharacters.size();
    }

    private void countSubstrings() {
        String wrappedText = text + text.substring(0, order);
        for (int length = order; length <= order + 1; length++) {
            for (int start = 0; start < text.length(); start++) {
                String substring = wrappedText.substring(start, start + length);
                substringCounts.merge(substring, 1, Integer::sum);
            }
        }
    }

    public int getCount(String substring) {
        return substringCounts.getOrDefault(substring, 0);
    }

    public double laplace(String substring) {
        String kgram = substring.substring(0, order);
        int kgramCount = getCount(kgram);
        int followedCount = getCount(substring);
        return (double) (followedCount + 1) / (kgramCount + alphabetSize);
    }

    @Override
    public String toString(){
        StringBuilder builder = new StringBuilder();
        builder.append("S = " + calculateAlphabetSize() + "\n");
        for (String substring : substringCounts.keySet()){
            builder.append(String.format("%-8s%d%n", "\"" + substring + "\"", substringCounts.get(substring)));
        }
        return builder.toString();
    }
}
