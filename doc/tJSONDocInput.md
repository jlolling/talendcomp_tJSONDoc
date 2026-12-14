# tJSONDocInput

Selects nodes of a JSON document of the [tJSONDoc suite](tJSONDoc.md) with a JSON path and reads their attributes (or values) as flow. Chained with other tJSONDoc components it reads documents of any depth.

> **Applies to:** component version 18.4 (`pom.xml`), code state December 2026.
> The column *Input* of the tables is explained in [Parameter input kinds](tJSONDoc.md#parameter-input-kinds).
> **Variant:** [tJSONDocExtractFields](tJSONDocExtractFields.md) does the same inside a flow (per incoming record).

## How it works

- The component starts at the **current node** of the parent component and addresses the **loop node** with *JSON path to loop*.
- What it delivers depends on the loop node:

  | Loop node | Output |
  |---|---|
  | Object | one record with the attributes of the object |
  | Array of objects | one record per object |
  | Array of values | one record per value; the value goes into the schema column(s) (one column is useful here) |
  | Array of arrays (with *Array of arrays*) | one record per inner array; the columns are read by their *Array index* |

- During the flow the current object is published as `CURRENT_NODE`, so other components (tJSONDocInput, tJSONDocOutput, ...) can use it as parent, typically connected with *Iterate*.
- The value of each column is also put into `globalMap` under `<component name>.<column name>`. This is the way to bring values of higher levels into the flow of a deeper level (for example in a tMap).

## Basic settings

| Setting (UI label) | Internal name | Input | Default | Description |
|---|---|---|---|---|
| Parent JSON Document | `JSON_DOCUMENT` | Component list | – | Component whose current node is the starting point: tJSONDocOpen, tJSONDocInput, tJSONDocOutput, tJSONDocMerge or tJSONDocSave. |
| Take the values from the referenced parent object | `USE_PARENT_AS_CURRENT_OBJECT` | Check box | false | Reads directly from the current node of the parent (same as path `"."`). Useful to read other attributes of the same object with other constraints. |
| JSON path to loop | `PARENT_JSON_PATH` | Java code (String) | `"$"` | Path to the loop node. Starting with `$`: absolute from the root, with full JsonPath syntax. Otherwise relative to the current node of the parent, for example `"items"`. See [JSON paths](tJSONDoc.md#json-paths). Only visible without *Take the values from the referenced parent object*. |
| Send an empty output record if the parent does not exists | `PROVIDE_EMPTY_OUTPUT_IF_PARENT_DOES_NOT_EXISTS` | Check box | false | If the loop node is missing or empty, one record is delivered anyway (all attributes missing). This way default values for missing attributes can be applied. |
| Die if parent attribute does not exists | `DIE_IF_PARENT_JSON_PATH_DOES_NOT_EXISTS` | Check box | false | Stops the job if the loop node does not exist or is `null`. Only visible without *Send an empty output record*. |
| Die if parent object is empty | `DIE_IF_PARENT_JSON_OBJECT_IS_EMPTY` | Check box | false | Stops the job if the loop node is an empty array or object. Only visible without *Send an empty output record*. |
| Structure of incoming objects | `INPUT_STRUCTURE` | Closed list: `ARRAY_OF_OBJECTS` (Json objects (in an array or as single object)), `ARRAY_OF_VALUES` (Array of values), `ARRAY_OF_ARRAYS` (Array of arrays) | Json objects | Expected structure of the loop node, see the table above. With *Json objects* a value element in the array is an error. |
| Attributes | `COLUMN_CONFIG` | Table, one row per schema column, see below | – | How each column is read. |
| Provide values as comma separated list (as return value -> Outline) | `PROVIDE_VALUES_AS_COMMA_SEP_LIST` | Check box | false | Collects all read values (not `null`) of all columns into the return value `VALUES_AS_COMMA_SEP_LIST`, for example to use them in a `where ... in (...)` of the next query. Useful with one column. |
| As SQL list without brackets | `PROVIDE_VALUES_AS_COMMA_SEP_LIST_SQL` | Check box | false | Puts texts in single quotes (`'a','b'`, quotes doubled). Numbers stay without quotes. Only visible with *Provide values as comma separated list*. |
| Schema | `SCHEMA` | Schema | – | The columns to read. Date patterns are used to parse dates, the *Nullable* flag matters (see below). |

Columns of *Attributes*:

| Column (UI label) | Internal name | Input | Description |
|---|---|---|---|
| Json path | `ATTRIBUTE_ALIAS` | Java code (String) | Name of the attribute if it differs from the schema column name, for example `"item-key"` (names with `-` are not possible as column names). Can also be a relative path into the object, for example `"address.city"` or `"phones[0]"`. Empty: the schema column name. |
| Array index | `ARRAY_INDEX` | Java code (int) | Only with *Array of arrays*: index of the value in the inner array. Empty: the position of the column in the schema. |
| Use column | `USE` | Check box | Off: the column is not read and stays `null`. |
| Allow missing | `MISSING_ATTRIBUTE_ALLOWED` | Check box | The attribute may be missing. Without this option a missing attribute always stops the job. |
| Value if the attribute is missing | `MISSING_ATTRIBUTE_REPLACEMENT` | Java code (type of the column) | Value for a missing attribute, for example `9999` to recognize missing values later. Only with *Allow missing*. A `null` value is not missing and stays `null`. |

**Missing and `null`:**

| Attribute | Column nullable | Column not nullable |
|---|---|---|
| has a value | value | value |
| is `null` | `null` | error |
| is missing, *Allow missing* off | error | error |
| is missing, *Allow missing* on | replacement value or `null` | replacement value; error if there is none |

## Advanced settings

| Setting (UI label) | Internal name | Input | Default | Description |
|---|---|---|---|---|
| Default locale | `DEFAULT_LOCALE` | Java code (String) | `"en_UK"` | Locale to parse dates with month or day names, format `"de"` or `"de_DE"`. |

## Return values

| Return value | Type | Availability | Description |
|---|---|---|---|
| `CURRENT_NODE` | Object (`JsonNode`) | flow | The current object (or value) |
| `CURRENT_PATH` | String | flow | Path of the loop node |
| `COUNT_OBJECTS` | Integer | flow | Number of elements of the loop node |
| `PARENT_ATTRIBUTE_EXISTS` | Boolean | flow | `true` if the loop node exists |
| `NB_NOT_NULL_ATTRIBUTES` | Integer | flow | Number of attributes of the current record that are not `null` |
| `NB_LINE` | Integer | after | Number of delivered records |
| `VALUES_AS_COMMA_SEP_LIST` | String | after | The collected values, with *Provide values as comma separated list* |
| `ERROR_MESSAGE` | String | after | Error message |

## Scenarios

### Scenario 1: Read a document with several levels

Each tJSONDocInput is connected with *Iterate* to the flow of the level above and uses it as parent, so it runs once per object of the upper level.

![Chained components](tJSONDocInput_example_job1.png)

A variant where a deeper level is read from the root and another from the upper level:

![Variant](tJSONDocInput_example_job.png)

The levels can also be started with *OnComponentOk* after a tJava that prepares values:

![Variant with OnComponentOk](tJSONDocInput_example_job2.png)

Settings of a level with an absolute path and a replacement value for a missing attribute:

![Absolute path and replacement value](tJSONDocInput_test_job.png)

The path `"$.participation.rolenames"` starts at the root. The column `language_id` gets `9999` if the attribute is missing.

### Scenario 2: Several nested arrays in one flow

Goal: the values of the upper levels and the details of the lowest level in one flow.

Input:

```json
[
  { "header": "global header1",
    "items": [
      { "group_header": "group_header1",
        "item_data": [ {"item-key": 1}, {"item-key": 2}, {"item-key": 3} ] },
      { "group_header": "group_header2",
        "item_data": [ {"item-key": 1}, {"item-key": 2}, {"item-key": 3} ] } ] },
  { "header": "global header2",
    "items": [ ... ] }
]
```

Desired output:

```
header        |group_header |item_key
global header1|group_header1|1
global header1|group_header1|2
global header1|group_header1|3
global header1|group_header2|1
...
```

The first tJSONDocInput (`root`) references the tJSONDocOpen, every following one its predecessor (`items` with path `"items"`, `item_data` with path `"item_data"` and *Json path* `"item-key"`):

![Job with nested arrays](tJSONDocInput_example_job_nested_arrays.png)

A tMap adds the values of the upper levels from `globalMap`, for example `(String) globalMap.get("tJSONDocInput_1.header")`:

![Values of the upper levels in a tMap](tJSONDocInput_example_job_nested_arrays_tmap.png)

For very large files the same can be done with [tJSONDocInputStream](tJSONDocInputStream.md#scenario-read-nested-arrays).

## Known limitations

- The whole document is in memory; for very large files use tJSONDocInputStream.

## Troubleshooting

| Symptom | Cause and solution |
|---|---|
| `Path: ... does not exist or is null!` | *Die if parent attribute does not exists* is on and the loop node is missing. |
| `The parent node contains a value node at position ...` | The loop node is an array of values; choose *Array of values*. |
| `Attribute: ... is missing but mandatory!` | The attribute is missing; set *Allow missing* if this is expected. |
| `Attribute: ... is missing and configured as not-nullable but the replacement value is also null!` | Make the column nullable or set a replacement value. |
| `value is null but configured as not-nullable!` | Make the column nullable. |
| `No JSON document received from the parent component` | The parent has not run yet. Connect this component with *Iterate* or *OnComponentOk* after its parent. |
| Wrong dates | Set the date pattern in the schema column; the default is `yyyy-MM-dd'T'HH:mm:ss.SSS`. |
