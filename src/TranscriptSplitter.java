import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Prepares the input files for the model: reads the two training debate
 * transcripts, removes stage directions like (APPLAUSE), and splits the
 * remaining lines into bush.txt and kerry.txt by speaker label.
 */
public class TranscriptSplitter {
    private static final Pattern SPEAKER_LABEL = Pattern.compile("^([A-Z]+):\\s*(.*)$");
    private static final Pattern STAGE_NOTE = Pattern.compile("\\((APPLAUSE|LAUGHTER|CROSSTALK|OFF-MIKE|INAUDIBLE)\\)", Pattern.CASE_INSENSITIVE);

    public static void main(String[] arguments) throws IOException {
        StringBuilder bushText = new StringBuilder();
        StringBuilder kerryText = new StringBuilder();

        for (String transcriptFile : List.of("debate1.txt", "debate2.txt")) {
            String currentSpeaker = "";
            for (String line : Files.readAllLines(Path.of(transcriptFile))) {
                String cleanedLine = STAGE_NOTE.matcher(line).replaceAll("").trim();
                if (cleanedLine.isEmpty()) continue;

                Matcher labelMatcher = SPEAKER_LABEL.matcher(cleanedLine);
                if (labelMatcher.matches()) {
                    currentSpeaker = labelMatcher.group(1);
                    cleanedLine = labelMatcher.group(2);
                    if (cleanedLine.isEmpty()) continue;
                }

                if (currentSpeaker.equals("BUSH")) bushText.append(cleanedLine).append(' ');
                else if (currentSpeaker.equals("KERRY")) kerryText.append(cleanedLine).append(' ');
            }
        }

        Files.writeString(Path.of("bush.txt"), bushText.toString().trim());
        Files.writeString(Path.of("kerry.txt"), kerryText.toString().trim());
        System.out.println("bush.txt: " + bushText.length() + " characters");
        System.out.println("kerry.txt: " + kerryText.length() + " characters");
    }
}