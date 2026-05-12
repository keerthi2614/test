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
public class GenericCorrelationTO {
	
	private int projectId;
	private int projectConnectorId;
	private List<String> ids;
	private String type;
	private List<String> inputFieldList;
	private List<String> outputFieldList;

	private List<String> baseFieldList;
	private List<SearchQueryTO> inputQuery;
	private List<SearchQueryTO> outputQuery;
	private String correlationType;


	private int baseLimit;
	private int baseOffset;




}
