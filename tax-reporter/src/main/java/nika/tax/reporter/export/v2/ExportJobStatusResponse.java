package nika.tax.reporter.export.v2;

public record ExportJobStatusResponse(
        String jobId,
        String status,
        long totalMatching,
        boolean truncated,
        String errorMessage) {
}
