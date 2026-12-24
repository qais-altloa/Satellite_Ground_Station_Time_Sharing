public class SecurityPolicyService {

	public Boolean verifyApprovedIP(String aUniId, String aIpAddress) {
		throw new UnsupportedOperationException();
	}

	public Boolean verifyTwoFactor(String aOperatorId, TwoFactorData aVerificationData) {
		throw new UnsupportedOperationException();
	}

	public Boolean verifySignature(RemoteCommand aCommand, String aPublicKey) {
		throw new UnsupportedOperationException();
	}

	public Boolean verifyCommandingPermission(String aUniId) {
		throw new UnsupportedOperationException();
	}
}