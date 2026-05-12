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
public class DataCatalogTO {

	private int projectId;
	private int projectConnectorId;
	private int baseLimit;
	private int baseOffset;
	private String commitId;
	private String startCommitId;
	private String endCommitId;
	private boolean countOnly;
	private List<String> baseFieldList;
	private List<String> ids;
	private int offset;
	private int limit;
	private int threshold;
	private String id;
	private String collectionName;
	private int depth;
	private List<String> fieldList;
	private List<SearchQueryTO> query;
}