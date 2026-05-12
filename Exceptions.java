package com.ltimindtree.knowledge.service;

import java.util.List;
import java.util.Map;

import com.ltimindtree.common.exception.CustomException;
import com.ltimindtree.knowledge.to.DataCatalogTO;


public interface CKUCEntityCorrelationUserStoriesService {
	/**
	 * Entity-360View-10 - this method returns user stories with high correlated entities
	 * 
	 * @param inputData
	 * @param accessToken
	 * @return
	 * @throws CustomException
	 */
	public Map<String, Object> getUserStoriesWithHighestCorrelatedEntities(DataCatalogTO inputData, String accessToken) throws CustomException;
	/**
	 * insightsApi - this method returns user stories with max dependencies
	 * 
	 * @param inputData
	 * @param accessToken
	 * @return
	 * @throws CustomException
	 */
	public List<Map<String, Object>>  getUserStoriesWithMostDependencies(DataCatalogTO inputData, String accessToken) throws CustomException;
	/**
	 * insightsApi - this method returns user stories with most source files correlated
	 * 
	 * @param inputData
	 * @param accessToken
	 * @return
	 * @throws CustomException
	 */
	
	public List<Map<String, Object>> getUserStoriesCorrelatedWithMostFiles(DataCatalogTO inputData, String accessToken) throws CustomException;
	
	/**
	 * insightsApi - this method returns User Story IDs not correlated with any test cases and source code
	 * 
	 * @param inputData
	 * @param accessToken
	 * @return
	 * @throws CustomException
	 */
	
	public List<Map<String, Object>>  getUserStoriesNotCorrelatedWithTestCasesFiles(DataCatalogTO inputData, String accessToken) throws CustomException;
	
	public Map<String, Object> getUserStoriesWithMostDefects(DataCatalogTO inputData, String accessToken) throws CustomException;

	
}
