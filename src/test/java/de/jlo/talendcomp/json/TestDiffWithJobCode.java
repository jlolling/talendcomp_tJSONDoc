package de.jlo.talendcomp.json;

import static org.junit.Assert.assertTrue;

import java.util.HashMap;
import java.util.Map;

import org.junit.Before;
import org.junit.Test;

import com.fasterxml.jackson.databind.JsonNode;

public class TestDiffWithJobCode {
	
	private Map<String, Object> globalMap = new HashMap<>();
	
	private void createDocRef() throws Exception {
		globalMap.remove("tJSONDocOpen_2_CURRENT_NODE");
		globalMap.put("tJSONDocOpen_2_COUNT_ROOT_OBJECTS", 0);
	   	try {
			Object jsonContent = "{\n" +
			"  \"level-1\" : {\n" +
			"    \"level-2\" : [ {\n" +
			"      \"id\" : \"edf\",\n" +
			"      \"level-3\" : {\n" +
			"        \"integer-value\" : 20,\n" +
			"        \"float_val\" : 1.1,\n" +
			"        \"double_val\" : 2.2,\n" +
			"        \"bigDec_value\" : 2.3,\n" +
			"        \"string_val\" : \"üöä\",\n" +
			"        \"bool_val\" : false,\n" +
			"        \"date_val\" : \"07-09-2018\",\n" +
			"        \"jsonString\" : {\n" +
			"          \"a2\" : \"v2\"\n" +
			"        },\n" +
			"        \"empty_value\" : null,\n" +
			"        \"level-4\" : [ {\n" +
			"          \"integer-value\" : 10,\n" +
			"          \"float_val\" : 1.1,\n" +
			"          \"double_val\" : 1.2,\n" +
			"          \"bigDec_value\" : 1.3,\n" +
			"          \"string_val\" : null,\n" +
			"          \"bool_val\" : true,\n" +
			"          \"date_val\" : \"01-01-2018\",\n" +
			"          \"jsonString\" : {\n" +
			"            \"a1\" : \"v1\"\n" +
			"          }\n" +
			"        }, {\n" +
			"          \"integer-value\" : 20,\n" +
			"          \"double_val\" : 2.2,\n" +
			"          \"bigDec_value\" : 2.3,\n" +
			"          \"string_val\" : \"üöä\",\n" +
			"          \"bool_val\" : false,\n" +
			"          \"date_val\" : \"01-01-2018\",\n" +
			"          \"jsonString\" : {\n" +
			"            \"a2\" : \"v2\"\n" +
			"          }\n" +
			"        }, {\n" +
			"          \"integer-value\" : 10,\n" +
			"          \"float_val\" : 1.1,\n" +
			"          \"double_val\" : 1.2,\n" +
			"          \"bigDec_value\" : 1.3,\n" +
			"          \"string_val\" : null,\n" +
			"          \"bool_val\" : true,\n" +
			"          \"date_val\" : \"01-01-2018\",\n" +
			"          \"jsonString\" : {\n" +
			"            \"a1\" : \"v1\"\n" +
			"          }\n" +
			"        }, {\n" +
			"          \"integer-value\" : 20,\n" +
			"          \"double_val\" : 2.2,\n" +
			"          \"bigDec_value\" : 2.3,\n" +
			"          \"string_val\" : \"üöä\",\n" +
			"          \"bool_val\" : false,\n" +
			"          \"date_val\" : \"01-01-2018\",\n" +
			"          \"jsonString\" : {\n" +
			"            \"a2\" : \"v2\"\n" +
			"          }\n" +
			"        } ]\n" +
			"      },\n" +
			"      \"example_array\" : [ 10, 30 ]\n" +
			"    } ]\n" +
			"  },\n" +
			"  \"root_value\" : \"root_value\"\n" +
			"}";
			de.jlo.talendcomp.json.JsonDocument tJSONDocOpen_2 = null;
			tJSONDocOpen_2 = new de.jlo.talendcomp.json.JsonDocument((String) jsonContent); 
			globalMap.put("tJSONDocOpen_2", tJSONDocOpen_2);
			globalMap.put("tJSONDocOpen_2_CURRENT_NODE", tJSONDocOpen_2.getRootNode());
			globalMap.put("tJSONDocOpen_2_CURRENT_PATH", "$");
			globalMap.put("tJSONDocOpen_2_COUNT_ROOT_OBJECTS", tJSONDocOpen_2.getCountRootObjects());	
		} catch (Exception e) {
	   		globalMap.put("tJSONDocOpen_2_ERROR_MESSAGE", e.getMessage());
	   		throw e;
		}

	}
	
