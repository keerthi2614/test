package com.ltimindtree.knowledge.to;

import java.util.List;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@NoArgsConstructor
@AllArgsConstructor
@ToString
@Getter
@Setter
@SuppressWarnings("rawtypes")
public class XhotspotTO {

	private int topHotspotCount;
	private int projectId;
	private int projectConnectorId;
	private int mlConfigurationId;
	private List entityList;
	private String getHotspotDetail;
	private String type;
	private int offset;
	private int limit;
	private List<String> fieldList;
	private List<String> baseFieldList;
	private List<Map<String, Object>> query;

}
