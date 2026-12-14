# tJSONDocOutput

Creates objects, arrays and values in a JSON document of the [tJSONDoc suite](tJSONDoc.md) and writes the incoming flow into them. Chained with other tJSONDoc components it builds documents of any depth; with the foreign key mode child objects are assigned to their parents with one query per level.

> **Applies to:** component version 18.2 (`pom.xml`), code state December 2026.
> The column *Input* of the tables is explained in [Parameter input kinds](tJSONDoc.md#parameter-input-kinds).

## Contents

1. [How it works](#how-it-works)
2. [Basic settings](#basic-settings)
3. [Advanced settings](#advanced-settings)
4. [Output structures](#output-structures)
5. [Foreign key assignment](#foreign-key-assignment)
6. [Return values](#return-values)
7. [Scenarios](#scenarios)
8. [Troubleshooting](#troubleshooting)

## How it works

- The component starts at the **current node** of the parent component and finds or creates the node given by *JSON path for the parent* (missing nodes along the path are created).
- For every incoming record it writes the columns as attributes or values, depending on the [output structure](#output-structures).
- The node written last is published as `CURRENT_NODE`. Child components that reference this component work on this node; connect them with *Iterate* to the output flow, so that they run once per written record.
- The output flow is mainly used to trigger the child components with *Iterate* once per written record.

## Basic settings

| Setting (UI label) | Internal name | Input | Default | Description |
|---|---|---|---|---|
| Parent JSON Document | `JSON_DOCUMENT` | Component list | – | Component whose current node is the starting point: tJSONDocOpen, tJSONDocOutput, tJSONDocInput, tJSONDocExtractFields or tJSONDocMerge. |
| Use foreign key column to address the parent node. | `AUTOMATIC_PARENT_CHILD_RELATIONS` | Check box | false | Assigns each record to the parent node whose key equals the foreign key of the record, see [Foreign key assignment](#foreign-key-assignment). The parent component must be a tJSONDocOutput with a key column. |
| Foreign key column | `PARENT_KEY_COLUMN` | Column list (incoming flow) | – | Column with the key of the parent node. Only visible with *Use foreign key column*. |
| Die if parent does not exists | `DIE_IF_PARENT_NOT_EXISTS` | Check box | **true** | Stops the job if no parent with this key exists. Off: the record is skipped. Only visible with *Use foreign key column*. |
| Use the referenced parent object | `USE_PARENT_AS_CURRENT_OBJECT` | Check box | false | Writes into the current node of the parent component itself (same as path `"."`). |
| JSON path for the parent | `PARENT_JSON_PATH` | Java code (String) | `"$"` | Path in dot notation to the node to write, relative to the current node of the parent, or absolute with `$`. The last part is the attribute that receives the new array or object. Missing nodes are created. Example: `"level-one.level-two"`, `"bo.person[0].address"`. Only visible without *Use the referenced parent object*. |
| Output structure | `OUTPUT_STRUCTURE` | Closed list, see [Output structures](#output-structures) | Array of objects | What the component creates. |
| Attributes | `COLUMN_CONFIG` | Table, one row per schema column, see below | – | How each column is written. |
| Schema | `SCHEMA` | Schema | – | The columns to write. Date patterns are used to format dates. For the foreign key mode one column must be marked as *Key*. |

Columns of *Attributes*:

| Column (UI label) | Internal name | Input | Description |
|---|---|---|---|
| Alternative Name | `ATTRIBUTE_ALIAS` | Java code (String) | Attribute name if it differs from the schema column name, for example `"integer-value"`. Empty: the schema column name. |
| Use column | `USE` | Check box | Off: the column is not written (it can still serve as key or foreign key). |
| Is a JSON object/array (not a simple value) | `IS_DOC` | Check box | The column contains JSON: a `JsonNode` (column type Object) or a JSON text (type String, parsed). It is inserted as node instead of being written as escaped text. |
| Omit attribute if value is null | `OMIT_ATTRIBUTE_IF_NULL` | Check box | A `null` value is not written at all (instead of `"attr": null`). Only for nullable columns. |

## Advanced settings

| Setting (UI label) | Internal name | Input | Default | Description |
|---|---|---|---|---|
| SQL code in case of there were no records and therefore no keys. | `KEYS_AS_SQL_IN_CLAUSE_REPLACEMENT` | Java code (String) | `"='0'"` | Text of `KEYS_AS_SQL_IN_CLAUSE` if no keys were written. Chosen so that a following `where parent_id <clause>` finds nothing. |

## Output structures

| Value (UI label) | Internal value | Result per incoming record |
|---|---|---|
| Array of new created json objects with the schema columns as attributes | `ARRAY_OF_OBJECTS` | A new object in the array at the path; the columns are its attributes. |
| One single json object with the schema columns as attributes | `SINGLE_OBJECT` | The columns are written into the object at the path. With several records the last one wins. |
| Array of simple values or given json objects (as String in a schema column) | `ARRAY_OF_VALUES` | Each column value is added to the array at the path. Usually one column is used. |
| Array of arrays (aka CSV mode) | `ARRAY_OF_ARRAYS` | A new inner array with the column values, added to the array at the path. |

## Foreign key assignment

Building a document with orders and their items the classic way needs one query for the items per order. The foreign key mode needs one query per **level**:

1. The parent tJSONDocOutput (for example orders) has **one** schema column marked as *Key* (it does not need to be written into the document). It remembers every written node with its key and provides all keys as `KEYS_AS_SQL_IN_CLAUSE`, for example ` in (234,9341,632)`.
2. The query for the children uses this clause: `select ... from items where order_id` + `KEYS_AS_SQL_IN_CLAUSE`.
3. The child tJSONDocOutput references the parent component, switches on *Use foreign key column* and selects the column with the key of the parent. Each child is added to the matching parent node, under *JSON path for the parent*.
4. This can be repeated for further levels: the child component can have its own key column.

Records whose parent is not found stop the job (*Die if parent does not exists*) or are skipped. If the parent component did not write any record at all, the children are skipped without error.

## Return values

| Return value | Type | Availability | Description |
|---|---|---|---|
| `CURRENT_NODE` | Object (`JsonNode`) | after | The node written last |
| `CURRENT_PATH` | String | flow | Path of the node at *JSON path for the parent* |
| `NB_LINE` | Integer | after | Number of written records |
| `KEYS_AS_SQL_IN_CLAUSE` | String | after | ` in (...)` with the values of the key column (texts quoted), or the replacement text |
| `ERROR_MESSAGE` | String | after | Error message |

The value of each column is also put into `globalMap` under `<component name>.<column name>`.

## Scenarios

### Scenario 1: A document with several levels

![Job building four levels](tJSONDocOutput_example_job.png)

Every record of an upper level triggers (*Iterate*) the components of the level below, which write into the object just created. Settings of `level-3`, which writes under `level-one.level-two` of its parent:

![Settings of level-3](tJSONDocOutput_example_job_level-3_settings.png)

### Scenario 2: Which parent does a component reference?

![Parent references](tJSONDocOutput_example3_job_design.png)

The red arrows show the parent of each component. Result:

```json
{
  "AttributA" : "AAA",
  "AttributB" : "BBB",
  "AttributC" : [ {
    "AttributC_ID" : 1,
    "AttributE" : [ "EEE1", "EEE2" ]
  }, {
    "AttributC_ID" : 2,
    "AttributE" : [ "EEE1", "EEE2" ]
  } ],
  "AttributD" : [ { "id" : 6 }, { "id" : 7 } ]
}
```

### Scenario 3: A real-life document from a database

![Document per business partner](tJSONDocOutput_complex_jobdesign.png)

Per business partner a document is created and enriched with further objects (names, identities, types) from other queries. tJSONDocSave writes the result into a tBufferOutput, so that the job can be used as child job.

### Scenario 4: Foreign key assignment

Expected document:

```json
[ {
  "key_attr" : "a",
  "value_attr" : "x",
  "children" : [ {
    "foreignKey" : "a",
    "child_key_attr" : "a1",
    "children2" : [ { "key2" : "k1" } ]
  }, {
    "foreignKey" : "a",
    "child_key_attr" : "a2",
    "children2" : [ { "key2" : "k2" }, { "key2" : "k3" } ]
  } ]
}, {
  "key_attr" : "b",
  "value_attr" : "y",
  "children" : [ ... ]
} ]
```

![Job with three levels](tJSONDocInput_foreign_key_assignment_example_job.png)

The first tJSONDocOutput builds the root objects; `key_attr` is the key column:

![Settings of the root level](tJSONDocInput_foreign_key_assignment_example_job_c1_settings.png)

The second gets the children with the column `foreignKey`, which points to the parent, and its own key `child_key_attr`:

![Settings of the children](tJSONDocInput_foreign_key_assignment_example_job_c2_settings.png)

The third builds `children2` below the children with the foreign key `foreignKey2`:

![Settings of children2](tJSONDocInput_foreign_key_assignment_example_job_c3_settings.png)

### Scenario 5: Dynamic paths

![Path from the flow](tJSONDocOutput_example_dynamic_objects.png)

The path can be calculated per record, here `String.valueOf(row2.index)`, so every record writes into its own object.

## Troubleshooting

| Symptom | Cause and solution |
|---|---|
| `... an ArrayNode is expected, but there is already an ObjectNode at the path` | At the path there is an object but the output structure needs an array (or the other way around). Check *JSON path for the parent* and *Output structure*. |
| `Foreign key not found: ...` | A child has no parent with this key. Check the data, or switch off *Die if parent does not exists*. |
| `No parent key map available` | The parent component is not a tJSONDocOutput, or it has no key column. |
| `The referenced current document from component: ... is null` | The parent has not run yet. Connect with *Iterate* or *OnComponentOk* after the parent. |
| `Misconfiguration in column: ... It must be of type Object (actually JsonNode) or String.` | *Is a JSON object/array* is set for a column of another type. |
