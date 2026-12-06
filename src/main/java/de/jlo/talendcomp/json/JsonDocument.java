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

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStreamWriter;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.MissingNode;
import com.fasterxml.jackson.databind.node.NullNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.ValueNode;
import com.jayway.jsonpath.Configuration;
import com.jayway.jsonpath.DocumentContext;
import com.jayway.jsonpath.JsonPath;
import com.jayway.jsonpath.ParseContext;
import com.jayway.jsonpath.PathNotFoundException;
import com.jayway.jsonpath.spi.json.JacksonJsonNodeJsonProvider;
import com.jayway.jsonpath.spi.mapper.JacksonMappingProvider;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.ValidationMessage;

/**
 * Convenient class to work with the Jackson-API for JSON
 */
public class JsonDocument {
	
	public static final String NULL_STRING = "null";
	public static final Integer NULL_INTEGER = Integer.MAX_VALUE;
	public static final Long NULL_LONG = Long.MAX_VALUE;
	public static final Double NULL_DOUBLE = Double.MAX_VALUE;
	public static final Float NULL_FLOAT = Float.MAX_VALUE;
	public static final Short NULL_SHORT = Short.MAX_VALUE;
	public static final BigDecimal NULL_BIGDECIMAL = new BigDecimal(Long.MAX_VALUE);
	public static final BigInteger NULL_BIGINTEGER = new BigInteger(String.valueOf(Long.MAX_VALUE)); 
	public static final Date NULL_DATE = new Date(Long.MAX_VALUE);
	
	private JsonNode rootNode = null;
	// the mappers are configured once and never changed afterwards, this way they can be shared between threads
	private final static ObjectMapper objectMapper = createObjectMapper(Include.ALWAYS);
	private final static ObjectMapper objectMapperSuppressEmpty = createObjectMapper(Include.NON_EMPTY);
	private static final String DEFAULT_DATE_PATTERN = "yyyy-MM-dd'T'HH:mm:ss.SSS";
	private final Map<String, SimpleDateFormat> dateFormatMap = new HashMap<String, SimpleDateFormat>();
	private DocumentContext rootContext = null;
	private static final Configuration JACKSON_JSON_NODE_CONFIGURATION = Configuration
            .builder()
            .mappingProvider(new JacksonMappingProvider())
            .jsonProvider(new JacksonJsonNodeJsonProvider())
            .build();
	private static final ThreadLocal<ParseContext> tl = new ThreadLocal<ParseContext>();
	private ParseContext parseContext = JsonPath.using(JACKSON_JSON_NODE_CONFIGURATION);
	private static ParseContext staticParseContext = JsonPath.using(JACKSON_JSON_NODE_CONFIGURATION);
	private final Map<String, JsonPath> compiledPathMap = new HashMap<String, JsonPath>();
	private String currentPath = "";
	private Locale defaultLocale = Locale.getDefault();
	private static final Map<String, JsonNode> schemaMap = new ConcurrentHashMap<String, JsonNode>();
	private static final Map<String, JsonSchema> compiledSchemaMap = new ConcurrentHashMap<String, JsonSchema>();
	private Set<ValidationMessage> lastValidationReport = new HashSet<>();
	
	private static ObjectMapper createObjectMapper(Include inclusion) {
		ObjectMapper mapper = new ObjectMapper();
		mapper.enable(JsonGenerator.Feature.WRITE_BIGDECIMAL_AS_PLAIN);
		mapper.setSerializationInclusion(inclusion);
		return mapper;
	}

	private static ObjectMapper getObjectMapper(boolean suppressEmpty) {
		return suppressEmpty ? objectMapperSuppressEmpty : objectMapper;
	}
	
	/**
	 * creates an empty container node
	 * @param isArray
	 */
	public JsonDocument(boolean isArray) {
		if (isArray) {
			rootContext = parseContext.parse("[]");
		} else {
			rootContext = parseContext.parse("{}");
		}
		tl.remove();
		rootNode = rootContext.read("$");
		JsonNode testNode = rootContext.read("$");
		if (rootNode != testNode) {
			throw new IllegalStateException("Cloned objects detected! Use the latest Jayway library 2.2.1+");
		}
	}
	
	/**
	 * Creates an json object tree based on the given String content
	 * @param jsonContent the json to parse
	 */
	public JsonDocument(String jsonContent) throws Exception {
		if (jsonContent != null && jsonContent.trim().isEmpty() == false) {
			try {
				rootContext = parseContext.parse(jsonContent);
			} catch (Exception pe) {
				throw new Exception("Create json document from content:\n" + jsonContent + "\nfailed: " + pe.getMessage(), pe);
			}
		} else { 
			throw new IllegalArgumentException("Json input content cannot be empty or null");
		}
		rootNode = rootContext.read("$");
		JsonNode testNode = rootContext.read("$");
		if (rootNode != testNode) {
			throw new IllegalStateException("Cloned objects detected! Use the latest Jayway library 2.2.1+");
		}
	}
	
	/**
	 * Creates a json object tree based on the given file
	 * @param jsonFile the file to read
	 * @throws Exception if parsing failes
	 */
	public JsonDocument(File jsonFile) throws Exception {
		if (jsonFile != null) {
			if (jsonFile.exists() == false) {
				throw new Exception("JSON input file: " + jsonFile.getAbsolutePath() + " does not exists or is not readable!");
			}
			InputStream in = new FileInputStream(jsonFile); 
			try {
				rootContext = parseContext.parse(in);
			} catch (Exception pe) {
				throw new Exception("Create json document from file: " + jsonFile + " failed: " + pe.getMessage(), pe);
			}
			// parseContext closes this stream
		} else { 
			throw new IllegalArgumentException("Json input input file cannot be null!");
		}
		rootNode = rootContext.read("$");
		JsonNode testNode = rootContext.read("$");
		if (rootNode != testNode) {
			throw new IllegalStateException("Clones objects detected! Use the latest Jayway library 2.2.1+");
		}
	}
	
	private void setupRootNode() {
		rootNode = rootContext.read("$");
		JsonNode testNode = rootContext.read("$");
		if (rootNode != testNode) {
			throw new IllegalStateException("Clones objects detected! Use the latest Jayway library 2.2.1+");
		}
	}
	
	/**
	 * Creates a json object tree based on the given file
	 * @param jsonFile the file to read
	 * @throws Exception if parsing failes
	 */
	public JsonDocument(InputStream inputStream) throws Exception {
		if (inputStream != null) {
			try {
				rootContext = parseContext.parse(inputStream);
			} catch (Exception pe) {
				throw new Exception("Create json document from given input stream failed: " + pe.getMessage(), pe);
			}
		} else {
			throw new IllegalArgumentException("Input stream cannot be null!");
		}
		setupRootNode();
	}

	public static JsonDocument createByFile(File file) throws Exception {
		return new JsonDocument(file);
	}

	public static JsonDocument createByResource(String inputResourceName) throws Exception {
		if (inputResourceName == null || inputResourceName.trim().isEmpty()) {
			throw new IllegalArgumentException("Input resource name cannot be null or empty!");
		}
		if (inputResourceName.startsWith("/") == false) {
			inputResourceName = "/" + inputResourceName;
		}
		InputStream in = JsonDocument.class.getResourceAsStream(inputResourceName.trim());
		if (in == null) {
			throw new Exception("There is no input resource with the name: " + inputResourceName);
		}
		JsonDocument doc = null;
		try {
			doc = new JsonDocument(in);
		} catch (Exception pe) {
			throw new Exception("Create json document from resource: " + inputResourceName + " failed: " + pe.getMessage(), pe);
		}
		return doc;
	}
	
