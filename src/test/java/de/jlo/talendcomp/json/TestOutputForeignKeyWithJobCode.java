package de.jlo.talendcomp.json;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.Before;
import org.junit.Test;

/**
 * Runs the code that tJSONDocOpen and tJSONDocOutput generate for a parent-child relation
 * by foreign key ("Automatic parent child relations"):
 *
 * tJSONDocOpen_1:   new empty JSON object
 * tJSONDocOutput_1: JSON document = tJSONDocOpen_1, parent path "customers", ARRAY_OF_OBJECTS,
 *                   columns customer_id (key), name
 * tJSONDocOutput_2: JSON document = tJSONDocOutput_1, automatic parent child relations,
 *                   parent key column customer_id, parent path "orders", ARRAY_OF_OBJECTS,
 *                   columns order_id, customer_id, product
 */
public class TestOutputForeignKeyWithJobCode {

	private Map<String, Object> globalMap = new HashMap<>();

	public static class Row1 {
		Integer customer_id;
		String name;

		Row1(Integer customer_id, String name) {
			this.customer_id = customer_id;
			this.name = name;
		}
	}

	public static class Row2 {
		Integer order_id;
		Integer customer_id;
		String product;

		Row2(Integer order_id, Integer customer_id, String product) {
			this.order_id = order_id;
			this.customer_id = customer_id;
			this.product = product;
		}
	}

	@Before
	public void createDocument() throws Exception {
		// tJSONDocOpen_1: create a new object
		de.jlo.talendcomp.json.JsonDocument tJSONDocOpen_1 = new de.jlo.talendcomp.json.JsonDocument(false);
		globalMap.put("tJSONDocOpen_1", tJSONDocOpen_1);
		globalMap.put("tJSONDocOpen_1_CURRENT_NODE", tJSONDocOpen_1.getRootNode());
		globalMap.put("tJSONDocOpen_1_CURRENT_PATH", "$");
	}

