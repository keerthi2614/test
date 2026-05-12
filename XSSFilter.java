package com.ltimindtree.knowledge.service;

import java.util.List;
import java.util.Map;

import com.ltimindtree.common.exception.CustomException;
import com.ltimindtree.knowledge.to.CorrelationFilterTO;

public interface CKUseCaseCorrelationFilterPrimaryService {

	public  Map<String, Object> getCorrelationsFilteringPrimary(String authToken, CorrelationFilterTO payLoadUI)
			throws CustomException;

	public List<Map<String, Object>> getEntities(String authToken, CorrelationFilterTO payLoadUI, String baseApi)
			throws CustomException;

	public  Map<String, Object> getCorrelatedEntities(String authToken, CorrelationFilterTO payLoadUI,
			List<String> entityList, String value) throws CustomException;
	
}
