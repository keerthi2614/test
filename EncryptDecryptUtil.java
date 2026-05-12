package com.ltimindtree.knowledge.to;

import java.util.List;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class ClusterCorrelationTO {

	private Integer projectId;
	private Integer projectConnectorId;

	private List<String> testCaseCluster;
	private List<String> defectHotspot;

}