	/**
	 * tJSONDocOutput_1 (begin, main per row, end)
	 */
	private void runParent(List<Row1> rows) throws Exception {
		// ---- begin
		globalMap.remove("tJSONDocOutput_1_CURRENT_NODE");
		globalMap.remove("tJSONDocOutput_1_CURRENT_PATH");
		globalMap.put("tJSONDocOutput_1_NB_LINE", 0);
		java.util.Map<Object, com.fasterxml.jackson.databind.JsonNode> keyMap_tJSONDocOutput_1 = new java.util.HashMap<Object, com.fasterxml.jackson.databind.JsonNode>();
		globalMap.put("keyMap_tJSONDocOutput_1", keyMap_tJSONDocOutput_1);
		de.jlo.talendcomp.json.JsonDocument tJSONDocOutput_1 = (de.jlo.talendcomp.json.JsonDocument) globalMap.get("tJSONDocOpen_1");
		if (tJSONDocOutput_1 != null && globalMap.get("tJSONDocOpen_1_CURRENT_NODE") != null && globalMap.get("entryNode_tJSONDocOutput_1") == null && false == false) {
			try {
				globalMap.put("tJSONDocOutput_1", tJSONDocOutput_1);
				String jsonPath = "customers";
				String path = null;
				if (jsonPath != null && jsonPath.isEmpty() == false) {
					if (jsonPath.startsWith("$")) {
						path = jsonPath;
					} else if (".".equals(jsonPath)) {
						path = (String) globalMap.get("tJSONDocOpen_1_CURRENT_PATH");
					} else {
						path = (String) globalMap.get("tJSONDocOpen_1_CURRENT_PATH") + "." + jsonPath;
					}
				} else {
					path = (String) globalMap.get("tJSONDocOpen_1_CURRENT_PATH");
				}
				globalMap.put("tJSONDocOutput_1_CURRENT_PATH", path);
				tJSONDocOutput_1.setCurrentPath(path);
				com.fasterxml.jackson.databind.JsonNode entryNode_tJSONDocOutput_1 = (com.fasterxml.jackson.databind.JsonNode) globalMap.get("tJSONDocOpen_1_CURRENT_NODE");
				globalMap.put("entryNode_tJSONDocOutput_1", entryNode_tJSONDocOutput_1);
				if (".".equals(jsonPath) == false) {
					if (jsonPath == null) {
						jsonPath = "[" + Integer.MAX_VALUE + "]";
					} else if (jsonPath.endsWith("]") == false) {
						jsonPath = jsonPath + "[" + Integer.MAX_VALUE + "]";
					}
				}
				com.fasterxml.jackson.databind.JsonNode node = tJSONDocOutput_1.getNode(entryNode_tJSONDocOutput_1, jsonPath, true);
				com.fasterxml.jackson.databind.node.ArrayNode parentNode_tJSONDocOutput_1 = null;
				if (node instanceof com.fasterxml.jackson.databind.node.ArrayNode) {
					parentNode_tJSONDocOutput_1 = (com.fasterxml.jackson.databind.node.ArrayNode) node;
					globalMap.put("parent_node_tJSONDocOutput_1", parentNode_tJSONDocOutput_1);
				} else if (node instanceof com.fasterxml.jackson.databind.node.ObjectNode) {
					throw new Exception(path + ": Actually an ArrayNode is expected, but there is already an ObjectNode at the path: " + jsonPath + ". Got node: " + node);
				} else {
					throw new Exception(path + ": Actually an ArrayNode is expected, but there is " + node + " at the path: " + jsonPath + ". Got node: " + node);
				}
			} catch (Exception e) {
				globalMap.put("tJSONDocOutput_1_ERROR_MESSAGE", e.getMessage());
				throw e;
			}
		}
		for (Row1 row1 : rows) {
			// ---- main
			com.fasterxml.jackson.databind.JsonNode entryNode_tJSONDocOutput_1 = (com.fasterxml.jackson.databind.JsonNode) globalMap.get("tJSONDocOpen_1_CURRENT_NODE");
			if (entryNode_tJSONDocOutput_1 != null) {
				String jsonPath = "customers";
				String path = null;
				if (jsonPath != null && jsonPath.isEmpty() == false) {
					if (jsonPath.startsWith("$")) {
						path = jsonPath;
					} else if (".".equals(jsonPath)) {
						path = (String) globalMap.get("tJSONDocOpen_1_CURRENT_PATH");
					} else {
						path = (String) globalMap.get("tJSONDocOpen_1_CURRENT_PATH") + "." + jsonPath;
					}
				} else {
					path = (String) globalMap.get("tJSONDocOpen_1_CURRENT_PATH");
				}
				if (globalMap.get("entryNode_tJSONDocOutput_1") == null
					|| (path.equals(globalMap.get("tJSONDocOutput_1_CURRENT_PATH")) == false)
					|| (globalMap.get("entryNode_tJSONDocOutput_1") != entryNode_tJSONDocOutput_1)) {
					try {
						tJSONDocOutput_1 = (de.jlo.talendcomp.json.JsonDocument) globalMap.get("tJSONDocOpen_1");
						globalMap.put("tJSONDocOutput_1", tJSONDocOutput_1);
						globalMap.put("entryNode_tJSONDocOutput_1", entryNode_tJSONDocOutput_1);
						globalMap.put("tJSONDocOutput_1_CURRENT_PATH", path);
						tJSONDocOutput_1.setCurrentPath(path);
						if (".".equals(jsonPath) == false) {
							if (jsonPath == null) {
								jsonPath = "[" + Integer.MAX_VALUE + "]";
							} else if (jsonPath.endsWith("]") == false) {
								jsonPath = jsonPath + "[" + Integer.MAX_VALUE + "]";
							}
						}
						com.fasterxml.jackson.databind.JsonNode node = tJSONDocOutput_1.getNode(entryNode_tJSONDocOutput_1, jsonPath, true);
						com.fasterxml.jackson.databind.node.ArrayNode parentNode_tJSONDocOutput_1 = null;
						if (node instanceof com.fasterxml.jackson.databind.node.ArrayNode) {
							parentNode_tJSONDocOutput_1 = (com.fasterxml.jackson.databind.node.ArrayNode) node;
						} else if (node instanceof com.fasterxml.jackson.databind.node.ObjectNode) {
							throw new Exception(path + ": ArrayNode is expected, but there is already an ObjectNode at the path: " + jsonPath + ". Got node: " + node);
						} else {
							throw new Exception(path + ": ArrayNode is expected, but there is " + node + " at the path: " + jsonPath + ". Got node: " + node);
						}
						globalMap.put("parent_node_tJSONDocOutput_1", parentNode_tJSONDocOutput_1);
						globalMap.put("tJSONDocOutput_1_NB_LINE", 0);
					} catch (Exception e) {
						globalMap.put("tJSONDocOutput_1_ERROR_MESSAGE", e.getMessage());
						throw e;
					}
				}
				try {
					com.fasterxml.jackson.databind.JsonNode node = (com.fasterxml.jackson.databind.JsonNode) globalMap.get("parent_node_tJSONDocOutput_1");
					com.fasterxml.jackson.databind.node.ArrayNode parentNode = null;
					if (node instanceof com.fasterxml.jackson.databind.node.ArrayNode) {
						parentNode = (com.fasterxml.jackson.databind.node.ArrayNode) node;
					} else if (node instanceof com.fasterxml.jackson.databind.node.ObjectNode) {
						throw new Exception(globalMap.get("tJSONDocOutput_1_CURRENT_PATH") + ": Actually as parent an ArrayNode is expected, but there is already an ObjectNode: " + node + ". Check the configuration.");
					} else {
						throw new Exception(globalMap.get("tJSONDocOutput_1_CURRENT_PATH") + ": Actually as parent an ArrayNode is expected, but there is anything else (or null): " + node + ". Check the configuration.");
					}
					com.fasterxml.jackson.databind.node.ObjectNode currentNode_tJSONDocOutput_1 = parentNode.addObject();
					// memorise the key + node
					keyMap_tJSONDocOutput_1.put(row1.customer_id, currentNode_tJSONDocOutput_1);
					{
						String fieldName = "";
						if (fieldName == null || fieldName.trim().isEmpty()) {
							fieldName = "customer_id";
						}
						tJSONDocOutput_1.setValue(currentNode_tJSONDocOutput_1, fieldName, row1.customer_id, false);
					}
					globalMap.put("tJSONDocOutput_1.customer_id", row1.customer_id);
					// memorise the key + node
					keyMap_tJSONDocOutput_1.put(row1.customer_id, currentNode_tJSONDocOutput_1);
					{
						String fieldName = "";
						if (fieldName == null || fieldName.trim().isEmpty()) {
							fieldName = "name";
						}
						tJSONDocOutput_1.setValue(currentNode_tJSONDocOutput_1, fieldName, row1.name, false);
					}
					globalMap.put("tJSONDocOutput_1.name", row1.name);
					globalMap.put("tJSONDocOutput_1_CURRENT_NODE", currentNode_tJSONDocOutput_1);
					Integer counter_tJSONDocOutput_1 = (Integer) globalMap.get("tJSONDocOutput_1_NB_LINE");
					globalMap.put("tJSONDocOutput_1_NB_LINE", counter_tJSONDocOutput_1.intValue() + 1);
				} catch (Exception e) {
					globalMap.put("tJSONDocOutput_1_ERROR_MESSAGE", e.getMessage());
					throw e;
				}
			} else {
				throw new Exception("The referenced current document from component: tJSONDocOpen_1 is null. Please check the job structur!");
			}
		}
		// ---- end
		globalMap.remove("entryNode_tJSONDocOutput_1");
		globalMap.put("tJSONDocOutput_1_KEYS_AS_SQL_IN_CLAUSE", de.jlo.talendcomp.json.Util.buildSQLInClause(keyMap_tJSONDocOutput_1.keySet(), null));
	}

