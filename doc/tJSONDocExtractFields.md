# tJSONDocExtractFields

Reads attributes of a JSON document of the [tJSONDoc suite](tJSONDoc.md) inside a flow: per incoming record it addresses nodes with a JSON path and adds their attributes to the record. It follows the pattern of the Talend `t*ExtractFields` components.

> **Applies to:** component version 18.2 (`pom.xml`), code state December 2026.
> This manual describes only the differences to [tJSONDocInput](tJSONDocInput.md). All settings, the attribute configuration, the handling of missing and `null` values and the return values are the same, see there.

## Differences to tJSONDocInput

| | tJSONDocInput | tJSONDocExtractFields |
|---|---|---|
| Position in the job | Start of a flow (no input flow) | Inside a flow (input and output flow) |
| Runs | Once per start of the subjob or iteration | Once per incoming record |
| Columns with *Use column* off | stay `null` | are taken from the incoming record with the same column name (pass-through) |
| `NB_LINE` | number of delivered records | number of delivered records of the last incoming record |

Typical use: a tJSONDocOpen with *Read from input flow column* creates a document per incoming record, and tJSONDocExtractFields in the same flow reads values from it. If the addressed node is an array, one output record per element is delivered for each incoming record.

## Settings

The basic and advanced settings are the same as in [tJSONDocInput](tJSONDocInput.md#basic-settings) (same labels and internal names). The selection *Structure of incoming objects* names the first value *Json nodes (in an array or as single node)*; unlike tJSONDocInput, value elements in an array of objects are not rejected.

## Known limitations

- *Provide values as comma separated list* currently has no effect: the values are collected, but the return value `VALUES_AS_COMMA_SEP_LIST` is never set.