	private void createDocTest() throws Exception {
		globalMap.remove("tJSONDocOpen_1_CURRENT_NODE");
		globalMap.put("tJSONDocOpen_1_COUNT_ROOT_OBJECTS", 0);
	   	try {
			String jsonContent = "{\n" +
			"  \"level-1\" : {\n" +
			"    \"level-2\" : [ {\n" +
			"      \"id\" : \"edf\",\n" +
			"      \"level-3\" : {\n" +
			"        \"integer-value\" : 20,\n" +
			"        \"float_val\" : 1.1,\n" +
			"        \"double_val\" : 2.2,\n" +
			"        \"bigDec_value\" : 2.3,\n" +
			"        \"string_val\" : \"üöä\",\n" +
			"        \"bool_val\" : false,\n" +
			"        \"date_val\" : \"07-09-2018\",\n" +
			"        \"jsonString\" : {\n" +
			"          \"a2\" : \"v2\"\n" +
			"        },\n" +
			"        \"empty_value\" : null,\n" +
			"        \"level-4\" : [ {\n" +
			"          \"integer-value\" : 10,\n" +
			"          \"float_val\" : 1.1,\n" +
			"          \"double_val\" : 1.2,\n" +
			"          \"bigDec_value\" : 1.3,\n" +
			"          \"string_val\" : null,\n" +
			"          \"bool_val\" : true,\n" +
			"          \"date_val\" : \"01-01-2018\",\n" +
			"          \"jsonString\" : {\n" +
			"            \"a1\" : \"v1\"\n" +
			"          }\n" +
			"        }, {\n" +
			"          \"integer-value\" : 20,\n" +
			"          \"double_val\" : 2.2,\n" +
			"          \"bigDec_value\" : 2.3,\n" +
			"          \"string_val\" : \"üöä\",\n" +
			"          \"bool_val\" : false,\n" +
			"          \"date_val\" : \"01-01-2018\",\n" +
			"          \"jsonString\" : {\n" +
			"            \"a2\" : \"v2\"\n" +
			"          }\n" +
			"        }, {\n" +
			"          \"integer-value\" : 10,\n" +
			"          \"float_val\" : 1.1,\n" +
			"          \"double_val\" : 1.2,\n" +
			"          \"bigDec_value\" : 1.3,\n" +
			"          \"string_val\" : null,\n" +
			"          \"bool_val\" : true,\n" +
			"          \"date_val\" : \"01-01-2018\",\n" +
			"          \"jsonString\" : {\n" +
			"            \"a1\" : \"v1\"\n" +
			"          }\n" +
			"        }, {\n" +
			"          \"integer-value\" : 20,\n" +
			"          \"double_val\" : 2.2,\n" +
			"          \"bigDec_value\" : 2.3,\n" +
			"          \"string_val\" : \"üöä\",\n" +
			"          \"bool_val\" : false,\n" +
			"          \"date_val\" : \"01-01-2018\",\n" +
			"          \"jsonString\" : {\n" +
			"            \"a2\" : \"v2\"\n" +
			"          }\n" +
			"        } ]\n" +
			"      },\n" +
			"      \"example_array\" : [ 10, 30 ]\n" +
			"    } ]\n" +
			"  },\n" +
			"  \"root_value\" : \"root_value\"\n" +
			"}";
			de.jlo.talendcomp.json.JsonDocument tJSONDocOpen_1 = null;
			tJSONDocOpen_1 = new de.jlo.talendcomp.json.JsonDocument((String) jsonContent); 
			globalMap.put("tJSONDocOpen_1", tJSONDocOpen_1);
			globalMap.put("tJSONDocOpen_1_CURRENT_NODE", tJSONDocOpen_1.getRootNode());
			globalMap.put("tJSONDocOpen_1_CURRENT_PATH", "$");
			globalMap.put("tJSONDocOpen_1_COUNT_ROOT_OBJECTS", tJSONDocOpen_1.getCountRootObjects());	
		} catch (Exception e) {
	   		globalMap.put("tJSONDocOpen_1_ERROR_MESSAGE", e.getMessage());
	   		throw e;
		}		
	}
	
