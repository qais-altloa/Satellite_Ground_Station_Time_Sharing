import java.util.Vector;

public class Credit_Transaction {
	private String _transactionId;
	private CreditType _type;
	private Decimal _amount;
	private LocalDate _date;
	public University _charged_to;
	public Vector<Contact> _bills = new Vector<Contact>();

	public Boolean isCharge() {
		throw new UnsupportedOperationException();
	}
}