package de.jlo.talendcomp.json;

import static org.junit.Assert.assertEquals;

import java.math.BigDecimal;
import java.util.List;

import org.junit.Test;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import de.jlo.talendcomp.json.ops.Diff;

public class TestDiff {

	@Test
	public void testDiffObjectsWithChangedAndAddedFields() throws Exception {
		System.out.println("#### testDiffObjectsWithChangedAndAddedFields ...");
		String nodeStr1 = "{\"a1\": 1, \"b\": \"x\", \"c\": 2}";
		String nodeStr2 = "{\"a1\": 1, \"b\": \"y\"}";
		Diff comp = new Diff();
		List<Diff.Difference> result = comp.findDifference(nodeStr1, nodeStr2);
		for (Diff.Difference diff : result) {
			System.out.println(diff);
		}
		assertEquals(2, result.size());
	}

	@Test
	public void testDiffObjectsWithChangedAndAddedFieldsInArrays() throws Exception {
		System.out.println("#### testDiffObjectsWithChangedAndAddedFieldsInArrays ...");
		String nodeStr1 = "[{\"a1\": 1, \"b\": \"x\", \"c\": 2},{\"a1\": 2, \"b\": \"x2\", \"c\": 22}]";
		String nodeStr2 = "[{\"a1\": 1, \"b\": \"y\"}]";
		JsonNode refNode = JsonDocument.createByJsonString(nodeStr1).getRootNode();
		JsonNode testNode = JsonDocument.createByJsonString(nodeStr2).getRootNode();
		Diff comp = new Diff();
		List<Diff.Difference> result = comp.findDifference(refNode, testNode);
		for (Diff.Difference diff : result) {
			System.out.println(diff);
		}
		assertEquals(3, result.size());
	}

	@Test
	public void testDiffArrays() throws Exception {
		System.out.println("#### testDiffArrays ...");
		String nodeStr1 = "[1,2,3,4,6]";
		String nodeStr2 = "[1,2,4,5]";
		JsonNode refNode = JsonDocument.createByJsonString(nodeStr1).getRootNode();
		JsonNode testNode = JsonDocument.createByJsonString(nodeStr2).getRootNode();
		Diff comp = new Diff();
		List<Diff.Difference> result = comp.findDifference(refNode, testNode);
		for (Diff.Difference diff : result) {
			System.out.println(diff);
		}
		assertEquals(3, result.size());
	}

	@Test
	public void testDiffArraysIgnoreIndex() throws Exception {
		System.out.println("#### testDiffArraysIgnoreIndex ...");
		String nodeStr1 = "[1,2,3,4,5]";
		String nodeStr2 = "[1,2,5,3,4]";
		JsonNode refNode = JsonDocument.createByJsonString(nodeStr1).getRootNode();
		JsonNode testNode = JsonDocument.createByJsonString(nodeStr2).getRootNode();
		Diff comp = new Diff();
		comp.setIgnoreArrayIndex(true);
		List<Diff.Difference> result = comp.findDifference(refNode, testNode);
		for (Diff.Difference diff : result) {
			System.out.println(diff);
		}
		assertEquals(0, result.size());
	}

	@Test
	public void testDiffObjectsEmptyLikeNull() throws Exception {
		System.out.println("#### testDiffObjectsEmptyLikeNull ...");
		String nodeStr1 = "{\"a\" : [], \"b\" : null}";
		String nodeStr2 = "{\"a\" : null, \"b\" : {}}";
		JsonNode refNode = JsonDocument.createByJsonString(nodeStr1).getRootNode();
		JsonNode testNode = JsonDocument.createByJsonString(nodeStr2).getRootNode();
		Diff comp = new Diff();
		comp.setTakeEmptyLikeNull(true);
		List<Diff.Difference> result = comp.findDifference(refNode, testNode);
		for (Diff.Difference diff : result) {
			System.out.println(diff);
		}
		assertEquals(0, result.size());
	}

