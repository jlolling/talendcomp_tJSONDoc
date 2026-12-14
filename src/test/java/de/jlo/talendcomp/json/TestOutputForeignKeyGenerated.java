package de.jlo.talendcomp.json;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.junit.BeforeClass;
import org.junit.Test;
import org.talend.core.model.metadata.IMetadataColumn;
import org.talend.core.model.metadata.types.JavaTypesManager;

import de.jlo.talendcomp.javajet.JavaSourceCompiler;
import de.jlo.talendcomp.javajet.JetComponent;
import de.jlo.talendcomp.javajet.mock.FakeConnection;
import de.jlo.talendcomp.javajet.mock.FakeMetadataColumn;
import de.jlo.talendcomp.javajet.mock.FakeMetadataTable;
import de.jlo.talendcomp.javajet.mock.FakeNode;
import de.jlo.talendcomp.javajet.mock.FakeProcess;

/**
 * The scenario of {@link TestOutputForeignKeyWithJobCode}, but the job code is generated from
 * the real templates of tJSONDocOpen and tJSONDocOutput (mock-talend-javajet), compiled and run.
 * A change of the templates is tested here without updating hand written code.
 *
 * <pre>
 * tJSONDocOpen_1:   new empty JSON object
 * tFixedFlowInput_1 --row1--&gt; tJSONDocOutput_1: JSON document = tJSONDocOpen_1, parent path "customers",
 *                   columns customer_id (key), name
 * tFixedFlowInput_2 --row2--&gt; tJSONDocOutput_2: JSON document = tJSONDocOutput_1, automatic parent child
 *                   relations, parent key column customer_id, parent path "orders",
 *                   columns order_id, customer_id, product
 * </pre>
 */
public class TestOutputForeignKeyGenerated {

	/**
	 * Implemented by the compiled job class. A row is an Object[] with the values in schema order.
	 */
	public interface ForeignKeyJob {

		Map<String, Object> getGlobalMap();

		void openDocument() throws Exception;

		void writeParents(List<Object[]> rows) throws Exception;

		void writeChildren(List<Object[]> rows) throws Exception;

	}

	private static Class<?> jobDieIfParentNotExists;
	private static Class<?> jobSkipIfParentNotExists;
	private ForeignKeyJob job;

	@BeforeClass
	public static void generateJobs() {
		Path components = Paths.get("src/main/components");
		JetComponent open = JetComponent.load(components.resolve("tJSONDocOpen"));
		JetComponent output = JetComponent.load(components.resolve("tJSONDocOutput"));
		jobDieIfParentNotExists = generateJob(open, output, true);
		jobSkipIfParentNotExists = generateJob(open, output, false);
	}