	public static JsonDocument createByJsonString(String inputJsonString) throws Exception {
		return new JsonDocument(inputJsonString);
	}

	public static JsonDocument createByJsonString(JsonNode node) throws Exception {
		return new JsonDocument(node);
	}

	public static JsonDocument createEmpty(boolean rootArray) throws Exception {
		return new JsonDocument(rootArray);
	}

	/**
	 * Creates an instance of JsonDocument based on the given json node (will be root)
	 * @param jsonNode the root node
	 * @throws Exception
	 */
	public JsonDocument(JsonNode jsonNode) throws Exception {
		setRootNode(jsonNode);
	}
	
	public void setRootNode(JsonNode jsonNode) throws Exception {
		if (jsonNode == null || jsonNode.isNull()) {
			throw new IllegalArgumentException("jsonNode cannot be null or a NullNode");
		}
		try {
			rootContext = parseContext.parse(jsonNode);
		} catch (Exception pe) {
			throw new Exception("Create json document from given jsonn document: " + jsonNode.asText() + " failed: " + pe.getMessage(), pe);
		}
		this.rootNode = jsonNode;
		JsonNode testNode = rootContext.read("$");
		if (this.rootNode != testNode) {
			throw new IllegalStateException("Clones objects detected! Use the latest Jayway library 2.2.1+");
		}
	}
	
	/**
	 * @return The DocumentContext
	 */
	public DocumentContext getDocumentContext() {
		return rootContext;
	}
	
	/**
	 * 
	 * @return true if the root node is an array
	 */
	public boolean isArray() {
		return rootNode.isArray();
	}
	
	/**
	 * 
	 * @return number of objects on the root (or children in the root array)
	 */
	public int getCountRootObjects() {
		return getCountObjects(rootNode);
	}
	
	/**
	 * 
	 * @return true if the root is an empty container node
	 */
	public boolean isEmpty() {
		if (rootNode instanceof ArrayNode || rootNode instanceof ObjectNode) {
			return rootNode.size() == 0;
		} else if (rootNode != null) {
			if (rootNode.isNull()) {
				return true;
			} else {
				return false;
			}
		} else {
			return false;
		}
	}

	/**
	 * 
	 * @param node the container node
	 * @return number of objects on the root (or children in the given array node)
	 */
	public int getCountObjects(JsonNode node) {
		if (node instanceof ArrayNode) {
			return node.size();
		} else if (node instanceof ObjectNode) {
			return 1;
		} else {
			return 0;
		}
	}

	@Deprecated
	public ObjectNode createEmptyNode() {
		return objectMapper.createObjectNode();
	}
	
	/**
	 * 
	 * @return a new object node
	 */
	public ObjectNode createEmptyObjectNode() {
		return objectMapper.createObjectNode();
	}
	
	/**
	 * 
	 * @return a new array node
	 */
	public ArrayNode createEmptyArrayNode() {
		return objectMapper.createArrayNode();
	}

	/**
	 * 
	 * @param name of the attribute which points to the new object node
	 * @return a new object node
	 */
	public ObjectNode createObjectNode(String name) {
		if (rootNode == null) {
			throw new IllegalStateException("JsonDocument was not correct initialized. Root node is missing");
		}
		ObjectNode child = ((ObjectNode) rootNode).objectNode();
		if (isArray()) {
			throw new IllegalStateException("Root is an array, use addObjectNode instead!");
		}
		((ObjectNode) rootNode).set(name, child);
		return child;
	}

	public ObjectNode addObjectNode(String name) {
		if (rootNode == null) {
			throw new IllegalStateException("JsonDocument was not correct initialized. Root node is missing");
		}
		ObjectNode child = ((ArrayNode) rootNode).objectNode();
		if (isArray() == false) {
			throw new IllegalStateException("Root is an array, use addObjectNode instead!");
		}
		((ArrayNode) rootNode).add(child);
		return child;
	}

	public ObjectNode addObjectNode(JsonNode parent, String name) {
		if (parent instanceof ArrayNode) {
			ObjectNode child = ((ArrayNode) parent).objectNode();
			((ArrayNode) parent).add(child);
			return child;
		} else {
			throw new IllegalArgumentException("parent must be an ArrayNode!");
		}
	}

	public ArrayNode addArrayNode(JsonNode parent, String name) {
		if (parent instanceof ArrayNode) {
			ArrayNode child = ((ArrayNode) parent).arrayNode();
			((ArrayNode) parent).add(child);
			return child;
		} else {
			throw new IllegalArgumentException("parent must be an ArrayNode!");
		}
	}

	public ArrayNode createArrayNode(String name) {
		if (rootNode == null) {
			throw new IllegalStateException("JsonDocument was not correct initialized. Root node is missing");
		}
		if (isArray()) {
			ArrayNode child = ((ArrayNode) rootNode).arrayNode();
			((ArrayNode) rootNode).add(child);
			return child;
		} else {
			ArrayNode child = ((ObjectNode) rootNode).arrayNode();
			((ObjectNode) rootNode).set(name, child);
			return child;
		}
	}

	@Override
	public String toString() {
		return rootNode.toString();
	}

	public JsonPath getCompiledJsonPath(String jsonPathStr) {
		JsonPath compiledPath = compiledPathMap.get(jsonPathStr);
		if (compiledPath == null) {
			compiledPath = JsonPath.compile(jsonPathStr);
			compiledPathMap.put(jsonPathStr, compiledPath);
		}
		return compiledPath;
	}
	
	/**
	 * returns the node start from the root
	 * @param jsonPath
	 * @return node or null if nothing found or a MissingNode was found
	 */
	public JsonNode getNode(String jsonPath) {
		if (rootContext == null) {
			throw new IllegalStateException("JsonDocument was not correct initialized. Root node is missing");
		}
		try {
			JsonPath compiledPath = getCompiledJsonPath(jsonPath);
			JsonNode node = rootContext.read(compiledPath);
			if (node.isMissingNode() || node.isNull()) {
				return null;
			} else {
				return node;
			}
		} catch (PathNotFoundException e) {
			return null;
		}
	}
	
	/**
	 * returns the node start from the root
	 * @param jsonPath
	 * @return node or null if nothing found or a MissingNode was found
	 */
	public JsonNode getNodeIncludeMissing(String jsonPath) {
		if (rootContext == null) {
			throw new IllegalStateException("JsonDocument was not correct initialized. Root node is missing");
		}
		try {
			JsonPath compiledPath = getCompiledJsonPath(jsonPath);
			JsonNode node = rootContext.read(compiledPath);
			if (node.isNull()) {
				return null;
			} else {
				return node;
			}
		} catch (PathNotFoundException e) {
			return MissingNode.getInstance();
		}
	}

	/**
	 * Retrieve a node by direct-path jsonPath
	 * @param jsonPath must be a path with query parts and starts with root
	 * @param create if true, missing nodes will be created
	 * @return node
	 * @throws Exception 
	 */
	public JsonNode getNode(String jsonPath, boolean create) throws Exception {
		if (rootNode == null) {
			throw new IllegalStateException("JsonDocument was not correct initialized. Root node is missing");
		}
		return getNode(rootNode, jsonPath, create);
	}
	
