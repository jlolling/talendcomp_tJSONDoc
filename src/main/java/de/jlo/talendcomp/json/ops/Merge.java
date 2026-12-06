/**
 * Copyright 2023 Jan Lolling jan.lolling@gmail.com
 * 
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package de.jlo.talendcomp.json.ops;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.ValueNode;

import de.jlo.talendcomp.json.JsonDocument;

public class Merge {
	
	private String sourceLoopPath = null;
	private String sourceIdentifier = null;
	private String targetLoopPath = null;
	private String targetIdentifier = null;
	private JsonNode sourceRootNode = null;
	private JsonNode targetRootNode = null;
	private JsonDocument sourceDoc = null;
	private JsonDocument targetDoc = null;
	private String targetMountAttribute = null;
	private boolean targetMountNodeIsArray = true;
	private boolean cloneSourceNodes = false;
	private int countAssigned = 0;
	private int countSourceNodes = 0;
	private int countTargetNodes = 0;
	private List<JsonNode> listSourceNodesNotAssigned = null;
	private boolean dieIfSourceKeyNotExists = false;
	private boolean dieIfTargetKeyNotExists = false;
	private boolean dieIfSourceLoopPathNotExists = false;
	private boolean dieIfTargetLoopPathNotExists = false;
		
	public JsonNode setSourceNode(JsonNode node) throws Exception {
		this.sourceRootNode = node;
		this.sourceDoc = new JsonDocument(node);
		return this.sourceRootNode;
	}

	public JsonNode setSourceNode(String node) throws Exception {
		this.sourceDoc = new JsonDocument(node);
		this.sourceRootNode = sourceDoc.getRootNode();
		return this.sourceRootNode;
	}

	public JsonNode setTargetNode(JsonNode node) throws Exception {
		this.targetRootNode = node;
		this.targetDoc = new JsonDocument(node);
		return this.targetRootNode;
	}

	public JsonNode setTargetNode(String node) throws Exception {
		this.targetDoc = new JsonDocument(node);
		this.targetRootNode = targetDoc.getRootNode();
		return this.targetRootNode;
	}
	
	public JsonNode getTargetNode() {
		return targetRootNode;
	}

	public void setSourceLoopPath(String path) {
		this.sourceLoopPath = path;
	}
	
	public void setTargetLoopPath(String path) {
		this.targetLoopPath = path;
	}

	public String getSourceIdentifier() {
		return sourceIdentifier;
	}

	public void setSourceIdentifier(String sourceIdentifier) {
		this.sourceIdentifier = sourceIdentifier;
	}

	public String getTargetIdentifier() {
		return targetIdentifier;
	}

	public void setTargetIdentifier(String targetIdentifier) {
		this.targetIdentifier = targetIdentifier;
	}
	
	public String getTargetMountAttribute() {
		return targetMountAttribute;
	}

	public void setTargetMountAttribute(String targetMountAttribute, boolean targetMountNodeIsArray, boolean cloneSourceNodes) {
		this.targetMountAttribute = targetMountAttribute;
		this.targetMountNodeIsArray = targetMountNodeIsArray;
		this.cloneSourceNodes = cloneSourceNodes;
	}
	
	public int getCountAssigned() {
		return countAssigned;
	}

	public int getCountSourceNodes() {
		return countSourceNodes;
	}

	public int getCountTargetNodes() {
		return countTargetNodes;
	}

	public static boolean isEmpty(String s) {
		if (s == null) {
			return true;
		}
		if (s.trim().isEmpty()) {
			return true;
		}
		if (s.trim().equalsIgnoreCase("null")) {
			return true;
		}
		return false;
	}
	
	public void executeMerge() throws Exception {
		if (sourceDoc == null) {
			throw new IllegalStateException("Source node not set!");
		}
		if (targetDoc == null) {
			throw new IllegalStateException("Target node not set!");
		}
		if (isEmpty(sourceLoopPath)) {
			throw new IllegalStateException("sourceLoopPath cannot be null or empty.");
		}
		if (isEmpty(targetLoopPath)) {
			throw new IllegalStateException("targetLoopPath cannot be null or empty.");
		}
		if (isEmpty(sourceIdentifier)) {
			throw new IllegalStateException("sourceIdentifier cannot be null or empty.");
		}
		if (isEmpty(targetIdentifier)) {
			throw new IllegalStateException("targetIdentifier cannot be null or empty.");
		}
		if (isEmpty(targetMountAttribute)) {
			throw new IllegalStateException("targetMountAttribute cannot be null or empty.");
		}
		listSourceNodesNotAssigned = new ArrayList<JsonNode>();
		JsonNode sourceSearchResult = sourceDoc.getNode(sourceLoopPath);
		if (dieIfSourceLoopPathNotExists && sourceSearchResult == null) {
			throw new Exception("Source loop path does not exist. source-document:\n" + sourceDoc + "\nsourceLoopPath: " + sourceLoopPath);
		}
		List<JsonNode> sourceListNodes = sourceDoc.getArrayValuesAsList(sourceSearchResult, true);
		countSourceNodes = sourceListNodes.size();
		JsonNode targetSearchResult = targetDoc.getNode(targetLoopPath);
		if (dieIfTargetLoopPathNotExists && targetSearchResult == null) {
			throw new Exception("Target loop path does not exist. target-document:\n" + targetDoc + "\ntargetLoopPath: " + targetLoopPath);
		}
		List<JsonNode> targetListNodes = targetDoc.getArrayValuesAsList(targetSearchResult, false);
		countTargetNodes = targetListNodes.size();
		TargetKeyIndex targetIndex = null;
		for (JsonNode sourceNode : sourceListNodes) {
			if (sourceNode.isNull()) {
				throw new Exception("Found null as source node in the search result: " + sourceSearchResult);
			}
			if ((sourceNode instanceof ObjectNode) == false) {
				throw new Exception("Found in source nodes a none-ObjectNode: " + sourceNode + " in the search result: " + sourceSearchResult);
			}
			if (targetIndex == null) {
				// the keys of the targets are read only once (and only if there are source nodes)
				targetIndex = new TargetKeyIndex(targetListNodes);
			}
			JsonNode sourceKey = sourceDoc.getNode(sourceNode, sourceIdentifier);
			if (sourceKey == null && dieIfSourceKeyNotExists) {
				throw new Exception("Source node: " + sourceNode.toString() + " does not have the expected key attribute: " + sourceIdentifier);
			}
			boolean foundTarget = false;
			for (JsonNode targetNode : targetIndex.findTargets(sourceKey)) {
				if (targetNode == sourceNode) {
					continue; // prevent self assignment
				}
				// we found source and target nodes with matching keys
				// now add source to the target
				if (targetMountNodeIsArray) {
					ArrayNode targetArray = ((ObjectNode) targetNode).withArray(targetMountAttribute);
					if (contains(targetArray, sourceNode) == false) {
						// take care we do not add a node twice
						if (cloneSourceNodes) {
							targetArray.add(sourceNode.deepCopy());
						} else {
							targetArray.add(sourceNode);
						}
						countAssigned++;
					}
				} else {
					if (".".equals(targetMountAttribute)) {
						// merge all attributes from source to target node
						Iterator<Map.Entry<String, JsonNode>> it = ((ObjectNode) sourceNode).fields();
						while (it.hasNext()) {
							Map.Entry<String, JsonNode> sourceValueEntry = it.next();
							String sourceKeyName = sourceValueEntry.getKey();
							JsonNode sourceValue = sourceValueEntry.getValue();
							if (cloneSourceNodes) {
								((ObjectNode) targetNode).set(sourceKeyName, sourceValue.deepCopy());
							} else {
								((ObjectNode) targetNode).set(sourceKeyName, sourceValue);
							}
						}
						countAssigned++;
					} else {
						JsonNode child = ((ObjectNode) targetNode).path(targetMountAttribute);
						if (child.isNull() || child.isMissingNode()) {
							if (cloneSourceNodes) {
								((ObjectNode) targetNode).set(targetMountAttribute, sourceNode.deepCopy());
							} else {
								((ObjectNode) targetNode).set(targetMountAttribute, sourceNode);
							}
							countAssigned++;
						}
					}
				}
				foundTarget = true;
			}
			if (foundTarget == false) {
				// the source nodes are unique already (getArrayValuesAsList with unique = true)
				listSourceNodesNotAssigned.add(sourceNode);
			}
		}
	}

	/**
	 * Index of the target nodes by their key.
	 * Matching rules (unchanged):
	 * - source and target key are values: equal text after trim
	 * - target key is an array: it contains the source key (equal json)
	 * - otherwise: source and target key are equal json
	 * The targets are returned in the order of the target list.
	 */
	private class TargetKeyIndex {

		private final List<JsonNode> targets;
		private final Map<String, List<Integer>> byValueText = new HashMap<String, List<Integer>>();
		private final Map<JsonNode, List<Integer>> byArrayElement = new HashMap<JsonNode, List<Integer>>();
		private final Map<JsonNode, List<Integer>> byContainerKey = new HashMap<JsonNode, List<Integer>>();

		TargetKeyIndex(List<JsonNode> targets) throws Exception {
			this.targets = targets;
			for (int i = 0; i < targets.size(); i++) {
				JsonNode targetNode = targets.get(i);
				JsonNode key = targetDoc.getNode(targetNode, targetIdentifier);
				if (key == null) {
					if (dieIfTargetKeyNotExists) {
						throw new Exception("Target node: " + targetNode.toString() + " does not have the expected key attribute: " + targetIdentifier);
					}
				} else if (key instanceof ArrayNode) {
					Set<JsonNode> distinctElements = new HashSet<JsonNode>();
					for (JsonNode element : key) {
						if (distinctElements.add(element)) {
							put(byArrayElement, element, i);
						}
					}
				} else if (key instanceof ValueNode) {
					put(byValueText, key.asText().trim(), i);
				} else {
					put(byContainerKey, key, i);
				}
			}
		}

		private <K> void put(Map<K, List<Integer>> map, K key, int index) {
			List<Integer> list = map.get(key);
			if (list == null) {
				list = new ArrayList<Integer>();
				map.put(key, list);
			}
			list.add(index);
		}

		List<JsonNode> findTargets(JsonNode sourceKey) {
			List<JsonNode> result = new ArrayList<JsonNode>();
			if (sourceKey == null) {
				return result;
			}
			// a target has only one key and is therefore only in one of the maps
			TreeSet<Integer> indexes = new TreeSet<Integer>();
			List<Integer> found = byArrayElement.get(sourceKey);
			if (found != null) {
				indexes.addAll(found);
			}
			if (sourceKey instanceof ValueNode) {
				found = byValueText.get(sourceKey.asText().trim());
			} else {
				found = byContainerKey.get(sourceKey);
			}
			if (found != null) {
				indexes.addAll(found);
			}
			for (Integer i : indexes) {
				result.add(targets.get(i));
			}
			return result;
		}

	}

	public List<JsonNode> getListSourceNodesNotAssigned() {
		return listSourceNodesNotAssigned;
	}
	
	private boolean contains(ArrayNode arrayNode, JsonNode node) {
		for (JsonNode element : arrayNode) {
			if (element.equals(node)) {
				return true;
			}
		}
		return false;
	}

	public boolean isDieIfSourceKeyNotExists() {
		return dieIfSourceKeyNotExists;
	}

	public void setDieIfSourceKeyNotExists(boolean dieIfSourceKeyNotExists) {
		this.dieIfSourceKeyNotExists = dieIfSourceKeyNotExists;
	}

	public boolean isDieIfTargetKeyNotExists() {
		return dieIfTargetKeyNotExists;
	}

	public void setDieIfTargetKeyNotExists(boolean dieIfTargetKeyNotExists) {
		this.dieIfTargetKeyNotExists = dieIfTargetKeyNotExists;
	}

	public boolean isDieIfSourceLoopPathNotExists() {
		return dieIfSourceLoopPathNotExists;
	}

	public void setDieIfSourceLoopPathNotExists(boolean dieIfSourceLoopPathNotExists) {
		this.dieIfSourceLoopPathNotExists = dieIfSourceLoopPathNotExists;
	}

	public boolean isDieIfTargetLoopPathNotExists() {
		return dieIfTargetLoopPathNotExists;
	}

	public void setDieIfTargetLoopPathNotExists(boolean dieIfTargetLoopPathNotExists) {
		this.dieIfTargetLoopPathNotExists = dieIfTargetLoopPathNotExists;
	}

}
