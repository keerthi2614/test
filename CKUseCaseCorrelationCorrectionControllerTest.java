package com.ltimindtree.knowledge.to;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@EqualsAndHashCode
public class SearchQueryTO {
	
	String op;
	String key;
	Object value;

}