	private static Class<?> generateJob(JetComponent open, JetComponent output, boolean dieIfParentNotExists) {
		FakeProcess process = new FakeProcess("foreign_key_job");
		FakeNode openNode = process.addNode(open.createNode("tJSONDocOpen_1"));
		openNode.setParam("SETUP", "EMPTY_OBJECT");

		FakeMetadataTable customers = new FakeMetadataTable("customers")
				.addColumn(new FakeMetadataColumn("customer_id", "id_Integer").key(true))
				.addColumn("name", "id_String");
		FakeNode input1 = process.addNode(new FakeNode("tFixedFlowInput_1", "tFixedFlowInput")).setSchema(customers.copy("tFixedFlowInput_1"));
		FakeNode parentNode = process.addNode(output.createNode("tJSONDocOutput_1")).setSchema(customers.copy("tJSONDocOutput_1"));
		parentNode.setParam("JSON_DOCUMENT", "tJSONDocOpen_1");
		parentNode.setParam("PARENT_JSON_PATH", "\"customers\"");
		useAllColumns(parentNode, customers);
		FakeConnection.connect(input1, parentNode, "row1");

		FakeMetadataTable orders = new FakeMetadataTable("orders")
				.addColumn("order_id", "id_Integer")
				.addColumn("customer_id", "id_Integer")
				.addColumn("product", "id_String");
		FakeNode input2 = process.addNode(new FakeNode("tFixedFlowInput_2", "tFixedFlowInput")).setSchema(orders.copy("tFixedFlowInput_2"));
		FakeNode childNode = process.addNode(output.createNode("tJSONDocOutput_2")).setSchema(orders.copy("tJSONDocOutput_2"));
		childNode.setParam("JSON_DOCUMENT", "tJSONDocOutput_1");
		childNode.setParam("AUTOMATIC_PARENT_CHILD_RELATIONS", true);
		childNode.setParam("PARENT_KEY_COLUMN", "customer_id");
		childNode.setParam("PARENT_JSON_PATH", "\"orders\"");
		childNode.setParam("DIE_IF_PARENT_NOT_EXISTS", dieIfParentNotExists);
		useAllColumns(childNode, orders);
		FakeConnection.connect(input2, childNode, "row2");

		String className = "jobgen.ForeignKeyJob" + (dieIfParentNotExists ? "Die" : "Skip");
		StringBuilder src = new StringBuilder();
		src.append("package jobgen;\n");
		src.append("public class ").append(className.substring(className.indexOf('.') + 1))
				.append(" implements ").append(ForeignKeyJob.class.getCanonicalName()).append(" {\n");
		src.append("public final java.util.Map<String, Object> globalMap = new java.util.HashMap<>();\n");
		src.append("public java.util.Map<String, Object> getGlobalMap() { return globalMap; }\n");
		src.append(rowStruct("row1", customers));
		src.append(rowStruct("row2", orders));
		src.append("public void openDocument() throws Exception {\n");
		open.generateAll(openNode).values().forEach(src::append);
		src.append("}\n");
		src.append(flowMethod("writeParents", "row1", customers, output, parentNode));
		src.append(flowMethod("writeChildren", "row2", orders, output, childNode));
		src.append("}\n");
		try {
			return new JavaSourceCompiler().compile(className, src.toString());
		} catch (RuntimeException e) {
			throw new IllegalStateException(e.getMessage() + "\n----- generated job:\n" + withLineNumbers(src.toString()), e);
		}
	}

	/**
	 * Checks "Use" in the column configuration for every column (unchecked by default).
	 */
	private static void useAllColumns(FakeNode node, FakeMetadataTable table) {
		for (IMetadataColumn col : table.getListColumns()) {
			node.setSchemaTableValue("COLUMN_CONFIG", col.getLabel(), "USE", "true");
		}
	}

	/**
	 * The row class as Studio generates it (rowXStruct).
	 */
	private static String rowStruct(String connName, FakeMetadataTable table) {
		StringBuilder sb = new StringBuilder("public static class " + connName + "Struct {\n");
		for (IMetadataColumn col : table.getListColumns()) {
			sb.append("  public ").append(JavaTypesManager.getTypeToGenerate(col.getTalendType(), col.isNullable()))
					.append(' ').append(col.getLabel()).append(";\n");
		}
		return sb.append("}\n").toString();
	}

	/**
	 * begin, the main part per row (the row comes from the Object[]) and end of the component.
	 */
	private static String flowMethod(String methodName, String connName, FakeMetadataTable table, JetComponent component, FakeNode node) {
		StringBuilder sb = new StringBuilder();
		sb.append("public void ").append(methodName).append("(java.util.List<Object[]> rows) throws Exception {\n");
		sb.append(component.generate(JetComponent.BEGIN, node));
		sb.append("for (Object[] values : rows) {\n");
		sb.append(connName).append("Struct ").append(connName).append(" = new ").append(connName).append("Struct();\n");
		int i = 0;
		for (IMetadataColumn col : table.getListColumns()) {
			sb.append(connName).append('.').append(col.getLabel()).append(" = (")
					.append(JavaTypesManager.getTypeToGenerate(col.getTalendType(), true)).append(") values[").append(i++).append("];\n");
		}
		sb.append(component.generate(JetComponent.MAIN, node));
		sb.append("}\n");
		sb.append(component.generate(JetComponent.END, node));
		sb.append("}\n");
		return sb.toString();
	}

	private static String withLineNumbers(String source) {
		StringBuilder sb = new StringBuilder();
		String[] lines = source.split("\n");
		for (int i = 0; i < lines.length; i++) {
			sb.append(String.format("%4d ", i + 1)).append(lines[i]).append('\n');
		}
		return sb.toString();
	}

