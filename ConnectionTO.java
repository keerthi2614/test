package com.ltimindtree.knowledge.service.impl;

import java.util.ArrayList;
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
import com.ltimindtree.common.utils.CommonUtil;
import com.ltimindtree.knowledge.service.CKUCEntityCorrelationFilesService;
import com.ltimindtree.knowledge.to.DataCatalogTO;

@Service
public class CKUCEntityCorrelationFilesServiceImpl implements CKUCEntityCorrelationFilesService {

	private static final Logger logger = LoggerFactory.getLogger(CKUCEntityCorrelationFilesServiceImpl.class);

	@Autowired
	CKUCEntityCorrelationServiceImpl cKUCEntityCorrelationService;

	@Value("${default.depth}")
	private int defaultDepth;

	@Value("${iteration.limit}")
	private int iterationLimit;

	@Override
	public Map<String, Object> getFilesWithHighestCorrelatedEntities(DataCatalogTO inputData, String accessToken)
			throws CustomException {
		String collectionName = CommonConstants.FILES;
		// get baseURL for provided collection
		String baseURL = cKUCEntityCorrelationService.getBaseURL(collectionName);
		// set the count in header
		String totalRecordCount = cKUCEntityCorrelationService.getEntityCountFromHeader(inputData, baseURL,
				accessToken);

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

		return CommonUtil.createFinalResultWithMetadata(entitiesWithHighCorrelatedEntities,
				Map.of(CommonConstants.TOTAL_RECORD_COUNT, Integer.valueOf(totalRecordCount),
						CommonConstants.RECORD_COUNT, entitiesWithHighCorrelatedEntities.size(),
						CommonConstants.THRESHOLD, inputData.getThreshold()));
	}

	public List<Map<String, Object>> getFilesNotCorrelatedWithUserStories(DataCatalogTO inputData, String accessToken)
			throws CustomException {
		String collectionName = CommonConstants.FILES;
		// get baseURL for provided collection
		String baseURL = cKUCEntityCorrelationService.getBaseURL(collectionName);
		// set the count in header
		cKUCEntityCorrelationService.getEntityCountFromHeader(inputData, baseURL, accessToken);

		inputData.setThreshold(0);

		List<String> entitiesIdList = cKUCEntityCorrelationService.getEntityIds(inputData, accessToken, baseURL);
		if (inputData.getDepth() != 0)
			inputData.setDepth(inputData.getDepth() + 1);
		else
			inputData.setDepth(defaultDepth + 1);
		SearchQueryTO op = new SearchQueryTO();
		op.setOp(CommonConstants.EQUALS);
		op.setKey(CommonConstants.VERTICES_TYPE);
		op.setValue(CommonConstants.USER_STORIES);
		List<SearchQueryTO> query = new ArrayList<>();
		query.add(op);
		inputData.setBaseQuery(query);
		inputData.setGraphOptVertexCollections(Set.of(CommonConstants.TEST_CASES, CommonConstants.USER_STORIES1));
		inputData.setEntityValue(CommonConstants.USER_STORY);

		String baseApiUrl = CommonConstants.ORGANIC_ML_SESSION_CORRELATION_API;
		List<String> entitiesIdsNotCorrelatedWithFiles = cKUCEntityCorrelationService
				.getListOfEntitiesMappedToEntitiesWithThreshold(inputData, entitiesIdList, accessToken, baseApiUrl,
						collectionName);

		inputData.setIds(new ArrayList<>(entitiesIdsNotCorrelatedWithFiles));
		inputData.setBaseFieldList(inputData.getFieldList());
		inputData.setBaseQuery(inputData.getQuery());
		List<Map<String, Object>> entities = cKUCEntityCorrelationService.getCatalogDataByIds(inputData, accessToken,
				baseURL);

		logger.info("{} fetched: {}", collectionName, entitiesIdList.size());
		logger.info("{}  files with  non correlated ids: {}", collectionName, entitiesIdsNotCorrelatedWithFiles.size());
		logger.info("{} files with  not correlated us attributes: {}", collectionName, entities.size());

		return entities;
	}

