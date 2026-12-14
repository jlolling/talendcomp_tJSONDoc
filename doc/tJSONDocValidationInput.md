# tJSONDocValidationInput

Delivers the problems found by the JSON schema validation of [tJSONDocOpen](tJSONDocOpen.md) or [tJSONDocSave](tJSONDocSave.md) as flow. Part of the [tJSONDoc suite](tJSONDoc.md). No records means no problems (or no validation).

> **Applies to:** component version 18.4 (`pom.xml`), code state December 2026.
> The column *Input* of the tables is explained in [Parameter input kinds](tJSONDoc.md#parameter-input-kinds).

## How it works

- tJSONDocOpen (*Validate input*) or tJSONDocSave (*Validate output*) validate the document with the JSON schema configured in tJSONDocOpen and keep the result.
- This component reads the result of the selected component and delivers one record per problem.
- Background on JSON schema: <https://json-schema.org/learn/getting-started-step-by-step>

## Basic settings

| Setting (UI label) | Internal name | Input | Default | Description |
|---|---|---|---|---|
| Validating JSON component | `JSON_DOCUMENT` | Component list | – | The tJSONDocOpen or tJSONDocSave that performed the validation. |
| Schema | `SCHEMA` | Schema (fixed) | – | See below. |

| Column | Type | Description |
|---|---|---|
| `JSON_PATH` | String | Path of the problem in the document |
| `VALIDATION_TYPE` | String | Kind of problem, for example `type` (wrong value type), `unionType` (none of several allowed types; note that `null` is a type of its own in JSON), `additionalProperties` (attribute not defined in the schema), `required` (required attribute missing) |
| `VALIDATION_MESSAGE` | String | Description of the problem |

## Return values

| Return value | Type | Description |
|---|---|---|
| `NB_LINE` | Integer | Number of delivered problems |
| `ERROR_MESSAGE` | String | All problems as text |

## Scenario

![Validation when reading and when saving](tJSONDocValidationInput_example_job.png)

tJSONDocOpen validates the document when reading (without dying) and tJSONDocValidationInput_1 delivers the problems. tJSONDocSave validates again when writing and dies on problems; in its *OnSubjobError* path tJSONDocValidationInput_2 delivers the problems.

![Output](tJSONDocValidationInput_example_job_output.png)

After a component died, use a dedicated tDie to let the job fail: tJSONDocValidationInput itself runs successfully and would otherwise end the job with success.

## Known limitations

- Up to version 18.3 this component was not assembled by the build and therefore missing in the releases. It is included since version 18.4.
