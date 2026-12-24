import java.util.Vector;

public class Contact {
	private String _contactId;
	private LocalDateTime _startTime;
	private LocalDateTime _endTime;
	private ContactStatus _status;
	private String _passId;
	public Credit_Transaction _bills;
	public Contact_Request _results_in;
	public Pass _divided_into;
	public Vector<_Telemetry_File> _belongs_to_ = new Vector<_Telemetry_File>();
	public Vector<RemoteCommand> _executed_during = new Vector<RemoteCommand>();
	public Vector<PassPlan> _prepared_for = new Vector<PassPlan>();

	public Boolean isActive() {
		throw new UnsupportedOperationException();
	}
}