package com.ltimindtree.knowledge.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.ltimindtree.common.constants.CommonConstants;
import com.ltimindtree.common.exception.CustomException;
import com.ltimindtree.common.to.SearchQueryTO;
import com.ltimindtree.knowledge.service.CKUCEntityCorrelationMethodsService;
import com.ltimindtree.knowledge.to.DataCatalogTO;


@Service
public class CKUCEntityCorrelationMethodsServiceImpl implements CKUCEntityCorrelationMethodsService {

	private static final Logger logger = LoggerFactory.getLogger(CKUCEntityCorrelationMethodsServiceImpl.class);

	@Autowired
	CKUCEntityCorrelationServiceImpl cKUCEntityCorrelationService;

	@Value("${default.depth}")
	private int defaultDepth;

	@Override
	public List<Map<String, Object>> getMethodsCorrelatedWithUserStories(DataCatalogTO inputData, String accessToken)
			throws CustomException {
		
		String collectionName = CommonConstants.METHODS;
		// get baseURL for provided collection
		String baseURL = cKUCEntityCorrelationService.getBaseURL(collectionName);
		// set the count in header
		cKUCEntityCorrelationService.getEntityCountFromHeader(inputData, baseURL, accessToken);

		List<String> entitiesIdList;
		entitiesIdList = cKUCEntityCorrelationService.getEntityIds(inputData, accessToken, baseURL);
		SearchQueryTO op1 = new SearchQueryTO();
		op1.setOp(CommonConstants.EQUALS);
		op1.setKey(CommonConstants.VERTICES_TYPE);
		op1.setValue(CommonConstants.TEST_CASE);
		List<SearchQueryTO> query1 = new ArrayList<>();
		query1.add(op1);
		inputData.setBaseQuery(query1);
		inputData.setGraphOptVertexCollections(Set.of(CommonConstants.TEST_CASES));
		
		String baseApiUrl = CommonConstants.SESSION_CORRELATION_METHOD_LEVEL_IMPACT_DATA_API;
		Map<String, List<Map<String, Object>>> testCasesFromMethods = cKUCEntityCorrelationService
				.getMapOfCorrelatedEntities(inputData, entitiesIdList, accessToken, collectionName, baseApiUrl);
		List<String> testCaseList = new ArrayList<>();
		List<String> duplicateTestCaseList = new ArrayList<>();
		for (Map.Entry<String, List<Map<String, Object>>> entry : testCasesFromMethods.entrySet()) {
			List<Map<String, Object>> testCases = entry.getValue();
			for (Map<String, Object> testCase : testCases) {
				testCaseList.add((String) testCase.get("id"));
				String testCaseMethod = testCase.get("id") + "!" + entry.getKey();
				duplicateTestCaseList.add(testCaseMethod);

			}
		}
		SearchQueryTO op = new SearchQueryTO();
		op.setOp(CommonConstants.EQUALS);
		op.setKey(CommonConstants.VERTICES_TYPE);
		op.setValue(CommonConstants.USER_STORY);
		List<SearchQueryTO> query = new ArrayList<>();
		query.add(op);
		inputData.setBaseQuery(query);		
		inputData.setGraphOptVertexCollections(Set.of(CommonConstants.USER_STORIES1));
		inputData.setEntityValue(CommonConstants.USER_STORY);

		collectionName = CommonConstants.TEST_CASES;
		baseApiUrl = CommonConstants.ORGANIC_ML_CORRELATION_API;
		List<String> entitiesIdsCorrelatedWithUserStory = cKUCEntityCorrelationService
				.getListOfEntitiesMappedToEntitiesWithThreshold(inputData, testCaseList, accessToken, baseApiUrl,
						collectionName);

		List<String> listOfMethods = new ArrayList<>();
		Map<String,String> entityMap = new HashMap<>();
		for (String testCase : entitiesIdsCorrelatedWithUserStory) {
			for (String testCaseMethod : duplicateTestCaseList) {
				String[] testCaseAndMethod = testCaseMethod.split("!");
				if (testCase.equals(testCaseAndMethod[0])) {
					listOfMethods.add(testCaseAndMethod[1]);
					if(entityMap.containsKey(testCaseAndMethod[1])) {
						Integer totalCount = Integer.valueOf(entityMap.get(testCaseAndMethod[1])) + Integer.valueOf(inputData.getEntityCountMap().get(testCase));
						entityMap.put(testCaseAndMethod[1],String.valueOf(totalCount));
					}
					else {
						entityMap.put(testCaseAndMethod[1], inputData.getEntityCountMap().get(testCase));
					}
				}
			}
		}

		inputData.setIds(new ArrayList<>(listOfMethods));
		inputData.setBaseFieldList(inputData.getFieldList());
		inputData.setBaseQuery(inputData.getQuery());
		inputData.setEntityCountMap(entityMap);
		List<Map<String, Object>> entities = cKUCEntityCorrelationService.getCatalogDataByIds(inputData, accessToken,
				baseURL);
		entities.sort((x,y) -> -1 *(Integer.valueOf((String) x.get("user_story_count")).compareTo(Integer.valueOf((String) y.get("user_story_count")))));

		logger.info("methods fetched: {}", entitiesIdList.size());
		logger.info("testcases fetched: {}", testCaseList.size());
		logger.info("number of methods with  correlated user story: {}", listOfMethods.size());

		return entities;
	}

