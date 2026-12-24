import java.util.Vector;

public class Satellite {
	private String _satelliteId;
	private String _noradId;
	private String _name;
	private Integer _missionPriority;
	private List<String> _supportedBands;
	public University _owns;
	public Vector<TLERecord> _belongs_to_ = new Vector<TLERecord>();
	public Vector<RemoteCommand> _targets = new Vector<RemoteCommand>();
	public Conflict _wins;
	public Conflict _loses;
	public Vector<FrequencyLicense> _held_by = new Vector<FrequencyLicense>();
	public Vector<Pass> _sees = new Vector<Pass>();
	public Vector<Contact_Request> _requested_for = new Vector<Contact_Request>();

	public String getNordadId() {
		throw new UnsupportedOperationException();
	}

	public String getStatus() {
		throw new UnsupportedOperationException();
	}
}