	/**
	 * tJSONDocOutput_2 (begin, main per row, end)
	 * @param dieIfParentDoesNotExist stands for the option "Die if parent does not exist":
	 *   the generated code contains the throw only if the option is checked
	 */
	private void runChild(List<Row2> rows, boolean dieIfParentDoesNotExist) throws Exception {
		// ---- begin
		globalMap.remove("tJSONDocOutput_2_CURRENT_NODE");
		globalMap.remove("tJSONDocOutput_2_CURRENT_PATH");
		globalMap.put("tJSONDocOutput_2_NB_LINE", 0);
		java.util.Map<Object, com.fasterxml.jackson.databind.JsonNode> keyMap_tJSONDocOutput_2 = new java.util.HashMap<Object, com.fasterxml.jackson.databind.JsonNode>();
		globalMap.put("keyMap_tJSONDocOutput_2", keyMap_tJSONDocOutput_2);
		de.jlo.talendcomp.json.JsonDocument tJSONDocOutput_2 = (de.jlo.talendcomp.json.JsonDocument) globalMap.get("tJSONDocOutput_1");
		// the initialisation in begin is skipped with automatic parent child relations (condition ends with true == false)
		for (Row2 row2 : rows) {
			// ---- main
			@SuppressWarnings("unchecked")
			java.util.Map<Object, com.fasterxml.jackson.databind.JsonNode> parentkeyMap_tJSONDocOutput_2 = (java.util.Map<Object, com.fasterxml.jackson.databind.JsonNode>) globalMap.get("keyMap_tJSONDocOutput_1");
			com.fasterxml.jackson.databind.JsonNode entryNode_tJSONDocOutput_2 = null;
			if (parentkeyMap_tJSONDocOutput_2 != null) {
				// because of the foreign key releation we add our current values to this node referenced by the foreign key
				entryNode_tJSONDocOutput_2 = (com.fasterxml.jackson.databind.JsonNode) parentkeyMap_tJSONDocOutput_2.get(row2.customer_id);
			} else {
				throw new Exception("No parent key map available. Take care you have referenced the correct tJSONDocOutput component.");
			}
			if (entryNode_tJSONDocOutput_2 != null) {
				String jsonPath = "orders";
				String path = null;
				if (jsonPath != null && jsonPath.isEmpty() == false) {
					if (jsonPath.startsWith("$")) {
						path = jsonPath;
					} else if (".".equals(jsonPath)) {
						path = (String) globalMap.get("tJSONDocOutput_1_CURRENT_PATH");
					} else {
						path = (String) globalMap.get("tJSONDocOutput_1_CURRENT_PATH") + "." + jsonPath;
					}
				} else {
					path = (String) globalMap.get("tJSONDocOutput_1_CURRENT_PATH");
				}
				if (globalMap.get("entryNode_tJSONDocOutput_2") == null
					|| (path.equals(globalMap.get("tJSONDocOutput_2_CURRENT_PATH")) == false)
					|| (globalMap.get("entryNode_tJSONDocOutput_2") != entryNode_tJSONDocOutput_2)) {
					try {
						tJSONDocOutput_2 = (de.jlo.talendcomp.json.JsonDocument) globalMap.get("tJSONDocOutput_1");
						globalMap.put("tJSONDocOutput_2", tJSONDocOutput_2);
						globalMap.put("entryNode_tJSONDocOutput_2", entryNode_tJSONDocOutput_2);
						globalMap.put("tJSONDocOutput_2_CURRENT_PATH", path);
						tJSONDocOutput_2.setCurrentPath(path);
						if (".".equals(jsonPath) == false) {
							if (jsonPath == null) {
								jsonPath = "[" + Integer.MAX_VALUE + "]";
							} else if (jsonPath.endsWith("]") == false) {
								jsonPath = jsonPath + "[" + Integer.MAX_VALUE + "]";
							}
						}
						com.fasterxml.jackson.databind.JsonNode node = tJSONDocOutput_2.getNode(entryNode_tJSONDocOutput_2, jsonPath, true);
						com.fasterxml.jackson.databind.node.ArrayNode parentNode_tJSONDocOutput_2 = null;
						if (node instanceof com.fasterxml.jackson.databind.node.ArrayNode) {
							parentNode_tJSONDocOutput_2 = (com.fasterxml.jackson.databind.node.ArrayNode) node;
						} else if (node instanceof com.fasterxml.jackson.databind.node.ObjectNode) {
							throw new Exception(path + ": ArrayNode is expected, but there is already an ObjectNode at the path: " + jsonPath + ". Got node: " + node);
						} else {
							throw new Exception(path + ": ArrayNode is expected, but there is " + node + " at the path: " + jsonPath + ". Got node: " + node);
						}
						globalMap.put("parent_node_tJSONDocOutput_2", parentNode_tJSONDocOutput_2);
						globalMap.put("tJSONDocOutput_2_NB_LINE", 0);
					} catch (Exception e) {
						globalMap.put("tJSONDocOutput_2_ERROR_MESSAGE", e.getMessage());
						throw e;
					}
				}
				try {
					com.fasterxml.jackson.databind.JsonNode node = (com.fasterxml.jackson.databind.JsonNode) globalMap.get("parent_node_tJSONDocOutput_2");
					com.fasterxml.jackson.databind.node.ArrayNode parentNode = null;
					if (node instanceof com.fasterxml.jackson.databind.node.ArrayNode) {
						parentNode = (com.fasterxml.jackson.databind.node.ArrayNode) node;
					} else if (node instanceof com.fasterxml.jackson.databind.node.ObjectNode) {
						throw new Exception(globalMap.get("tJSONDocOutput_2_CURRENT_PATH") + ": Actually as parent an ArrayNode is expected, but there is already an ObjectNode: " + node + ". Check the configuration.");
					} else {
						throw new Exception(globalMap.get("tJSONDocOutput_2_CURRENT_PATH") + ": Actually as parent an ArrayNode is expected, but there is anything else (or null): " + node + ". Check the configuration.");
					}
					com.fasterxml.jackson.databind.node.ObjectNode currentNode_tJSONDocOutput_2 = parentNode.addObject();
					{
						String fieldName = "";
						if (fieldName == null || fieldName.trim().isEmpty()) {
							fieldName = "order_id";
						}
						tJSONDocOutput_2.setValue(currentNode_tJSONDocOutput_2, fieldName, row2.order_id, false);
					}
					globalMap.put("tJSONDocOutput_2.order_id", row2.order_id);
					{
						String fieldName = "";
						if (fieldName == null || fieldName.trim().isEmpty()) {
							fieldName = "customer_id";
						}
						tJSONDocOutput_2.setValue(currentNode_tJSONDocOutput_2, fieldName, row2.customer_id, false);
					}
					globalMap.put("tJSONDocOutput_2.customer_id", row2.customer_id);
					{
						String fieldName = "";
						if (fieldName == null || fieldName.trim().isEmpty()) {
							fieldName = "product";
						}
						tJSONDocOutput_2.setValue(currentNode_tJSONDocOutput_2, fieldName, row2.product, false);
					}
					globalMap.put("tJSONDocOutput_2.product", row2.product);
					globalMap.put("tJSONDocOutput_2_CURRENT_NODE", currentNode_tJSONDocOutput_2);
					Integer counter_tJSONDocOutput_2 = (Integer) globalMap.get("tJSONDocOutput_2_NB_LINE");
					globalMap.put("tJSONDocOutput_2_NB_LINE", counter_tJSONDocOutput_2.intValue() + 1);
				} catch (Exception e) {
					globalMap.put("tJSONDocOutput_2_ERROR_MESSAGE", e.getMessage());
					throw e;
				}
			} else {
				if (dieIfParentDoesNotExist) {
					if (globalMap.get("tJSONDocOutput_1_NB_LINE") != null && ((Integer) globalMap.get("tJSONDocOutput_1_NB_LINE")) > 0) {
						// we had records for parents but did not found the right one... sorry
						throw new Exception("Foreign key not found: customer_id=" + row2.customer_id + " in referenced document:\n" + globalMap.get("tJSONDocOutput_1"));
					}
				}
			}
		}
		// ---- end
		globalMap.remove("entryNode_tJSONDocOutput_2");
		globalMap.put("tJSONDocOutput_2_KEYS_AS_SQL_IN_CLAUSE", de.jlo.talendcomp.json.Util.buildSQLInClause(keyMap_tJSONDocOutput_2.keySet(), null));
	}

