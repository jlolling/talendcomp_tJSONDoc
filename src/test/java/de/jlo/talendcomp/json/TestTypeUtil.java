package de.jlo.talendcomp.json;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.fail;

import java.math.BigDecimal;
import java.math.BigInteger;

import org.junit.Test;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class TestTypeUtil {

	private static final ObjectMapper MAPPER = new ObjectMapper();

	private static JsonNode json(String s) throws Exception {
		return MAPPER.readTree(s);
	}

	private static void assertFails(String description, Callable c) {
		try {
			Object result = c.call();
			fail(description + " must fail but returned: " + result);
		} catch (Exception e) {
			// expected
		}
	}

	private interface Callable {
		Object call() throws Exception;
	}

	@Test
	public void testParseValidNumbers() throws Exception {
		assertEquals(Double.valueOf(1.5), TypeUtil.convertToDouble("1.5"));
		assertEquals(Double.valueOf(-1500), TypeUtil.convertToDouble("-1.5E3"));
		assertEquals(Double.valueOf(1234567.25), TypeUtil.convertToDouble("1,234,567.25"));
		assertEquals(Double.valueOf(12), TypeUtil.convertToDouble(" 12 "));
		assertEquals(Integer.valueOf(1234), TypeUtil.convertToInteger("1,234"));
		assertEquals(Integer.valueOf(-7), TypeUtil.convertToInteger("-7"));
		assertEquals(Integer.valueOf(2), TypeUtil.convertToInteger("2.0"));
		assertEquals(Long.valueOf(9000000000L), TypeUtil.convertToLong("9000000000"));
		assertEquals(Short.valueOf((short) 12), TypeUtil.convertToShort("12"));
		assertEquals(new BigDecimal("12345678901234567890.123456789"), TypeUtil.convertToBigDecimal("12345678901234567890.123456789"));
		assertEquals(new BigDecimal("1234.5"), TypeUtil.convertToBigDecimal("1,234.5"));
		assertEquals(new BigInteger("12345678901234567890"), TypeUtil.convertToBigInteger(" 12345678901234567890 "));
		assertEquals(Double.valueOf(Double.NaN), TypeUtil.convertToDouble("NaN"));
	}

	@Test
	public void testParseEmptyIsNull() throws Exception {
		assertNull(TypeUtil.convertToDouble((String) null));
		assertNull(TypeUtil.convertToDouble(""));
		assertNull(TypeUtil.convertToInteger(" "));
		assertNull(TypeUtil.convertToLong(""));
		assertNull(TypeUtil.convertToBigDecimal(""));
	}

	@Test
	public void testParseInvalidNumbersFail() {
		assertFails("Double 1,5 (decimal comma)", () -> TypeUtil.convertToDouble("1,5"));
		assertFails("Double 1,23,4", () -> TypeUtil.convertToDouble("1,23,4"));
		assertFails("Integer 12abc", () -> TypeUtil.convertToInteger("12abc"));
		assertFails("Integer 1.9", () -> TypeUtil.convertToInteger("1.9"));
		assertFails("Integer 3000000000", () -> TypeUtil.convertToInteger("3000000000"));
		assertFails("Short 40000", () -> TypeUtil.convertToShort("40000"));
		assertFails("Long 1.5", () -> TypeUtil.convertToLong("1.5"));
		assertFails("BigDecimal abc", () -> TypeUtil.convertToBigDecimal("abc"));
		assertFails("BigDecimal 1.2.3", () -> TypeUtil.convertToBigDecimal("1.2.3"));
	}

	@Test
	public void testNodeConversions() throws Exception {
		assertEquals(Integer.valueOf(5), TypeUtil.convertToInteger(json("5")));
		assertEquals(Integer.valueOf(5), TypeUtil.convertToInteger(json("5.0")));
		assertEquals(Long.valueOf(9000000000L), TypeUtil.convertToLong(json("9000000000")));
		assertEquals(Short.valueOf((short) -3), TypeUtil.convertToShort(json("-3")));
		assertEquals(new BigInteger("123456789012345678901234"), TypeUtil.convertToBigInteger(json("123456789012345678901234")));
		assertEquals(new BigInteger("3"), TypeUtil.convertToBigInteger(json("3.0")));
		assertEquals(Integer.valueOf(7), TypeUtil.convertToInteger(json("\"7\"")));
	}

	@Test
	public void testNodeConversionsFail() {
		assertFails("Integer node 3000000000", () -> TypeUtil.convertToInteger(json("3000000000")));
		assertFails("Integer node 1.9", () -> TypeUtil.convertToInteger(json("1.9")));
		assertFails("Short node 40000", () -> TypeUtil.convertToShort(json("40000")));
		assertFails("Long node 1e30", () -> TypeUtil.convertToLong(json("1000000000000000000000000000000")));
		assertFails("BigInteger node 1.5", () -> TypeUtil.convertToBigInteger(json("1.5")));
	}

	@Test
	public void testConvertToStringKeepsBackslashes() throws Exception {
		// values are already unescaped, a backslash followed by n must stay as it is
		assertEquals("C:\\new\\\"x\"", TypeUtil.convertToString("C:\\new\\\"x\""));
	}


	@Test
	public void testCreateLocale() {
		assertEquals(java.util.Locale.GERMANY, Util.createLocale("de_DE"));
		assertEquals(java.util.Locale.GERMANY, Util.createLocale("de-DE"));
		assertEquals(java.util.Locale.ENGLISH, Util.createLocale("en"));
		assertEquals(',', TypeUtil.getNumberFormat("de_DE").getDecimalFormatSymbols().getDecimalSeparator());
	}

}
