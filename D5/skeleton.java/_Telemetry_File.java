public class _Telemetry_File {
	private String _fileId;
	private String _fileName;
	private Long _fileSize;
	private LocalDateTime _receivedAt;
	private LocalDateTime _expiresAt;
	public Contact _belongs_to_;

	public Boolean isWithinRetentionPeriod(LocalDateTime aCurrentTime) {
		throw new UnsupportedOperationException();
	}
}