	public class Row9 {
		String JSON_PATH;
		JsonNode REF_VALUE_NODE;
		String REF_VALUE_STRING;
		JsonNode TEST_VALUE_NODE;
		String TEST_VALUE_STRING;
		Boolean TYPE_MISMATCH;
		
		public String toString() {
			return "JSON_PATH=" + JSON_PATH + ": REF_VALUE_STRING=" + REF_VALUE_STRING + " <> TEST_VALUE_STRING=" + TEST_VALUE_STRING + ", TYPE_MISMATCH=" + TYPE_MISMATCH;
		}
	}
	
	@Before
	public void createDocuments() throws Exception {
		createDocRef();
		createDocTest();
	}
	
	@Test
	public void testRunDiff() throws Exception {
		Row9 row9 = new Row9();
		de.jlo.talendcomp.json.ops.Diff tJSONDocDiff_1 = new de.jlo.talendcomp.json.ops.Diff();
		tJSONDocDiff_1.setTakeEmptyLikeNull(false);
		tJSONDocDiff_1.setIgnoreArrayIndex(false);
		tJSONDocDiff_1.setSortKeyAttribute(null);
		tJSONDocDiff_1.setReferenceNode((com.fasterxml.jackson.databind.JsonNode) globalMap.get("tJSONDocOpen_2_CURRENT_NODE"));
		tJSONDocDiff_1.setRefJsonPath(null);
		tJSONDocDiff_1.setTestNode((com.fasterxml.jackson.databind.JsonNode) globalMap.get("tJSONDocOpen_1_CURRENT_NODE"));
		tJSONDocDiff_1.setTestJsonPath(null);
		try {
			tJSONDocDiff_1.executeDiff();
			globalMap.put("tJSONDocDiff_1_COUNT_DIFFERENCES", tJSONDocDiff_1.getCountDifferences());
		} catch (Exception e) {
			globalMap.put("tJSONDocDiff_1_ERROR_MESSAGE", e.getMessage());
			throw e;
		}
		int countDiffs = 0;
		for (de.jlo.talendcomp.json.ops.Diff.Difference diff : tJSONDocDiff_1.getResult()) {
			globalMap.put("tJSONDocDiff_1_CURRENT_NODE", diff.getRefValue());
			globalMap.put("tJSONDocDiff_1_CURRENT_PATH", diff.getJsonPath());
			globalMap.put("tJSONDocDiff_1_REF_VALUE_NODE", diff.getRefValue());
			globalMap.put("tJSONDocDiff_1_TEST_VALUE_NODE", diff.getTestValue());
			row9.JSON_PATH = diff.getJsonPath();
			row9.REF_VALUE_NODE = diff.getRefValue();
			if (row9.REF_VALUE_NODE != null) {
				row9.REF_VALUE_STRING = row9.REF_VALUE_NODE.toString();
			} else {
				row9.REF_VALUE_STRING = null; 
			}
			row9.TEST_VALUE_NODE = diff.getTestValue();
			if (row9.TEST_VALUE_NODE != null) {
				row9.TEST_VALUE_STRING = row9.TEST_VALUE_NODE.toString();
			} else {
				row9.TEST_VALUE_STRING = null;
			}
			row9.TYPE_MISMATCH = diff.isTypeMismatch();
			countDiffs++;
			System.out.println(row9);
		}
		assertTrue("Found difference wher no should be", countDiffs == 0);
	}

}
