package com.ltimindtree.knowledge.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.ltimindtree.common.to.SearchQueryTO;
import com.ltimindtree.common.utils.CommonUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ltimindtree.common.exception.CustomException;
import com.ltimindtree.common.constants.CommonConstants;
import com.ltimindtree.knowledge.service.CKUCEntityCorrelationTestCasesService;
import com.ltimindtree.knowledge.to.DataCatalogTO;


@Service
public class CKUCEntityCorrelationTestCasesServiceImpl implements CKUCEntityCorrelationTestCasesService {

	private static final Logger logger = LoggerFactory.getLogger(CKUCEntityCorrelationTestCasesServiceImpl.class);

	@Autowired
	CKUCEntityCorrelationServiceImpl cKUCEntityCorrelationService;

	@Override
	public Map<String, Object> getTestCasesWithHighestCorrelatedEntities(DataCatalogTO inputData,
																		 String accessToken) throws CustomException {
		String collectionName = CommonConstants.TEST_CASES;
		// get baseURL for provided collection
		String baseURL = cKUCEntityCorrelationService.getBaseURL(collectionName);

		String totalRecordCount = cKUCEntityCorrelationService.getEntityCountFromHeader(inputData, baseURL, accessToken);

		List<String> entitiesIdList = cKUCEntityCorrelationService.getEntityIds(inputData, accessToken, baseURL);

		List<String> entitiesIdsWithHighCorrelatedEntities = cKUCEntityCorrelationService
				.getListOfEntitiesIdsWithHighCorrelatedEntities(inputData, entitiesIdList, accessToken, collectionName);

		inputData.setIds(new ArrayList<>(entitiesIdsWithHighCorrelatedEntities));
		inputData.setBaseFieldList(inputData.getFieldList());
		inputData.setBaseQuery(inputData.getQuery());
		List<Map<String, Object>> entitiesWithHighCorrelatedEntities = cKUCEntityCorrelationService
				.getCatalogDataByIds(inputData, accessToken, baseURL);

		logger.info("{} fetched: {}", collectionName, entitiesIdList.size());
		logger.info("{} with high correlated entities ids: {}", collectionName,
				entitiesIdsWithHighCorrelatedEntities.size());
		logger.info("{} with high correlated entities attributes: {}", collectionName,
				entitiesWithHighCorrelatedEntities.size());
		return CommonUtil.createFinalResultWithMetadata(entitiesWithHighCorrelatedEntities, Map.of(CommonConstants.TOTAL_RECORD_COUNT, Integer.valueOf(totalRecordCount), CommonConstants.RECORD_COUNT, entitiesWithHighCorrelatedEntities.size(), CommonConstants.THRESHOLD, inputData.getThreshold()));
	}

	@Override
	public Map<String, Object> getTestCasesCorrelatedWithMostUserStories(DataCatalogTO inputData,
			String accessToken) throws CustomException {

//		inputData.setBaseFieldList(Arrays.asList("id"));
		String collectionName = CommonConstants.TEST_CASES;
		String baseURL = cKUCEntityCorrelationService.getBaseURL(collectionName);
		//set count in the header of response
		String totalRecordCount = cKUCEntityCorrelationService.getEntityCountFromHeader(inputData, baseURL, accessToken);

		List<String> listOfAllTestCases = cKUCEntityCorrelationService.getEntityIds(inputData, accessToken, baseURL);
		List<SearchQueryTO> baseQuery = new ArrayList<>();
		SearchQueryTO op1 = new SearchQueryTO();
		op1.setOp(CommonConstants.EQUALS);
		op1.setKey(CommonConstants.VERTICES_TYPE);
		op1.setValue(CommonConstants.USER_STORY);
		baseQuery.add(op1);
		inputData.setBaseQuery(baseQuery);
		inputData.setThreshold(inputData.getThreshold());
		//setting value to get user story count
		inputData.setEntityValue(CommonConstants.USER_STORY);

		String baseApiUrl = CommonConstants.ORGANIC_ML_CORRELATION_API;
		List<String> filteredTestCaseIds = cKUCEntityCorrelationService.getListOfEntitiesMappedToEntitiesWithThreshold(
				inputData, listOfAllTestCases, accessToken, baseApiUrl, collectionName);

		logger.info("{} fetched: {}", collectionName, listOfAllTestCases.size());
		logger.info("{} with high correlated entities ids: {}", collectionName, filteredTestCaseIds.size());

		inputData.getBaseQuery().clear();

		if (inputData.getQuery() != null) {
			inputData.setBaseQuery(inputData.getQuery());
		}
		inputData.setIds(filteredTestCaseIds);
		inputData.setBaseFieldList(inputData.getFieldList());

		List<?> finalResult = cKUCEntityCorrelationService.getCatalogDataByIds(inputData, accessToken, baseURL);

		return CommonUtil.createFinalResultWithMetadata(finalResult, Map.of(CommonConstants.TOTAL_RECORD_COUNT, Integer.valueOf(totalRecordCount), CommonConstants.RECORD_COUNT, finalResult.size(), CommonConstants.THRESHOLD, inputData.getThreshold()));

	}

}