	private void createJob(boolean dieIfParentNotExists) throws Exception {
		Class<?> jobClass = dieIfParentNotExists ? jobDieIfParentNotExists : jobSkipIfParentNotExists;
		job = (ForeignKeyJob) jobClass.getDeclaredConstructor().newInstance();
		job.openDocument();
	}

	private static Object[] customer(Integer id, String name) {
		return new Object[] { id, name };
	}

	private static Object[] order(Integer id, Integer customerId, String product) {
		return new Object[] { id, customerId, product };
	}

	private JsonDocument getDocument() {
		return (JsonDocument) job.getGlobalMap().get("tJSONDocOpen_1");
	}

	private String getResult() throws Exception {
		return getDocument().getJsonString(false, false);
	}

	@Test
	public void testChildrenAreAddedToTheirParents() throws Exception {
		createJob(true);
		job.writeParents(Arrays.asList(customer(1, "A"), customer(2, "B")));
		// orders of customer 1 do not come in one block
		job.writeChildren(Arrays.asList(order(10, 1, "x"), order(20, 2, "y"), order(11, 1, "z")));
		String expected = "{\"customers\":["
				+ "{\"customer_id\":1,\"name\":\"A\",\"orders\":[{\"order_id\":10,\"customer_id\":1,\"product\":\"x\"},{\"order_id\":11,\"customer_id\":1,\"product\":\"z\"}]},"
				+ "{\"customer_id\":2,\"name\":\"B\",\"orders\":[{\"order_id\":20,\"customer_id\":2,\"product\":\"y\"}]}"
				+ "]}";
		assertEquals(expected, getResult());
		assertEquals(Integer.valueOf(2), job.getGlobalMap().get("tJSONDocOutput_1_NB_LINE"));
	}

	@Test
	public void testManyChildrenToOneParent() throws Exception {
		createJob(true);
		job.writeParents(Arrays.asList(customer(1, "A"), customer(2, "B"), customer(3, "C")));
		job.writeChildren(Arrays.asList(
				order(20, 2, "p20"),
				order(21, 2, "p21"),
				order(22, 2, "p22"),
				order(10, 1, "p10"),
				order(23, 2, "p23"),
				order(24, 2, "p24")));
		JsonDocument doc = getDocument();
		com.fasterxml.jackson.databind.JsonNode orders2 = doc.getNode("$.customers[1].orders");
		assertTrue("orders of customer 2 must be an array: " + orders2, orders2 != null && orders2.isArray());
		int[] expectedIds = {20, 21, 22, 23, 24};
		assertEquals(expectedIds.length, orders2.size());
		for (int i = 0; i < expectedIds.length; i++) {
			assertEquals(expectedIds[i], orders2.get(i).get("order_id").asInt());
		}
		assertEquals(1, doc.getNode("$.customers[0].orders").size());
		assertTrue(doc.getNode("$.customers[2]").has("orders") == false);
	}

	@Test
	public void testForeignKeyNotFoundDies() throws Exception {
		createJob(true);
		job.writeParents(Arrays.asList(customer(1, "A"), customer(2, "B")));
		try {
			job.writeChildren(Arrays.asList(order(10, 1, "x"), order(30, 99, "unknown")));
			fail("Missing parent for customer_id=99 must stop the job");
		} catch (Exception e) {
			String message = e.getMessage();
			assertTrue(message, message.startsWith("Foreign key not found: customer_id=99 in referenced document:\n"));
			assertEquals(getResult(), message.substring(message.indexOf('\n') + 1));
		}
	}

	@Test
	public void testForeignKeyNotFoundIsSkipped() throws Exception {
		createJob(false);
		job.writeParents(Arrays.<Object[]>asList(customer(1, "A")));
		job.writeChildren(Arrays.asList(order(30, 99, "unknown"), order(10, 1, "x")));
		assertEquals("{\"customers\":[{\"customer_id\":1,\"name\":\"A\",\"orders\":[{\"order_id\":10,\"customer_id\":1,\"product\":\"x\"}]}]}", getResult());
	}

	@Test
	public void testNoParentsDoesNotDie() throws Exception {
		createJob(true);
		job.writeParents(Arrays.<Object[]>asList());
		job.writeChildren(Arrays.<Object[]>asList(order(10, 1, "x")));
		assertEquals("{\"customers\":[]}", getResult());
	}

}