	/**
	 * Retrieves with real JSONPath the nodes starting from the given node
	 * @param parentNode the node where we start searching
	 * @param jsonPath the json path
	 * @return an ArrayNode with the search result
	 */
	public JsonNode getNode(JsonNode parentNode, String jsonPath) {
		if (rootNode == null) {
			throw new IllegalStateException("JsonDocument was not correct initialized. Root node is missing");
		}
		if (jsonPath == null || jsonPath.trim().isEmpty()) {
			throw new IllegalArgumentException("jsonPath cannot be null or empty");
		}
		if (parentNode == null) {
			throw new IllegalArgumentException("parentNode cannot be null");
		}
		if (parentNode == rootNode && jsonPath.startsWith("$")) {
			return getNode(jsonPath);
		}
		if (jsonPath.equals(".")) {
			return parentNode;
		}
		ParseContext parseContext = JsonPath.using(JACKSON_JSON_NODE_CONFIGURATION);
		DocumentContext context = parseContext.parse(parentNode);
		// fake a root path but use a arbitrary node as fake root
		JsonPath compiledPath = getCompiledJsonPath(jsonPath);
		JsonNode node = null;
		try {
			node = context.read(compiledPath);
			if (node.isMissingNode() || node.isNull()) {
				return null;
			} else {
				return node;
			}
		} catch (PathNotFoundException e) {
			return null;
		}
	}
			
	/**
	 * Retrieves with real JSONPath the nodes starting from the given node
	 * @param parentNode the node where we start searching
	 * @param jsonPath the json path
	 * @return an ArrayNode with the search result
	 */
	public JsonNode getNodeIncludeMissing(JsonNode parentNode, String jsonPath) {
		if (rootNode == null) {
			throw new IllegalStateException("JsonDocument was not correct initialized. Root node is missing");
		}
		if (jsonPath == null || jsonPath.trim().isEmpty()) {
			throw new IllegalArgumentException("jsonPath cannot be null or empty");
		}
		if (parentNode == null) {
			throw new IllegalArgumentException("parentNode cannot be null");
		}
		if (parentNode == rootNode || jsonPath.startsWith("$")) {
			return getNodeIncludeMissing(jsonPath);
		}
		if (jsonPath.equals(".")) {
			return parentNode;
		}
		ParseContext parseContext = JsonPath.using(JACKSON_JSON_NODE_CONFIGURATION);
		DocumentContext context = parseContext.parse(parentNode);
		// fake a root path but use a arbitrary node as fake root
		JsonPath compiledPath = getCompiledJsonPath(jsonPath);
		JsonNode node = null;
		try {
			node = context.read(compiledPath);
			if (node.isNull()) {
				return null;
			} else {
				return node;
			}
		} catch (PathNotFoundException e) {
			return MissingNode.getInstance();
		}
	}

	/**
	 * Retrieve a node by direct-path jsonPath
	 * @param parentNode node to start
	 * @param jsonPath must be a path with query parts and starts with the given parent node
	 * @param create if true, missing nodes will be created otherwise it returns null
	 * @return node
	 * @throws Exception if there is an error while creating the missing nodes
	 */
	public JsonNode getNode(JsonNode parentNode, String jsonPath, boolean create) throws Exception {
		if (rootNode == null) {
			throw new IllegalStateException("JsonDocument was not correct initialized. Root node is missing");
		}
		if (jsonPath == null || jsonPath.trim().isEmpty()) {
			throw new IllegalArgumentException("jsonPath cannot be null or empty");
		}
		if (parentNode == null) {
			throw new IllegalArgumentException("parentNode cannot be null");
		}
		if (jsonPath.equals("$")) {
			return rootNode;
		}
		if (jsonPath.equals(".")) {
			return parentNode;
		}
		if (create == false) {
			if (parentNode == rootNode || jsonPath.startsWith("$")) {
				return getNode(jsonPath);
			} else {
				return getNode(parentNode, jsonPath);
			}
		} else {
			JsonNode childNode = null;
			if (jsonPath == null || jsonPath.trim().isEmpty() || jsonPath.trim().equals(".")) {
				return parentNode;
			}
			// starting from the given parentNode we search the childNode
			// $.bo.person[1].address[2][3].street[4]
			List<PathToken> listTokens = PathToken.parse(jsonPath);
			for (PathToken t : listTokens) {
				childNode = null;
				if (parentNode instanceof ObjectNode) {
					if (t instanceof AttributeToken) {
						String name = ((AttributeToken) t).getName();
						// check if there is a NullNode -> withArray does not work in this case
						childNode = ((ObjectNode) parentNode).get(name);
						if (childNode instanceof NullNode) {
							((ObjectNode) parentNode).remove(name);
							childNode = null;
						}
						if (childNode == null) {
							if (t.isNextTokenArray()) {
								// setup an array
								childNode = ((ObjectNode) parentNode).withArray(name);
							} else {
								// setup an object
								childNode = ((ObjectNode) parentNode).with(name);
							}
						}
					} else if (t instanceof ArrayToken) {
						// we have a ObjectNode and expect to get an node from an array
						// we are wrong here
						throw new Exception("The jsonpath expects an array node but found an object node at: "+ t.getPath() + " parentNode: " + parentNode);
					}
				} else if (parentNode instanceof ArrayNode) {
					if (t instanceof ArrayToken) {
						childNode = ((ArrayNode) parentNode).get(((ArrayToken) t).getIndex());
						if (childNode == null || childNode.isNull()) {
							if (t.hasNext()) {
								if (t.isNextTokenArray()) {
									childNode = ((ArrayNode) parentNode).addArray();
								} else {
									childNode = ((ArrayNode) parentNode).addObject();
								}
							} else {
								childNode = parentNode;
							}
						}
					} else if (t instanceof AttributeToken) {
						// we have a ObjectNode and expect to get an node from an array
						// we are wrong here
						throw new Exception("The jsonpath expects an object node but found an array node at: "+ t.getPath() + " parentNode: " + parentNode);
					}
				} else if (parentNode instanceof ValueNode) {
					if (parentNode.isNull() == false) {
						throw new Exception("The jsonpath expects an object or array node but found an value node at: "+ t.getPath() + " parentNode: " + parentNode);
					}
				}
				if (childNode != null) {
					parentNode = childNode;
				} else {
					break;
				}
			}
			return childNode;
		}
	}
	
	public DocumentContext getRootContext() {
		return rootContext;
	}
	
	public JsonNode getRootNode() {
		return rootNode;
	}
	
	public String formatDate(Date value, String pattern) {
		if (value == null) {
			return null;
		}
		if (pattern == null || pattern.trim().isEmpty()) {
			pattern = DEFAULT_DATE_PATTERN;
		}
		SimpleDateFormat sdf = dateFormatMap.get(pattern);
		if (sdf == null) {
			sdf = new SimpleDateFormat(pattern);
			dateFormatMap.put(pattern, sdf);
		}
		return sdf.format(value);
	}

	public Date parseDate(String value, String pattern) throws ParseException {
		if (value == null) {
			return null;
		}
		return GenericDateUtil.parseDate(value, defaultLocale, pattern);
	}

	public JsonNode setJsonObject(ObjectNode node, String fieldName, String json) throws Exception {
		return setJsonObject(node, fieldName, json, false);
	}

	public JsonNode setJsonObject(ObjectNode node, String fieldName, String json, boolean omitAttrIfNullValue) throws Exception {
		if (omitAttrIfNullValue && json == null) {
			return node;
		}
		JsonNode newnode = buildNode(json);
		node.set(fieldName, newnode);
		return node;
	}

	public JsonNode setJsonObject(ObjectNode node, String fieldName, JsonNode json) throws Exception {
		return setJsonObject(node, fieldName, json, false);
	}

	public JsonNode setJsonObject(ObjectNode node, String fieldName, JsonNode json, boolean omitAttrIfNullValue) throws Exception {
		if (omitAttrIfNullValue && json == null) {
			return node;
		}
		node.set(fieldName, json);
		return node;
	}

	public ObjectNode setValue(ObjectNode node, String fieldName, String value) {
		return setValue(node, fieldName, value, false);
	}
	
