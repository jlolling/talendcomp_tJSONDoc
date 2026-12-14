# tJSONDocSave

Renders a JSON document of the [tJSONDoc suite](tJSONDoc.md) as text: into a file, into a column of the output flow, as return value, or to the standard output. Optionally validates it with the JSON schema of tJSONDocOpen.

> **Applies to:** component version 18.2 (`pom.xml`), code state December 2026.
> The column *Input* of the tables is explained in [Parameter input kinds](tJSONDoc.md#parameter-input-kinds).

## How it works

- The component takes the **current node** of the selected component (for tJSONDocOpen the whole document) and renders it.
- It is not mandatory: the document can also be used directly as `JsonNode` from the return value `CURRENT_NODE` of tJSONDocOpen.
- With an output flow the component delivers one record with the content in the selected column.

## Basic settings

| Setting (UI label) | Internal name | Input | Default | Description |
|---|---|---|---|---|
| JSON document root | `JSON_DOCUMENT` | Component list | – | Component whose current node is rendered. Usually the tJSONDocOpen; for validation it must be the tJSONDocOpen with the schema. |
| Write output as file | `OUTPUT_AS_FILE` | Check box | false | Writes the content into a file (UTF-8, line breaks `\n`). Missing directories are created. |
| Output file path | `OUTPUT_FILE_PATH` | Java code (String, file path) | `"/path/to/output_file.json"` | Target file. Only visible with *Write output as file*. |
| Schema | `SCHEMA` | Schema | – | Schema of the output flow. |
| Output schema column | `JSON_OUTPUT_COLUMN` | Column list | – | Column of the output flow that receives the content. Type String, or Object with *Output as Node*. |
| Output as Node (No String rendering, expects data type Object) | `OUTPUT_AS_NODE` | Check box | false | Delivers the `JsonNode` itself into the output column instead of text. The file output (if any) is still written as text. |
| Pretty print | `PRETTY_PRINT` | Check box | **true** | Indented, human-readable text. Off: everything in one line. Only visible without *Output as Node*. See [Known limitations](#known-limitations). |
| Ignore Empty Values | `IGNORE_EMPTY` | Check box | false | Leaves out attributes with `null` values, empty strings, empty arrays and empty objects. Only visible without *Output as Node*. |
| Write the content to standard out | `STD_OUTPUT` | Check box | false | Prints the text to the standard output, for debugging. Only visible without *Output as Node*. |
| Conditionally remove the a root array | `REMOVE_ROOT_ARRAY` | Check box | false | Renders the first element instead of the root array, if the condition below is true. Useful if the document was built as array but one object is expected. |
| Boolean expression to allow the root array removal | `REMOVE_ROOT_ARRAY_CONDITION` | Java code (Boolean) | `true` | Condition for the removal, for example `((Integer) globalMap.get("tJSONDocOutput_1_NB_LINE")) == 1`. Only visible with *Conditionally remove the a root array*. |
| Die while removing the root array if it contains more than one object | `DIE_IF_REMOVAL_NOT_POSSIBLE` | Check box | **true** | Stops the job if the array has more than one element. Off: only the first element is rendered, the others are dropped. Only visible with *Conditionally remove the a root array*. |
| Validate output | `VALIDATE_OUTPUT` | Check box | false | Validates the document with the JSON schema of the tJSONDocOpen selected as *JSON document root*. |
| Die on validation errors | `DIE_ON_VALIDATE_ERRORS` | Check box | **true** | Stops the job if the validation finds problems. Off: the problems are in `ERROR_MESSAGE` and can be read with [tJSONDocValidationInput](tJSONDocValidationInput.md). Only visible with *Validate output*. |

## Return values

| Return value | Type | Description |
|---|---|---|
| `JSON_STRING` | String | The rendered text (not set with *Output as Node*) |
| `OUTPUT_FILE_PATH` | String | Path of the written file |
| `CURRENT_NODE` | Object (`JsonNode`) | The rendered node (after removing the root array) |
| `ERROR_MESSAGE` | String | Error message, or the validation problems as text |

## Scenario

![Settings: file and output column](tJSONDocSave_settings.png)

The document of `tJSONDocOpen_1` is written pretty printed into a file whose name contains a sequence number, and delivered in the column `json` of the output flow. Empty values are left out.

## Known limitations

- *Pretty print* and *Ignore Empty Values* also apply to the file output, but are hidden with *Output as Node*. With *Output as Node* and *Write output as file* the file is written with the last settings of these hidden options.
- An empty root array is rendered as `{}` when *Conditionally remove the a root array* applies.
- Validation is only possible with a tJSONDocOpen as *JSON document root*, because the schema belongs to it.

## Troubleshooting

| Symptom | Cause and solution |
|---|---|
| `Cannot remove root array because it contains more than one nodes` | The condition was true but the array has several elements. Fix the condition, or switch off *Die while removing*. |
| `Cannot create output dir` | No permission for the directory. |
| The output column stays empty | *Output schema column* not set, or type String with *Output as Node*. |
