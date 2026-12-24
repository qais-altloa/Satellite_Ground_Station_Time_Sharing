import java.util.Vector;

public class Operator {
	private String _operatorId;
	private String _name;
	private String _role;
	private Boolean _twoFactorEnabled;
	public University _employees;
	public Vector<Contact_Request> _submits = new Vector<Contact_Request>();

	public Boolean hasPermission(String aAction) {
		throw new UnsupportedOperationException();
	}
}