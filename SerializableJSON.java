package com.ltimindtree.knowledge.to;

import java.util.LinkedHashMap;
import java.util.List;

import com.ltimindtree.common.to.BaseTO;
import com.ltimindtree.common.to.SearchOutputQueryTO;
import com.ltimindtree.common.to.SearchQueryTO;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@EqualsAndHashCode(callSuper = false)
public class CorrelationFilterTO extends BaseTO {

	private List<SearchQueryTO> inputQuery;
	private String inputEntity;
	private String correlationType;
	private List<String> outputFieldList;
	private List<SearchOutputQueryTO> outputQuery;

	private int inputLimit;
	private int inputOffset;
	private int outputLimit;
	private int outputOffset;

	private LinkedHashMap<String, Integer> outputSort;

}
