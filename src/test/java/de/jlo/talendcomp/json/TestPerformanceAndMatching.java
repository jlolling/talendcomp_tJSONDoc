package de.jlo.talendcomp.json;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.List;

import org.junit.Test;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import de.jlo.talendcomp.json.ops.Diff;
import de.jlo.talendcomp.json.ops.Merge;

public class TestPerformanceAndMatching {

	private static final ObjectMapper MAPPER = new ObjectMapper();

	private static Merge merge(String source, String target) throws Exception {
		Merge m = new Merge();
		m.setSourceNode(source);
		m.setTargetNode(target);
		m.setSourceLoopPath("$[*]");
		m.setTargetLoopPath("$[*]");
		m.setSourceIdentifier("id");
		m.setTargetIdentifier("id");
		m.setTargetMountAttribute("children", true, true);
		m.executeMerge();
		return m;
	}

	// Merge matching rules

	@Test
	public void testMergeValueKeysByTrimmedText() throws Exception {
		// number and text with spaces match as text
		Merge m = merge("[{\"id\":1,\"v\":\"a\"}]", "[{\"id\":\" 1 \"},{\"id\":\"2\"}]");
		assertEquals(1, m.getCountAssigned());
		assertEquals("[{\"id\":\" 1 \",\"children\":[{\"id\":1,\"v\":\"a\"}]},{\"id\":\"2\"}]", m.getTargetNode().toString());
	}

	@Test
	public void testMergeTargetArrayKey() throws Exception {
		// a target with an array as key gets every source whose key is in the array
		Merge m = merge("[{\"id\":1},{\"id\":2},{\"id\":3}]", "[{\"id\":[1,3,3]},{\"id\":[2]}]");
		assertEquals(3, m.getCountAssigned());
		assertEquals("[{\"id\":[1,3,3],\"children\":[{\"id\":1},{\"id\":3}]},{\"id\":[2],\"children\":[{\"id\":2}]}]", m.getTargetNode().toString());
	}

	@Test
	public void testMergeObjectKey() throws Exception {
		Merge m = merge("[{\"id\":{\"a\":1,\"b\":2}}]", "[{\"id\":{\"b\":2,\"a\":1}},{\"id\":{\"a\":1}}]");
		assertEquals(1, m.getCountAssigned());
	}

	@Test
	public void testMergeOneSourceToSeveralTargetsInOrder() throws Exception {
		Merge m = merge("[{\"id\":\"k\"}]", "[{\"id\":\"k\",\"n\":1},{\"id\":\"x\"},{\"id\":\"k\",\"n\":2}]");
		assertEquals(2, m.getCountAssigned());
		assertEquals("[{\"id\":\"k\",\"n\":1,\"children\":[{\"id\":\"k\"}]},{\"id\":\"x\"},{\"id\":\"k\",\"n\":2,\"children\":[{\"id\":\"k\"}]}]", m.getTargetNode().toString());
	}

	@Test
	public void testMergeNotAssignedSources() throws Exception {
		Merge m = merge("[{\"id\":1},{\"id\":9},{\"v\":\"no key\"}]", "[{\"id\":1}]");
		assertEquals(1, m.getCountAssigned());
		assertEquals(2, m.getListSourceNodesNotAssigned().size());
	}

	@Test
	public void testMergeDieIfTargetKeyMissing() throws Exception {
		Merge m = new Merge();
		m.setSourceNode("[{\"id\":1}]");
		m.setTargetNode("[{\"id\":1},{\"x\":1}]");
		m.setSourceLoopPath("$[*]");
		m.setTargetLoopPath("$[*]");
		m.setSourceIdentifier("id");
		m.setTargetIdentifier("id");
		m.setTargetMountAttribute("children", true, true);
		m.setDieIfTargetKeyNotExists(true);
		try {
			m.executeMerge();
			fail("missing target key must fail");
		} catch (Exception e) {
			assertTrue(e.getMessage(), e.getMessage().contains("{\"x\":1}"));
		}
	}

	@Test(timeout = 10000)
	public void testMergeLarge() throws Exception {
		int n = 20000;
		ArrayNode src = MAPPER.createArrayNode();
		ArrayNode tgt = MAPPER.createArrayNode();
		for (int i = 0; i < n; i++) {
			src.addObject().put("id", i);
			tgt.addObject().put("id", String.valueOf(n - 1 - i));
		}
		Merge m = new Merge();
		m.setSourceNode(src);
		m.setTargetNode(tgt);
		m.setSourceLoopPath("$[*]");
		m.setTargetLoopPath("$[*]");
		m.setSourceIdentifier("id");
		m.setTargetIdentifier("id");
		m.setTargetMountAttribute("children", true, false);
		m.executeMerge();
		assertEquals(n, m.getCountAssigned());
		assertEquals(0, m.getListSourceNodesNotAssigned().size());
	}

	// Diff

	private static JsonNode tree(int depth, int value) {
		if (depth == 0) {
			return MAPPER.getNodeFactory().numberNode(value);
		}
		ObjectNode o = MAPPER.createObjectNode();
		o.set("a", tree(depth - 1, value));
		o.set("b", tree(depth - 1, value));
		return o;
	}

	@Test(timeout = 10000)
	public void testDiffDeepTree() throws Exception {
		JsonNode ref = tree(16, 1);
		JsonNode test = ref.deepCopy();
		((ObjectNode) test.get("a").get("b")).put("a", 2); // replaces a whole subtree by a value
		((ObjectNode) test).put("new", 1);
		((ObjectNode) ref.get("b").get("b")).remove("b");
		List<Diff.Difference> result = new Diff().findDifference(ref, test);
		assertEquals(result.toString(), 3, result.size());
		assertEquals("$.a.b.a", result.get(0).getJsonPath());
		assertTrue(result.get(0).isTypeMismatch());
		assertEquals("$.b.b.b", result.get(1).getJsonPath());
		assertEquals("$.new", result.get(2).getJsonPath());
	}

	@Test
	public void testDiffFieldsOnlyInTestAndNulls() throws Exception {
		List<Diff.Difference> result = new Diff().findDifference("{\"a\":{\"x\":null,\"y\":1}}", "{\"a\":{\"x\":1,\"y\":null,\"z\":2}}");
		assertEquals(result.toString(), 3, result.size());
		assertEquals("$.a.x", result.get(0).getJsonPath());
		assertEquals("$.a.y", result.get(1).getJsonPath());
		assertEquals("$.a.z", result.get(2).getJsonPath());
	}

	// unique lists

	@Test(timeout = 10000)
	public void testUniqueListLarge() throws Exception {
		ArrayNode arr = MAPPER.createArrayNode();
		for (int i = 0; i < 200000; i++) {
			arr.addObject().put("id", i % 1000);
		}
		JsonDocument doc = new JsonDocument(arr);
		List<JsonNode> unique = doc.getArrayValuesAsList(arr, true);
		assertEquals(1000, unique.size());
		assertEquals("{\"id\":0}", unique.get(0).toString());
		assertEquals("{\"id\":999}", unique.get(999).toString());
		assertEquals(1000, doc.getArrayValuesAsList(arr, true, false).size());
		assertEquals(200000, doc.getArrayValuesAsList(arr, false).size());
	}

}
