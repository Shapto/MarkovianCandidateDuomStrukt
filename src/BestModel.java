import java.util.Arrays;
import java.util.Comparator;

public class BestModel {
    private static final int TOP_POSITION_COUNT = 10;

    /** arg 1: 2 bush.txt kerry.txt bush-quote.txt kerry-quote.txt. arg 2 from TestFileMaker **/
    public static void main(String[] arguments) {
        int order = Integer.parseInt(arguments[0]);
        MarkovModel firstModel = new MarkovModel(order, new In(arguments[1]).readAll());
        MarkovModel secondModel = new MarkovModel(order, new In(arguments[2]).readAll());

        for (int fileIndex = 3; fileIndex < arguments.length; fileIndex++) {
            String fileName = arguments[fileIndex];
            String sequence = new In(fileName).readAll();

            double[] firstLogProbabilities = firstModel.logProbabilities(sequence);
            double[] secondLogProbabilities = secondModel.logProbabilities(sequence);

            double firstAverage = average(firstLogProbabilities);
            double secondAverage = average(secondLogProbabilities);
            System.out.printf("%s  %.4f  %.4f   %+.4f%n", fileName, firstAverage, secondAverage, firstAverage - secondAverage);

            printBiggestDifferences(sequence, order, firstLogProbabilities, secondLogProbabilities);
            System.out.println();
        }
    }

    private static void printBiggestDifferences(String sequence, int order, double[] firstLogProbabilities, double[] secondLogProbabilities) {
        Integer[] positions = new Integer[sequence.length()];
        for (int position = 0; position < positions.length; position++) {
            positions[position] = position;
        }

        Arrays.sort(positions, Comparator.comparingDouble((Integer position) -> Math.abs(firstLogProbabilities[position] - secondLogProbabilities[position])).reversed());

        String wrappedSequence = MarkovModel.wrapAroundEnd(sequence, order);
        int printedCount = Math.min(TOP_POSITION_COUNT, positions.length);

        for (int rank = 0; rank < printedCount; rank++) {
            int position = positions[rank];
            String contextWithCharacter = wrappedSequence.substring(position, position + order + 1).replaceAll("\\s", " ");
            double difference = firstLogProbabilities[position] - secondLogProbabilities[position];
            System.out.printf("%-10s%.3f  %.3f  %+.3f%n", "\"" + contextWithCharacter + "\"", firstLogProbabilities[position], secondLogProbabilities[position], difference);
        }
    }

    /**
     * Returns the mean of the values, i.e. the average log probability per
     * character, which is what the two models' fits are compared by.
     **/
    private static double average(double[] logProbabilities) {
        double totalLogProbability = 0.0;
        for (double logProbability : logProbabilities) {
            totalLogProbability += logProbability;
        }
        return totalLogProbability / logProbabilities.length;
    }
}