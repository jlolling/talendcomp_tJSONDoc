# tJSONDocDiff

Compares two JSON documents (or parts of them) of the [tJSONDoc suite](tJSONDoc.md) semantically and delivers every difference as one record with its JSON path, the reference value and the test value.

> **Applies to:** component version 18.4 (`pom.xml`), code state December 2026.
> The column *Input* of the tables is explained in [Parameter input kinds](tJSONDoc.md#parameter-input-kinds).

## How it works

- One document is the **reference**, the other the **test**. Both are taken either from a text or `JsonNode` (*Read from input field*) or from the current node of another tJSONDoc component (*Read from components*). An optional JSON path selects the node to compare within each document.
- The comparison is **semantic**: the order of the attributes of an object does not matter, and numbers are compared by their value (`1` equals `1.0`). Other values are compared by their JSON text, so the text `"1"` and the number `1` differ.
- Objects are compared attribute by attribute, recursively. An attribute that exists only on one side is a difference.
- Arrays are compared **element by element at the same index**. If one array is longer, every additional element is a difference. *Sort key for arrays* and *Ignore array indexes* relax this, see below.
- If the two values at a path have different kinds (object, array, simple value), the difference is reported once at this path with *TYPE_MISMATCH* = true; the content below it is not compared.
- Every path is reported only once. Equal documents deliver no record.
- The component starts a flow (no input flow). It runs the comparison completely and then delivers the differences.

### Paths and values of a difference

| Situation | `JSON_PATH` | Reference value | Test value |
|---|---|---|---|
| Values differ | path of the value, for example `$.order.items[2].price` | the reference value | the test value |
| Attribute only in the reference | path of the attribute | the value | `null` (Java null) |
| Attribute only in the test | path of the attribute | JSON `null` (text `"null"`) | the value |
| Array element only in the reference | path with index, for example `$.items[3]` | the element | JSON `null` |
| Array element only in the test | path with index | JSON `null` | the element |
| Different kinds | path of the node | the reference node | the test node |
| JSON path of one side does not exist | `$` | the found node or JSON `null` | the found node or JSON `null` |

The paths always start with `$` at the compared node, not at the root of the document, if a JSON path was used to select the node.

## Basic settings

| Setting (UI label) | Internal name | Input | Default | Description |
|---|---|---|---|---|
| Schema for Differences | `SCHEMA` | Schema (fixed) | – | Columns of the output flow, see [Output schema](#output-schema). |
| **Reference** | | | | |
| Setup Reference | `REF_SETUP` | Closed list: `READ_FROM_INPUT` (Read from input field), `READ_FROM_COMPONENTS` (Read from components) | Read from input field | Where the reference document comes from. |
| Reference component | `REF_JSON_COMPONENT` | Component list (tJSONDocOpen, tJSONDocInput, tJSONDocOutput, tJSONDocSave, tJSONDocMerge) | – | Component whose current node is the reference. Only visible with *Read from components*. |
| Reference input | `REF_JSON_CONTENT` | Java code (String or JsonNode) | – | Reference document, for example `(String) globalMap.get("expected_json")`. Only visible with *Read from input field*. |
| JsonPath to address the reference node | `REF_JSON_PATH` | Java code (String) | – | JSON path of the node to compare, for example `"$.products[*]"`. Empty: the whole reference. |
| **Test** | | | | |
| Setup test | `TEST_SETUP` | Closed list: `READ_FROM_INPUT`, `READ_FROM_COMPONENTS` | Read from input field | Where the test document comes from. |
| Test component | `TEST_JSON_COMPONENT` | Component list (as for the reference) | – | Component whose current node is the test. Only visible with *Read from components*. |
| Test input | `TEST_JSON_CONTENT` | Java code (String or JsonNode) | – | Test document. Only visible with *Read from input field*. |
| JsonPath to address test node | `TEST_JSON_PATH` | Java code (String) | – | JSON path of the node to compare. Empty: the whole test document. |
| **Comparison** | | | | |
| Empty values and null values are equal | `TAKE_EMPTY_LIKE_NULL` | Check box | false | An empty object `{}`, an empty array `[]`, a JSON `null` and a missing attribute are taken as equal. Empty strings are **not** taken as `null`. |
| Ignore array indexes (while comparing value arrays) | `IGNORE_ARRAY_INDEX` | Check box | false | A simple value in a test array is not reported if the reference array contains it at any position. Elements beyond the length of the shorter array are still reported. Objects and arrays as elements are still compared by index. |
| Sort key for arrays | `ROOT_ARRAY_SORT_KEY` | Java code (String) | – | Name of an attribute of the array elements. Before comparing, the elements of **every** array (on both sides) are sorted by this attribute: text alphabetically, numbers by value. Elements without this attribute keep their order. Use it to compare arrays of objects whose order differs, for example `"product_id"`. |

The advanced settings contain only the release label.

## Output schema

The schema is fixed.

| Column | Type | Description |
|---|---|---|
| `JSON_PATH` | String | Path of the difference, starting with `$` at the compared node |
| `REF_VALUE_STRING` | String | Reference value as JSON text |
| `REF_VALUE_NODE` | Object (`JsonNode`) | Reference value as node |
| `TEST_VALUE_STRING` | String | Test value as JSON text |
| `TEST_VALUE_NODE` | Object (`JsonNode`) | Test value as node |
| `TYPE_MISMATCH` | Boolean | true if the two values have different kinds (object, array, simple value) |

The `*_STRING` columns contain the JSON text: a text value keeps its double quotes (`"abc"`), a JSON `null` is the text `null`, a missing value is Java `null` (see [Paths and values of a difference](#paths-and-values-of-a-difference)).

## Return values

| Return value | Type | Availability | Description |
|---|---|---|---|
| `COUNT_DIFFERENCES` | Integer | After | Number of differences |
| `CURRENT_NODE` | Object (`JsonNode`) | Flow | Reference value of the current difference |
| `CURRENT_PATH` | String | Flow | Path of the current difference |
| `REF_VALUE_NODE` | Object (`JsonNode`) | Flow | Reference value of the current difference |
| `TEST_VALUE_NODE` | Object (`JsonNode`) | Flow | Test value of the current difference |
| `ERROR_MESSAGE` | String | After | Error message if the comparison failed |

## Scenarios

### Scenario 1: Compare two documents completely

![Compare two documents](tJSONDocDiff_example2_job.png)

Two tJSONDocOpen read the expected and the actual document. tJSONDocDiff compares them completely (no JSON path) and writes every difference to tLogRow. To let a test job fail on differences, check `((Integer) globalMap.get("tJSONDocDiff_1_COUNT_DIFFERENCES")) > 0` in a *Run if* to a tDie.

### Scenario 2: Compare arrays of objects in a different order

![Compare product lists sorted by product_id](tJSONDocDiff_example_job.png)

Both documents contain a product list whose order is not defined. Both JSON paths select `$.products[*]`, *Sort key for arrays* `"product_id"` sorts the products on both sides, so products with the same id are compared with each other. tFilterColumns keeps the columns of interest.

## Known limitations

- Arrays are compared by index. Without a sort key, an element inserted at the start of an array makes all following elements differ.
- *Ignore array indexes* checks only whether a test value exists in the reference array, not how often. `[1, 1, 2]` and `[1, 2, 2]` are equal with this option.
- The sort key is applied to all arrays of the compared documents, not only to the root array, although the internal name is `ROOT_ARRAY_SORT_KEY`.
- tJSONDocExtractFields cannot be selected as reference or test component.

## Troubleshooting

| Symptom | Cause and solution |
|---|---|
| One difference at `$` with the whole document | The JSON path of one side does not exist, or the selected component has no current node yet. Check the path and the order of the subjobs. |
| Many differences in an array although the content is the same | The order of the elements differs. Set *Sort key for arrays* or, for arrays of simple values, *Ignore array indexes*. |
| `"1"` and `1` reported as difference | Text and number are different JSON values. Fix the type in the document that is built. |
| `{}` or `[]` reported against a missing attribute | Switch on *Empty values and null values are equal*. |
