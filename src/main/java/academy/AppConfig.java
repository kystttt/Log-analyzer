package academy;

import academy.utils.DateRange;
import academy.utils.ReportFormat;
import java.nio.file.Path;
import java.util.List;

public record AppConfig(List<String> paths, ReportFormat format, Path outputPath, DateRange range) {}
