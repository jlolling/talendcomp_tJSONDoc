package de.jlo.talendcomp.json;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.Test;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * Calls the library the same way the generated code of tJSONDocInput, tJSONDocExtractFields,
 * tJSONDocInputStream and tJSONDocOutput does for the column types
 * Character, Byte, byte[], List and Object.
 */
public class TestColumnTypes {

	private static final String JSON = "{\"c\":\"x\",\"b\":-5,\"bytes\":\"SGVsbG8=\",\"list\":[1,\"a\",null,[2],{\"k\":true}],\"obj\":{\"a\":1}}";

	@Test
	public void testReadObjectColumns() throws Exception {
		JsonDocument doc = new JsonDocument(JSON);
		JsonNode node = doc.getRootNode();
		String position = null;
		// generated: <type> var = doc.getValueAs<suffix>(node, position, nullable, allowMissing, (<castType>) missingValue);
		position = "c";
		Character c = doc.getValueAsCharacter(node, position, true, true, (Character) null);
		assertEquals(Character.valueOf('x'), c);
		position = "b";
		Byte b = doc.getValueAsByte(node, position, true, true, (Byte) null);
		assertEquals(Byte.valueOf((byte) -5), b);
		position = "bytes";
		byte[] bytes = doc.getValueAsBytes(node, position, true, true, (byte[]) null);
		assertArrayEquals("Hello".getBytes("UTF-8"), bytes);
		position = "list";
		java.util.List<Object> list = doc.getValueAsList(node, position, true, true, (java.util.List<Object>) null);
		assertEquals(5, list.size());
		assertEquals(Integer.valueOf(1), list.get(0));
		assertEquals("a", list.get(1));
		assertNull(list.get(2));
		assertEquals(Arrays.asList(2), list.get(3));
		assertEquals(true, ((Map<?, ?>) list.get(4)).get("k"));
		position = "obj";
		Object obj = doc.getValueAsObject(node, position, true, true, (Object) null);
		assertEquals("{\"a\":1}", obj.toString());
	}

	@Test
	public void testReadMissingWithReplacement() throws Exception {
		JsonDocument doc = new JsonDocument("{}");
		JsonNode node = doc.getRootNode();
		assertEquals(Character.valueOf('?'), doc.getValueAsCharacter(node, "c", false, true, (Character) '?'));
		assertEquals(Byte.valueOf((byte) 1), doc.getValueAsByte(node, "b", false, true, (Byte) (byte) 1));
		assertNull(doc.getValueAsList(node, "list", true, true, (java.util.List<Object>) null));
		assertNull(doc.getValueAsBytes(node, "bytes", true, true, (byte[]) null));
	}

	@Test
	public void testReadArrayOfArraysColumns() throws Exception {
		JsonDocument doc = new JsonDocument("[[\"x\",7,\"SGk=\",[1,2],{\"a\":1}]]");
		JsonNode row = doc.getRootNode().get(0);
		Integer position = null;
		position = 0;
		assertEquals(Character.valueOf('x'), doc.getValueAsCharacter(row, position, true, true, (Character) null));
		position = 1;
		assertEquals(Byte.valueOf((byte) 7), doc.getValueAsByte(row, position, true, true, (Byte) null));
		position = 2;
		assertArrayEquals("Hi".getBytes("UTF-8"), doc.getValueAsBytes(row, position, true, true, (byte[]) null));
		position = 3;
		assertEquals(Arrays.asList(1, 2), doc.getValueAsList(row, position, true, true, (java.util.List<Object>) null));
		position = 4;
		assertEquals("{\"a\":1}", doc.getValueAsObject(row, position, true, true, (Object) null).toString());
	}

