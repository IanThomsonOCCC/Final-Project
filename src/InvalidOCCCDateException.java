/**
 * Clay Waldroup
 * InvalidOCCCDateException
 * Advanced Java
 * Fall 2014
 */

public class InvalidOCCCDateException extends Exception {
	private String msg;
	
	public InvalidOCCCDateException() {
		super();
		msg = "Date is invalid.";
	}
	
	public InvalidOCCCDateException(String msg) {
		super(msg);
		this.msg = msg;
	}
	
	public String getMessage() {
		return msg;
	}
	
	public String toString() {
		return "InvalidOCCCDateException: " + msg;
	}
}
