import java.util.Comparator;
import java.util.HashSet;
import java.util.TreeMap;

public class MarkovModel {
    public String text; //s
    public int order; //k
    public int alphabetSize;

    /** A k-th order Markov model built from text `s`, counting every
     k-length context and (k+1)-length context·character pair so that
     N(p) and N(p·c) can be looked up to estimate P(c follows p). */
    private final TreeMap<String, Integer> substringCounts = new TreeMap<>(Comparator.comparingInt(String::length).thenComparing(Comparator.naturalOrder()));

    public MarkovModel(int k, String s){
        this.text = s;
        this.order = k;
        countSubstrings();
        this.alphabetSize = calculateAlphabetSize();
    }

    /// <summary>
    /// The alphabet size S: the number of distinct characters in the text.
    /// S is the smoothing denominator in the Laplace estimate (N(p·c) + 1) / (N(p) + S).
    /// </summary>
    public int calculateAlphabetSize(){
        HashSet<Character> seenCharacters = new HashSet<>();
        for (int index = 0; index < text.length(); index++) {
            seenCharacters.add(text.charAt(index));
        }
        return seenCharacters.size();
    }

    /// <summary>
    /// Scans the text once per length, counting N(·) for every k-length context
    /// p and every (k+1)-length sequence p·c. The string is treated as circular,
    /// so it is wrapped with its first k characters and contexts that span the
    /// end of the text are counted correctly.
    /// </summary>
    private void countSubstrings() {
        String wrappedText = text + text.substring(0, order);
        for (int length = order; length <= order + 1; length++) {
            for (int start = 0; start < text.length(); start++) {
                String substring = wrappedText.substring(start, start + length);
                substringCounts.merge(substring, 1, Integer::sum);
            }
        }
    }


    /// <summary>
    /// Returns N(·) of a substring: how many times it occurs in the (circular)
    /// text, which is the count N(p) for a k-length context or N(p·c) for a
    /// (k+1)-length sequence. Unknown substrings have count 0.
    /// </summary>
    public int getCount(String substring) {
        return substringCounts.getOrDefault(substring, 0);
    }

    /// <summary>
    /// The Laplace-smoothed estimate of P(c follows its k-length context p),
    /// where the caller passes the (k+1)-length sequence p·c as the argument:
    /// (N(p·c) + 1) / (N(p) + S). The +1 keeps zero counts from being a problem.
    /// </summary>
    public double laplace(String substring) {
        String kgram = substring.substring(0, order);
        int kgramCount = getCount(kgram);
        int followedCount = getCount(substring);
        return (double) (followedCount + 1) / (kgramCount + alphabetSize);
    }

    /**
     * Log probability of each character in the sequence given its k-character context,
     * treating the sequence as circular.
     */
    public double[] logProbabilities(String sequence) {
        String wrappedSequence = sequence + sequence.substring(0, order);
        double[] logProbabilities = new double[sequence.length()];
        for (int position = 0; position < sequence.length(); position++) {
            String contextWithNextCharacter = wrappedSequence.substring(position, position + order + 1);
            logProbabilities[position] = Math.log(laplace(contextWithNextCharacter));
        }
        return logProbabilities;
    }

    public double logLikelihood(String sequence) {
        double totalLogLikelihood = 0.0;
        for (double logProbability : logProbabilities(sequence)) {
            totalLogLikelihood += logProbability;
        }
        return totalLogLikelihood;
    }

    public double averageLogLikelihood(String sequence) {
        return logLikelihood(sequence) / sequence.length();
    }

    public void printLogLikelihoodTable(String sequence) {
        String wrappedSequence = sequence + sequence.substring(0, order);
        double totalLogLikelihood = 0.0;
        System.out.println("context   c             log probability");
        System.out.println("-----------------------------------------------");
        for (int position = 0; position < sequence.length(); position++) {
            String context = wrappedSequence.substring(position, position + order);
            char nextCharacter = wrappedSequence.charAt(position + order);
            int followedCount = getCount(context + nextCharacter);
            int contextCount = getCount(context);
            double logProbability = Math.log((double) (followedCount + 1) / (contextCount + alphabetSize));
            totalLogLikelihood += logProbability;

            System.out.printf("%-9s%-7sln((%d + 1) / (%d + %d)) = %.4f%n", "\"" + context + "\"", "'" + nextCharacter + "'", followedCount, contextCount, alphabetSize, logProbability);
        }
        System.out.println();
        System.out.printf("     TOTAL   log likelihood    = %.4f%n", totalLogLikelihood);
        System.out.printf("     AVERAGE log likelihood    = %.4f%n", totalLogLikelihood / sequence.length());
    }

    /// <summary>
    /// Prints S and every counted substring with its N(·), first the k-length
    /// contexts, then the (k+1)-length pairs, as in the assignment's example
    /// output for s = "aabcabaacaac".
    /// </summary>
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
