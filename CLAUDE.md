# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

Talend component suite tJSONDoc* for fine-grained JSON processing (Jackson based).
User-facing behaviour and parameters are described in `README.md` and the manuals in `doc/`.

## Build

```bash
mvn clean install                      # test, assemble component(s), copy them to ${custom_component_folder}
mvn test -Dtest=SomeTest#someMethod   # single test class or method
```

Java 17 (`<release>17</release>`); `cimt-talendcomp-maven-plugin` 5.2.1: the components are assembled in the phase `install`, `mvn package` only builds the jar. `custom_component_folder` is defined in `~/.m2/settings.xml`.

## Structure

- `src/main/java` (`de.jlo.talendcomp.json`): the runtime library. Generated job code calls these classes by fully qualified name.
- `src/main/components/<Name>/`: `<Name>_java.xml` (descriptor), `*.javajet` (code-generation templates), `<Name>_messages.properties` (labels, `LONG_NAME` required) and the icon. A parameter change usually touches all three plus the library.
- Components (each with its manual `doc/<Name>.md`):
  - tJSONDocOpen (bundles the jars)
  - tJSONDocInputStream (bundles the jars)
  - tJSONDocInput
  - tJSONDocOutput
  - tJSONDocSave
  - tJSONDocMerge
  - tJSONDocDiff
  - tJSONDocExtractFields
  - tJSONDocTraverseFields
  - tJSONDocValidationInput

  Each component has its own plugin `<execution>` in `pom.xml`; a new component needs one, otherwise it is copied unprocessed (no IMPORTS/version update). Only the two marked ones bundle the jars; the others set `noJars` and need a jar-bundling component in the same job.
- Documentation: every component needs a Markdown manual `doc/<Name>.md`. A new or renamed component must be added to all component lists: `README.md`, the table in `doc/tJSONDoc.md` and the list above. Component lists always have one component per line (bullet list or table row), never comma-separated.
- Generated at `install`, do not hand-edit: the `<IMPORTS>` block and HEADER `VERSION`/`RELEASE_DATE` in `_java.xml`, and jars in the component folders. Bump the version in `pom.xml`.
- Template tests use the test dependency `mock-talend-javajet` (workspace project, must be installed in `~/.m2`): `TestTemplates` compiles all javajet files and generates every phase with the defaults from `_java.xml` (a template reading an undeclared parameter fails); `TestOutputForeignKeyGenerated` generates the job code of a scenario from the real templates, compiles and runs it. Prefer this over hand-expanded `…WithJobCode` tests for new template tests.
- `com/fasterxml/jackson/databind/node/{ObjectNode,ArrayNode}.java` are patched copies that shadow Jackson's classes; keep them in sync when upgrading Jackson.
