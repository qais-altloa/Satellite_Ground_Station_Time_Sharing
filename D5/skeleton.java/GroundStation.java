import java.util.Vector;

public class GroundStation {
	private String _stationId;
	private String _name;
	private Double _latitude;
	private Double _longitude;
	private StationStatus _status;
	private Boolean _lastKnownLinkUp;
	public Vector<Pass> _sees = new Vector<Pass>();
	public Vector<PassPlan> _sent_to_ = new Vector<PassPlan>();
	public Vector<FrequencyBand> _supports = new Vector<FrequencyBand>();

	public Coordinates getCoordinates() {
		throw new UnsupportedOperationException();
	}

	public Boolean supportBand(FrequencyBand aBand) {
		throw new UnsupportedOperationException();
	}
}