	private String getResult() throws Exception {
		return ((JsonDocument) globalMap.get("tJSONDocOpen_1")).getJsonString(false, false);
	}

	@Test
	public void testChildrenAreAddedToTheirParents() throws Exception {
		runParent(Arrays.asList(new Row1(1, "A"), new Row1(2, "B")));
		// orders of customer 1 do not come in one block
		runChild(Arrays.asList(new Row2(10, 1, "x"), new Row2(20, 2, "y"), new Row2(11, 1, "z")), true);
		String expected = "{\"customers\":["
				+ "{\"customer_id\":1,\"name\":\"A\",\"orders\":[{\"order_id\":10,\"customer_id\":1,\"product\":\"x\"},{\"order_id\":11,\"customer_id\":1,\"product\":\"z\"}]},"
				+ "{\"customer_id\":2,\"name\":\"B\",\"orders\":[{\"order_id\":20,\"customer_id\":2,\"product\":\"y\"}]}"
				+ "]}";
		assertEquals(expected, getResult());
		assertEquals(" in (1,2) ", globalMap.get("tJSONDocOutput_1_KEYS_AS_SQL_IN_CLAUSE"));
	}

	@Test
	public void testManyChildrenToOneParent() throws Exception {
		runParent(Arrays.asList(new Row1(1, "A"), new Row1(2, "B"), new Row1(3, "C")));
		runChild(Arrays.asList(
				// 3 orders of customer 2 in one block
				new Row2(20, 2, "p20"),
				new Row2(21, 2, "p21"),
				new Row2(22, 2, "p22"),
				// one order for customer 1 in between
				new Row2(10, 1, "p10"),
				// 2 more orders of customer 2 after the switch to customer 1
				new Row2(23, 2, "p23"),
				new Row2(24, 2, "p24")), true);
		System.out.println(((JsonDocument) globalMap.get("tJSONDocOpen_1")).getJsonString(true, false));
		JsonDocument doc = (JsonDocument) globalMap.get("tJSONDocOpen_1");
		// customer 2 gets all 5 orders in one array, in the order of the rows
		com.fasterxml.jackson.databind.JsonNode orders2 = doc.getNode("$.customers[1].orders");
		assertTrue("orders of customer 2 must be an array: " + orders2, orders2 != null && orders2.isArray());
		assertEquals(5, orders2.size());
		int[] expectedIds = {20, 21, 22, 23, 24};
		for (int i = 0; i < expectedIds.length; i++) {
			assertEquals(expectedIds[i], orders2.get(i).get("order_id").asInt());
			assertEquals(2, orders2.get(i).get("customer_id").asInt());
			assertEquals("p" + expectedIds[i], orders2.get(i).get("product").asText());
		}
		// customer 1 gets only its own order
		com.fasterxml.jackson.databind.JsonNode orders1 = doc.getNode("$.customers[0].orders");
		assertEquals(1, orders1.size());
		assertEquals(10, orders1.get(0).get("order_id").asInt());
		// customer 3 has no orders, so no orders array is created
		assertTrue(doc.getNode("$.customers[2]").has("orders") == false);
		// the customers themselves are unchanged
		assertEquals(3, doc.getNode("$.customers").size());
		assertEquals("B", doc.getNode("$.customers[1].name").asText());
	}