	@Test
	public void testDiffObjectsEmptyLikeNull2() throws Exception {
		System.out.println("#### testDiffObjectsEmptyLikeNull2 ...");
		String nodeStr1 = "{\"a\" : false, \"b\" : null, \"c\" : null, \"d\" : null}";
		String nodeStr2 = "{\"a\" : null, \"b\" : [], \"c\" : null}";
		Diff comp = new Diff();
		comp.setReferenceNode(nodeStr1);
		comp.setTestNode(nodeStr2);
		comp.setTakeEmptyLikeNull(true);
		comp.executeDiff();
		List<Diff.Difference> result = comp.getResult();
		for (Diff.Difference diff : result) {
			System.out.println(diff);
		}
		assertEquals(1, result.size());
	}

	@Test
	public void testDiffArraysInObjects() throws Exception {
		System.out.println("#### testDiffArraysInObjects ...");
		String nodeStr1 = "{\"a\" : [1,2,3,4,6]}";
		String nodeStr2 = "{\"a\" : [1,2,4,5]}";
		JsonNode refNode = JsonDocument.createByJsonString(nodeStr1).getRootNode();
		JsonNode testNode = JsonDocument.createByJsonString(nodeStr2).getRootNode();
		Diff comp = new Diff();
		List<Diff.Difference> result = comp.findDifference(refNode, testNode);
		for (Diff.Difference diff : result) {
			System.out.println(diff);
		}
		assertEquals(3, result.size());
	}

	@Test
	public void testDiffArraysInObjectsApiCreated() throws Exception {
		System.out.println("#### testDiffArraysInObjectsApiCreated ...");
		String nodeStr1 = "{\"a\" : [1,2,3,4,6]}";
		String nodeStr2 = "{\"a\" : []}";
		JsonNode refNode = JsonDocument.createByJsonString(nodeStr1).getRootNode();
		JsonNode testNode = JsonDocument.createByJsonString(nodeStr2).getRootNode();
		ArrayNode arrayNode = (ArrayNode) testNode.withArray("a");
		arrayNode.add(new BigDecimal("1"));
		arrayNode.add(Long.valueOf("2"));
		arrayNode.add(4l);
		arrayNode.add(5l);
		Diff comp = new Diff();
		List<Diff.Difference> result = comp.findDifference(refNode, testNode);
		for (Diff.Difference diff : result) {
			System.out.println(diff);
		}
		assertEquals(3, result.size());
	}

	@Test
	public void testDiffArraysInObjects2() throws Exception {
		System.out.println("#### testDiffArraysInObjects2 ...");
		String nodeStr1 = "{\"a\" : [1,2,3,{\"x\": {\"y\":\"text1\"}},6]}";
		String nodeStr2 = "{\"a\" : [1,2,4,{\"x\": {\"y\":\"text2\"}}]}";
		JsonNode refNode = JsonDocument.createByJsonString(nodeStr1).getRootNode();
		JsonNode testNode = JsonDocument.createByJsonString(nodeStr2).getRootNode();
		Diff comp = new Diff();
		List<Diff.Difference> result = comp.findDifference(refNode, testNode);
		for (Diff.Difference diff : result) {
			System.out.println(diff);
		}
		assertEquals(3, result.size());
	}

	@Test
	public void testDiffArraysByKeys() throws Exception {
		System.out.println("#### testDiffArraysByKeys ...");
		String nodeStr1 = "[{\"key\":1},{\"key\":2},{\"key\":3},{\"key\":4}]";
		String nodeStr2 = "[{\"key\":1},{\"key\":3},{\"key\":2},{\"key\":4}]";
		JsonNode refNode = JsonDocument.createByJsonString(nodeStr1).getRootNode();
		JsonNode testNode = JsonDocument.createByJsonString(nodeStr2).getRootNode();
		Diff comp = new Diff();
		comp.setIgnoreArrayIndex(true);
		comp.setSortKeyAttribute("key");
		List<Diff.Difference> result = comp.findDifference(refNode, testNode);
		for (Diff.Difference diff : result) {
			System.out.println(diff);
		}
		assertEquals(0, result.size());
	}

