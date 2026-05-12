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
public class OrganicMLSessionCorrelationTO {
	private int offset;
	private int limit;
	private int projectConnectorId;
	private String nodeId;
	private List<String> ids;
	private List<String> baseFieldList;
	private int projectId;
	private List<String> fieldList;
	private List<SearchQueryTO> query;
	private List<SearchQueryTO> baseQuery;

	private boolean countOnly = false;
	private boolean returnEdges;
}
