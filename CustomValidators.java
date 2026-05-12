package com.ltimindtree.knowledge.to;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@EqualsAndHashCode
public class AddCorrelationTO {

	// Add API Input Fields
	
	@JsonProperty("_from")
	private String from;
	
	@JsonProperty("_to")
	private String to;
	
	@JsonProperty("project_id")
	private String projectId;
	
	@JsonProperty("action_by")
	private String actionBy;
	
	@JsonProperty("comment")
	private String comment;
	
}
