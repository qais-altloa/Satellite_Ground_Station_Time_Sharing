import java.util.Vector;

public class Contact_Request {
	private String _requestId;
	private Integer _minPassPerDay;
	private Integer _minContactDuration;
	private Integer _mandatoryPasses;
	private RequestOutcome _outcome;
	private String _rejectionReason;
	public Operator _submits;
	public Satellite _requested_for;
	public Vector<Pass> _includes = new Vector<Pass>();
	public Conflict _involves;
	public Vector<Contact> _results_in = new Vector<Contact>();

	public OutcomeDetails explain() {
		throw new UnsupportedOperationException();
	}
}