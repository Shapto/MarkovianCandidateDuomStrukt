public class Main {
    public static void main(String[] args) {
        int k = 2;
        String s = "aabcabaacaac";
        MarkovModel model = new MarkovModel(k, s);
        System.out.println(model);
        System.out.printf("%.4f\n", model.laplace("aac"));
        System.out.printf("%.4f\n", model.laplace("aaa"));
        System.out.printf("%.4f\n", model.laplace("aab"));
        model.printLogLikelihoodTable("aabca");
    }
}