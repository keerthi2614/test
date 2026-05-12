package com.ltimindtree.knowledge.to;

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
public class OrganicMLSessionCorrelationTO {
	private int offset;
	private int limit;
	private int projectConnectorId;
	private int nodeId;
	private String collectionName;
	private int projectId;

}