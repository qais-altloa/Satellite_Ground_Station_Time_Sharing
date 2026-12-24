public class FrequencyLicense {
	private String _licenseId;
	private String _licenseNumber;
	private LocalDate _validFrom;
	private LocalDate _validTo;
	private LicenseStatus _status;
	public Satellite _held_by;
	public FrequencyBand _covers;

	public Boolean isValidOn(LocalDate aPassDate) {
		throw new UnsupportedOperationException();
	}
}