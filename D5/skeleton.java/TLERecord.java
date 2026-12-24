public class TLERecord {
	private String _recordId;
	private String _line1;
	private String _line2;
	private LocalDateTime _epoch;
	private LocalDateTime _fetchedAt;
	public Satellite _belongs_to_;

	public Boolean isValid() {
		throw new UnsupportedOperationException();
	}
}