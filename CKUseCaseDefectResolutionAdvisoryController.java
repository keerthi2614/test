package com.ltimindtree.knowledge.to;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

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
public class MLContextualSearchTO {

	@JsonProperty("adv-search-top_n")
	private int adv_search_top_n;

	@JsonProperty("cut-off-score")
	private int cut_off_score;
	private List<String> uniqueFileIdentifierID;

	@JsonProperty("search-text")
	private String search_text;
	private List<String> entity_type;

}