	@Test
	public void testDiffArraysByKeys2() throws Exception {
		System.out.println("#### testDiffArraysByKeys2 ...");
		String nodeStr1 = "[{\"key\":1,\"a\":10,\"b\":\"x\"},{\"key\":2,\"a\":11,\"b\":\"y\"},{\"key\":3,\"a\":12},{\"key\":4,\"a\":13}]";
		String nodeStr2 = "[{\"key\":2,\"a\":21,\"b\":\"z\"},{\"key\":1,\"a\":10,\"b\":\"x\"},{\"key\":4,\"a\":13},{\"key\":3,\"a\":12}]";
		JsonNode refNode = JsonDocument.createByJsonString(nodeStr1).getRootNode();
		JsonNode testNode = JsonDocument.createByJsonString(nodeStr2).getRootNode();
		Diff comp = new Diff();
		comp.setIgnoreArrayIndex(true);
		comp.setSortKeyAttribute("key");
		List<Diff.Difference> result = comp.findDifference(refNode, testNode);
		for (Diff.Difference diff : result) {
			System.out.println(diff);
		}
		assertEquals(2, result.size());
	}

	@Test
	public void testDiffComplex() throws Exception {
		System.out.println("#### testDiffArraysByKeys2 ...");
		String nodeStr1 = "{\n"
			    + "  \"merge_source_product_id\" : 1371066279,\n"
			    + "  \"products\" : [ {\n"
			    + "    \"product_id\" : 1,\n"
			    + "    \"source\" : \"navi\",\n"
			    + "    \"rightsownerships\" : [ {\n"
			    + "      \"rights_ownership_id\" : 11,\n"
			    + "      \"source\" : \"navi\",\n"
			    + "      \"process_status\" : \"rights_ownership_deactivated\",\n"
			    + "      \"tu_id\" : 1156,\n"
			    + "      \"valid_from\" : \"2016-01-01\",\n"
			    + "      \"valid_to\" : \"2999-01-01\",\n"
			    + "      \"region_include\" : [ 7391, 7393, 7394, 7395, 7396 ],\n"
			    + "      \"usage_include\" : [ 10406, 10435 ]\n"
			    + "    }, \n"
			    + "    {\n"
			    + "      \"rights_ownership_id\" : 12,\n"
			    + "      \"source\" : \"navi\",\n"
			    + "      \"process_status\" : \"rights_ownership_in_conflict\",\n"
			    + "      \"tu_id\" : 1156,\n"
			    + "      \"valid_from\" : \"2016-01-01\",\n"
			    + "      \"valid_to\" : \"2999-01-01\",\n"
			    + "      \"region_include\" : [1234],\n"
			    + "      \"usage_include\" : [ 10406, 10435 ]\n"
			    + "    },\n"
			    + "    {\n"
			    + "      \"rights_ownership_id\" : 14,\n"
			    + "      \"source\" : \"navi\",\n"
			    + "      \"process_status\" : \"rights_ownership_preliminarily_verified\",\n"
			    + "      \"tu_id\" : 1156,\n"
			    + "      \"valid_from\" : \"2015-01-01\",\n"
			    + "      \"valid_to\" : \"2015-01-02\",\n"
			    + "      \"region_include\" : [7393],\n"
			    + "      \"usage_include\" : [ 10406 ]\n"
			    + "    }, \n"
			    + "    {\n"
			    + "      \"rights_ownership_id\" : 15,\n"
			    + "      \"source\" : \"navi\",\n"
			    + "      \"process_status\" : \"rights_ownership_created\",\n"
			    + "      \"tu_id\" : 1156,\n"
			    + "      \"valid_from\" : \"2016-01-01\",\n"
			    + "      \"valid_to\" : \"2999-01-01\",\n"
			    + "      \"region_include\" : [ 7391, 7393, 7394, 7395, 7396 ],\n"
			    + "      \"usage_include\" : [ 10406, 10435 ]\n"
			    + "    } \n"
			    + "    ]\n"
			    + "  }, {\n"
			    + "    \"product_id\" : 2,\n"
			    + "    \"source\" : \"core\",\n"
			    + "    \"rightsownerships\" : [ {\n"
			    + "      \"rights_ownership_id\" : 21,\n"
			    + "      \"process_status\" : \"rights_ownership_created\",\n"
			    + "      \"source\" : \"core\",\n"
			    + "      \"tu_id\" : 1156,\n"
			    + "      \"valid_from\" : \"2016-01-01\",\n"
			    + "      \"valid_to\" : \"2999-01-01\",\n"
			    + "      \"region_include\" : [ 7391, 7393, 7394, 7395, 7396 ],\n"
			    + "      \"usage_include\" : [ 10406, 10435 ]\n"
			    + "    } ]\n"
			    + "  }, {\n"
			    + "    \"product_id\" : 3,\n"
			    + "    \"source\" : \"navi\",\n"
			    + "    \"rightsownerships\" : [ {\n"
			    + "      \"rights_ownership_id\" : 31,\n"
			    + "      \"process_status\" : \"rights_ownership_created\",\n"
			    + "      \"source\" : \"navi\",\n"
			    + "      \"tu_id\" : 1156,\n"
			    + "      \"valid_from\" : \"2016-01-01\",\n"
			    + "      \"valid_to\" : \"2999-01-01\",\n"
			    + "      \"region_include\" : [ 7391, 7393, 7394, 7395, 7396 ],\n"
			    + "      \"usage_include\" : [ 10406, 10435 ]\n"
			    + "    } ]\n"
			    + "  }, {\n"
			    + "    \"product_id\" : 4,\n"
			    + "    \"source\" : \"navi\",\n"
			    + "    \"rightsownerships\" : [ {\n"
			    + "      \"rights_ownership_id\" : 41,\n"
			    + "      \"process_status\" : \"rights_ownership_created\",\n"
			    + "      \"source\" : \"navi\",\n"
			    + "      \"tu_id\" : 1156,\n"
			    + "      \"valid_from\" : \"2011-01-01\",\n"
			    + "      \"valid_to\" : \"2011-01-01\",\n"
			    + "      \"region_include\" : [ 7391, 7393, 7394, 7395, 7396 ],\n"
			    + "      \"usage_include\" : [ 10406, 10435 ]\n"
			    + "    } ]\n"
			    + "  } ]\n"
			    + "}";
		String nodeStr2 = "{\n"
			    + "  \"merge_source_product_id\" : 137106627,\n"
			    + "  \"products\" : [ {\n"
			    + "    \"product_id\" : 1,\n"
			    + "    \"source\" : \"navi\",\n"
			    + "    \"rightsownerships\" : [ {\n"
			    + "      \"rights_ownership_id\" : 11,\n"
			    + "      \"source\" : \"navi\",\n"
			    + "      \"process_status\" : \"rights_ownership_deactivated\",\n"
			    + "      \"tu_id\" : 1156,\n"
			    + "      \"valid_from\" : \"2016-01-01\",\n"
			    + "      \"valid_to\" : \"2999-01-01\",\n"
			    + "      \"region_include\" : [ 7391, 7393, 7394, 7395, 7396 ],\n"
			    + "      \"usage_include\" : [ 10406, 10435 ]\n"
			    + "    }, \n"
			    + "    {\n"
			    + "      \"rights_ownership_id\" : 12,\n"
			    + "      \"source\" : \"navi\",\n"
			    + "      \"process_status\" : \"rights_ownership_in_conflict\",\n"
			    + "      \"tu_id\" : 1156,\n"
			    + "      \"valid_from\" : \"2016-01-01\",\n"
			    + "      \"valid_to\" : \"2999-01-01\",\n"
			    + "      \"region_include\" : [1234],\n"
			    + "      \"usage_include\" : [ 10406, 10435 ]\n"
			    + "    },\n"
			    + "    {\n"
			    + "      \"rights_ownership_id\" : 14,\n"
			    + "      \"source\" : \"navi\",\n"
			    + "      \"process_status\" : \"rights_ownership_preliminarily_verified\",\n"
			    + "      \"tu_id\" : 1156,\n"
			    + "      \"valid_from\" : \"2015-01-01\",\n"
			    + "      \"valid_to\" : \"2015-01-02\",\n"
			    + "      \"region_include\" : [7393],\n"
			    + "      \"usage_include\" : [ 10406 ]\n"
			    + "    }, \n"
			    + "    {\n"
			    + "      \"rights_ownership_id\" : 15,\n"
			    + "      \"source\" : \"navi\",\n"
			    + "      \"process_status\" : \"rights_ownership_created\",\n"
			    + "      \"tu_id\" : 1156,\n"
			    + "      \"valid_from\" : \"2016-01-01\",\n"
			    + "      \"valid_to\" : \"2999-01-01\",\n"
			    + "      \"region_include\" : [ 7391, 7393, 7394, 7395, 7396 ],\n"
			    + "      \"usage_include\" : [ 10406, 10435 ]\n"
			    + "    } \n"
			    + "    ]\n"
			    + "  }, {\n"
			    + "    \"product_id\" : 2,\n"
			    + "    \"source\" : \"core\",\n"
			    + "    \"rightsownerships\" : [ {\n"
			    + "      \"rights_ownership_id\" : 21,\n"
			    + "      \"process_status\" : \"rights_ownership_created\",\n"
			    + "      \"source\" : \"core\",\n"
			    + "      \"tu_id\" : 1156,\n"
			    + "      \"valid_from\" : \"2016-01-01\",\n"
			    + "      \"valid_to\" : \"2999-01-01\",\n"
			    + "      \"region_include\" : [ 7391, 7393, 7394, 7395, 7396 ],\n"
			    + "      \"usage_include\" : [ 10406, 10435 ]\n"
			    + "    } ]\n"
			    + "  }, {\n"
			    + "    \"product_id\" : 3,\n"
			    + "    \"source\" : \"navi\",\n"
			    + "    \"rightsownerships\" : [ {\n"
			    + "      \"rights_ownership_id\" : 31,\n"
			    + "      \"process_status\" : \"rights_ownership_created\",\n"
			    + "      \"source\" : \"navi\",\n"
			    + "      \"tu_id\" : 1156,\n"
			    + "      \"valid_from\" : \"2016-01-01\",\n"
			    + "      \"valid_to\" : \"2999-01-01\",\n"
			    + "      \"region_include\" : [ 7391, 7393, 7394, 7395, 7396 ],\n"
			    + "      \"usage_include\" : [ 10406, 10435 ]\n"
			    + "    } ]\n"
			    + "  }, {\n"
			    + "    \"product_id\" : 4,\n"
			    + "    \"source\" : \"navi\",\n"
			    + "    \"rightsownerships\" : [ {\n"
			    + "      \"rights_ownership_id\" : 41,\n"
			    + "      \"process_status\" : \"rights_ownership_created\",\n"
			    + "      \"source\" : \"navi\",\n"
			    + "      \"tu_id\" : 1156,\n"
			    + "      \"valid_from\" : \"2011-01-01\",\n"
			    + "      \"valid_to\" : \"2011-01-01\",\n"
			    + "      \"region_include\" : [ 7391, 7393, 7394, 7395, 7396 ],\n"
			    + "      \"usage_include\" : [ 10406, 10435 ]\n"
			    + "    } ]\n"
			    + "  } ]\n"
			    + "}";
		JsonNode refNode = JsonDocument.createByJsonString(nodeStr1).getRootNode();
		JsonNode testNode = JsonDocument.createByJsonString(nodeStr2).getRootNode();
		Diff comp = new Diff();
		comp.setIgnoreArrayIndex(true);
		comp.setTakeEmptyLikeNull(true);
		comp.setSortKeyAttribute(null);
		comp.setReferenceNode(refNode);
		comp.setRefJsonPath(null);
		comp.setTestNode(testNode);
		comp.setTestJsonPath(null);
		comp.executeDiff();
		List<Diff.Difference> result = comp.getResult();
		for (Diff.Difference diff : result) {
			System.out.println("JsonPath=" + diff.getJsonPath());
			System.out.println("Ref-Value=" + diff.getRefValue());
			System.out.println("Test-Value=" + diff.getTestValue());
		}
		assertEquals(1, result.size());
	}

