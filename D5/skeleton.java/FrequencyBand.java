import java.util.Vector;

public class FrequencyBand {
	private String _bandId;
	private String _bandCode;
	private Double _minFreqMHz;
	private Double _maxFreqMHz;
	public Vector<GroundStation> _supports = new Vector<GroundStation>();
	public Vector<FrequencyLicense> _covers = new Vector<FrequencyLicense>();

	public Boolean covers(Double aFreq) {
		throw new UnsupportedOperationException();
	}
}