	public ObjectNode setValue(ObjectNode node, String fieldName, String value, boolean omitAttrIfNullValue) {
		if (omitAttrIfNullValue && value == null) {
			return node;
		}
		node.put(fieldName, value);
		return node;
	}

	public ObjectNode setValue(ObjectNode node, String fieldName, Boolean value) {
		return setValue(node, fieldName, value, false);
	}

	public ObjectNode setValue(ObjectNode node, String fieldName, Boolean value, boolean omitAttrIfNullValue) {
		if (omitAttrIfNullValue && value == null) {
			return node;
		}
		node.put(fieldName, value);
		return node;
	}

	public ObjectNode setValue(ObjectNode node, String fieldName, Integer value) {
		return setValue(node, fieldName, value, false);
	}

	public ObjectNode setValue(ObjectNode node, String fieldName, Integer value, boolean omitAttrIfNullValue) {
		if (omitAttrIfNullValue && value == null) {
			return node;
		}
		node.put(fieldName, value);
		return node;
	}

	public ObjectNode setValue(ObjectNode node, String fieldName, Long value) {
		return setValue(node, fieldName, value, false);
	}

	public ObjectNode setValue(ObjectNode node, String fieldName, Long value, boolean omitAttrIfNullValue) {
		if (omitAttrIfNullValue && value == null) {
			return node;
		}
		node.put(fieldName, value);
		return node;
	}

	public ObjectNode setValue(ObjectNode node, String fieldName, BigDecimal value) {
		return setValue(node, fieldName, value, false);
	}

	public ObjectNode setValue(ObjectNode node, String fieldName, BigDecimal value, boolean omitAttrIfNullValue) {
		if (omitAttrIfNullValue && value == null) {
			return node;
		}
		node.put(fieldName, value);
		return node;
	}

	public ObjectNode setValue(ObjectNode node, String fieldName, BigInteger value) {
		return setValue(node, fieldName, value, false);
	}

	public ObjectNode setValue(ObjectNode node, String fieldName, BigInteger value, boolean omitAttrIfNullValue) {
		if (omitAttrIfNullValue && value == null) {
			return node;
		}
		node.put(fieldName, value);
		return node;
	}

	public ObjectNode setValue(ObjectNode node, String fieldName, Double value) {
		return setValue(node, fieldName, value, false);
	}

	public ObjectNode setValue(ObjectNode node, String fieldName, Double value, boolean omitAttrIfNullValue) {
		if (omitAttrIfNullValue && value == null) {
			return node;
		}
		node.put(fieldName, value);
		return node;
	}

	public ObjectNode setValue(ObjectNode node, String fieldName, Float value) {
		return setValue(node, fieldName, value, false);
	}

	public ObjectNode setValue(ObjectNode node, String fieldName, Float value, boolean omitAttrIfNullValue) {
		if (omitAttrIfNullValue && value == null) {
			return node;
		}
		node.put(fieldName, value);
		return node;
	}

	public ObjectNode setValue(ObjectNode node, String fieldName, Short value) {
		return setValue(node, fieldName, value, false);
	}

	public ObjectNode setValue(ObjectNode node, String fieldName, Short value, boolean omitAttrIfNullValue) {
		if (omitAttrIfNullValue && value == null) {
			return node;
		}
		node.put(fieldName, value);
		return node;
	}

	public ObjectNode setValue(ObjectNode node, String fieldName, Date value, String pattern) {
		return setValue(node, fieldName, value, pattern, false);
	}
	
	public ObjectNode setValue(ObjectNode node, String fieldName, Date value, String pattern, boolean omitAttrIfNullValue) {
		if (omitAttrIfNullValue && value == null) {
			return node;
		}
		node.put(fieldName, formatDate(value, pattern));
		return node;
	}

	public static JsonNode buildNode(Object value) throws Exception {
		if (value instanceof String) {
			String jsonString = (String) value;
			if (jsonString == null || jsonString.trim().isEmpty()) {
				return null;
			} else {
				return objectMapper.readTree(jsonString);
			}
		} else if (value instanceof JsonNode) {
			return (JsonNode) value;
		} else {
			return null;
		}
	}
	
	public String getJsonString(boolean prettyPrint, boolean suppressEmpty) throws JsonProcessingException {
		ObjectMapper mapper = getObjectMapper(suppressEmpty);
		if (prettyPrint) {
			return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(rootNode);
		} else {
			return mapper.writeValueAsString(rootNode);
		}
	}
	
	public String getJsonString(JsonNode node, boolean prettyPrint, boolean suppressEmpty) throws JsonProcessingException {
		ObjectMapper mapper = getObjectMapper(suppressEmpty);
		if (node != null) {
			if (prettyPrint) {
				return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(node);
			} else {
				return mapper.writeValueAsString(node);
			}
		} else {
			return "{}";
		}
	}

	public void writeToFile(String filePath, boolean prettyPrint, boolean suppressEmpty) throws Exception {
		if (rootNode == null) {
			throw new IllegalStateException("JsonDocument was not correct initialized. Root node is missing");
		}
		writeToFile(rootNode, filePath, prettyPrint, suppressEmpty);
	}
	
