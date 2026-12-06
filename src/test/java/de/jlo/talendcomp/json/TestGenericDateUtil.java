package de.jlo.talendcomp.json;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

import org.junit.Test;

public class TestGenericDateUtil {

	private static String utc(Date d) {
		SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
		f.setTimeZone(TimeZone.getTimeZone("UTC"));
		return f.format(d);
	}

	private static String local(Date d) {
		return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS").format(d);
	}

	@Test
	public void testIsoWithoutMillisAndZulu() throws Exception {
		// the default pattern of the components does not fit, the time must not get lost
		Date d = GenericDateUtil.parseDate("2023-05-06T10:11:12Z", "yyyy-MM-dd'T'HH:mm:ss.SSS");
		assertEquals("2023-05-06 10:11:12.000", utc(d));
	}

	@Test
	public void testIsoWithMillisAndZulu() throws Exception {
		Date d = GenericDateUtil.parseDate("2023-05-06T10:11:12.345Z");
		assertEquals("2023-05-06 10:11:12.345", utc(d));
	}

	@Test
	public void testIsoWithOffset() throws Exception {
		assertEquals("2023-05-06 08:11:12.000", utc(GenericDateUtil.parseDate("2023-05-06T10:11:12+02:00")));
		assertEquals("2023-05-06 08:11:12.000", utc(GenericDateUtil.parseDate("2023-05-06T10:11:12+0200")));
	}

	@Test
	public void testIsoLocalTime() throws Exception {
		assertEquals("2023-05-06 10:11:12.000", local(GenericDateUtil.parseDate("2023-05-06T10:11:12")));
		assertEquals("2023-05-06 10:11:12.345", local(GenericDateUtil.parseDate("2023-05-06T10:11:12.345")));
	}

	@Test
	public void testCommonFormats() throws Exception {
		assertEquals("2023-02-01 00:00:00.000", local(GenericDateUtil.parseDate("01.02.2023")));
		assertEquals("2023-05-06 10:11:12.000", local(GenericDateUtil.parseDate("2023-05-06 10:11:12")));
		assertEquals("2023-05-06 00:00:00.000", local(GenericDateUtil.parseDate("20230506")));
	}

	@Test
	public void testUserPatternDoesNotLeakIntoLaterCalls() throws Exception {
		assertEquals("2023-01-02 00:00:00.000", local(GenericDateUtil.parseDate("01.02.2023", "MM.dd.yyyy")));
		// without the user pattern the build-in pattern dd.MM.yyyy must be used again
		assertEquals("2023-02-01 00:00:00.000", local(GenericDateUtil.parseDate("01.02.2023")));
		assertEquals("2023-02-01 00:00:00.000", local(GenericDateUtil.parseDate("01.02.2023", (String) null)));
	}

	@Test
	public void testInvalidDateIsRejected() throws Exception {
		for (String invalid : new String[] {"2023-13-45", "2023-02-30", "31.04.2023"}) {
			try {
				Date d = GenericDateUtil.parseDate(invalid, "yyyy-MM-dd");
				fail(invalid + " must not be parsed, got: " + local(d));
			} catch (ParseException e) {
				// expected
			}
		}
	}

	@Test
	public void testJsonDocumentGetValueAsDate() throws Exception {
		JsonDocument doc = new JsonDocument("{\"d\":\"2023-05-06T10:11:12Z\"}");
		Date d = doc.getValueAsDate(doc.getRootNode(), "d", true, true, null, "yyyy-MM-dd'T'HH:mm:ss.SSS");
		assertEquals("2023-05-06 10:11:12.000", utc(d));
	}

}