	@Test
	public void testForeignKeyNotFoundDies() throws Exception {
		runParent(Arrays.asList(new Row1(1, "A"), new Row1(2, "B")));
		try {
			runChild(Arrays.asList(new Row2(10, 1, "x"), new Row2(30, 99, "unknown")), true);
			fail("Missing parent for customer_id=99 must stop the job");
		} catch (Exception e) {
			String message = e.getMessage();
			System.out.println(message);
			assertTrue(message, message.startsWith("Foreign key not found: customer_id=99 in referenced document:\n"));
			// the message contains the referenced document with the rows written so far
			String document = message.substring(message.indexOf('\n') + 1);
			assertEquals(getResult(), document);
			assertTrue(document, document.contains("\"order_id\":10"));
		}
	}

	@Test
	public void testForeignKeyNotFoundIsSkipped() throws Exception {
		runParent(Arrays.asList(new Row1(1, "A")));
		runChild(Arrays.asList(new Row2(30, 99, "unknown"), new Row2(10, 1, "x")), false);
		assertEquals("{\"customers\":[{\"customer_id\":1,\"name\":\"A\",\"orders\":[{\"order_id\":10,\"customer_id\":1,\"product\":\"x\"}]}]}", getResult());
	}

	@Test
	public void testNoParentsDoesNotDie() throws Exception {
		// without any parent record there is nothing to attach to, the generated code does not stop the job
		runParent(Arrays.<Row1>asList());
		runChild(Arrays.asList(new Row2(10, 1, "x")), true);
		assertEquals("{\"customers\":[]}", getResult());
	}

}
