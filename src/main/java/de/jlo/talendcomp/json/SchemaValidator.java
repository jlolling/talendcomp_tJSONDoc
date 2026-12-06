/**
 * Copyright 2023 Jan Lolling jan.lolling@gmail.com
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

import java.net.URI;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import com.fasterxml.jackson.databind.JsonNode;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SpecVersion.VersionFlag;
import com.networknt.schema.SpecVersionDetector;
import com.networknt.schema.ValidationMessage;

public class SchemaValidator {

	private final String uriString;
	private final String schemaContent;
	private volatile JsonSchema schema = null;
	private Set<ValidationMessage> lastValidationReport = new HashSet<>();
	private static final Map<VersionFlag, JsonSchemaFactory> schemaFactoryMap = new ConcurrentHashMap<>();

	/**
	 * @param uri the base uri of the schema to resolve relative references, can be null
	 * @param schemaContent the json schema as text
	 */
	public SchemaValidator(String uri, String schemaContent) {
		if (schemaContent == null || schemaContent.trim().isEmpty()) {
			throw new IllegalArgumentException("schemaContent cannot be null or empty");
		}
		this.uriString = uri;
		this.schemaContent = schemaContent;
	}

	public SchemaValidator(String schemaContent) {
		this(null, schemaContent);
	}

	/**
	 * Build a summary text from the report.
	 * @param report
	 * @return the text or null if the report is empty
	 */
	public static String buildValidationReportText(Set<ValidationMessage> report) {
		if (report.isEmpty()) {
			return null;
		} else {
			StringBuilder text = new StringBuilder();
			text.append("JSON schema validation found " + report.size() + " problems");
			text.append("\n");
			for (ValidationMessage m : report) {
				text.append(m.getMessage());
				text.append("\n");
			}
			return text.toString();
		}
	}

	/**
	 * Returns the factory fitting to the version in the attribute $schema
	 * (draft-04, draft-06, draft-07, 2019-09, 2020-12; http or https, with or without trailing #).
	 * A schema without $schema is handled as draft-04.
	 * @param schemaNode the schema
	 * @return the factory
	 * @throws Exception if the $schema value is not a known schema version
	 */
	public static JsonSchemaFactory getJsonSchemaFactoryInstance(JsonNode schemaNode) throws Exception {
		if (schemaNode == null) {
			throw new IllegalArgumentException("schemaNode cannot be null");
		}
		VersionFlag version = SpecVersionDetector.detectOptionalVersion(schemaNode).orElse(VersionFlag.V4);
		return schemaFactoryMap.computeIfAbsent(version, JsonSchemaFactory::getInstance);
	}

	/**
	 * @return the compiled schema, it will be compiled only once
	 * @throws Exception if the schema content cannot be parsed or compiled
	 */
	public JsonSchema getSchema() throws Exception {
		JsonSchema s = schema;
		if (s == null) {
			JsonNode schemaNode = JsonDocument.parse(schemaContent);
			JsonSchemaFactory factory = getJsonSchemaFactoryInstance(schemaNode);
			if (uriString != null && uriString.trim().isEmpty() == false) {
				s = factory.getSchema(new URI(uriString.trim()), schemaNode);
			} else {
				s = factory.getSchema(schemaNode);
			}
			schema = s;
		}
		return s;
	}

	/**
	 * validates the given content against the schema
	 * @param contentNode the json to validate
	 * @return the report text or null if no problems found
	 * @throws Exception in case the validation technically fails
	 */
	public String validate(JsonNode contentNode) throws Exception {
		lastValidationReport = getSchema().validate(contentNode);
		return buildValidationReportText(lastValidationReport);
	}

	public Set<ValidationMessage> getLastValidationReport() {
		return lastValidationReport;
	}

}
