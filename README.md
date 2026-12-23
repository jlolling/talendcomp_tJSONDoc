# Talend Component Suite tJSONDoc*
This project consists of components to work with JSON in a fine grained way.
* [tJSONDocOpen](doc/tJSONDocOpen.md) - creates or opens a JSON document. This is always the start point: it parses the content into a native JSON document, all other components read from or write into this document
* [tJSONDocOutput](doc/tJSONDocOutput.md) - creates sub-nodes in the document or writes into fields
* [tJSONDocInput](doc/tJSONDocInput.md) - selects nodes via JSON path and reads attributes from them
* [tJSONDocExtractFields](doc/tJSONDocExtractFields.md) - similar to tJSONDocInput, but works within a flow and does not have to start the flow
* [tJSONDocInputStream](doc/tJSONDocInputStream.md) - reads a large JSON file with the streaming API to extract values or objects
* [tJSONDocSave](doc/tJSONDocSave.md) - writes the JSON document as file or provides the content as flow
* [tJSONDocValidationInput](doc/tJSONDocValidationInput.md) - delivers the problems found by the schema validation as flow
* [tJSONDocDiff](doc/tJSONDocDiff.md) - compares 2 JSON documents and returns a detailed list of the differences
* [tJSONDocMerge](doc/tJSONDocMerge.md) - merges 2 JSON documents by the help of key attributes
* [tJSONDocTraverseFields](doc/tJSONDocTraverseFields.md) - returns all key value pairs of simple attributes, walking through the whole object and array hierarchy

These components can be downloaded in the Release section of this repository (at the right side).

Please refer to the [documentation](doc/tJSONDoc.md)

## Compatibility
The components work with Talend Studio and with [Talaxie](https://talaxie.github.io/) ([talaxie.deilink.fr](https://talaxie.deilink.fr)), the open source alternative to Talend Studio.
