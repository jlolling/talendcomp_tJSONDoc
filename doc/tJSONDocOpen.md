# tJSONDocOpen

Creates a JSON document or reads it from a file, a text, a flow column or a variable. Root of all other components of the [tJSONDoc suite](tJSONDoc.md); optionally validates the document with a JSON schema.

> **Applies to:** component version 18.2 (`pom.xml`), code state December 2026.
> The column *Input* of the tables is explained in [Parameter input kinds](tJSONDoc.md#parameter-input-kinds).

## How it works

- The component creates the document and publishes its root node as `CURRENT_NODE` (path `$`). All other components reference it directly or through other components.
- It contains the libraries of the suite (together with tJSONDocInputStream) and is therefore needed in every job.
- Placed at the start of a job it builds one document. Placed in a flow or iteration it builds one document per record or iteration; with *Read from input flow column* the content comes from the incoming record.
- If a JSON schema is configured (advanced settings), the document can be validated right after reading. The same schema is used by tJSONDocSave.

## Basic settings

| Setting (UI label) | Internal name | Input | Default | Description |
|---|---|---|---|---|
| Setup the document as/from | `SETUP` | Closed list, see below | New empty object | Where the document comes from. |
| Simplified line breaks | `SIMPLIFIED_LINE_BREAKS` | Check box | **true** | The Java code in *JSON content (Java)* can contain line breaks inside the String literal; they are joined automatically. See [Java code content](#java-code-content). Only visible with *Read from input field below as Java Code*. |
| JSON content (Java) | `JSON_CONTENT` | Java code (String, JsonNode or File) | – | Java expression delivering the content, for example `context.json`, `(String) globalMap.get("request_body")` or a String literal. Only visible with *Read from input field below as Java Code*. |
| Use the plain text content only as test data (default is the Java based content if not null) | `USE_PLAIN_TEXT_ONLY_AS_TEST` | Check box | **true** | See [Plain text as test data](#plain-text-as-test-data). Only visible with *Read from input field below as plain text*. |
| JSON content (Plain text) | `JSON_CONTENT_PLAIN_TEXT` | Plain text | `{}` | The JSON document as it is, without quotes or escaping. Only visible with *Read from input field below as plain text*. |
| Filename | `FILENAME` | Java code (String, file path) | `"/path/to/input_file.json"` | File to read (UTF-8). Only visible with *Read from file*. |
| Input column | `JSON_INPUT_COLUMN` | Column list (incoming flow) | – | Column of the incoming flow with the content: String, `JsonNode` or `File`. A `null` value stops the job. Only visible with *Read from input flow column*. |
| Validate input | `VALIDATE_INPUT` | Check box | false | Validates the document with the JSON schema. Only visible if a JSON schema is configured in the advanced settings. |
| Die on validation errors | `DIE_ON_VALIDATE_ERRORS` | Check box | **true** | Stops the job if the validation finds problems. Off: the problems are counted in `NB_VALIDATION_PROBLEMS` and can be read with [tJSONDocValidationInput](tJSONDocValidationInput.md). Only visible with *Validate input*. |

Values of *Setup the document as/from*:

| Value (UI label) | Internal value | Result |
|---|---|---|
| New empty object | `EMPTY_OBJECT` | `{}` |
| New empty array | `EMPTY_ARRAY` | `[]` |
| Read from input flow column | `READ_FROM_FLOW` | Content of a column of the incoming record. Useful to build or read one document per record, for example per request of a tRESTRequest. |
| Read from file | `READ_FROM_FILE` | Content of a file |
| Read from input field below as Java Code | `READ_FROM_INPUT` | Result of a Java expression |
| Read from input field below as plain text | `READ_FROM_INPUT_PLAIN_TEXT` | The text as it is. Very handy for tests: paste the document. |

## Advanced settings

| Setting (UI label) | Internal name | Input | Default | Description |
|---|---|---|---|---|
| JSON Schema | `SETUP_JSON_SCHEMA` | Closed list: `NO_JSON_SCHEMA` (No JSON Schema), `READ_SCHEMA_FROM_PLAIN_TEXT` (Read from plain text), `READ_SCHEMA_FROM_JAVA` (Read from Java Code) | No JSON Schema | Source of the JSON schema used for validation in this component and in tJSONDocSave. |
| JSON Schema as plain text | `JSON_SCHEMA_CONTENT_PLAIN_TEXT` | Plain text | – | The schema as it is. Only visible with *Read from plain text*. |
| JSON Schema as Java Code | `JSON_SCHEMA_CONTENT_JAVA` | Java code (String) | – | Java expression delivering the schema, for example `context.json_schema`. Only visible with *Read from Java Code*. |

The schema version is taken from the `$schema` keyword of the schema; without it draft 4 is assumed.

## Java code content

With *Read from input field below as Java Code* the field contains a Java expression. Classic Java String concatenation works:

```java
"{\n"
    + "  \"level-1\" : {\n"
    + "    \"id\" : \"abc\"\n"
    + "  }\n"
    + "}"
```

With *Simplified line breaks* the literal can simply span several lines, like an SQL statement in a database input component. Double quotes inside must still be escaped, and the whole text needs a double quote at the start and the end:

```java
"{
   \"level-1\" : {
     \"id\" : \"abc\"
   }
}"
```

## Plain text as test data

With *Read from input field below as plain text* and *Use the plain text content only as test data*, the component first evaluates the Java expression of *JSON content (Java)*. Only if it delivers nothing (`null` or empty), the plain text is used, and a note is written to the error output. This way a job can contain a test document and still use the real input (for example `context.json`) when it is set. See [Known limitations](#known-limitations).

## Return values

| Return value | Type | Description |
|---|---|---|
| `CURRENT_NODE` | Object (`JsonNode`) | Root node of the document |
| `CURRENT_PATH` | String | Always `$` |
| `COUNT_ROOT_OBJECTS` | Integer | Number of elements of the root node (first level, not recursive) |
| `NB_VALIDATION_PROBLEMS` | Integer | Number of problems found by the validation, `0` if none |
| `ERROR_MESSAGE` | String | Error message, for example of the parser |

## Scenario

See [tJSONDocValidationInput](tJSONDocValidationInput.md#scenario) for a document that is validated when it is read and when it is saved.

## Known limitations

- With *Use the plain text content only as test data* the field *JSON content (Java)* is evaluated although it is not visible in this mode. Switch to *Read from input field below as Java Code* to see or change it.
- The whole document is held in memory. For very large files use [tJSONDocInputStream](tJSONDocInputStream.md).

## Troubleshooting

| Symptom | Cause and solution |
|---|---|
| `Content to setup the JSON document cannot be null!` | The Java expression or the variable delivers `null`. |
| `JSON input file: ... does not exists or is not readable!` | Path wrong or not readable. |
| Parser error (`Unexpected character ...`) | The content is not valid JSON; the message names line and column. |
| Compile error in the job with *Read from input field below as Java Code* | Quotes inside the text are not escaped, or the text does not start and end with a double quote. |
| `NoClassDefFoundError` of Jackson classes in other components | The job has no tJSONDocOpen or tJSONDocInputStream, which bring the libraries. |