	@Override
	public Map<String, Object> getFilesCorrelatedWithUserStories(DataCatalogTO inputData, String accessToken)
			throws CustomException {

		String collectionName = CommonConstants.FILES;
		// get baseURL for provided collection
		String baseURL = cKUCEntityCorrelationService.getBaseURL(collectionName);
		// set the count in header
		String totalRecordCount = cKUCEntityCorrelationService.getEntityCountFromHeader(inputData, baseURL,
				accessToken);

		List<String> entitiesIdList = cKUCEntityCorrelationService.getEntityIds(inputData, accessToken, baseURL);
		if (inputData.getDepth() != 0)
			inputData.setDepth(inputData.getDepth() + 1);

		else
			inputData.setDepth(defaultDepth + 1);
		SearchQueryTO op = new SearchQueryTO();
		op.setOp(CommonConstants.EQUALS);
		op.setKey(CommonConstants.VERTICES_TYPE);
		op.setValue(CommonConstants.USER_STORY);
		List<SearchQueryTO> query = new ArrayList<>();
		query.add(op);
		inputData.setBaseQuery(query);
		inputData.setGraphOptVertexCollections(Set.of(CommonConstants.TEST_CASES, CommonConstants.USER_STORIES1));
		inputData.setEntityValue(CommonConstants.USER_STORY);

		String baseApiUrl = CommonConstants.ORGANIC_ML_SESSION_CORRELATION_API;

		int from = 0;
		int to = Math.min(entitiesIdList.size(), iterationLimit);

		List<String> subList = entitiesIdList.subList(from, to);

		List<String> filesCorrelatedWithUserStories = new ArrayList<>();
		List<String> resultTemp;

		while (true) {
			logger.info("->iteration for ids -> getting {} entities data from index {} to {}", subList.size(), from,
					to);

			resultTemp = cKUCEntityCorrelationService.getListOfEntitiesMappedToEntitiesWithThreshold(inputData, subList,
					accessToken, baseApiUrl, collectionName);

			filesCorrelatedWithUserStories.addAll(resultTemp);

			if (subList.size() < iterationLimit) {
				break;
			}

			from += iterationLimit;
			to += iterationLimit;
			if (to > entitiesIdList.size()) {
				to = entitiesIdList.size();
			}
			subList = entitiesIdList.subList(from, to);
			if (subList.isEmpty()) {
				break;
			}
		}

		inputData.setIds(new ArrayList<>(filesCorrelatedWithUserStories));
		inputData.setBaseFieldList(inputData.getFieldList());
		inputData.setBaseQuery(inputData.getQuery());
		List<Map<String, Object>> entities = cKUCEntityCorrelationService.getCatalogDataByIds(inputData, accessToken,
				baseURL);
		entities.sort((x,y) -> -1 *(Integer.valueOf((String) x.get("user_story_count")).compareTo(Integer.valueOf((String) y.get("user_story_count")))));

		logger.info("{} fetched: {}", collectionName, entitiesIdList.size());
		logger.info("{}  files with  correlated user story ids: {}", collectionName,
				filesCorrelatedWithUserStories.size());
		logger.info("{} files with   correlated user story attributes: {}", collectionName, entities.size());

		return CommonUtil.createFinalResultWithMetadata(entities,
				Map.of(CommonConstants.TOTAL_RECORD_COUNT, Integer.valueOf(totalRecordCount),
						CommonConstants.RECORD_COUNT, entities.size(), CommonConstants.THRESHOLD,
						inputData.getThreshold()));
	}