	@Override
	public List<Map<String, Object>> getMethodsCorrelatedWithDefects(DataCatalogTO inputData, String accessToken)
			throws CustomException {
		
		String collectionName = CommonConstants.METHODS;
		// get baseURL for provided collection
		String baseURL = cKUCEntityCorrelationService.getBaseURL(collectionName);
		// set the count in header
		cKUCEntityCorrelationService.getEntityCountFromHeader(inputData, baseURL, accessToken);

		List<String> entitiesIdList;
		entitiesIdList = cKUCEntityCorrelationService.getEntityIds(inputData, accessToken, baseURL);

		SearchQueryTO op1 = new SearchQueryTO();
		op1.setOp(CommonConstants.EQUALS);
		op1.setKey(CommonConstants.VERTICES_TYPE);
		op1.setValue(CommonConstants.TEST_CASE);
		List<SearchQueryTO> query1 = new ArrayList<>();
		query1.add(op1);
		inputData.setBaseQuery(query1);
		inputData.setGraphOptVertexCollections(Set.of(CommonConstants.TEST_CASES));

		String baseApiUrl = CommonConstants.SESSION_CORRELATION_METHOD_LEVEL_IMPACT_DATA_API;
		Map<String, List<Map<String, Object>>> testCasesFromMethods = cKUCEntityCorrelationService
				.getMapOfCorrelatedEntities(inputData, entitiesIdList, accessToken, collectionName, baseApiUrl);
		List<String> testCaseList = new ArrayList<>();
		List<String> duplicateTestCaseList = new ArrayList<>();
		for (Map.Entry<String, List<Map<String, Object>>> entry : testCasesFromMethods.entrySet()) {
			List<Map<String, Object>> testCases = entry.getValue();
			for (Map<String, Object> testCase : testCases) {
				testCaseList.add((String) testCase.get("id"));
				String testCaseMethod = testCase.get("id") + "!" + entry.getKey();
				duplicateTestCaseList.add(testCaseMethod);

			}
		}
		SearchQueryTO op = new SearchQueryTO();
		op.setOp(CommonConstants.EQUALS);
		op.setKey(CommonConstants.VERTICES_TYPE);
		op.setValue(CommonConstants.BUG);
		List<SearchQueryTO> query = new ArrayList<>();
		query.add(op);
		inputData.setBaseQuery(query);
		inputData.setGraphOptVertexCollections(Set.of(CommonConstants.DEFECTS));
		inputData.setEntityValue(CommonConstants.DEFECT);

		collectionName = CommonConstants.TEST_CASES;
		baseApiUrl = CommonConstants.ORGANIC_ML_CORRELATION_API;
		List<String> entitiesIdsCorrelatedWithDefects = cKUCEntityCorrelationService
				.getListOfEntitiesMappedToEntitiesWithThreshold(inputData, testCaseList, accessToken, baseApiUrl,
						collectionName);
		logger.info("testCases with defects: {}", entitiesIdsCorrelatedWithDefects.size());
		List<String> listOfMethods = new ArrayList<>();
		Map<String,String> entityMap = new HashMap<>();
		for (String testCase : entitiesIdsCorrelatedWithDefects) {
			for (String testCaseMethod : duplicateTestCaseList) {
				String[] testCaseAndMethod = testCaseMethod.split("!");
				if (testCase.equals(testCaseAndMethod[0])) {
					listOfMethods.add(testCaseAndMethod[1]);
					if(entityMap.containsKey(testCaseAndMethod[1])) {
						Integer totalCount = Integer.valueOf(entityMap.get(testCaseAndMethod[1])) + Integer.valueOf(inputData.getEntityCountMap().get(testCase));
						entityMap.put(testCaseAndMethod[1],String.valueOf(totalCount));
					}
					else {
						entityMap.put(testCaseAndMethod[1], inputData.getEntityCountMap().get(testCase));
					}
				}
			}
		}
		inputData.setIds(new ArrayList<>(listOfMethods));
		inputData.setBaseFieldList(inputData.getFieldList());
		inputData.setBaseQuery(inputData.getQuery());
		inputData.setEntityCountMap(entityMap);
		List<Map<String, Object>> entities = cKUCEntityCorrelationService.getCatalogDataByIds(inputData, accessToken,
				baseURL);
		entities.sort((x,y) -> -1 *(Integer.valueOf((String) x.get("defect_count")).compareTo(Integer.valueOf((String) y.get("defect_count")))));

		logger.info("methods fetched: {}", entitiesIdList.size());
		logger.info("testcases fetched: {}", testCaseList.size());
		logger.info("number of methods with  correlated defect : {}", listOfMethods.size());

		return entities;
	}
}
