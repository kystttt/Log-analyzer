package academy;

import academy.IO.LogOpener;
import academy.IO.WebLogOpener;
import academy.core.LogParser;
import academy.core.LogsStatsCollector;
import academy.core.NginxLogParser;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import java.time.LocalDate;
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
        LogParser parser = new NginxLogParser();
        LogsStatsCollector stats = new LogsStatsCollector();
        try (Stream<String> lines = fo.openLog("https://raw.githubusercontent.com/elastic/examples/master/Common%20Data%20Formats/nginx_logs/nginx_logs")) {
            stats.acceptAll(lines, parser);
            for (String tmp : stats.getProtocolName()){
                System.out.println(tmp);
            }
            for (Map.Entry<LocalDate, Double> entry : stats.getDateStat().entrySet()){
                System.out.println(entry.getKey() + " : " + entry.getValue() + "%");
            }
        }
        catch(Exception e) {
            System.out.println(e);
            System.exit(1);
        }
    }
}
