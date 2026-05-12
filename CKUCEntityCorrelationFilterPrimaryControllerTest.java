package com.ltimindtree.knowledge.to;

import java.util.Date;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@EqualsAndHashCode
public class CommitDataTO{

	public CommitDataTO(Date commitDate, String commitDateStr, Integer projectConnectorId, String commitId) {
		super();
		this.commitDate = commitDate;
		this.commitDateStr = commitDateStr;
		this.projectConnectorId = projectConnectorId;
		this.commitId = commitId;
	}

	Date commitDate;
	String commitDateStr;
	Integer projectConnectorId;
	String commitId;
	
}
