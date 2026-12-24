import java.util.Vector;

public class Conflict {
	private String _conflictId;
	private LocalDateTime _detectedAt;
	private Resolution _resolution;
	private Satellite _winningSatellite;
	public Vector<Satellite> _wins = new Vector<Satellite>();
	public Vector<Satellite> _loses = new Vector<Satellite>();
	public Vector<Contact_Request> _involves = new Vector<Contact_Request>();

	public void resolve() {
		throw new UnsupportedOperationException();
	}

	public Satellite getWinner() {
		throw new UnsupportedOperationException();
	}
}