	@Test
	public void testReadInvalidValuesFail() throws Exception {
		JsonDocument doc = new JsonDocument("{\"c\":\"xy\",\"b\":300,\"bytes\":\"not base64!\",\"list\":{\"a\":1}}");
		JsonNode node = doc.getRootNode();
		String[][] cases = {{"c", "Character"}, {"b", "Byte"}, {"bytes", "byte[]"}, {"list", "List"}};
		for (String[] c : cases) {
			try {
				switch (c[1]) {
					case "Character": doc.getValueAsCharacter(node, c[0], true, true, null); break;
					case "Byte": doc.getValueAsByte(node, c[0], true, true, null); break;
					case "byte[]": doc.getValueAsBytes(node, c[0], true, true, null); break;
					default: doc.getValueAsList(node, c[0], true, true, null);
				}
				fail(c[1] + " from " + node.get(c[0]) + " must fail");
			} catch (Exception e) {
				assertTrue(e.getMessage(), e.getMessage().contains(c[0]));
			}
		}
	}

	@Test
	public void testStreamConversions() throws Exception {
		// generated: <type> var = TypeUtil.convertTo<suffix>(valueStr);
		Character c = TypeUtil.convertToCharacter("x");
		assertEquals(Character.valueOf('x'), c);
		Byte b = TypeUtil.convertToByte("12");
		assertEquals(Byte.valueOf((byte) 12), b);
		byte[] bytes = TypeUtil.convertToBytes("SGVsbG8=");
		assertArrayEquals("Hello".getBytes("UTF-8"), bytes);
		java.util.List<Object> list = TypeUtil.convertToList("[1,\"a\"]");
		assertEquals(Arrays.asList(1, "a"), list);
		Object obj = TypeUtil.convertToObject("{\"a\":1}");
		assertEquals("{\"a\":1}", obj);
		assertNull(TypeUtil.convertToCharacter(""));
		assertNull(TypeUtil.convertToBytes((String) null));
		assertNull(TypeUtil.convertToList(" "));
	}

	@Test
	public void testWriteObjectColumns() throws Exception {
		JsonDocument doc = new JsonDocument(false);
		ObjectNode node = (ObjectNode) doc.getRootNode();
		Character c = 'x';
		Byte b = (byte) -5;
		byte[] bytes = "Hello".getBytes("UTF-8");
		List<Object> list = Arrays.asList((Object) 1, "a", null);
		Map<String, Object> map = new HashMap<String, Object>();
		map.put("k", 2);
		Object obj = map;
		Object jsonNode = JsonDocument.parse("{\"j\":1}");
		Character nullChar = null;
		// generated: doc.setValue(currentNode, fieldName, row.col, omitAttribute);
		doc.setValue(node, "c", c, false);
		doc.setValue(node, "b", b, false);
		doc.setValue(node, "bytes", bytes, false);
		doc.setValue(node, "list", list, false);
		doc.setValue(node, "obj", obj, false);
		doc.setValue(node, "node", jsonNode, false);
		doc.setValue(node, "nullChar", nullChar, false);
		doc.setValue(node, "omitted", nullChar, true);
		assertEquals("{\"c\":\"x\",\"b\":-5,\"bytes\":\"SGVsbG8=\",\"list\":[1,\"a\",null],\"obj\":{\"k\":2},\"node\":{\"j\":1},\"nullChar\":null}", doc.getJsonString(false, false));
		// and read it back
		assertArrayEquals(bytes, doc.getValueAsBytes(node, "bytes", false, false, null));
	}

	@Test
	public void testWriteArrayValues() throws Exception {
		JsonDocument doc = new JsonDocument(true);
		ArrayNode array = (ArrayNode) doc.getRootNode();
		Character c = 'x';
		Byte b = (byte) 3;
		Short s = null; // ArrayNode.add(int) would fail with a NullPointerException
		List<Object> list = Arrays.asList((Object) 1, 2);
		Object obj = JsonDocument.parse("{\"j\":1}");
		// generated: doc.addValue(currentNode, row.col);
		doc.addValue(array, c);
		doc.addValue(array, b);
		doc.addValue(array, s);
		doc.addValue(array, list);
		doc.addValue(array, obj);
		assertEquals("[\"x\",3,null,[1,2],{\"j\":1}]", doc.getJsonString(false, false));
	}

}
