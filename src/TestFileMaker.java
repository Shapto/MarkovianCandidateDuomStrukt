import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Splits the test debate (debate3.txt) into one file per speaking turn:
 * bush3-00.txt, bush3-01.txt, ... and kerry3-00.txt, kerry3-01.txt, ...
 * Deletes old test files first, then prints the program arguments for BestModel.
 */
public class TestFileMaker {
    private static final Pattern SPEAKER_LABEL = Pattern.compile("\\b([A-Z]{2,}):");
    private static final Pattern STAGE_NOTE = Pattern.compile("\\((APPLAUSE|LAUGHTER|CROSSTALK|OFF-MIKE|INAUDIBLE)\\)", Pattern.CASE_INSENSITIVE);

    public static void main(String[] arguments) throws IOException {
        deleteOldTestFiles();

        String transcript = STAGE_NOTE.matcher(new In("debate3.txt").readAll()).replaceAll("");
        Matcher labelMatcher = SPEAKER_LABEL.matcher(transcript);

        List<String> createdFileNames = new ArrayList<>();
        int bushTurnCount = 0;
        int kerryTurnCount = 0;
        String currentSpeaker = "";
        int turnStart = 0;

        // Each iteration takes the text between two speaker labels (or between the last label and the end of the transcript) as one turn.
        while (true) {
            boolean foundLabel = labelMatcher.find();
            int turnEnd = foundLabel ? labelMatcher.start() : transcript.length();
            String turnText = transcript.substring(turnStart, turnEnd).replaceAll("\\s+", " ").trim();

            if (!turnText.isEmpty()) {
                String turnFileName = null;
                if (currentSpeaker.equals("BUSH")) {
                    turnFileName = "bush3-%02d.txt".formatted(bushTurnCount++);
                } else if (currentSpeaker.equals("KERRY")) {
                    turnFileName = "kerry3-%02d.txt".formatted(kerryTurnCount++);
                }
                if (turnFileName != null) {
                    Files.writeString(Path.of(turnFileName), turnText);
                    createdFileNames.add(turnFileName);
                }
            }

            if (!foundLabel) {
                break;
            }
            currentSpeaker = labelMatcher.group(1);
            turnStart = labelMatcher.end();
        }

        System.out.println("Created " + bushTurnCount + " Bush and " + kerryTurnCount + " Kerry test files. Program arguments for BestModel:");
        System.out.println("2 bush.txt kerry.txt " + String.join(" ", createdFileNames));
    }

    private static void deleteOldTestFiles() throws IOException {
        // The glob {a,b} matches either pattern, so one pass clears all old Bush and Kerry test files.
        try (DirectoryStream<Path> oldTestFiles = Files.newDirectoryStream(Path.of("."), "{bush3-*,kerry3-*}.txt")) {
            for (Path oldTestFile : oldTestFiles) {
                Files.delete(oldTestFile);
            }
        }
    }
}