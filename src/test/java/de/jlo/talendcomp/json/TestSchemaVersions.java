package de.jlo.talendcomp.json;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.junit.Test;

public class TestSchemaVersions {

	private static int schemaCounter = 0;

	/**
	 * @return the validation report text of JsonDocument.validate, null if valid
	 */
	private static String validate(String schema, String json) throws Exception {
		String id = "TestSchemaVersions." + (schemaCounter++);
		JsonDocument.setJsonSchema(id, schema);
		return new JsonDocument(json).validate(id);
	}

	@Test
	public void testDraft07Const() throws Exception {
		String schema = "{\"$schema\":\"http://json-schema.org/draft-07/schema#\",\"properties\":{\"a\":{\"const\":1}}}";
		assertNotNull(validate(schema, "{\"a\":2}"));
		assertNull(validate(schema, "{\"a\":1}"));
	}

	@Test
	public void testDraft06() throws Exception {
		String schema = "{\"$schema\":\"http://json-schema.org/draft-06/schema#\",\"properties\":{\"a\":{\"const\":\"x\"}}}";
		assertNotNull(validate(schema, "{\"a\":\"y\"}"));
		assertNull(validate(schema, "{\"a\":\"x\"}"));
	}

	@Test
	public void testDraft201909DependentRequired() throws Exception {
		// dependentRequired exists only since 2019-09, a draft-04 validator would ignore it
		String schema = "{\"$schema\":\"https://json-schema.org/draft/2019-09/schema\",\"dependentRequired\":{\"a\":[\"b\"]}}";
		assertNotNull(validate(schema, "{\"a\":1}"));
		assertNull(validate(schema, "{\"a\":1,\"b\":2}"));
	}

	@Test
	public void testDraft202012PrefixItems() throws Exception {
		String schema = "{\"$schema\":\"https://json-schema.org/draft/2020-12/schema\",\"prefixItems\":[{\"type\":\"integer\"},{\"type\":\"string\"}]}";
		assertNotNull(validate(schema, "[1,2]"));
		assertNull(validate(schema, "[1,\"x\"]"));
	}

	@Test
	public void testSchemaUriVariants() throws Exception {
		for (String uri : new String[] {"http://json-schema.org/draft-07/schema#", "https://json-schema.org/draft-07/schema#", "http://json-schema.org/draft-07/schema", "https://json-schema.org/draft-07/schema"}) {
			String schema = "{\"$schema\":\"" + uri + "\",\"properties\":{\"a\":{\"const\":1}}}";
			assertNotNull(uri, validate(schema, "{\"a\":2}"));
		}
	}

	@Test
	public void testWithoutSchemaAttributeIsDraft04() throws Exception {
		String schema = "{\"type\":\"object\",\"required\":[\"a\"],\"properties\":{\"a\":{\"type\":\"integer\"}}}";
		assertNotNull(validate(schema, "{}"));
		assertNotNull(validate(schema, "{\"a\":\"x\"}"));
		assertNull(validate(schema, "{\"a\":1}"));
	}

	@Test
	public void testUnknownSchemaVersionFails() throws Exception {
		try {
			validate("{\"$schema\":\"http://example.com/my-schema\",\"type\":\"object\"}", "{}");
			fail("unknown $schema must fail");
		} catch (Exception e) {
			assertTrue(e.getMessage(), e.getMessage().contains("my-schema"));
		}
	}

	@Test
	public void testSchemaValidator() throws Exception {
		SchemaValidator v = new SchemaValidator("{\"$schema\":\"http://json-schema.org/draft-07/schema#\",\"required\":[\"a\"]}");
		assertNotNull(v.validate(JsonDocument.parse("{}")));
		assertEquals(1, v.getLastValidationReport().size());
		// compiled once, used again
		assertNull(v.validate(JsonDocument.parse("{\"a\":1}")));
		assertEquals(0, v.getLastValidationReport().size());
	}

	@Test
	public void testSchemaValidatorWithUri() throws Exception {
		SchemaValidator v = new SchemaValidator("http://example.com/schemas/test.json", "{\"$schema\":\"http://json-schema.org/draft-07/schema#\",\"type\":\"array\"}");
		assertNotNull(v.validate(JsonDocument.parse("{}")));
		assertNull(v.validate(JsonDocument.parse("[]")));
	}

	@Test(expected = IllegalArgumentException.class)
	public void testSchemaValidatorEmptyContent() throws Exception {
		new SchemaValidator("  ");
	}

}
