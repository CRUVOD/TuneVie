package cruvie.tunevie.record;

public record ScanResult(
    int added,
    int updated,
    int deleted,
    int unchanged,
    int total
) {}