package com.ltimindtree.knowledge.to;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@EqualsAndHashCode
public class TestCaseWithMaxDefectTO {

	private int offset;
	private int limit;
	private int projectConnectorId;
	private int projectId;
	private int[] ids;
	private int defectThreshold;

}
