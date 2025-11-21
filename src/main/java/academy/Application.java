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
        LogOpener fo = new WebLogOpener();
        FileLog log = new FileLog();
        try (Stream<String> lines = fo.openLog("https://raw.githubusercontent.com/elastic/examples/master/Common%20Data%20Formats/nginx_logs/nginx_logs")) {
            log.parse(lines);
            for (String tmp : log.getProtocolName()){
                System.out.println(tmp);
            }
            for (Map.Entry<String, Double> entry : log.getDateStat().entrySet()){
                System.out.println(entry.getKey() + " : " + entry.getValue() + "%");
            }
        }
        catch(Exception e) {
            System.out.println(e);
            System.exit(1);
        }
    }
}
