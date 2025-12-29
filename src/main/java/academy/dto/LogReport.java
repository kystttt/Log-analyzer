package academy.dto;

import java.util.List;

/** Хранит статиску, которую будем записывать в отчет */
public record LogReport(
        List<String> files,
        long totalRequestsCount,
        ResponseSizeStats responseSizeInBytes,
        List<ResourceStat> resources,
        List<ResponseCodeStat> responseCodes,
        List<RequestsPerDateStat> requestsPerDate,
        List<String> uniqueProtocols) {}
