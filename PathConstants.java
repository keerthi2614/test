package com.ltimindtree.knowledge.service;

import java.util.List;
import java.util.Map;

import com.ltimindtree.common.exception.CustomException;
import com.ltimindtree.knowledge.to.DataCatalogTO;

public interface CKUCEntityCorrelationMethodsService {

	List<Map<String, Object>> getMethodsCorrelatedWithUserStories(DataCatalogTO inputData, String accessToken)
			throws CustomException;

	List<Map<String, Object>> getMethodsCorrelatedWithDefects(DataCatalogTO inputData, String accessToken)
			throws CustomException;

}
