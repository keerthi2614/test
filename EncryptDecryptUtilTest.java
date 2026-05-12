package com.ltimindtree.knowledge.to;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@EqualsAndHashCode
public class DeleteRestoreCorrelationTO {
	
	@JsonProperty("_id")
	private String id;
	
	@JsonProperty("comment")
	private String comment;

}
