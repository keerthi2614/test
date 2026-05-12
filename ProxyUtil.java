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
public class CorrelationCorrectionTO {
	
	@JsonProperty("action")
	private String action;
	
	@JsonProperty("correlation_id")
	private String correlationId;
	
	@JsonProperty("old_from")
	private String oldFrom;
	
	@JsonProperty("old_to")
	private String oldTo;
	
	@JsonProperty("new_from")
	private String newFrom;
	
	@JsonProperty("new_to")
	private String newTo;
	
	@JsonProperty("project_id")
	private String projectId;
	
	@JsonProperty("action_by")
	private String actionBy;
	
	@JsonProperty("comment")
	private String comment;

}
