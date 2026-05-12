package com.ltimindtree.knowledge.service;

import java.util.List;
import java.util.Map;

import com.ltimindtree.common.exception.CustomException;
import com.ltimindtree.knowledge.to.DataCatalogTO;

public interface CKUCEntityCorrelationFilesService {
	/**
	 * Entity-360View-44 - this method returns files with high correlated entities
	 *
	 * @param inputData
	 * @param accessToken
	 * @return
	 * @throws CustomException
	 */
	public Map<String, Object> getFilesWithHighestCorrelatedEntities(DataCatalogTO inputData, String accessToken) throws CustomException;

	public List<Map<String, Object>> getFilesNotCorrelatedWithUserStories(DataCatalogTO inputData, String accessToken)throws CustomException;

	public Map<String, Object> getFilesWithMostDefects(DataCatalogTO inputData, String accessToken) throws CustomException;
	/**
	 * InsightsApi- this method returns files with correlated user stories
	 *
	 * @param inputData
	 * @param accessToken
	 * @return
	 * @throws CustomException
	 */
	public Map<String, Object> getFilesCorrelatedWithUserStories(DataCatalogTO inputData, String accessToken)throws CustomException;
	//public List<Map<String, Object>> getFilesWithMostDefects(DataCatalogTO inputData, String accessToken) throws CustomException;

	public List<Map<String, Object>> getFilesWithMostDependencies(DataCatalogTO inputData, String accessToken)throws CustomException;
}