	@Override
	public Map<String, Object> getFilesWithMostDefects(DataCatalogTO inputData, String accessToken)
			throws CustomException {

		String collectionName = CommonConstants.FILES;
		String baseURL = cKUCEntityCorrelationService.getBaseURL(collectionName);
		// set the count in header
		String totalRecordCount = cKUCEntityCorrelationService.getEntityCountFromHeader(inputData, baseURL,
				accessToken);

		List<String> listOfFileIds = cKUCEntityCorrelationService.getEntityIds(inputData, accessToken, baseURL);
		SearchQueryTO op = new SearchQueryTO();
		op.setOp(CommonConstants.EQUALS);
		op.setKey(CommonConstants.VERTICES_TYPE);
		op.setValue(CommonConstants.BUG);
		List<SearchQueryTO> query = new ArrayList<>();
		query.add(op);
		inputData.setBaseQuery(query);
		inputData.setGraphOptVertexCollections(Set.of(CommonConstants.TEST_CASES, CommonConstants.DEFECTS));
		inputData.setEntityValue(CommonConstants.DEFECT);

		if (inputData.getDepth() != 0)
			inputData.setDepth(inputData.getDepth() + 1);
		else
			inputData.setDepth(defaultDepth + 1);
		String baseApiUrl = CommonConstants.ORGANIC_ML_SESSION_CORRELATION_API;

		int from = 0;
		int to = Math.min(listOfFileIds.size(), iterationLimit);

		List<String> subList = listOfFileIds.subList(from, to);

		List<String> filesCorrelatedWithMostDefects = new ArrayList<>();
		List<String> resultTemp;

		while (true) {
			logger.info("->iteration for ids -> getting {} entities data from index {} to {}", subList.size(), from,
					to);

			resultTemp = cKUCEntityCorrelationService.getListOfEntitiesMappedToEntitiesWithThreshold(inputData, subList,
					accessToken, baseApiUrl, collectionName);

			filesCorrelatedWithMostDefects.addAll(resultTemp);

			if (subList.size() < iterationLimit) {
				break;
			}

			from += iterationLimit;
			to += iterationLimit;
			if (to > listOfFileIds.size()) {
				to = listOfFileIds.size();
			}
			subList = listOfFileIds.subList(from, to);
			if (subList.isEmpty()) {
				break;
			}
		}

		inputData.setIds(filesCorrelatedWithMostDefects);
		inputData.setBaseFieldList(inputData.getFieldList());
		inputData.setBaseQuery(inputData.getQuery());
		List<Map<String, Object>> filesWithAttributes = cKUCEntityCorrelationService.getCatalogDataByIds(inputData,
				accessToken, baseURL);
		filesWithAttributes.sort((x,y) -> -1 *(Integer.valueOf((String) x.get("defect_count")).compareTo(Integer.valueOf((String) y.get("defect_count")))));

		logger.info("fetched: {}", listOfFileIds.size());
		logger.info("files with  most defect : {}", filesCorrelatedWithMostDefects.size());
		logger.info("files with  most defect attributes: {}", filesWithAttributes.size());

		return CommonUtil.createFinalResultWithMetadata(filesWithAttributes,
				Map.of(CommonConstants.TOTAL_RECORD_COUNT, Integer.valueOf(totalRecordCount),
						CommonConstants.RECORD_COUNT, filesWithAttributes.size(), CommonConstants.THRESHOLD,
						inputData.getThreshold()));
	}

	public List<Map<String, Object>> getFilesWithMostDependencies(DataCatalogTO inputData, String accessToken)
			throws CustomException {
		String collectionName = CommonConstants.FILES;
		// get baseURL for provided collection
		String baseURL = cKUCEntityCorrelationService.getBaseURL(collectionName);
		// set the count in header
		cKUCEntityCorrelationService.getEntityCountFromHeader(inputData, baseURL, accessToken);

		List<String> entitiesIdList = cKUCEntityCorrelationService.getEntityIds(inputData, accessToken, baseURL);
		if (inputData.getDepth() != 0)
			inputData.setDepth(inputData.getDepth() + 1);

		else
			inputData.setDepth(defaultDepth + 1);
		SearchQueryTO op = new SearchQueryTO();
		op.setOp(CommonConstants.EQUALS);
		op.setKey(CommonConstants.VERTICES_TYPE);
		op.setValue(CommonConstants.FILE);
		List<SearchQueryTO> query = new ArrayList<>();
		query.add(op);
		inputData.setBaseQuery(query);
		inputData.setGraphOptVertexCollections(Set.of(CommonConstants.TEST_CASES, CommonConstants.FILES));
		inputData.setEntityValue(CommonConstants.FILE);
		String baseApiUrl = CommonConstants.ML_SESSION_CORRELATION_API;
		List<String> entitiesIdsCorrelatedWithFiles = cKUCEntityCorrelationService
				.getListOfEntitiesMappedToEntitiesWithThreshold(inputData, entitiesIdList, accessToken, baseApiUrl,
						collectionName);

		inputData.setIds(new ArrayList<>(entitiesIdsCorrelatedWithFiles));
		inputData.setBaseFieldList(inputData.getFieldList());
		inputData.setBaseQuery(inputData.getQuery());
		List<Map<String, Object>> entities = cKUCEntityCorrelationService.getCatalogDataByIds(inputData, accessToken,
				baseURL);

		logger.info("{} fetched: {}", collectionName, entitiesIdList.size());
		logger.info("{}  files with correlated ids: {}", collectionName, entitiesIdsCorrelatedWithFiles.size());
		logger.info("{} files with correlated file attributes: {}", collectionName, entities.size());

		return entities;
	}

}
