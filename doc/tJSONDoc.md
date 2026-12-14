# tJSONDoc component suite

Talend components to read, build, change, compare and validate JSON documents in a fine-grained way. Each component works on a part of the document; chained together they can read or build documents of any structure.

> **Applies to:** component version 18.4 (`pom.xml`), code state December 2026.

## Contents

1. [Components](#components)
2. [How the components work together](#how-the-components-work-together)
3. [Installation](#installation)
4. [JSON paths](#json-paths)
5. [Data types and dates](#data-types-and-dates)
6. [Parameter input kinds](#parameter-input-kinds)
7. [Scenario: REST service](#scenario-rest-service)
8. [Known limitations](#known-limitations)

## Components

| Component | Purpose | Manual |
|---|---|---|
| tJSONDocOpen | Creates an empty document or reads it from a file, a text, a flow column or a variable. Optional JSON schema validation. **Always needed.** | [tJSONDocOpen.md](tJSONDocOpen.md) |
| tJSONDocInput | Selects nodes with a JSON path and reads their attributes as flow. | [tJSONDocInput.md](tJSONDocInput.md) |
| tJSONDocExtractFields | Like tJSONDocInput, but inside a flow: per incoming record, with pass-through of the incoming columns. | [tJSONDocExtractFields.md](tJSONDocExtractFields.md) |
| tJSONDocOutput | Creates objects, arrays and values and writes the incoming flow into them. | [tJSONDocOutput.md](tJSONDocOutput.md) |
| tJSONDocSave | Renders the document as text into a file, a flow column or a return value. Optional schema validation. | [tJSONDocSave.md](tJSONDocSave.md) |
| tJSONDocInputStream | Reads very large JSON files with a stream parser. | [tJSONDocInputStream.md](tJSONDocInputStream.md) |
| tJSONDocValidationInput | Delivers the problems found by the schema validation of tJSONDocOpen or tJSONDocSave as flow. | [tJSONDocValidationInput.md](tJSONDocValidationInput.md) |
| tJSONDocMerge | Merges nodes of one document into another, matched by key attributes. | [tJSONDocMerge.md](tJSONDocMerge.md) |
| tJSONDocDiff | Compares two documents and delivers the differences as flow. | [tJSONDocDiff.md](tJSONDocDiff.md) |
| tJSONDocTraverseFields | Walks through a node recursively and delivers every value (and optionally every node) with its path. | [tJSONDocTraverseFields.md](tJSONDocTraverseFields.md) |

All components are in the palette under **JSON**.

## How the components work together

- **tJSONDocOpen** creates the document and is the root of all other components. Where it is placed decides how many documents are built: at the start of a job one document; inside an iteration or flow one document per iteration or record (for example one per request of a REST service).
- The other components select a **parent component** in the setting *Parent JSON Document* (or *JSON Document*). They work on the **current node** of this parent: the root for tJSONDocOpen, the node currently read or written for tJSONDocInput and tJSONDocOutput. A relative JSON path starts at this node.
- This way components form a hierarchy that reflects the structure of the document. Typically the child component is connected with *Iterate* (or *OnComponentOk*) to the flow of its parent, so that it runs once per node of the parent.
- Every component publishes its current node and path as return values (`CURRENT_NODE`, `CURRENT_PATH`) and its column values in `globalMap` under `<component name>.<column name>` (for example `globalMap.get("tJSONDocInput_1.header")`).
- **tJSONDocSave** renders the result. The document can also be taken directly as `JsonNode` from the return value `CURRENT_NODE` of tJSONDocOpen.

![Chained tJSONDocInput components](tJSONDocInput_example_job1.png)

## Installation

- Download the release from <https://github.com/jlolling/talendcomp_tJSONDoc/releases> (or build with `mvn install`) and copy all component folders into the user component folder of your Studio. How to set it up is described on the [help page for custom components](https://jan-lolling.de/).
- **Only tJSONDocOpen and tJSONDocInputStream contain the libraries** (Jackson, Jayway JsonPath, the JSON schema validator). The other components use them through these components, so every job needs one of them.
- The components use Jackson. They can conflict with other components that bring other Jackson versions.

## JSON paths

The components use the JSON path syntax of [Jayway JsonPath](https://github.com/json-path/JsonPath) (see also <https://goessner.net/articles/JsonPath/>). Expressions can be tested online, for example at <https://jsonpath.com/>.

| Path | Meaning |
|---|---|
| `$` | Root of the document |
| `$.order.items[*]` | Absolute path, starting at the root, with full JsonPath syntax (filters, wildcards) |
| `items` or `order.items` | Relative path, starting at the current node of the parent component |
| `.` | The current node of the parent component itself |

- **Reading** (tJSONDocInput, tJSONDocExtractFields, tJSONDocMerge, tJSONDocDiff) supports the full syntax.
- **Writing** (tJSONDocOutput) creates missing nodes along the path. This needs the **dot notation** without search functions, for example `bo.person[0].address[2].street`.
- tJSONDocInputStream supports only a small subset, see its manual.

## Data types and dates

- Values are converted into the type of the schema column (String, numbers, Boolean, Date, Object, List, byte[]). A column of type Object receives the node (`JsonNode`) itself.
- JSON has no date type. Dates are read from and written as text with the **date pattern of the schema column**. Without a pattern the component uses `yyyy-MM-dd'T'HH:mm:ss.SSS`.
- A `null` value and a **missing** attribute are different things. Reading components can replace missing attributes by a configured value; `null` stays `null`.

## Parameter input kinds

Each manual lists the settings with the UI label, the internal name, the kind of input, the default and a description. The column *Input* names the kind of field:

| Input | Meaning |
|---|---|
| **Java code** (type) | Text field. The content is put into the generated job code as a Java expression of the given type: text in double quotes (`"$.items[*]"`), numbers without. Context variables, `globalMap` values and method calls are possible. Optional fields can stay empty. |
| **Plain text** | Text field whose content is used as it is (no Java, no quotes, no escaping), for example a JSON document. |
| **Component list** | Selection of another component of the job. |
| **Closed list** | Selection of one of the predefined values. |
| **Column list** | Selection of a column of the component's schema or of the incoming flow. |
| **Table** | List of entries, each with its own columns. The kind of each column is given. |
| **Check box** | On or off. |
| **Schema** | Columns of the flow. Fixed (read-only) or defined by you. |

Check boxes, lists and schemas are fixed when the job code is generated and cannot be set by a context variable. Some fields are only visible under the conditions given in their description.

## Scenario: REST service

A REST service with tRESTRequest builds one document per request: tJSONDocOpen is placed in the request flow, the following subjobs fill the document with tJSONDocOutput, and tJSONDocSave renders the response.

![REST service with several operations](service_job.png)

![GET operation building the response document](service_get_job_1.png)

![Response handling of the GET operation](service_get_job_2.png)

## Known limitations

- The libraries are only in tJSONDocOpen and tJSONDocInputStream.
- Creating missing nodes when writing needs the dot notation.
- Further limitations are described in the manual of each component.
