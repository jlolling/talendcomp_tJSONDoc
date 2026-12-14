# tJSONDocTraverseFields

Walks recursively through a node of a JSON document of the [tJSONDoc suite](tJSONDoc.md) and delivers every simple value (and optionally every object and array) as one record with its JSON path. Useful for documents whose structure is not known in advance, for example to store them as key value pairs.

> **Applies to:** component version 18.4 (`pom.xml`), code state December 2026.
> The column *Input* of the tables is explained in [Parameter input kinds](tJSONDoc.md#parameter-input-kinds).

## How it works

- The component takes the **current node** of the selected component (for tJSONDocOpen the whole document) and walks through all objects and arrays below it.
- Depending on *Kind of Output* it delivers a record for every simple value (text, number, boolean, `null`), for every object and array, or for both.
- The component can start a flow or work inside a flow. Inside a flow it walks once per incoming record, for example through a document that a tJSONDocOpen with *Read from input flow column* creates per record. Incoming columns whose names match columns of the output schema are passed through.
- The paths start with `$` at the traversed node. Array elements are written with their index, for example `$.order.items[2].price`.

## Basic settings

| Setting (UI label) | Internal name | Input | Default | Description |
|---|---|---|---|---|
| JSON Document | `JSON_DOCUMENT` | Component list (tJSONDocOpen, tJSONDocInput, tJSONDocExtractFields, tJSONDocOutput, tJSONDocMerge, tJSONDocSave) | – | Component whose current node is traversed. |
| Max level of recursive traverse | `MAX_LEVEL` | Java code (Integer) | – | Deepest level that is delivered (see column `LEVEL`). Deeper parts are skipped completely. Empty or `0`: no limit. |
| Kind of Output | `OUTPUT_TYPE` | Closed list: `ONLY_VALUES` (Only values), `VALUES_AND_JSON_NODES` (Values and json nodes), `ONLY_JSON_NODES` (Only json nodes) | Only values | Which parts are delivered. *Json nodes* are the traversed node itself, every object and every array that contains objects or arrays. Arrays of simple values are not delivered as node, only their values. |
| Exclude array nodes | `EXCLUDE_ARRAY_NODES` | Check box | false | Delivers only objects, no arrays. Only visible with *Only json nodes*. |
| Schema | `SCHEMA` | Schema | – | Columns of the output flow. The columns below are fixed; you can add columns for the pass-through of the incoming flow. |

The advanced settings contain only the release label.

## Output schema

| Column | Type | Description |
|---|---|---|
| `JSON_PATH` | String | Path of the value or node, starting with `$`, for example `$.publisher[0].name` |
| `LEVEL` | Integer | Depth of the path: the number of attribute names and array indexes after `$`. `$.name` is 1, `$.publisher[0].name` is 3, the traversed node itself is 0. |
| `ATTRIBUTE_NAME` | String | Name of the attribute. For array elements the name of the array, for the traversed node itself `$`. |
| `VALUE` | Object | The value: `String`, `Long` (or `BigInteger` for very large integers), `Double`, `BigDecimal`, `Boolean` or `null`. For nodes the `JsonNode` itself. |
| `IS_ARRAY_VALUE` | Boolean | true if the value is an element of an array |
| `COUNT_ATTRIBUTES` | Integer | Number of records delivered by this traversal (the same in every record of one run) |
| `IS_JSON_NODE` | Boolean | true if `VALUE` is an object or array node |

## Return values

| Return value | Type | Availability | Description |
|---|---|---|---|
| `NB_LINE` | Integer | After | Number of delivered records |
| `CURRENT_NODE` | Object (`JsonNode`) | After | The last delivered object or array node. Not set with *Only values* or without output flow. |
| `ERROR_MESSAGE` | String | After | Error message |

## Scenario: All values of a document as key value pairs

![Job design and schema](tJSONDocTraverseFields_example_job_design.png)

tFixedFlowInput delivers one record with the column `any_column` and the document. tJSONDocOpen parses it, tJSONDocTraverseFields walks through the document with *Only values* and no level limit. `any_column` is passed through because the output schema contains a column with the same name.

![Input document and result](tJSONDocTraverseFields_example_input_output.png)

The document delivers 17 values. The values of the objects in the array `publisher` have level 4 (`2012-09-11`, `publisher`, the index and the attribute), the values of the value array `total` have level 3 and *IS_ARRAY_VALUE* = true.

## Known limitations

- `NB_LINE` is counted per job run, not per incoming record: inside a flow or an iteration it sums up the records of all runs. It is only counted if an output flow is connected; without output flow the component delivers nothing. Use `COUNT_ATTRIBUTES` for the number of records of one run.
- *Max level of recursive traverse* is read only once per job run (on the first run of the component).
- Empty objects and empty arrays deliver no record with *Only values*.

## Troubleshooting

| Symptom | Cause and solution |
|---|---|
| No records | The selected component has no current node yet (check the order of the subjobs), or *Max level* is too small. |
| Values of an array of simple values are missing as node | Arrays of simple values are delivered only as values, not as node. |
| Pass-through column stays empty | The column must have exactly the same name in the incoming and the output schema. |
