public class RemoteCommand {
	private String _commandId;
	private String _targetSatId;
	private String _payload;
	private String _signature;
	private LocalDateTime _loggedAt;
	private Boolean _confirmed;
	public University _authorized_by;
	public Satellite _targets;
	public Contact _executed_during;

	public Boolean isValid() {
		throw new UnsupportedOperationException();
	}
}