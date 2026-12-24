import java.util.Vector;

public class University {
	private String _universeityId;
	private int _annualAllownace;
	private List<String> _approvedIps;
	private String _publicKeyRef;
	private Boolean _commandingBlocked;
	public Vector<Satellite> _owns = new Vector<Satellite>();
	public Vector<Credit_Transaction> _charged_to = new Vector<Credit_Transaction>();
	public Vector<Operator> _employees = new Vector<Operator>();
	public Vector<RemoteCommand> _authorized_by = new Vector<RemoteCommand>();

	public Boolean isIPApproved(String aIp) {
		throw new UnsupportedOperationException();
	}
}