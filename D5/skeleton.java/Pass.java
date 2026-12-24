import java.util.Vector;

public class Pass {
	private String _passId;
	private LocalDate _passDate;
	private LocalDateTime _startTime;
	private LocalDateTime _endTime;
	private LocalDateTime _aosTime;
	private LocalDateTime _losTime;
	private Double _maxElevationDeg;
	private Boolean _weatherRiskFlag;
	public GroundStation _sees;
	public Contact_Request _includes;
	public Vector<Contact> _divided_into = new Vector<Contact>();

	public Integer getDurationMinutes() {
		throw new UnsupportedOperationException();
	}

	public LocalDate getPassDate() {
		return this._passDate;
	}
}