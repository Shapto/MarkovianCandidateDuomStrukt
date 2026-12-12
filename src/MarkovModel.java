import java.util.Comparator;
import java.util.HashSet;
import java.util.TreeMap;

public class MarkovModel {
    public String text; //s
    public int order; //k
    public int alphabetSize;

    /**
     * Every sequence of length k (the contexts, N(p)) and every sequence of
     * length k+1 (the continuations N(p·c)) that occurs in the circular text,
     * with its count. A TreeMap ordered by length, then alphabetically, so the
     * printed model lists all contexts first and all continuations second,
     * as in the assignment's example output.
     */
    private final TreeMap<String, Integer> substringCounts = new TreeMap<>(Comparator.comparingInt(String::length).thenComparing(Comparator.naturalOrder()));

    /**
     * Builds the model from text s: counts every k-gram and (k+1)-gram
     * (circularly) and records the alphabet size S.
     *
     * @param  k the order of the model
     * @param  s the text sample
     */
    public MarkovModel(int k, String s){
        this.text = s;
        this.order = k;
        countSubstrings();
        this.alphabetSize = calculateAlphabetSize();
    }

    /**
     * Returns the size S of the alphabet: the number of distinct characters
     * appearing in the text. S is the smoothing term in the Laplace estimate
     * (N(p·c) + 1) / (N(p) + S).
     *
     * @return the alphabet size
     */
    public int calculateAlphabetSize(){
        HashSet<Character> seenCharacters = new HashSet<>();
        for (int index = 0; index < text.length(); index++) {
            seenCharacters.add(text.charAt(index));
        }
        return seenCharacters.size();
    }

    /**
     * Counts N(·) for the whole text: every length-k context p and every
     * length-(k+1) continuation p·c, including those that wrap around the
     * end of the circular string (e.g. N(caa) with text "aabcabaacaac").
     */
    private void countSubstrings() {
        // Wrapping the first `order` characters onto the end handles the
        // circular counting of sequences that span the end of the string.
        String wrappedText = text + text.substring(0, order);
        for (int length = order; length <= order + 1; length++) {
            for (int start = 0; start < text.length(); start++) {
                String substring = wrappedText.substring(start, start + length);
                substringCounts.merge(substring, 1, Integer::sum);
            }
        }
    }


    /**
     * Returns N(x): how many times sequence x occurs in the circular text,
     * or 0 if it does not occur. x is either a length-k context p or a
     * length-(k+1) continuation p·c.
     *
     * @param  substring the sequence whose count is returned
     * @return N(substring), possibly 0
     */
    public int getCount(String substring) {
        return substringCounts.getOrDefault(substring, 0);
    }

    /**
     * Returns the Laplace-smoothed estimate of P(c given p) for one symbol:
     * (N(p·c) + 1) / (N(p) + S), where the argument is the whole
     * (k+1)-sequence p·c and p is its first k characters. The +1 keeps the
     * estimate defined even when N(p·c) is zero.
     *
     * @param  substring a (k+1)-character sequence whose last symbol
     *                   follows its first k characters as a context
     * @return the smoothed probability estimate
     */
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

    /**
     * Returns the model's description: S on the first line, then every
     * context and continuation with its count, ordered by length then
     * alphabetically, as required by the assignment's sample output.
     *
     * @return the string representation of the model
     */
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
