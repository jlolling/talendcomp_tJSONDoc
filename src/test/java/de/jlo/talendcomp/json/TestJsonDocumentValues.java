package de.jlo.talendcomp.json;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.File;
import java.math.BigDecimal;
import java.nio.file.Files;

import org.junit.Test;

import com.fasterxml.jackson.databind.JsonNode;

public class TestJsonDocumentValues {

	// array of arrays input: the inner array [1,null] with index access

	@Test
	public void testArrayIndexNullElementNullable() throws Exception {
		JsonDocument doc = new JsonDocument("[[1,null]]");
		JsonNode inner = doc.getRootNode().get(0);
		assertNull(doc.getValueAsString(inner, 1, true, true, null));
		assertNull(doc.getValueAsInteger(inner, 1, true, true, null));
		assertEquals(Integer.valueOf(1), doc.getValueAsInteger(inner, 0, true, true, null));
	}

	@Test
	public void testArrayIndexNullElementNotNullable() throws Exception {
		JsonDocument doc = new JsonDocument("[[1,null]]");
		JsonNode inner = doc.getRootNode().get(0);
		try {
			doc.getValueAsString(inner, 1, false, true, null);
			fail("null element in a not nullable column must fail");
		} catch (Exception e) {
			assertTrue(e.getMessage(), e.getMessage().contains("index: 1"));
		}
	}

	@Test
	public void testArrayIndexMissingElementAllowed() throws Exception {
		JsonDocument doc = new JsonDocument("[[1]]");
		JsonNode inner = doc.getRootNode().get(0);
		assertNull(doc.getValueAsString(inner, 5, true, true, null));
	}

	// getValueAsBigDecimal with the replacement value as String

	@Test
	public void testBigDecimalMissingNullableWithoutReplacement() throws Exception {
		JsonDocument doc = new JsonDocument("{\"a\":1}");
		assertNull(doc.getValueAsBigDecimal(doc.getRootNode(), "b", true, true, (String) null));
		assertNull(doc.getValueAsBigDecimal(doc.getRootNode(), "b", true, true, " "));
	}

	@Test
	public void testBigDecimalMissingNotNullableWithoutReplacement() throws Exception {
		JsonDocument doc = new JsonDocument("{\"a\":1}");
		try {
			doc.getValueAsBigDecimal(doc.getRootNode(), "b", false, true, (String) null);
			fail("missing attribute in a not nullable column without replacement must fail");
		} catch (Exception e) {
			assertTrue(e.getMessage(), e.getMessage().contains("not-nullable"));
		}
	}

	@Test
	public void testBigDecimalMissingWithReplacement() throws Exception {
		JsonDocument doc = new JsonDocument("{\"a\":1}");
		assertEquals(new BigDecimal("12.5"), doc.getValueAsBigDecimal(doc.getRootNode(), "b", false, true, "12.5"));
		assertEquals(new BigDecimal("1"), doc.getValueAsBigDecimal(doc.getRootNode(), "a", false, true, "12.5"));
	}

	// writeToFile

	@Test
	public void testWriteToFileWithoutDirectory() throws Exception {
		JsonDocument doc = new JsonDocument("{\"a\":1}");
		String name = "test_write_without_dir_" + System.nanoTime() + ".json";
		File file = new File(name);
		try {
			doc.writeToFile(name, false, false);
			assertEquals("{\"a\":1}", new String(Files.readAllBytes(file.toPath()), "UTF-8"));
		} finally {
			file.delete();
		}
	}

	@Test
	public void testWriteToFileCreatesDirectory() throws Exception {
		JsonDocument doc = new JsonDocument("{\"a\":1}");
		File dir = Files.createTempDirectory("tjsondoc").toFile();
		File file = new File(dir, "sub/out.json");
		try {
			doc.writeToFile(file.getPath(), false, false);
			assertEquals("{\"a\":1}", new String(Files.readAllBytes(file.toPath()), "UTF-8"));
		} finally {
			file.delete();
			file.getParentFile().delete();
			dir.delete();
		}
	}

}