	public void writeToFile(JsonNode node, String filePath, boolean prettyPrint, boolean suppressEmpty) throws Exception {
		if (filePath == null || filePath.trim().isEmpty()) {
			throw new IllegalArgumentException("Output file path cannot be null or empty!");
		}
		// absolute file: a plain file name without directory has a parent too (the working dir)
		File file = new File(filePath).getAbsoluteFile();
		File dir = file.getParentFile();
		if (dir.exists() == false) {
			dir.mkdirs();
		}
		if (dir.exists() == false) {
			throw new Exception("Cannot create output dir: " + dir.getAbsolutePath());
		}
		BufferedWriter br = null;
		try {
			br = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(file), "UTF-8"));
			br.write(getJsonString(node, prettyPrint, suppressEmpty));
			br.flush();
		} finally {
			if (br != null) {
				br.close();
			}
		}
	}
	
	/**
	 * Returns the value of the addressed field
	 * @param node node containing the field 
	 * @param fieldName attribute name
	 * @param isNullable 
	 * @param dummy only to become compatible with the other methods
	 * @return if node is an ObjectNode: the value of the attribute, if node is a value node: the node itself, if the fieldName == ".": the node itself
	 * @throws Exception if iNullable == false and the attribute does not exists or is null or the node is null.
	 */
	public JsonNode getValueAsObject(JsonNode node, String fieldName, boolean isNullable, boolean allowMissing, Object dummy) throws Exception {
		if (node != null) {
			JsonNode valueNode = null;
			if (fieldName == null || ".".equals(fieldName) || node.isValueNode()) {
				valueNode = node;
			} else {
				if (fieldName.contains(".") || fieldName.contains("[") || fieldName.contains("$")) {
					valueNode = getNodeIncludeMissing(node, fieldName);
				} else {
					valueNode = node.path(fieldName);
				}
				if (isNullable == false && valueNode != null && valueNode.isNull()) {
					throw new Exception(currentPath + ": Attribute: <" + fieldName + ">: value is null but configured as not-nullable!");
				}
				if (allowMissing == false && valueNode != null && valueNode.isMissingNode()) {
					throw new Exception(currentPath + ": Attribute: <" + fieldName + "> is missing but mandatory!");
				}
			}
			return valueNode;
		} else if (isNullable == false) {
			throw new Exception(currentPath + ": Parent node does not exists.");
		}
		return null;
	}
	
	/**
	 * Returns the value of the addressed field
	 * @param node node containing the field 
	 * @param fieldName attribute name
	 * @param isNullable true if it allowed to get null
	 * @param dummy only to become compatible with the other methods
	 * @return if node is an ObjectNode: the value of the attribute, if node is a value node: the node itself, if the fieldName == ".": the node itself
	 * @throws Exception if iNullable == false and the attribute does not exists or is null or the node is null.
	 */
	private JsonNode getValueNode(JsonNode node, String fieldName, boolean isNullable, boolean allowMissing) throws Exception {
		if (node != null) {
			JsonNode valueNode = null;
			if (fieldName == null || ".".equals(fieldName) || node.isValueNode()) {
				valueNode = node;
				if (valueNode != null && valueNode.isNull()) {
					if (isNullable == false) {
						String message = currentPath + ": ";
						if (fieldName != null && ".".equals(fieldName) == false) {
							message = message + "Attribute: " + fieldName + ": ";
						}
						if (valueNode.isValueNode()) {
							message = message + "ValueNode is null";
						} else if (valueNode.isArray()) {
							message = message + "ArrayNode is null"; 
						} else {
							message = message + "ObjectNode is null"; 
						}
						message = message + " but configured as not-nullable!";
						throw new Exception(message);
					} else {
						valueNode = null;
					}
				}
			} else {
				if (fieldName.contains(".") || fieldName.contains("[") || fieldName.contains("$")) {
					valueNode = getNodeIncludeMissing(node, fieldName);
				} else {
					valueNode = node.path(fieldName);
				}
				if (valueNode != null && valueNode.isNull()) {
					if (isNullable == false) {
						throw new Exception(currentPath + ": Attribute: " + fieldName + ": value is null but configured as not-nullable!");
					} else {
						valueNode = null;
					}
				}
				if (allowMissing == false && valueNode != null && valueNode.isMissingNode()) {
					throw new Exception(currentPath + ": Attribute: " + fieldName + " is missing but mandatory! Node: " + node);
				}
			}
			return valueNode;
		} else if (isNullable == false) {
			throw new Exception(currentPath + ": Parent node does not exists.");
		} else {
			return null;
		}
	}

	public String getArrayValuesAsChain(ArrayNode arrayNode) {
		StringBuilder sb = new StringBuilder();
		if (arrayNode != null) {
			boolean firstLoop = true;
			for (JsonNode valueNode : arrayNode) {
				if (valueNode.isValueNode()) {
					String value = valueNode.asText();
					if (value != null && value.isEmpty() == false) {
						if (firstLoop) {
							firstLoop = false;
						} else {
							sb.append(",");
						}
						sb.append(value);
					}
				}
			}
		}
		return sb.toString();
	}
	
	private void collectNodes(JsonNode node, List<JsonNode> result, boolean unique) {
		if (node instanceof ArrayNode) {
			ArrayNode arrayNode = (ArrayNode) node;
			// because the search returns an array within an array
			// if we have more than one array (with a search over more than one elements) within the loop
			// we must uncover an additional array
			// check if we have an array made of arrays
			for (JsonNode childNode : arrayNode) {
				if (childNode instanceof ArrayNode) {
					collectNodes(childNode, result, unique);
				} else {
					if (unique == false || result.contains(childNode) == false) {
						result.add(childNode);
					}
				}
			}
		} else if (node instanceof ObjectNode) {
			if (unique == false || result.contains(node) == false) {
				result.add(node);
			}
		} else if (node instanceof ValueNode) {
			if (unique == false || result.contains(node) == false) {
				result.add(node);
			}
		}
	}
	
	public List<JsonNode> getArrayValuesAsList(JsonNode node, boolean unique, boolean deep) {
		if (deep) {
			return getArrayValuesAsList(node, unique);
		}
		List<JsonNode> result = new ArrayList<JsonNode>();
		if (node instanceof ArrayNode) {
			ArrayNode arrayNode = (ArrayNode) node;
			// because the search returns an array within an array
			// if we have more than one array (with a search over more than one elements) within the loop
			// we must uncover an additional array
			// check if we have an array made of arrays
			for (JsonNode childNode : arrayNode) {
				if (unique == false || result.contains(childNode) == false) {
					result.add(childNode);
				}
			}
		} else if (node instanceof ObjectNode) {
			if (unique == false || result.contains(node) == false) {
				result.add(node);
			}
		} else if (node instanceof ValueNode) {
			if (unique == false || result.contains(node) == false) {
				result.add(node);
			}
		}
		return result;
	}

	public List<JsonNode> getArrayValuesAsList(JsonNode node) {
		return getArrayValuesAsList(node, false);
	}
	
	public List<JsonNode> getArrayValuesAsList(JsonNode node, boolean unique) {
		List<JsonNode> result = new ArrayList<JsonNode>();
		collectNodes(node, result, unique);
		return result;
	}
	
	private JsonNode getNodeFromArray(JsonNode node, int arrayIndex, boolean isNullable, boolean allowMissing) throws Exception {
		if (node instanceof ArrayNode) {
			ArrayNode arrayNode = (ArrayNode) node;
			if (arrayIndex < arrayNode.size()) {
				JsonNode child = arrayNode.get(arrayIndex);
				if (child.isNull() && isNullable == false) {
					throw new Exception("ArrayNode: " + node + " contains at index: " + arrayIndex + " a null node but is configured as not nullable.");
				}
				return child; 
			} else if (allowMissing) {
				return null;
			} else {
				throw new Exception("ArrayNode: " + node + " has less elements than expected array index: " + arrayIndex);
			}
		}
		return node;
	}
	
	public String getValueAsString(JsonNode node, int arrayIndex, boolean isNullable, boolean allowMissing, String missingNodeValue) throws Exception {
		JsonNode oneNode = getNodeFromArray(node, arrayIndex, isNullable, allowMissing);
		return getValueAsString(oneNode, ".", isNullable, allowMissing, missingNodeValue);
	}
	
	public String getValueAsString(JsonNode node, String fieldName, boolean isNullable, boolean allowMissing, String missingNodeValue) throws Exception {
		JsonNode valueNode = getValueNode(node, fieldName, isNullable, allowMissing);
		if (valueNode != null) {
			if (valueNode.isMissingNode()) {
				if (isNullable == false && missingNodeValue == null) {
					throw new Exception(currentPath + ": Attribute: " + fieldName + " is missing and configured as not-nullable but the replacement value is also null!");
				} else {
					return missingNodeValue;
				}
			}
			if (valueNode.isValueNode()) {
				return valueNode.asText();
			} else {
				return valueNode.toString();
			}
		} else {
			return null;
		}
	}

	public Boolean getValueAsBoolean(JsonNode node, int arrayIndex, boolean isNullable, boolean allowMissing, Boolean missingNodeValue) throws Exception {
		JsonNode oneNode = getNodeFromArray(node, arrayIndex, isNullable, allowMissing);
		return getValueAsBoolean(oneNode, ".", isNullable, allowMissing, missingNodeValue);
	}
	
	public Boolean getValueAsBoolean(JsonNode node, String fieldName, boolean isNullable, boolean allowMissing, Boolean missingNodeValue) throws Exception {
		JsonNode valueNode = getValueNode(node, fieldName, isNullable, allowMissing);
		if (valueNode != null) {
			if (valueNode.isMissingNode()) {
				if (isNullable == false && missingNodeValue == null) {
					throw new Exception(currentPath + ": Attribute: " + fieldName + " is missing and configured as not-nullable but the replacement value is also null!");
				} else {
					return missingNodeValue;
				}
			}
			try {
				return TypeUtil.convertToBoolean(valueNode);
			} catch (Exception e) {
				throw new Exception("Convert attribute: " + fieldName + " failed.", e);
			}
		} else {
			return null;
		}
	}

	public Integer getValueAsInteger(JsonNode node, int arrayIndex, boolean isNullable, boolean allowMissing, Integer missingNodeValue) throws Exception {
		JsonNode oneNode = getNodeFromArray(node, arrayIndex, isNullable, allowMissing);
		return getValueAsInteger(oneNode, ".", isNullable, allowMissing, missingNodeValue);
	}
	
	public Integer getValueAsInteger(JsonNode node, String fieldName, boolean isNullable, boolean allowMissing, Integer missingNodeValue) throws Exception {
		JsonNode valueNode = getValueNode(node, fieldName, isNullable, allowMissing);
		if (valueNode != null) {
			if (valueNode.isMissingNode()) {
				if (isNullable == false && missingNodeValue == null) {
					throw new Exception(currentPath + ": Attribute: " + fieldName + " is missing and configured as not-nullable but the replacement value is also null!");
				} else {
					return missingNodeValue;
				}
			}
			try {
				return TypeUtil.convertToInteger(valueNode);
			} catch (Exception e) {
				throw new Exception("Convert attribute: " + fieldName + " failed.", e);
			}
		} else {
			return null;
		}
	}
	
	public Long getValueAsLong(JsonNode node, int arrayIndex, boolean isNullable, boolean allowMissing, Long missingNodeValue) throws Exception {
		JsonNode oneNode = getNodeFromArray(node, arrayIndex, isNullable, allowMissing);
		return getValueAsLong(oneNode, ".", isNullable, allowMissing, missingNodeValue);
	}
	
	public Long getValueAsLong(JsonNode node, String fieldName, boolean isNullable, boolean allowMissing, Long missingNodeValue) throws Exception {
		JsonNode valueNode = getValueNode(node, fieldName, isNullable, allowMissing);
		if (valueNode != null) {
			if (valueNode.isMissingNode()) {
				if (isNullable == false && missingNodeValue == null) {
					throw new Exception(currentPath + ": Attribute: " + fieldName + " is missing and configured as not-nullable but the replacement value is also null!");
				} else {
					return missingNodeValue;
				}
			}
			try {
				return TypeUtil.convertToLong(valueNode);
			} catch (Exception e) {
				throw new Exception("Convert attribute: " + fieldName + " failed.", e);
			}
		} else {
			return null;
		}
	}

	public Double getValueAsDouble(JsonNode node, int arrayIndex, boolean isNullable, boolean allowMissing, Double missingNodeValue) throws Exception {
		JsonNode oneNode = getNodeFromArray(node, arrayIndex, isNullable, allowMissing);
		return getValueAsDouble(oneNode, ".", isNullable, allowMissing, missingNodeValue);
	}
	
	public Double getValueAsDouble(JsonNode node, String fieldName, boolean isNullable, boolean allowMissing, Double missingNodeValue) throws Exception {
		JsonNode valueNode = getValueNode(node, fieldName, isNullable, allowMissing);
		if (valueNode != null) {
			if (valueNode.isMissingNode()) {
				if (isNullable == false && missingNodeValue == null) {
					throw new Exception(currentPath + ": Attribute: " + fieldName + " is missing and configured as not-nullable but the replacement value is also null!");
				} else {
					return missingNodeValue;
				}
			}
			try {
				return TypeUtil.convertToDouble(valueNode);
			} catch (Exception e) {
				throw new Exception("Convert attribute: " + fieldName + " failed.", e);
			}
		} else {
			return null;
		}
	}

	public Float getValueAsFloat(JsonNode node, int arrayIndex, boolean isNullable, boolean allowMissing, Float missingNodeValue) throws Exception {
		JsonNode oneNode = getNodeFromArray(node, arrayIndex, isNullable, allowMissing);
		return getValueAsFloat(oneNode, ".", isNullable, allowMissing, missingNodeValue);
	}
	
	public Float getValueAsFloat(JsonNode node, String fieldName, boolean isNullable, boolean allowMissing, Float missingNodeValue) throws Exception {
		JsonNode valueNode = getValueNode(node, fieldName, isNullable, allowMissing);
		if (valueNode != null) {
			if (valueNode.isMissingNode()) {
				if (isNullable == false && missingNodeValue == null) {
					throw new Exception(currentPath + ": Attribute: " + fieldName + " is missing and configured as not-nullable but the replacement value is also null!");
				} else {
					return missingNodeValue;
				}
			}
			try {
				return TypeUtil.convertToFloat(valueNode);
			} catch (Exception e) {
				throw new Exception("Convert attribute: " + fieldName + " failed.", e);
			}
		} else {
			return null;
		}
	}

	public Short getValueAsShort(JsonNode node, int arrayIndex, boolean isNullable, boolean allowMissing, Short missingNodeValue) throws Exception {
		JsonNode oneNode = getNodeFromArray(node, arrayIndex, isNullable, allowMissing);
		return getValueAsShort(oneNode, ".", isNullable, allowMissing, missingNodeValue);
	}
	
	public Short getValueAsShort(JsonNode node, String fieldName, boolean isNullable, boolean allowMissing, Short missingNodeValue) throws Exception {
		JsonNode valueNode = getValueNode(node, fieldName, isNullable, allowMissing);
		if (valueNode != null) {
			if (valueNode.isMissingNode()) {
				if (isNullable == false && missingNodeValue == null) {
					throw new Exception(currentPath + ": Attribute: " + fieldName + " is missing and configured as not-nullable but the replacement value is also null!");
				} else {
					return missingNodeValue;
				}
			}
			try {
				return TypeUtil.convertToShort(valueNode);
			} catch (Exception e) {
				throw new Exception("Convert attribute: " + fieldName + " failed.", e);
			}
		} else {
			return null;
		}
	}

	public BigDecimal getValueAsBigDecimal(JsonNode node, int arrayIndex, boolean isNullable, boolean allowMissing, BigDecimal missingNodeValue) throws Exception {
		JsonNode oneNode = getNodeFromArray(node, arrayIndex, isNullable, allowMissing);
		return getValueAsBigDecimal(oneNode, ".", isNullable, allowMissing, missingNodeValue);
	}
	
	public BigDecimal getValueAsBigDecimal(JsonNode node, String fieldName, boolean isNullable, boolean allowMissing, BigDecimal missingNodeValue) throws Exception {
		JsonNode valueNode = getValueNode(node, fieldName, isNullable, allowMissing);
		if (valueNode != null) {
			if (valueNode.isMissingNode()) {
				if (isNullable == false && missingNodeValue == null) {
					throw new Exception(currentPath + ": Attribute: " + fieldName + " is missing and configured as not-nullable but the replacement value is also null!");
				} else {
					return missingNodeValue;
				}
			}
			try {
				return TypeUtil.convertToBigDecimal(valueNode);
			} catch (Exception e) {
				throw new Exception("Convert attribute: " + fieldName + " failed.", e);
			}
		} else {
			return null;
		}
	}

	public BigDecimal getValueAsBigDecimal(JsonNode node, int arrayIndex, boolean isNullable, boolean allowMissing, String missingNodeValue) throws Exception {
		JsonNode oneNode = getNodeFromArray(node, arrayIndex, isNullable, allowMissing);
		return getValueAsBigDecimal(oneNode, ".", isNullable, allowMissing, missingNodeValue);
	}
	
	public BigDecimal getValueAsBigDecimal(JsonNode node, String fieldName, boolean isNullable, boolean allowMissing, String missingNodeValue) throws Exception {
		JsonNode valueNode = getValueNode(node, fieldName, isNullable, allowMissing);
		if (valueNode != null) {
			if (valueNode.isMissingNode()) {
				if (missingNodeValue == null || missingNodeValue.trim().isEmpty()) {
					if (isNullable == false) {
						throw new Exception(currentPath + ": Attribute: " + fieldName + " is missing and configured as not-nullable but the replacement value is also null or empty!");
					} else {
						return null;
					}
				} else {
					return TypeUtil.convertToBigDecimal(missingNodeValue);
				}
			}
			try {
				return TypeUtil.convertToBigDecimal(valueNode);
			} catch (Exception e) {
				throw new Exception("Convert attribute: " + fieldName + " failed.", e);
			}
		} else {
			return null;
		}
	}

	public BigInteger getValueAsBigInteger(JsonNode node, int arrayIndex, boolean isNullable, boolean allowMissing, BigInteger missingNodeValue) throws Exception {
		JsonNode oneNode = getNodeFromArray(node, arrayIndex, isNullable, allowMissing);
		return getValueAsBigInteger(oneNode, ".", isNullable, allowMissing, missingNodeValue);
	}
	
	public BigInteger getValueAsBigInteger(JsonNode node, String fieldName, boolean isNullable, boolean allowMissing, BigInteger missingNodeValue) throws Exception {
		JsonNode valueNode = getValueNode(node, fieldName, isNullable, allowMissing);
		if (valueNode != null) {
			if (valueNode.isMissingNode()) {
				if (isNullable == false && missingNodeValue == null) {
					throw new Exception(currentPath + ": Attribute: " + fieldName + " is missing and configured as not-nullable but the replacement value is also null!");
				} else {
					return missingNodeValue;
				}
			}
			try {
				return TypeUtil.convertToBigInteger(valueNode);
			} catch (Exception e) {
				throw new Exception("Convert attribute: " + fieldName + " failed.", e);
			}
		} else {
			return null;
		}
	}

	public Date getValueAsDate(JsonNode node, int arrayIndex, boolean isNullable, boolean allowMissing, Date missingNodeValue, String pattern) throws Exception {
		JsonNode oneNode = getNodeFromArray(node, arrayIndex, isNullable, allowMissing);
		return getValueAsDate(oneNode, ".", isNullable, allowMissing, missingNodeValue, pattern);
	}
	
	public Date getValueAsDate(JsonNode node, String fieldName, boolean isNullable, boolean allowMissing, Date missingNodeValue, String pattern) throws Exception {
		JsonNode valueNode = getValueNode(node, fieldName, isNullable, allowMissing);
		if (valueNode != null) {
			if (valueNode.isMissingNode()) {
				if (isNullable == false && missingNodeValue == null) {
					throw new Exception(currentPath + ": Attribute: " + fieldName + " is missing and configured as not-nullable but the replacement value is also null!");
				} else {
					return missingNodeValue;
				}
			}
			try {
				return parseDate(valueNode.asText(), pattern);
			} catch (Exception e) {
				throw new Exception("Convert attribute: " + fieldName + " failed.", e);
			}
		} else {
			return null;
		}
	}

	private interface NodeConverter<T> {
		T convert(JsonNode node) throws Exception;
	}

	private <T> T getValueAs(JsonNode node, String fieldName, boolean isNullable, boolean allowMissing, T missingNodeValue, NodeConverter<T> converter) throws Exception {
		JsonNode valueNode = getValueNode(node, fieldName, isNullable, allowMissing);
		if (valueNode != null) {
			if (valueNode.isMissingNode()) {
				if (isNullable == false && missingNodeValue == null) {
					throw new Exception(currentPath + ": Attribute: " + fieldName + " is missing and configured as not-nullable but the replacement value is also null!");
				} else {
					return missingNodeValue;
				}
			}
			try {
				return converter.convert(valueNode);
			} catch (Exception e) {
				throw new Exception("Convert attribute: " + fieldName + " failed.", e);
			}
		} else {
			return null;
		}
	}

	public JsonNode getValueAsObject(JsonNode node, int arrayIndex, boolean isNullable, boolean allowMissing, Object dummy) throws Exception {
		JsonNode oneNode = getNodeFromArray(node, arrayIndex, isNullable, allowMissing);
		return getValueAsObject(oneNode, ".", isNullable, allowMissing, dummy);
	}

	public Character getValueAsCharacter(JsonNode node, int arrayIndex, boolean isNullable, boolean allowMissing, Character missingNodeValue) throws Exception {
		JsonNode oneNode = getNodeFromArray(node, arrayIndex, isNullable, allowMissing);
		return getValueAsCharacter(oneNode, ".", isNullable, allowMissing, missingNodeValue);
	}

	public Character getValueAsCharacter(JsonNode node, String fieldName, boolean isNullable, boolean allowMissing, Character missingNodeValue) throws Exception {
		return getValueAs(node, fieldName, isNullable, allowMissing, missingNodeValue, TypeUtil::convertToCharacter);
	}

	public Byte getValueAsByte(JsonNode node, int arrayIndex, boolean isNullable, boolean allowMissing, Byte missingNodeValue) throws Exception {
		JsonNode oneNode = getNodeFromArray(node, arrayIndex, isNullable, allowMissing);
		return getValueAsByte(oneNode, ".", isNullable, allowMissing, missingNodeValue);
	}

	public Byte getValueAsByte(JsonNode node, String fieldName, boolean isNullable, boolean allowMissing, Byte missingNodeValue) throws Exception {
		return getValueAs(node, fieldName, isNullable, allowMissing, missingNodeValue, TypeUtil::convertToByte);
	}

	/**
	 * For Talend columns of type byte[]: the json value must be a Base64 text
	 */
	public byte[] getValueAsBytes(JsonNode node, int arrayIndex, boolean isNullable, boolean allowMissing, byte[] missingNodeValue) throws Exception {
		JsonNode oneNode = getNodeFromArray(node, arrayIndex, isNullable, allowMissing);
		return getValueAsBytes(oneNode, ".", isNullable, allowMissing, missingNodeValue);
	}

	public byte[] getValueAsBytes(JsonNode node, String fieldName, boolean isNullable, boolean allowMissing, byte[] missingNodeValue) throws Exception {
		return getValueAs(node, fieldName, isNullable, allowMissing, missingNodeValue, TypeUtil::convertToBytes);
	}

	/**
	 * For Talend columns of type List: the json value must be an array
	 */
	public List<Object> getValueAsList(JsonNode node, int arrayIndex, boolean isNullable, boolean allowMissing, List<Object> missingNodeValue) throws Exception {
		JsonNode oneNode = getNodeFromArray(node, arrayIndex, isNullable, allowMissing);
		return getValueAsList(oneNode, ".", isNullable, allowMissing, missingNodeValue);
	}

	public List<Object> getValueAsList(JsonNode node, String fieldName, boolean isNullable, boolean allowMissing, List<Object> missingNodeValue) throws Exception {
		return getValueAs(node, fieldName, isNullable, allowMissing, missingNodeValue, TypeUtil::convertToList);
	}

	public ObjectNode setValue(ObjectNode node, String fieldName, Character value) {
		return setValue(node, fieldName, value, false);
	}

	public ObjectNode setValue(ObjectNode node, String fieldName, Character value, boolean omitAttrIfNullValue) {
		if (omitAttrIfNullValue && value == null) {
			return node;
		}
		node.put(fieldName, value != null ? String.valueOf(value) : null);
		return node;
	}

	public ObjectNode setValue(ObjectNode node, String fieldName, Byte value) {
		return setValue(node, fieldName, value, false);
	}

	public ObjectNode setValue(ObjectNode node, String fieldName, Byte value, boolean omitAttrIfNullValue) {
		if (omitAttrIfNullValue && value == null) {
			return node;
		}
		node.put(fieldName, value != null ? Integer.valueOf(value.intValue()) : null);
		return node;
	}

	/**
	 * Writes the bytes as Base64 text
	 */
	public ObjectNode setValue(ObjectNode node, String fieldName, byte[] value) {
		return setValue(node, fieldName, value, false);
	}

	public ObjectNode setValue(ObjectNode node, String fieldName, byte[] value, boolean omitAttrIfNullValue) {
		if (omitAttrIfNullValue && value == null) {
			return node;
		}
		node.put(fieldName, value);
		return node;
	}

	/**
	 * Writes any other value: JsonNode as it is, List as array, Map as object, others as Jackson would serialize them
	 */
	public ObjectNode setValue(ObjectNode node, String fieldName, Object value) {
		return setValue(node, fieldName, value, false);
	}

	public ObjectNode setValue(ObjectNode node, String fieldName, Object value, boolean omitAttrIfNullValue) {
		if (omitAttrIfNullValue && value == null) {
			return node;
		}
		node.set(fieldName, toJsonNode(value));
		return node;
	}

	/**
	 * Adds a value of any type to the array, null is added as json null
	 */
	public ArrayNode addValue(ArrayNode arrayNode, Object value) {
		arrayNode.add(toJsonNode(value));
		return arrayNode;
	}

	private static JsonNode toJsonNode(Object value) {
		if (value == null) {
			return NullNode.getInstance();
		} else if (value instanceof JsonNode) {
			return (JsonNode) value;
		} else if (value instanceof Character) {
			return objectMapper.getNodeFactory().textNode(String.valueOf(value));
		} else if (value instanceof Byte) {
			return objectMapper.getNodeFactory().numberNode(((Byte) value).intValue());
		} else {
			return objectMapper.valueToTree(value);
		}
	}

	public static String escape(String value) {
		if (value == null) {
			return null;
		} else if (value.isEmpty()) {
			return "";
		} else {
			StringBuilder sb = new StringBuilder();
			char c;
			int n = value.length();
			for (int i = 0; i < n; i++) {
				c = value.charAt(i);
				switch (c) {
					case '\n': sb.append("\\n"); break;
					case '\t': sb.append("\\t"); break;
					case '\"': sb.append("\\\""); break;
					case '\\': sb.append("\\\\"); break;
					case '\r': sb.append("\\r"); break;
					case '\f': sb.append("\\f"); break;
					case '\b': sb.append("\\b"); break;
					default: sb.append(c);
				}
			}
			return sb.toString();
		}
	}

	public String getCurrentPath() {
		return currentPath;
	}

	public void setCurrentPath(String currentPath) {
		if (currentPath == null) {
			currentPath = "Unknown path";
		}
		this.currentPath = currentPath;
	}
	
	public static int countNotNullAttributes(JsonNode node) {
		if (node == null) {
			throw new IllegalArgumentException("Node is null");
		} else if (node.size() == 0) {
			return 0;
		} else {
			int count = 0;
			Iterator<JsonNode> it = node.elements();
			while (it.hasNext()) {
				JsonNode valueNode = it.next();
				if (valueNode.isMissingNode() == false && valueNode.isNull() == false) {
					count++;
				}
			}
			return count;
		}
	}
	
	/**
	 * Returns a node which does not contains the root array
	 * @param unwrap if not null and true -> leaf out the root array
	 * @param die throw an exception if the root array contains more than one nodes
	 * @return the node unwrapped from an array
	 * @throws Exception
	 */
	public JsonNode getConditionalUnwrappedRootNode(Boolean unwrap, boolean die) throws Exception {
		return getConditionalUnwrappedNode(rootNode, unwrap, die);
	}
	
	/**
	 * Returns a node which does not contains the node array
	 * @param node the node to be returned
	 * @param unwrap if not null and true -> leaf out the root array
	 * @param die throw an exception if the node array contains more than one nodes
	 * @return the node unwrapped from an array
	 * @throws Exception
	 */
	public JsonNode getConditionalUnwrappedNode(JsonNode node, Boolean unwrap, boolean die) throws Exception {
		if (unwrap != null && unwrap) {
			if (node instanceof ArrayNode) {
				if (node.size() > 1) {
					if (die) {
						throw new Exception("Cannot remove root array because it contains more than one nodes (" + node.size() + ")");
					} else {
						return ((ArrayNode) node).get(0);
					}
				} else if (node.size() == 1) {
					// take the first array node
					return ((ArrayNode) node).get(0);
				} else {
					return null;
				}
			} else {
				return node;
			}
		} else {
			return node;
		}
	}
	
	public void setDefaultLocale(String localeStr) {
		if (localeStr != null && localeStr.trim().isEmpty() == false) {
			this.defaultLocale = Util.createLocale(localeStr);
		}
	}
	
	public List<JsonNode> getAttributeNodes(ObjectNode objectNode) {
		List<JsonNode> listASttributes = new ArrayList<JsonNode>();
		Iterator<String> it = objectNode.fieldNames();
		while (it.hasNext()) {
			ObjectNode node = objectMapper.createObjectNode();
			String attrName = it.next();
			node.set(attrName, objectNode.get(attrName));
			listASttributes.add(node);
		}
		return listASttributes;
	}
	
	public static JsonNode parse(String jsonContent) throws Exception {
		if (jsonContent != null && jsonContent.trim().isEmpty() == false) {
			DocumentContext docContext = staticParseContext.parse(jsonContent);
			JsonNode node = docContext.json();
			return node;
		} else {
			throw new IllegalArgumentException("Json input content cannot be empty or null");
		}
	}
	
	/**
	 * Set the schema
	 * @param schemaId - typically the job name + component name
	 * @param schemaNode the schema as JsonNode
	 * @throws Exception
	 */
	public static void setJsonSchema(String schemaId, Object schemaContent) throws Exception {
		if (schemaId == null || schemaId.trim().isEmpty()) {
			throw new IllegalArgumentException("schemaId cannot be null or empty");
		}
		if (schemaContent != null && schemaId != null && schemaId.trim().isEmpty() == false) {
			JsonNode schemaNode = null;
			if (schemaContent instanceof String) {
				schemaNode = parse((String) schemaContent);
			} else if (schemaContent instanceof JsonNode) {
				schemaNode = (JsonNode) schemaContent;
			} else if (schemaContent instanceof JsonDocument) {
				schemaNode = ((JsonDocument) schemaContent).getRootNode();
			} else {
				throw new IllegalArgumentException("Schema content must be provided as String or JsonNode. Currently got object type: " + schemaContent.getClass().getName());
			}
			schemaMap.put(schemaId, schemaNode);
			// a new schema for this id must be compiled again
			compiledSchemaMap.remove(schemaId);
		}
	}
	
	/**
	 * validates the current document against a schema
	 * @param schemaId the id of the json-schema
	 * @return a set of ValidationMessage, the set is empty if no problems found 
	 * @throws ProcessingException in case of the validation technical fails
	 */
	public String validate(String schemaId) throws Exception {
		lastValidationReport.clear();
		JsonNode schemaNode = schemaMap.get(schemaId);
		if (schemaNode != null) {
			JsonSchema v = compiledSchemaMap.get(schemaId);
			if (v == null || v.getSchemaNode() != schemaNode) {
				// not compiled yet or compiled from a schema which has been replaced meanwhile
				// the schema version is taken from $schema, without $schema draft-04 is used
				v = SchemaValidator.getJsonSchemaFactoryInstance(schemaNode).getSchema(schemaNode);
				compiledSchemaMap.put(schemaId, v);
			}
			lastValidationReport = v.validate(rootNode);
	        return buildValidationReportText(lastValidationReport);
		} else {
			throw new Exception("No json schema defined for the component: " + schemaId);
		}
	}
	
	public Set<ValidationMessage> getLastValidationReport() {
		return lastValidationReport;
	}
	
	/**
	 * Build a summary text from the report.
	 * @param report
	 * @return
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

}