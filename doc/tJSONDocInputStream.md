# tJSONDocInputStream

Reads very large JSON files with a stream parser and delivers values addressed by simple JSON paths as flow. Part of the [tJSONDoc suite](tJSONDoc.md); the file is never loaded completely into memory.

> **Applies to:** component version 18.4 (`pom.xml`), code state December 2026.
> The column *Input* of the tables is explained in [Parameter input kinds](tJSONDoc.md#parameter-input-kinds).

## How it works

- The parser walks through the file and delivers one record per element of the *JSON path to loop*.
- The columns are read with paths relative to the loop element (or absolute paths). Values of upper levels (for example a header above the loop array) are repeated in every record.
- The text values are converted into the types of the schema columns.
- Like tJSONDocOpen, this component contains the libraries of the suite.

## JSON path rules

Only a subset of JSON path is supported:

- A path starts with `$`; attributes are separated by `.`.
- Arrays are addressed with `[*]` only (all elements). A single element (`[0]`), filters and searches are not possible.

Examples: `$[*]`, `$.orders[*]`, `$[*].items[*].item_data[*]`.

## Basic settings

| Setting (UI label) | Internal name | Input | Default | Description |
|---|---|---|---|---|
| JSON file path | `FILENAME` | Java code (String, file path) | `"/path/to/large_input_file.json"` | File to read. |
| JSON path to loop | `LOOP_PATH` | Java code (String) | `"$[*]"` | Path of the elements that become records, see [JSON path rules](#json-path-rules). |
| Attributes | `COLUMN_CONFIG` | Table, one row per schema column, see below | – | Path of each column. |
| Schema | `SCHEMA` | Schema | – | The columns to read. Date patterns are used to parse dates. A not nullable column fails if its value is `null` or missing. |
| Die on error | `DIE_ON_ERROR` | Check box | **true** | Stops the job at the first error. Off: the record goes to the reject flow and the reading continues. |
| Reject Schema | `SCHEMA_REJECT` | Schema (fixed) | – | `documentNumber` (Integer, number of the element), `json` (String, the element as text), `errorMessage` (String). Only visible without *Die on error*. |

Columns of *Attributes*:

| Column (UI label) | Internal name | Input | Description |
|---|---|---|---|
| JSON path | `JSON_PATH` | Java code (String) | Path of the value. Without `$` it is appended to the loop path (for example `"id"` becomes `$[*].id`). With `$` an absolute path, for example `"$[*].header"` for a value of an upper level. |
| Use column | `USE` | Check box | Off: the column is not read. |

## Advanced settings

| Setting (UI label) | Internal name | Input | Default | Description |
|---|---|---|---|---|
| Provide loop json object | `PROVIDE_CURRENT_JSON_OBJECT` | Check box | **true** | Builds the current loop element as `JsonNode` and publishes it as `CURRENT_NODE`, so tJSONDocInput can read further details of it. Costs some performance (typically 2–5 %). |

## Return values

| Return value | Type | Availability | Description |
|---|---|---|---|
| `CURRENT_NODE` | Object (`JsonNode`) | flow | Current loop element, with *Provide loop json object* |
| `NB_LINE` | Integer | after | Number of delivered records |
| `NB_LINE_REJECTED` | Integer | after | Number of rejected records |
| `ERROR_MESSAGE` | String | after | Last error message |

## Scenario: Read nested arrays

Input:

```json
[
  { "header": "global header1",
    "items": [
      { "group_header": "group_header11",
        "item_data": [ {"item-key": 111}, {"item-key": 112}, {"item-key": 113} ] },
      { "group_header": "group_header12",
        "item_data": [ {"item-key": 121}, {"item-key": 122}, {"item-key": 123} ] } ] },
  { "header": "global header2",
    "items": [ ... ] }
]
```

Settings: loop path `"$[*].items[*].item_data[*]"`, columns `header` with `"$[*].header"`, `group_header` with `"$[*].items[*].group_header"` and `item_key` with `"$[*].items[*].item_data[*].item-key"`.

![Job and settings](tJSONDocInputStream_nested_arrays.png)

Output:

```
header        |group_header  |item_key
global header1|group_header11|111
global header1|group_header11|112
global header1|group_header11|113
global header1|group_header12|121
...
global header2|group_header22|223
```

## Known limitations

- Only the path subset described above.
- Values of upper levels must appear in the file **before** the loop array to be available in its records.

## Troubleshooting

| Symptom | Cause and solution |
|---|---|
| `Input file: ... does not exists!` | Path wrong. |
| No records | The loop path does not match; check `[*]` for every array on the way. |
| `Not-nullable attribute: ... is null in record index: ...` | Make the column nullable or check the path. |
