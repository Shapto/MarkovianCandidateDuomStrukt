import java.util.Arrays;
import java.util.Comparator;

public class BestModel {
    private static final int TOP_POSITION_COUNT = 10;

    /** arg 1: 2 bush.txt kerry.txt bush-quote.txt kerry-quote.txt **/

    /** arg2: 2 bush.txt kerry.txt bush3-00.txt bush3-01.txt bush3-02.txt bush3-03.txt bush3-04.txt bush3-05.txt bush3-06.txt bush3-07.txt bush3-08.txt bush3-09.txt bush3-10.txt bush3-11.txt bush3-12.txt bush3-13.txt bush3-14.txt bush3-15.txt bush3-16.txt bush3-17.txt bush3-18.txt bush3-19.txt bush3-20.txt bush3-21.txt kerry3-00.txt kerry3-01.txt kerry3-02.txt kerry3-03.txt kerry3-04.txt kerry3-05.txt kerry3-06.txt kerry3-07.txt kerry3-08.txt kerry3-09.txt kerry3-10.txt kerry3-11.txt kerry3-12.txt kerry3-13.txt kerry3-14.txt kerry3-15.txt kerry3-16.txt kerry3-17.txt kerry3-18.txt kerry3-19.txt kerry3-20.txt kerry3-21.txt kerry3-22.txt kerry3-23.txt kerry3-24.txt kerry3-25.txt kerry3-26.txt kerry3-27.txt kerry3-28.txt kerry3-29.txt kerry3-30.txt kerry3-31.txt kerry3-32.txt kerry3-33.txt kerry3-34.txt kerry3-35.txt **/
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