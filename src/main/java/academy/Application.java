package academy;

import academy.IO.FileLogOpener;
import academy.IO.LogOpener;
import academy.IO.WebLogOpener;
import academy.core.FileLog;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import java.util.Map;
import java.util.stream.Stream;

@Command(name = "Application Example", version = "Example 1.0", mixinStandardHelpOptions = true)
public class Application implements Runnable {

    public static void main(String[] args) {
        int exitCode = new CommandLine(new Application()).execute(args);
        System.exit(exitCode);
    }

    @Override
    public void run() {
        FileLogOpener fo = new FileLogOpener();
        FileLog log = new FileLog();
        try (Stream<String> lines = fo.openLog("C:\\Users\\Admin\\IdeaProjects\\hw3-log-analyzer\\scripts\\data\\input\\logs\\part1.txt")) {
            log.parse(lines);
            for (Map.Entry<String, Integer> entry: log.getTopResource().entrySet()){
                String key = entry.getKey();
                Integer value = entry.getValue();
                System.out.println("Key: " + key + " Value: " + value);
            }
        }
        catch(Exception e) {
            System.exit(1);
        }
    }
}
