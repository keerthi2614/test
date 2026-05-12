package com.ltimindtree.knowledge.to;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class DefectDataTO {
	private int projectId;
	private int projectConnectorId;
	private List<String> ids;
	private String nodeId;
	private int limit;
	private int offset;
	private int baseLimit;
	private int baseOffset;
	private boolean countOnly;
	private String dateSinceLastModified;
	private List<String> baseFieldList;
	private List<String> fieldList;
	private List<Object> query;
	private int threshold;
}
