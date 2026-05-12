package com.ltimindtree.knowledge.to;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@EqualsAndHashCode
public class ErrorResponseTO {
	
	private String timeStamp ;
	private int status;
	private String error;
	private String message;
	
}
