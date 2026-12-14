# tJSONDocMerge

Merges nodes of one JSON document (source) into nodes of another (target), matched by key attributes. Part of the [tJSONDoc suite](tJSONDoc.md).

> **Applies to:** component version 18.4 (`pom.xml`), code state December 2026.
> The column *Input* of the tables is explained in [Parameter input kinds](tJSONDoc.md#parameter-input-kinds).

## How it works

- The source nodes (objects) are selected with *Loop path over the nodes* in the source, the target nodes with the loop path in the target.
- A source node is assigned to every target node whose key value equals its key value. The target key attribute can be an array of keys, so one target can receive several sources.
- The source node is either mounted under an attribute of the target, appended to an array attribute of the target, or its attributes are copied into the target.
- The component has no flow; start it with *OnSubjobOk* or *OnComponentOk*. The changed target is published as `CURRENT_NODE`.
- Source and target can be parts of the same document, but a target must not be part of a source node.

## Basic settings

| Setting (UI label) | Internal name | Input | Default | Description |
|---|---|---|---|---|
| Setup source | `SOURCE_SETUP` | Closed list: `READ_FROM_INPUT` (Read from input field), `READ_FROM_COMPONENTS` (Read from components) | Read from input field | Where the source document comes from. |
| Source component | `SOURCE_JSON_COMPONENT` | Component list | – | Component whose current node is the source. Only visible with *Read from components*. |
| Source input | `SOURCE_JSON_CONTENT` | Java code (String or JsonNode) | – | Source document, for example `(String) globalMap.get("source_json")`. Only visible with *Read from input field*. |
| Loop path over the nodes | `SOURCE_JSON_PATH` | Java code (String) | `"$"` | JSON path of the source nodes. They must be objects. |
| Die if missing | `DIE_IF_SOURCE_JSON_PATH_IS_MISSING` | Check box | false | Stops the job if the source path does not exist. |
| Key attribute to identify the source nodes | `SOURCE_JSON_KEY_ATTRIBUTE` | Java code (String) | `"key_source"` | Attribute (or relative path) with the key of a source node. |
| Die if key attribute is missing or null | `DIE_ON_MISSING_SOURCE_JSON_KEY_ATTRIBUTE` | Check box | false | Stops the job if a source node has no key. Off: the node cannot be assigned. |
| Setup target | `TARGET_SETUP` | Closed list: `READ_FROM_INPUT`, `READ_FROM_COMPONENTS` | Read from input field | Where the target document comes from. |
| Target component | `TARGET_JSON_COMPONENT` | Component list | – | Component whose current node is the target. Only visible with *Read from components*. |
| Target input | `TARGET_JSON_CONTENT` | Java code (String or JsonNode) | – | Target document. Only visible with *Read from input field*. |
| Loop path over the nodes | `TARGET_JSON_PATH` | Java code (String) | `"$"` | JSON path of the target nodes. |
| Die if missing | `DIE_IF_TARGET_JSON_PATH_IS_MISSING` | Check box | false | Stops the job if the target path does not exist. |
| Key attribute to identify the target nodes | `TARGET_JSON_KEY_ATTRIBUTE` | Java code (String) | `"key_target"` | Attribute with the key of a target node; may be an array of keys. |
| Die if key attribute is missing or null | `DIE_ON_MISSING_TARGET_JSON_KEY_ATTRIBUTE` | Check box | false | Stops the job if a target node has no key. |
| Merge source node attributes into target node | `MERGE_SOURCE_NODE_INTO_TARGET_NODE` | Check box | false | Copies all attributes of the source into the target node (existing attributes are overwritten). |
| Target attribute to mount the source objects | `TARGET_JSON_MOUNT_ATTRIBUTE` | Java code (String) | `"target"` | Attribute of the target that receives the source node. An existing non-null attribute is not overwritten. Only visible without *Merge source node attributes*. |
| Target node is an array | `TARGET_JSON_MOUNT_ATTRIBUTE_IS_ARRAY` | Check box | false | The mount attribute is an array; each matching source node is appended once. Only visible without *Merge source node attributes*. |
| Assign cloned nodes | `CLONE_OBJECTS` | Check box | false | Inserts copies of the source nodes, so later changes of the source do not affect the target. Default: the nodes themselves (saves memory). |
| Die if a source node could not be assigned | `DIE_IF_TARGET_NOT_FOUND` | Check box | **true** | Stops the job if a source node finds no target. The unassigned nodes are listed in the message. |

## Return values

| Return value | Type | Description |
|---|---|---|
| `CURRENT_NODE` | Object (`JsonNode`) | The target node after the merge |
| `COUNT_SOURCE_NODES` | Integer | Number of source nodes |
| `COUNT_TARGET_NODES` | Integer | Number of target nodes |
| `COUNT_MERGED_NODES` | Integer | Number of assignments |
| `COUNT_MISSED_MERGES` | Integer | Number of source nodes without target (only set if there are any) |
| `ERROR_MESSAGE` | String | Error message or the list of unassigned source nodes |

## Troubleshooting

| Symptom | Cause and solution |
|---|---|
| `These source nodes could not be assigned to a target` | Keys do not match (check type: `"1"` and `1` differ). Switch off *Die if a source node could not be assigned* if expected. |
| `Found in source nodes a none-ObjectNode` | The source loop path selects values or arrays; it must select objects. |