	@Test
	public void testDiffArraysTestLongerThanRef() throws Exception {
		List<Diff.Difference> result = new Diff().findDifference("[1,2]", "[9,8,7]");
		assertEquals(result.toString(), 3, result.size());
		assertEquals("$[0]", result.get(0).getJsonPath());
		assertEquals("9", result.get(0).getTestValue().toString());
		assertEquals("1", result.get(0).getRefValue().toString());
	}

	@Test
	public void testDiffArraysTestLongerThanRefIgnoreIndex() throws Exception {
		Diff comp = new Diff();
		comp.setIgnoreArrayIndex(true);
		List<Diff.Difference> result = comp.findDifference("[\"a\",\"b\"]", "[\"b\",\"a\",\"c\"]");
		assertEquals(result.toString(), 1, result.size());
		assertEquals("$[2]", result.get(0).getJsonPath());
	}

	@Test
	public void testDiffDecimalPrecision() throws Exception {
		assertEquals(1, new Diff().findDifference("{\"a\":1.23451}", "{\"a\":1.23452}").size());
		assertEquals(1, new Diff().findDifference("{\"a\":0.0001}", "{\"a\":0.0004}").size());
	}

	@Test
	public void testDiffNumbersEqualValue() throws Exception {
		assertEquals(0, new Diff().findDifference("{\"a\":1, \"b\":2.50}", "{\"a\":1.0, \"b\":2.5}").size());
	}

