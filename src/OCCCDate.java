import java.io.Serializable;
import java.util.Calendar;
import java.util.GregorianCalendar;

public class OCCCDate implements Serializable  {
	private int dayOfMonth;
	private int monthOfYear;
	private int year;
	private GregorianCalendar gc;

	private boolean dateFormat = FORMAT_US;
	private boolean dateStyle = STYLE_NUMBERS;
	private boolean dateDayName = SHOW_DAY_NAME;

	public static final boolean FORMAT_US = true;
	public static final boolean FORMAT_EURO = false;
	public static final boolean STYLE_NUMBERS = true;
	public static final boolean STYLE_NAMES = false;
	public static final boolean SHOW_DAY_NAME = true;
	public static final boolean HIDE_DAY_NAME = false;

	public OCCCDate() throws InvalidOCCCDateException {
		gc = new GregorianCalendar();
		updateFromCalendar();
	}

	public OCCCDate(int day, int month, int year) throws InvalidOCCCDateException {  
    	try {
    		if (month < 1 || month > 12) {
    			throw new InvalidOCCCDateException();
    		}
    		int totalDays = getTotalDaysInMonth(month, year);
    		if (day < 1 || day > totalDays) {
    			throw new InvalidOCCCDateException();
    		}
            this.gc = new GregorianCalendar(year, month - 1, day);
            updateFromCalendar();
    	}
    	catch (Exception e) {
    		  throw new InvalidOCCCDateException(e.getMessage());
    	}
    }

	public OCCCDate(GregorianCalendar gc) throws InvalidOCCCDateException {
		try {
			this.gc = new GregorianCalendar();
			this.gc.setTime(gc.getTime());
			updateFromCalendar();
		}
		catch (Exception e) {
			throw new InvalidOCCCDateException(e.getMessage());
		}
	}

	public OCCCDate(OCCCDate d)  throws InvalidOCCCDateException {
		this(d.dayOfMonth, d.monthOfYear, d.year);
	}

	private void updateFromCalendar() {
		this.dayOfMonth = gc.get(Calendar.DAY_OF_MONTH);
		this.monthOfYear = gc.get(Calendar.MONTH) + 1;
		this.year = gc.get(Calendar.YEAR);
	}

	public int getDayOfMonth() {
		return dayOfMonth;
	}

	public String getDayName() {
		return gc.getDisplayName(Calendar.DAY_OF_WEEK, Calendar.LONG, java.util.Locale.US);
	}

	public int getMonthNumber() {
		return monthOfYear;
	}

	public String getMonthName() {
		return gc.getDisplayName(Calendar.MONTH, Calendar.LONG, java.util.Locale.US);
	}

	public int getYear() {
		return year;
	}

	public void setDateFormat(boolean df) {
		dateFormat = df;
	}

	public void setStyleFormat(boolean sf) {
		dateStyle = sf;
	}

	public void setDayName(boolean nf) {
		dateDayName = nf;
	}

	public int getDifferenceInYears() throws InvalidOCCCDateException {
		try {
			return getDifferenceInYears(new OCCCDate());
		} catch (InvalidOCCCDateException e) {
			throw new InvalidOCCCDateException(e.getMessage());
		}
	}

	public int getDifferenceInYears(OCCCDate d) {
		int diff = d.year - this.year;
		if (d.monthOfYear < this.monthOfYear || (d.monthOfYear == this.monthOfYear && d.dayOfMonth < this.dayOfMonth)) {
			diff--;
		}
		return diff;
	}

	public boolean equals(OCCCDate dob) {
		return this.dayOfMonth == dob.dayOfMonth && this.monthOfYear == dob.monthOfYear && this.year == dob.year;
	}

	public String toString() {
		String date;

		if (dateStyle == STYLE_NUMBERS) {
			if (dateFormat == FORMAT_US)
				date = String.format("%02d/%02d/%04d", monthOfYear, dayOfMonth, year);
			else
				date = String.format("%02d/%02d/%04d", dayOfMonth, monthOfYear, year);
		} else {
			if (dateFormat == FORMAT_US)
				date = String.format("%s %d, %d", getMonthName(), dayOfMonth, year);
			else
				date = String.format("%d %s %d", dayOfMonth, getMonthName(), year);
		}

		if (dateDayName == SHOW_DAY_NAME)
			return getDayName() + ", " + date;

		return date;
	}
	
    private int getTotalDaysInMonth(int month, int year) {
        GregorianCalendar calendar = new GregorianCalendar(year, month - 1, 1);
        return calendar.getActualMaximum(Calendar.DAY_OF_MONTH);
    }
}
