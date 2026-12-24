public class PassPlan {
	private String _planId;
	private String _pointingAngles;
	private List<PlannedCommand> _plannedCommands;
	private LocalDateTime _sentAt;
	private DeliveryStatus _deliveryStatus;
	public GroundStation _sent_to_;
	public Contact _prepared_for;

	public Boolean validateLeadTime() {
		throw new UnsupportedOperationException();
	}
}