	@Test
	public void testDiffMissingRefPath() throws Exception {
		List<Diff.Difference> result = new Diff().findDifference("{\"a\":1}", "$.x", "{\"x\":2}", "$.x");
		assertEquals(result.toString(), 1, result.size());
		assertEquals("$", result.get(0).getJsonPath());
		assertEquals("null", result.get(0).getRefValue().toString());
		assertEquals("2", result.get(0).getTestValue().toString());
	}

	@Test
	public void testDiffMissingTestPathViaExecuteDiff() throws Exception {
		Diff comp = new Diff();
		comp.setReferenceNode("{\"x\":{\"b\":1}}");
		comp.setRefJsonPath("$.x");
		comp.setTestNode("{\"y\":{\"b\":1}}");
		comp.setTestJsonPath("$.x");
		comp.executeDiff();
		assertEquals(1, comp.getCountDifferences());
	}

	@Test
	public void testDiffBothPathsMissing() throws Exception {
		assertEquals(0, new Diff().findDifference("{\"a\":1}", "$.x", "{\"a\":2}", "$.x").size());
	}

	private JsonDocument buildDocWithFloats(float f1, float f2, Double d) throws Exception {
		// as tJSONDocOutput does it for Float and Double columns
		JsonDocument doc = new JsonDocument(false);
		ObjectNode root = (ObjectNode) doc.getRootNode();
		doc.setValue(root, "float_val", Float.valueOf(f1), false);
		ObjectNode child = (ObjectNode) doc.getNode(root, "level-1", true);
		doc.setValue(child, "float_val", Float.valueOf(f2), false);
		doc.setValue(child, "double_val", d, false);
		return doc;
	}

