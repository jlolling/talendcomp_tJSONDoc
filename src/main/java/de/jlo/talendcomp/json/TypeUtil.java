/**
 * Copyright 2015 Jan Lolling jan.lolling@gmail.com
 * 
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package de.jlo.talendcomp.json;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.text.ParseException;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

import org.apache.commons.lang3.time.FastDateFormat;

import com.fasterxml.jackson.core.Base64Variants;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public final class TypeUtil {
	
	private static final ObjectMapper LIST_MAPPER = new ObjectMapper();
	
	private static final Map<String, DecimalFormat> numberformatMap = new HashMap<String, DecimalFormat>();
	private static final String DEFAULT_DATE_PATTERN = "yyyy-MM-dd'T'HH:mm:ss.SSS";
	
	public TypeUtil() {}
	
	public static DecimalFormat getNumberFormat(String localeStr) {
		DecimalFormat nf = numberformatMap.get(localeStr);
		if (nf == null) {
			Locale locale = Util.createLocale(localeStr);
			nf = (DecimalFormat) NumberFormat.getInstance(locale);
			numberformatMap.put(localeStr, nf);
		}
		return nf;
	} 
	
	/**
	 * concerts the string format into a Date
	 * @param dateString
	 * @param pattern
	 * @return the resulting Date
	 */
	public static Date convertToDate(String dateString, String pattern) throws Exception {
		if (dateString == null || dateString.isEmpty()) {
			return null;
		}
		if (pattern == null) {
			pattern = DEFAULT_DATE_PATTERN;
		}
		try {
			FastDateFormat sdf = FastDateFormat.getInstance(pattern);
			Date date = null;
			try {
				date = sdf.parse(dateString);
			} catch (ParseException pe) {
				date = GenericDateUtil.parseDate(dateString);
			}
			return date;
		} catch (Throwable t) {
			throw new Exception("Failed to convert string to date:" + t.getMessage(), t);
		}
	}
	
	public static Timestamp convertToTimestamp(String dateString, String pattern) throws Exception {
		Date date = convertToDate(dateString, pattern);
		if (date != null) {
			return new Timestamp(date.getTime());
		} else {
			return null;
		}
	}

	public static Boolean convertToBoolean(String value) throws Exception {
		if (value == null) {
			return null;
		}
		value = value.toLowerCase();
		if ("true".equals(value)) {
			return Boolean.TRUE;
		} else if ("false".equals(value)) {
			return Boolean.FALSE;
		} else if ("1".equals(value)) {
			return Boolean.TRUE;
		} else if ("0".equals(value)) {
			return Boolean.FALSE;
		} else if ("yes".equals(value)) {
			return Boolean.TRUE;
		} else if ("y".equals(value)) {
			return Boolean.TRUE;
		} else if ("sí".equals(value)) {
			return Boolean.TRUE;
		} else if ("да".equals(value)) {
			return Boolean.TRUE;
		} else if ("no".equals(value)) {
			return Boolean.FALSE;
		} else if ("нет".equals(value)) {
			return Boolean.FALSE;
		} else if ("n".equals(value)) {
			return Boolean.FALSE;
		} else if ("ja".equals(value)) {
			return Boolean.TRUE;
		} else if ("j".equals(value)) {
			return Boolean.TRUE;
		} else if ("nein".equals(value)) {
			return Boolean.FALSE;
		} else if ("oui".equals(value)) {
			return Boolean.TRUE;
		} else if ("non".equals(value)) {
			return Boolean.FALSE;
		} else if ("ok".equals(value)) {
			return Boolean.TRUE;
		} else if ("x".equals(value)) {
			return Boolean.TRUE;
		} else if (value != null) {
			throw new Exception("Value: " + value + " cannot be parsed to a boolean");
		} else {
			return null;
		}
	}

	public static Boolean convertToBoolean(JsonNode node) throws Exception {
		if (node.isBoolean()) {
			return node.asBoolean();
		} else if (node.isTextual()) {
			return convertToBoolean(node.asText());
		} else if (node.isNumber()) {
			return convertToBoolean(node.asText());
		} else if (node.isNull()) {
			return null;
		} else if (node.isMissingNode()) {
			return null;
		} else {
			throw new Exception("Node: " + node + " cannot be converted to Boolean");
		}
	}

	private static final Pattern GROUPED_NUMBER = Pattern.compile("[+-]?\\d{1,3}(,\\d{3})+(\\.\\d*)?([eE][+-]?\\d+)?");

	/**
	 * Parses a number in the format of JSON or Java (decimal point '.').
	 * A comma is only accepted as thousands separator in the correct positions (1,234,567.5).
	 * The whole text must be a number, otherwise a NumberFormatException is thrown
	 * (e.g. for "12abc" or "1,5").
	 * @param value the text, surrounding whitespace is ignored
	 * @return the number or null if value is null or empty
	 */
	public static BigDecimal parseNumber(String value) {
		if (value == null) {
			return null;
		}
		String v = value.trim();
		if (v.isEmpty()) {
			return null;
		}
		if (v.indexOf(',') >= 0) {
			if (GROUPED_NUMBER.matcher(v).matches() == false) {
				throw new NumberFormatException("Value: " + value + " is not a valid number (only '.' is allowed as decimal separator and ',' as thousands separator)");
			}
			v = v.replace(",", "");
		}
		try {
			return new BigDecimal(v);
		} catch (NumberFormatException e) {
			throw new NumberFormatException("Value: " + value + " is not a valid number");
		}
	}

	public static Double convertToDouble(String value) throws Exception {
		if (value == null || value.trim().isEmpty()) {
			return null;
		}
		String v = value.trim();
		if ("NaN".equals(v) || v.endsWith("Infinity")) {
			return Double.parseDouble(v);
		}
		return parseNumber(v).doubleValue();
	}

	public static Double convertToDouble(JsonNode node) throws Exception {
		if (node.isNumber()) {
			return node.asDouble();
		} else if (node.isTextual()) {
			return convertToDouble(node.asText());
		} else if (node.isNull()) {
			return null;
		} else if (node.isMissingNode()) {
			return null;
		} else {
			throw new Exception("Node: " + node + " cannot be converted to Double");
		}
	}

	public static Integer convertToInteger(String value) throws Exception {
		BigDecimal n = parseNumber(value);
		if (n == null) {
			return null;
		}
		try {
			return n.intValueExact();
		} catch (ArithmeticException e) {
			throw new Exception("Value: " + value + " does not fit into an Integer (has fraction digits or is too large)", e);
		}
	}
	
	public static Integer convertToInteger(JsonNode node) throws Exception {
		if (node.isNumber()) {
			try {
				return node.decimalValue().intValueExact();
			} catch (ArithmeticException e) {
				throw new Exception("Node: " + node + " does not fit into an Integer (has fraction digits or is too large)", e);
			}
		} else if (node.isTextual()) {
			return convertToInteger(node.asText());
		} else if (node.isNull()) {
			return null;
		} else if (node.isMissingNode()) {
			return null;
		} else {
			throw new Exception("Node: " + node + " cannot be converted to Integer");
		}
	}

	public static Short convertToShort(String value) throws Exception {
		BigDecimal n = parseNumber(value);
		if (n == null) {
			return null;
		}
		try {
			return n.shortValueExact();
		} catch (ArithmeticException e) {
			throw new Exception("Value: " + value + " does not fit into a Short (has fraction digits or is too large)", e);
		}
	}

	public static Short convertToShort(JsonNode node) throws Exception {
		if (node.isNumber()) {
			try {
				return node.decimalValue().shortValueExact();
			} catch (ArithmeticException e) {
				throw new Exception("Node: " + node + " does not fit into a Short (has fraction digits or is too large)", e);
			}
		} else if (node.isTextual()) {
			return convertToShort(node.asText());
		} else if (node.isNull()) {
			return null;
		} else if (node.isMissingNode()) {
			return null;
		} else {
			throw new Exception("Node: " + node + " cannot be converted to Short");
		}
	}

	public static Character convertToChar(String value) throws Exception {
		if (value == null || value.isEmpty()) {
			return null;
		}
		return value.charAt(0);
	}

	public static String convertToString(String value) throws Exception {
		if (value == null || value.isEmpty()) {
			return null;
		}
		// the values from the JsonStreamParser are already unescaped
		return value;
	}

	public static Float convertToFloat(String value) throws Exception {
		if (value == null || value.isEmpty()) {
			return null;
		}
		return Float.parseFloat(value);
	}

	public static Float convertToFloat(JsonNode node) throws Exception {
		if (node.isNumber()) {
			return (float) node.asDouble();
		} else if (node.isTextual()) {
			return convertToFloat(node.asText());
		} else if (node.isNull()) {
			return null;
		} else if (node.isMissingNode()) {
			return null;
		} else {
			throw new Exception("Node: " + node + " cannot be converted to Float");
		}
	}

	public static Long convertToLong(String value) throws Exception {
		BigDecimal n = parseNumber(value);
		if (n == null) {
			return null;
		}
		try {
			return n.longValueExact();
		} catch (ArithmeticException e) {
			throw new Exception("Value: " + value + " does not fit into a Long (has fraction digits or is too large)", e);
		}
	}

	public static Long convertToLong(JsonNode node) throws Exception {
		if (node.isNumber()) {
			try {
				return node.decimalValue().longValueExact();
			} catch (ArithmeticException e) {
				throw new Exception("Node: " + node + " does not fit into a Long (has fraction digits or is too large)", e);
			}
		} else if (node.isTextual()) {
			return convertToLong(node.asText());
		} else if (node.isNull()) {
			return null;
		} else if (node.isMissingNode()) {
			return null;
		} else {
			throw new Exception("Node: " + node + " cannot be converted to Long");
		}
	}

	public static BigDecimal convertToBigDecimal(String value) throws Exception {
		try {
			return parseNumber(value);
		} catch (RuntimeException e) {
			throw new Exception("convertToBigDecimal:" + value + " failed:" + e.getMessage(), e);
		}
	}

	public static BigDecimal convertToBigDecimal(JsonNode node) throws Exception {
		if (node.isNumber()) {
			return new BigDecimal(node.asText());
		} else if (node.isTextual()) {
			return convertToBigDecimal(node.asText());
		} else if (node.isNull()) {
			return null;
		} else {
			throw new Exception("Node: " + node + " cannot be converted to BigDecimal");
		}
	}

	public static BigInteger convertToBigInteger(String value) throws Exception {
		if (value == null || value.trim().isEmpty()) {
			return null;
		}
		try {
			return new BigInteger(value.trim());
		} catch (RuntimeException e) {
			throw new Exception("convertToBigInteger:" + value + " failed:" + e.getMessage(), e);
		}
	}

	public static BigInteger convertToBigInteger(JsonNode node) throws Exception {
		if (node.isNumber()) {
			if (node.isIntegralNumber()) {
				return node.bigIntegerValue();
			}
			try {
				return node.decimalValue().toBigIntegerExact();
			} catch (ArithmeticException e) {
				throw new Exception("Node: " + node + " has fraction digits and cannot be converted to BigInteger", e);
			}
		} else if (node.isTextual()) {
			return convertToBigInteger(node.asText());
		} else if (node.isNull()) {
			return null;
		} else {
			throw new Exception("Node: " + node + " cannot be converted to BigInteger");
		}
	}

	/**
	 * @param value a text with exactly one character
	 * @return the character or null if the value is null or empty
	 * @throws Exception if the text has more than one character
	 */
	public static Character convertToCharacter(String value) throws Exception {
		if (value == null || value.isEmpty()) {
			return null;
		}
		if (value.length() > 1) {
			throw new Exception("Value: " + value + " has more than one character and cannot be converted to Character");
		}
		return value.charAt(0);
	}

	public static Character convertToCharacter(JsonNode node) throws Exception {
		if (node.isNull() || node.isMissingNode()) {
			return null;
		} else if (node.isValueNode()) {
			return convertToCharacter(node.asText());
		} else {
			throw new Exception("Node: " + node + " cannot be converted to Character");
		}
	}

	public static Byte convertToByte(String value) throws Exception {
		BigDecimal n = parseNumber(value);
		if (n == null) {
			return null;
		}
		try {
			return n.byteValueExact();
		} catch (ArithmeticException e) {
			throw new Exception("Value: " + value + " does not fit into a Byte (has fraction digits or is too large)", e);
		}
	}

	public static Byte convertToByte(JsonNode node) throws Exception {
		if (node.isNumber()) {
			try {
				return node.decimalValue().byteValueExact();
			} catch (ArithmeticException e) {
				throw new Exception("Node: " + node + " does not fit into a Byte (has fraction digits or is too large)", e);
			}
		} else if (node.isTextual()) {
			return convertToByte(node.asText());
		} else if (node.isNull() || node.isMissingNode()) {
			return null;
		} else {
			throw new Exception("Node: " + node + " cannot be converted to Byte");
		}
	}

	/**
	 * @param value Base64 encoded binary data (the way Jackson writes byte[])
	 * @return the decoded bytes or null if value is null or empty
	 */
	public static byte[] convertToBytes(String value) throws Exception {
		if (value == null || value.trim().isEmpty()) {
			return null;
		}
		try {
			return Base64Variants.getDefaultVariant().decode(value.trim());
		} catch (IllegalArgumentException e) {
			throw new Exception("Value is not valid Base64 and cannot be converted to byte[]: " + e.getMessage(), e);
		}
	}

	public static byte[] convertToBytes(JsonNode node) throws Exception {
		if (node.isNull() || node.isMissingNode()) {
			return null;
		} else if (node.isBinary()) {
			return node.binaryValue();
		} else if (node.isTextual()) {
			return convertToBytes(node.asText());
		} else {
			throw new Exception("Node: " + node + " cannot be converted to byte[] (expected a Base64 text)");
		}
	}

	/**
	 * @param node a json array
	 * @return the array as list of plain java values (String, Integer, Long, Double, Boolean, null, List, Map)
	 */
	public static List<Object> convertToList(JsonNode node) throws Exception {
		if (node.isNull() || node.isMissingNode()) {
			return null;
		} else if (node.isArray()) {
			return LIST_MAPPER.convertValue(node, new TypeReference<List<Object>>() {});
		} else {
			throw new Exception("Node: " + node + " is not an array and cannot be converted to List");
		}
	}

	/**
	 * @param value the json text of an array
	 */
	public static List<Object> convertToList(String value) throws Exception {
		if (value == null || value.trim().isEmpty()) {
			return null;
		}
		return convertToList(LIST_MAPPER.readTree(value));
	}

	/**
	 * Values from the JsonStreamParser are text (json text for objects and arrays).
	 * @return the value as it is
	 */
	public static Object convertToObject(String value) throws Exception {
		return value;
	}

	public static double roundScale(double value, int scale) {
    	double d = Math.pow(10, scale);
        return Math.round(value * d) / d;
    }
 
}
