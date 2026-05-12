package com.ltimindtree.knowledge.to;
import java.util.List;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@EqualsAndHashCode
public class TestCaseWithMaxDefectTO {
	
	private int baseOffset;
	private int baseLimit;
	private int projectConnectorId;
	private int projectId;
	List <String> ids;
	private int defectThreshold;
	List <String> fieldList;

}