	@Test
	public void testDiffFloatValuesBothBuilt() throws Exception {
		JsonDocument ref = buildDocWithFloats(1.1f, 2.2f, 3.3d);
		JsonDocument test = buildDocWithFloats(1.1f, 2.2f, 3.3d);
		Diff diff = new Diff();
		diff.setReferenceNode(ref.getRootNode());
		diff.setTestNode(test.getRootNode());
		diff.executeDiff();
		for (Diff.Difference d : diff.getResult()) {
			System.out.println(d);
		}
		assertEquals(0, diff.getCountDifferences());
	}

	@Test
	public void testDiffFloatValuesBuiltAgainstParsed() throws Exception {
		JsonDocument ref = new JsonDocument("{\"float_val\":1.1,\"level-1\":{\"float_val\":2.2,\"double_val\":3.3}}");
		JsonDocument test = buildDocWithFloats(1.1f, 2.2f, 3.3d);
		Diff diff = new Diff();
		diff.setReferenceNode(ref.getRootNode());
		diff.setTestNode(test.getRootNode());
		diff.executeDiff();
		for (Diff.Difference d : diff.getResult()) {
			System.out.println(d);
		}
		assertEquals(0, diff.getCountDifferences());
		// a real difference must still be found
		test = buildDocWithFloats(1.1f, 2.3f, 3.3d);
		diff = new Diff();
		diff.setReferenceNode(ref.getRootNode());
		diff.setTestNode(test.getRootNode());
		diff.executeDiff();
		assertEquals(1, diff.getCountDifferences());
		assertEquals("$.level-1.float_val", diff.getResult().get(0).getJsonPath());
	}

}
