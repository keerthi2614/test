package com.ltimindtree.knowledge.service;

import java.util.Map;

import com.ltimindtree.common.exception.CustomException;
import com.ltimindtree.knowledge.to.DataCatalogTO;

public interface CKUCEntityCorrelationTestCasesService {
	/**
	 * Entity-360View-35 - this method returns test cases with high correlated entities
	 *
	 * @param inputData
	 * @param accessToken
	 * @return
	 * @throws CustomException
	 */
	public Map<String, Object> getTestCasesWithHighestCorrelatedEntities(DataCatalogTO inputData, String accessToken) throws CustomException;

	Map<String, Object> getTestCasesCorrelatedWithMostUserStories(DataCatalogTO inputData, String accessToken) throws CustomException;

}// end of class CKUseCaseTestOptimizationService