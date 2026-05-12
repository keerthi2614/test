package com.ltimindtree.knowledge.service.impl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ltimindtree.common.constants.CommonConstants;
import com.ltimindtree.common.exception.CustomException;
import com.ltimindtree.common.exception.Exceptions;
import com.ltimindtree.common.to.BaseTO;
import com.ltimindtree.common.to.SearchOutputQueryTO;
import com.ltimindtree.common.to.SearchQueryTO;
import com.ltimindtree.common.utils.CommonRestTemplateUtil;
import com.ltimindtree.knowledge.to.DataCatalogTO;

@Service
public class CKUCEntityCorrelationServiceImpl {
	private static final Logger logger = LoggerFactory.getLogger(CKUCEntityCorrelationServiceImpl.class);

	@Autowired
	private RestTemplate restTemplate;

	@Value("${iteration.limit}")
	private int iterationLimit;

	@Value("${default.limit}")
	private int defaultLimit;

	@Value("${default.depth}")
	private int defaultDepth;

	@Value("${host.ip}")
	private String hostIp;

	@Value("${host.port}")
	private String hostPort;

	@Value("${apikey}")
	private String apikey;

	@Value("${basicAuth}")
	private String basicAuth;

	long timeTakenByBaseApis = 0;

	ObjectMapper objectMapper = new ObjectMapper();

	/**
	 * this method will return all the required entities in a project by entity IDs
	 * 
	 * @param inputData
	 * @param accessToken
	 * @return
	 * @throws CustomException
	 */
	@SuppressWarnings("unchecked")
	public List<Map<String, Object>> getCatalogDataByIds(DataCatalogTO inputData, String accessToken, String baseURL)
			throws CustomException {

		List<Map<String, Object>> catalogData = new ArrayList<>();

		List<String> entityIds = new ArrayList<>();
		if (inputData.getIds() != null)
			entityIds.addAll(inputData.getIds());

		if (entityIds.isEmpty()) {
			return Collections.emptyList();
		}

		int from = 0;
		int to = iterationLimit;
		if (to > entityIds.size()) {
			to = entityIds.size();
		}
		List<String> subList = entityIds.subList(from, to);

		HttpEntity<Object> entity = null;
		HttpHeaders header = getHeader(accessToken);
		String url = getUrl(baseURL);

		Map<String, Object> mapToBeSent = new HashMap<>();
		mapToBeSent.put(CommonConstants.PROJECT_ID, inputData.getProjectId());
		mapToBeSent.put(CommonConstants.PROJECT_CONNECTOR_ID, inputData.getProjectConnectorId());

		while (true) {
			logger.info("->iteration for ids -> getting {} data from index {} to {}", subList.size(), from, to);

			try {
				mapToBeSent.put(CommonConstants.LIMIT, iterationLimit);
				mapToBeSent.put(CommonConstants.IDS, subList);
				mapToBeSent.put(CommonConstants.FIELD_LIST, inputData.getBaseFieldList());
				mapToBeSent.put(CommonConstants.QUERY, inputData.getBaseQuery());

				entity = new HttpEntity<>(mapToBeSent, header);
			} catch (Exception e) {
				logger.error(CommonConstants.ERROR_MSG_002, e);
				throw new CustomException(HttpStatus.BAD_REQUEST, CommonConstants.ERROR_MSG_002);
			}

			Map<String, Object> result = null;

			Date startTime = new Date();
			result = CommonRestTemplateUtil.executePostMethod(restTemplate, url, entity);
			Date endTime = new Date();
			long timeElapsedToFetchTestCases = endTime.getTime() - startTime.getTime();
			timeTakenByBaseApis += timeElapsedToFetchTestCases;

			if (!result.containsKey(CommonConstants.DATA)) {
				throw new CustomException(HttpStatus.INTERNAL_SERVER_ERROR, CommonConstants.ERROR_MSG_010);
			}

			List<Map<String, Object>> userStories = new ArrayList<>();
			try {
				userStories = objectMapper.readValue(objectMapper.writeValueAsString(result.get(CommonConstants.DATA)),
						List.class);

			} catch (JsonProcessingException e) {
				logger.error(CommonConstants.ERROR_MSG_009, (Object[]) e.getStackTrace());
				throw new CustomException(Exceptions.ERROR004);
			}

			if (inputData.getFilteredEntityIdsWithCount() != null) {
				for (Map<String, Object> data : userStories) {
					String id = data.get("id").toString();
					Map<String, String> countData = (Map<String, String>) inputData.getFilteredEntityIdsWithCount()
							.get(id);

					data.put(CommonConstants.TOTAL_ENTITY_COUNT, countData.get(CommonConstants.TOTAL_ENTITY_COUNT));
					data.put(CommonConstants.USER_STORY_COUNT, countData.get(CommonConstants.USER_STORY));
					data.put(CommonConstants.EPIC_COUNT, countData.get(CommonConstants.EPIC));
					data.put(CommonConstants.FEATURE_COUNT, countData.get(CommonConstants.FEATURE));
					data.put(CommonConstants.TEST_CASE_COUNT, countData.get(CommonConstants.TEST_CASE));
					data.put(CommonConstants.DEFECT_COUNT, countData.get(CommonConstants.BUG));
					data.put(CommonConstants.TASK_COUNT, countData.get(CommonConstants.TASK));
					data.put(CommonConstants.COMMIT_COUNT, countData.get(CommonConstants.COMMIT));
					data.put(CommonConstants.FILE_COUNT, countData.get(CommonConstants.FILE));
					data.put(CommonConstants.METHOD_COUNT, countData.get(CommonConstants.METHOD));
					data.put(CommonConstants.THEME_COUNT, countData.get(CommonConstants.THEME));
					data.put(CommonConstants.SUB_TASK_COUNT, countData.get(CommonConstants.SUB_TASK));
					data.put(CommonConstants.TEST_PLAN_COUNT, countData.get(CommonConstants.TEST_PLAN));

				}
			}

			if (inputData.getEntityCountMap() != null) {

				for (Map<String, Object> data : userStories) {
					String id = data.get("id").toString();
					String entityCount = inputData.getEntityCountMap().get(id);

					if (inputData.getEntityValue().equals(CommonConstants.DEFECT)) {
						data.put(CommonConstants.DEFECT_COUNT, entityCount);
					}
					if (inputData.getEntityValue().equals(CommonConstants.USER_STORY)) {
						data.put(CommonConstants.USER_STORY_COUNT, entityCount);
					}
					if (inputData.getEntityValue().equals(CommonConstants.FILE)) {
						data.put(CommonConstants.FILE_COUNT, entityCount);
					}
					if (inputData.getEntityValue().equals(CommonConstants.TEST_CASE)) {
						data.put(CommonConstants.TEST_CASE_COUNT, entityCount);
					}
					if (inputData.getEntityValue().equals(CommonConstants.METHOD)) {
						data.put(CommonConstants.METHOD_COUNT, entityCount);
					}
				}
			}

			catalogData.addAll(userStories);

			if (subList.size() < iterationLimit) {
				break;
			}

			from += iterationLimit;
			to += iterationLimit;
			if (to > entityIds.size()) {
				to = entityIds.size();
			}
			subList = entityIds.subList(from, to);
		}

		return catalogData;
	}

	/**
	 * get all entities data in project
	 * 
	 * @param inputData
	 * @param accessToken
	 * @return
	 * @throws CustomException
	 */
	@SuppressWarnings("unchecked")
	public List<Map<String, Object>> getAllEntitiesDataInProjectWithOffsetAndLimit(DataCatalogTO inputData,
			String accessToken, String baseURL) throws CustomException {

		Map<String, Object> result;

		HttpEntity<Object> entity = null;
		HttpHeaders header = getHeader(accessToken);
		String url = getUrl(baseURL);

		try {
			Map<String, Object> requestBody = new HashMap<>();
			requestBody.put(CommonConstants.PROJECT_ID, inputData.getProjectId());
			requestBody.put(CommonConstants.PROJECT_CONNECTOR_ID, inputData.getProjectConnectorId());
			requestBody.put(CommonConstants.OFFSET, inputData.getBaseOffset());
			requestBody.put(CommonConstants.LIMIT, inputData.getBaseLimit());
			requestBody.put(CommonConstants.QUERY, inputData.getQuery());
			requestBody.put(CommonConstants.FIELD_LIST, inputData.getBaseFieldList());

			entity = new HttpEntity<>(requestBody, header);
		} catch (Exception e) {
			logger.error(CommonConstants.ERROR_MSG_002, e);
			throw new CustomException(HttpStatus.BAD_REQUEST, CommonConstants.ERROR_MSG_002);
		}

		Date startTime = new Date();
		result = CommonRestTemplateUtil.executePostMethod(restTemplate, url, entity);
		Date endTime = new Date();
		long timeElapsedToFetchTestCases = endTime.getTime() - startTime.getTime();
		timeTakenByBaseApis += timeElapsedToFetchTestCases;

		if (!result.containsKey(CommonConstants.DATA)) {
			return Collections.emptyList();
		}

		List<Map<String, Object>> entitiesData = new ArrayList<>();
		try {
			entitiesData = objectMapper.readValue(objectMapper.writeValueAsString(result.get(CommonConstants.DATA)),
					List.class);
		} catch (JsonProcessingException e) {
			logger.error(CommonConstants.ERROR_MSG_009, (Object[]) e.getStackTrace());
			throw new CustomException(Exceptions.ERROR004);
		}

		return entitiesData;
	}

	public List<Map<String, Object>> getAllEntitiesData(String accessToken, DataCatalogTO inputData, String baseURL)
			throws CustomException {
		List<Map<String, Object>> entitiesList = new ArrayList<>();
		int offset = 0;
		int limit = iterationLimit;

		while (true) {
			inputData.setBaseOffset(offset);
			inputData.setBaseLimit(limit);

			List<Map<String, Object>> testCasesWithOffsetAndLimit = getAllEntitiesDataInProjectWithOffsetAndLimit(
					inputData, accessToken, baseURL);
			entitiesList.addAll(testCasesWithOffsetAndLimit);

			int size = testCasesWithOffsetAndLimit.size();

			if (size < limit) {
				break;
			}
			offset = offset + limit;
		}

		return entitiesList;
	}

	public String getBaseURL(String collectionName) {
		return switch (collectionName) {
		case CommonConstants.TEST_CASES -> CommonConstants.TEST_CASE_URL;
		case CommonConstants.USER_STORIES1 -> CommonConstants.USER_STORY_URL;
		case CommonConstants.DEFECTS -> CommonConstants.DEFECT_DATA_URL;
		case CommonConstants.FILES -> CommonConstants.SOURCE_DATA_API;
		case CommonConstants.METHODS -> CommonConstants.METHOD_DATA_API;
		default -> "";
		};
	}

	public List<String> getEntityIds(DataCatalogTO inputData, String accessToken, String baseURL)
			throws CustomException {

		inputData.setBaseFieldList(List.of(CommonConstants.ID));
		List<Map<String, Object>> entitiesDataList = new ArrayList<>();
		List<String> entitiesIdList = new ArrayList<>();
		if (inputData.getIds() != null && !inputData.getIds().isEmpty()) {
			// check for data with IDs
			Set<String> uniqueIds = new HashSet<>(inputData.getIds());
			entitiesIdList = new ArrayList<>(uniqueIds);
		} else if (inputData.getBaseLimit() != 0) {
			// check for data with offset and limit
			entitiesDataList = getAllEntitiesDataInProjectWithOffsetAndLimit(inputData, accessToken, baseURL);
		} else {
			// check for whole data
			entitiesDataList = getAllEntitiesData(accessToken, inputData, baseURL);
		}

		if (entitiesIdList.isEmpty()) {
			for (Map<String, Object> entityJson : entitiesDataList) {
				entitiesIdList.add((String) entityJson.get(CommonConstants.ID));
			}
		}

		return entitiesIdList;
	}

//	@Override
//	public List<Map<String, Object>> getEntitiesWithHighCorrelatedEntities(DataCatalogTO inputData, String accessToken, String collectionName)
//			throws CustomException {
//		
//		// get baseURL for provided collection
//		String baseURL = getBaseURL(collectionName);
//		
//		List<String> entitiesIdList=new ArrayList<>();
//		entitiesIdList = getEntitityIds(inputData, accessToken, baseURL);
//		
//		List<String> entitiesIdsWithHighCorrelatedEntities = getListOfEntitiesIdsWithHighCorrelatedEntities(inputData, entitiesIdList, accessToken, collectionName);
//
//		inputData.setIds(new ArrayList<>(entitiesIdsWithHighCorrelatedEntities));
//		inputData.setBaseFieldList(inputData.getFieldList());
//		inputData.setBaseQuery(inputData.getQuery());
//		List<Map<String, Object>> entitiesWithHighCorrelatedEntities = getCatalogDataByIds(inputData, accessToken, baseURL);
//
//		return entitiesWithHighCorrelatedEntities;
//	}

	@SuppressWarnings("unchecked")
	public Map<String, List<Map<String, Object>>> getMapOfCorrelatedEntities(DataCatalogTO inputData,
			List<String> entitiesIdList, String accessToken, String collectionName, String baseApi)
			throws CustomException {

		List<String> entitiesIdListTemp = new ArrayList<>();
		Map<String, List<Map<String, Object>>> mapOfCorrelatedEntities = new LinkedHashMap<>();
		for (String entityId : entitiesIdList) {
			mapOfCorrelatedEntities.put(entityId, new ArrayList<>());
			entitiesIdListTemp.add(entityId);
		}

		int offset = 0;
		int limit = iterationLimit;

		Map<String, Object> result = null;

		HttpEntity<Object> entity = null;
		HttpHeaders header = getHeader(accessToken);
		String url = getUrl(baseApi);
		if (inputData.getCorrelationQuery() != null && !inputData.getCorrelationQuery().isEmpty()
				&& inputData.getBaseQuery() != null) {
			inputData.getBaseQuery().addAll(inputData.getCorrelationQuery());
		}

		Map<String, Object> requestBody = new HashMap<>();
		requestBody.put(CommonConstants.PROJECT_ID, inputData.getProjectId());
		requestBody.put(CommonConstants.PROJECT_CONNECTOR_ID, inputData.getProjectConnectorId());
		requestBody.put(CommonConstants.FIELD_LIST, List.of(CommonConstants.ID, CommonConstants.TYPE));
		requestBody.put(CommonConstants.QUERY,
				inputData.getBaseQuery() == null ? inputData.getCorrelationQuery() : inputData.getBaseQuery());
		requestBody.put(CommonConstants.DEPTH, inputData.getDepth());
		requestBody.put(CommonConstants.COLLECTION_NAME, collectionName);

		if (inputData.getGraphOptVertexCollections() != null)
			requestBody.put(CommonConstants.GRAPH_OPT_VERTEX_COLLECTIONS, inputData.getGraphOptVertexCollections());

		if (inputData.getBaseLimit() == -1) {
			requestBody.put(CommonConstants.LIMIT, -1);
		} else {
			requestBody.put(CommonConstants.LIMIT, limit);
			requestBody.put(CommonConstants.OFFSET, offset);
		}

		while (true) {
			try {
				requestBody.put(CommonConstants.NODE_ID, entitiesIdListTemp);

				entity = new HttpEntity<>(requestBody, header);
			} catch (Exception e) {
				logger.error(CommonConstants.ERROR_MSG_002, (Object[]) e.getStackTrace());
				throw new CustomException(HttpStatus.BAD_REQUEST, CommonConstants.ERROR_MSG_002);
			}

			Date startTime = new Date();
			result = CommonRestTemplateUtil.executePostMethod(restTemplate, url, entity);
			Date endTime = new Date();
			long timeElapsedToFetchTestCases = endTime.getTime() - startTime.getTime();
			timeTakenByBaseApis += timeElapsedToFetchTestCases;

			List<Map<String, Object>> vertices = new ArrayList<>();
			try {
				Map<String, Object> data = objectMapper
						.readValue(objectMapper.writeValueAsString(result.get(CommonConstants.DATA)), Map.class);

				vertices = objectMapper.readValue(objectMapper.writeValueAsString(data.get(CommonConstants.VERTICES)),
						List.class);
			} catch (JsonProcessingException e) {
				logger.error(CommonConstants.ERROR_MSG_009, (Object[]) e.getStackTrace());
				throw new CustomException(Exceptions.ERROR004);
			}

			List<String> idsForNextIteration = new ArrayList<>();
			for (Map<String, Object> temp : vertices) {
				for (Map.Entry<String, Object> entry : temp.entrySet()) {
					String key = entry.getKey();
					List<Map<String, Object>> v = (List<Map<String, Object>>) entry.getValue();
					mapOfCorrelatedEntities.get(key).addAll(v);
					if (v.size() >= limit) {
						idsForNextIteration.add(key);
					}
				}
			}
			entitiesIdListTemp = idsForNextIteration;

			int size = entitiesIdListTemp.size();

			if (size == 0) {
				break;
			}
			offset = offset + limit;
		}

		return mapOfCorrelatedEntities;
	}

	@SuppressWarnings("unchecked")
	public Map<String, Map<String, Object>> getCountOfMapOfCorrelatedEntities(DataCatalogTO inputData,
			List<String> entitiesIdList, String accessToken, String collectionName, String baseApi)
			throws CustomException {

		// List<String> entitiesIdListTemp = new ArrayList<>();
		Map<String, Map<String, Object>> mapOfCorrelatedEntities = new LinkedHashMap<>();

		int offset = 0;
		int limit = iterationLimit;

		Map<String, Object> result = null;

		HttpEntity<Object> entity = null;
		HttpHeaders header = getHeader(accessToken);
		String url = getUrl(baseApi);

		List<SearchQueryTO> queryList = new ArrayList<>();
		boolean flag = false;
		// check if e.score is present in correlation query :: To filter it based on
		// e.score
		if (inputData.getCorrelationQuery() != null) {
			List<SearchOutputQueryTO> queries = new ArrayList<>();
			List<Integer> count = new ArrayList<>();
			for (int i = 0; i < inputData.getCorrelationQuery().size(); i++) {
				// check if e.score is present
				if (inputData.getCorrelationQuery().get(i).getKey().equals("e.score")) {
					SearchOutputQueryTO originalQuery = new SearchOutputQueryTO();
					originalQuery.setKey(inputData.getCorrelationQuery().get(i).getKey());
					originalQuery.setOp(inputData.getCorrelationQuery().get(i).getOp());
					originalQuery.setValue(inputData.getCorrelationQuery().get(i).getValue());
					queries.add(originalQuery);
					// if flag=true then e.score is present
					flag = true;
					// keep count of e.score indexes
					count.add(i);
				}
			}

			// if e.score is present then create an additional query for organic correlation
			if (flag) {
				SearchOutputQueryTO output = new SearchOutputQueryTO();
				SearchOutputQueryTO additionalQuery = new SearchOutputQueryTO();
				additionalQuery.setOp(CommonConstants.EQUALS);
				additionalQuery.setKey("e.score");
				additionalQuery.setValue("null");
				queries.add(additionalQuery);
				output.setOr(queries);
				queryList.add(output);

				// remove e.score queries from correlation query
				count.sort(Comparator.reverseOrder());
				for (int index : count) {
					if (index >= 0 && index < inputData.getCorrelationQuery().size()) {
						inputData.getCorrelationQuery().remove(index);
					}
				}
			}
		}

		Map<String, Object> requestBody = new HashMap<>();
		requestBody.put(CommonConstants.PROJECT_ID, inputData.getProjectId());
		requestBody.put(CommonConstants.PROJECT_CONNECTOR_ID, inputData.getProjectConnectorId());
		List<SearchQueryTO> query = new ArrayList();

		if (inputData.getBaseQuery() != null && !inputData.getBaseQuery().isEmpty()) {
			query.addAll(inputData.getBaseQuery());
		}

		if (inputData.getCorrelationQuery() != null && !inputData.getCorrelationQuery().isEmpty()) {
			query.addAll(inputData.getCorrelationQuery());
		}

		if (flag) {
			// add e.score query
			query.addAll(queryList);
		}
		requestBody.put(CommonConstants.QUERY, query);
		requestBody.put(CommonConstants.DEPTH, inputData.getDepth());
		requestBody.put(CommonConstants.COLLECTION_NAME, collectionName);
		requestBody.put(CommonConstants.COUNT_ONLY, true);
		requestBody.put(CommonConstants.NODE_ID, entitiesIdList);

		if (inputData.getGraphOptVertexCollections() != null)
			requestBody.put(CommonConstants.GRAPH_OPT_VERTEX_COLLECTIONS, inputData.getGraphOptVertexCollections());

		if (inputData.getBaseLimit() == -1) {
			requestBody.put(CommonConstants.LIMIT, -1);
		} else {
			requestBody.put(CommonConstants.LIMIT, limit);
			requestBody.put(CommonConstants.OFFSET, offset);
		}

		try {
			entity = new HttpEntity<>(requestBody, header);
		} catch (Exception e) {
			logger.error(CommonConstants.ERROR_MSG_002, (Object[]) e.getStackTrace());
			throw new CustomException(HttpStatus.BAD_REQUEST, CommonConstants.ERROR_MSG_002);
		}

		Date startTime = new Date();
		result = CommonRestTemplateUtil.executePostMethod(restTemplate, url, entity);

		Date endTime = new Date();
		long timeElapsedToFetchTestCases = endTime.getTime() - startTime.getTime();
		timeTakenByBaseApis += timeElapsedToFetchTestCases;

		List<Map<String, Object>> vertices = new ArrayList<>();
		try {
			Map<String, Object> data = objectMapper
					.readValue(objectMapper.writeValueAsString(result.get(CommonConstants.DATA)), Map.class);

			vertices = objectMapper.readValue(objectMapper.writeValueAsString(data.get(CommonConstants.VERTICES)),
					List.class);
		} catch (JsonProcessingException e) {
			logger.error(CommonConstants.ERROR_MSG_009, (Object[]) e.getStackTrace());
			throw new CustomException(Exceptions.ERROR004);
		}

		for (Map<String, Object> temp : vertices) {
			for (Map.Entry<String, Object> entry : temp.entrySet()) {
				String key = entry.getKey();
				Map<String, Object> v = (Map<String, Object>) entry.getValue();
				mapOfCorrelatedEntities.put(key, v);
			}
		}

		return mapOfCorrelatedEntities;

	}

	public Map<String, Map<String, Object>> getMapOfCorrelatedEntitiesWithBatching(DataCatalogTO inputData,
			List<String> entitiesIdList, String accessToken, String collectionName, String baseApi)
			throws CustomException {

		Map<String, Map<String, Object>> mapOfCorrelatedEntities = new HashMap<>();

		int from = 0;
		int to = entitiesIdList.size() < iterationLimit ? entitiesIdList.size() : iterationLimit;

		List<String> subList = entitiesIdList.subList(from, to);

		Map<String, Map<String, Object>> resultTemp;

		while (true) {
			logger.info("->iteration for ids -> getting {} entities data from index {} to {}", subList.size(), from,
					to);

			resultTemp = getCountOfMapOfCorrelatedEntities(inputData, subList, accessToken, collectionName, baseApi);

			mapOfCorrelatedEntities.putAll(resultTemp);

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

		return mapOfCorrelatedEntities;
	}

	/**
	 * method to check if list of test cases IDs which have high correlated entities
	 * 
	 * @throws
	 * 
	 */
	public List<String> getListOfEntitiesIdsWithHighCorrelatedEntities(DataCatalogTO inputData,
			List<String> entitiesIdList, String accessToken, String collectionName) throws CustomException {

//		// check if correlation query is present and add the details 
		List<SearchOutputQueryTO> correlationQueryList = new ArrayList<>();
		if (inputData.getCorrelationQuery() != null) {
			for (SearchOutputQueryTO queries : inputData.getCorrelationQuery()) {
				correlationQueryList.add(queries);
			}

		}

		String baseApi = CommonConstants.ORGANIC_ML_SESSION_CORRELATION_API;
		inputData.setBaseLimit(-1);

		Map<String, Map<String, Object>> mapOfCorrelatedEntities = null;
		switch (collectionName) {
		case CommonConstants.TEST_CASES, CommonConstants.FILES ->

			// batching
			mapOfCorrelatedEntities = getMapOfCorrelatedEntitiesWithBatching(inputData, entitiesIdList, accessToken,
					collectionName, baseApi);

		case CommonConstants.DEFECTS, CommonConstants.USER_STORIES1 -> {
			// get everything other than files for any depth
			List<SearchQueryTO> baseQuery = new ArrayList<>();
			SearchQueryTO op1 = new SearchQueryTO();
			op1.setOp(CommonConstants.NOT_EQUALS);
			op1.setKey(CommonConstants.VERTICES_TYPE);
			op1.setValue(CommonConstants.FILE);
			baseQuery.add(op1);
			inputData.setBaseQuery(baseQuery);

			baseApi = CommonConstants.ORGANIC_ML_CORRELATION_API;
			mapOfCorrelatedEntities = getCountOfMapOfCorrelatedEntities(inputData, entitiesIdList, accessToken,
					collectionName, baseApi);

			// get only files
			List<SearchQueryTO> baseQuery2 = new ArrayList<>();
			SearchQueryTO op2 = new SearchQueryTO();
			op2.setOp(CommonConstants.EQUALS);
			op2.setKey(CommonConstants.VERTICES_TYPE);
			op2.setValue(CommonConstants.FILE);
			baseQuery2.add(op2);
			inputData.setBaseQuery(baseQuery2);
			if (!correlationQueryList.isEmpty()) {
				// add input correlation query, if data exist
				inputData.setCorrelationQuery(correlationQueryList);
				;
			}
			inputData.setDepth(inputData.getDepth() + 1);
			inputData.setGraphOptVertexCollections(Set.of(CommonConstants.TEST_CASES, CommonConstants.FILES));

			baseApi = CommonConstants.ORGANIC_ML_SESSION_CORRELATION_API;
			Map<String, Map<String, Object>> mapOfCorrelatedEntities2 = getCountOfMapOfCorrelatedEntities(inputData,
					entitiesIdList, accessToken, collectionName, baseApi);

			mapOfCorrelatedEntities = addCorrelatedEntities(mapOfCorrelatedEntities, mapOfCorrelatedEntities2,
					entitiesIdList);
		}
		}

		if (mapOfCorrelatedEntities == null) {
			return Collections.emptyList();
		}
		List<String> filteredEntityIds = new ArrayList<>();
		Map<String, Object> entityMap = new HashMap<>();
		Map<Integer, List<String>> sortCount = new TreeMap<>(Collections.reverseOrder());

		for (Map.Entry<String, Map<String, Object>> entry : mapOfCorrelatedEntities.entrySet()) {
			Map<String, Object> correlatedEntities = entry.getValue();
			String entityId = entry.getKey();
			int defects = 0, tasks = 0, testCases = 0, userStories = 0, epics = 0, features = 0, themes = 0, files = 0,
					methods = 0, commits = 0, subTask = 0, testPlan = 0;

			if (correlatedEntities.get(CommonConstants.DEFECT_COUNT) != null)
				defects = Integer.parseInt((String) correlatedEntities.get(CommonConstants.DEFECT_COUNT));
			if (correlatedEntities.get(CommonConstants.TASK_COUNT) != null)
				tasks = Integer.parseInt((String) correlatedEntities.get(CommonConstants.TASK_COUNT));
			if (correlatedEntities.get(CommonConstants.TEST_CASE_COUNT) != null)
				testCases = Integer.parseInt((String) correlatedEntities.get(CommonConstants.TEST_CASE_COUNT));
			if (correlatedEntities.get(CommonConstants.USER_STORY_COUNT) != null)
				userStories = Integer.parseInt((String) correlatedEntities.get(CommonConstants.USER_STORY_COUNT));
			if (correlatedEntities.get(CommonConstants.EPIC_COUNT) != null)
				epics = Integer.parseInt((String) correlatedEntities.get(CommonConstants.EPIC_COUNT));
			if (correlatedEntities.get(CommonConstants.FEATURE_COUNT) != null)
				features = Integer.parseInt((String) correlatedEntities.get(CommonConstants.FEATURE_COUNT));
			if (correlatedEntities.get(CommonConstants.THEME_COUNT) != null)
				themes = Integer.parseInt((String) correlatedEntities.get(CommonConstants.THEME_COUNT));
			if (correlatedEntities.get(CommonConstants.FILE_COUNT) != null)
				files = Integer.parseInt((String) correlatedEntities.get(CommonConstants.FILE_COUNT));
			if (correlatedEntities.get(CommonConstants.METHOD_COUNT) != null)
				methods = Integer.parseInt((String) correlatedEntities.get(CommonConstants.METHOD_COUNT));
			if (correlatedEntities.get(CommonConstants.COMMIT_COUNT) != null)
				commits = Integer.parseInt((String) correlatedEntities.get(CommonConstants.COMMIT_COUNT));
			if (correlatedEntities.get(CommonConstants.SUB_TASK_COUNT) != null)
				subTask = Integer.parseInt((String) correlatedEntities.get(CommonConstants.SUB_TASK_COUNT));
			if (correlatedEntities.get(CommonConstants.TEST_PLAN_COUNT) != null)
				testPlan = Integer.parseInt((String) correlatedEntities.get(CommonConstants.TEST_PLAN_COUNT));

			Map<String, Integer> entityCount = new HashMap<>();
			int totalCount = testCases + defects + userStories + tasks + features + epics + themes + files + commits
					+ methods + subTask + testPlan;
			entityCount.put(CommonConstants.TEST_CASE, testCases);
			entityCount.put(CommonConstants.BUG, defects);
			entityCount.put(CommonConstants.USER_STORY, userStories);
			entityCount.put(CommonConstants.TASK, tasks);
			entityCount.put(CommonConstants.FEATURE, features);
			entityCount.put(CommonConstants.EPIC, epics);
			entityCount.put(CommonConstants.THEME, themes);
			entityCount.put(CommonConstants.FILE, files);
			entityCount.put(CommonConstants.COMMIT, commits);
			entityCount.put(CommonConstants.METHOD, methods);
			entityCount.put(CommonConstants.TEST_PLAN, testPlan);
			entityCount.put(CommonConstants.SUB_TASK, subTask);
			entityCount.put(CommonConstants.TOTAL_ENTITY_COUNT, totalCount);

			if (checkNumberOfCorrelatedEntitiesAgainstThreshold(inputData, entityCount)) {
				entityMap.put(entityId, entityCount);
				Integer totalEntityCount = totalCount;
				if (sortCount.containsKey(totalEntityCount)) {
					sortCount.get(totalEntityCount).add(entityId);
				} else {
					List<String> entities = new ArrayList<>();
					entities.add(entityId);
					sortCount.put(totalEntityCount, entities);
				}
			}
		}

		for (Map.Entry<Integer, List<String>> entry : sortCount.entrySet()) {
			for (String entityId : entry.getValue())
				filteredEntityIds.add(entityId);
		}

		inputData.setFilteredEntityIdsWithCount(entityMap);
		return filteredEntityIds;
	}

	public Map<String, Map<String, Object>> addCorrelatedEntities(
			Map<String, Map<String, Object>> mapOfCorrelatedEntities,
			Map<String, Map<String, Object>> mapOfCorrelatedEntities2, List<String> entitiesIdList) {
		for (String entityId : entitiesIdList) {
			Integer fileCount = Integer.parseInt(
					mapOfCorrelatedEntities2.get(entityId).get(CommonConstants.TOTAL_ENTITY_COUNT).toString());
			Integer totalFileCount = Integer
					.parseInt(mapOfCorrelatedEntities.get(entityId).get(CommonConstants.TOTAL_ENTITY_COUNT).toString());
			mapOfCorrelatedEntities.get(entityId).put("file_count", String.valueOf(fileCount));
			mapOfCorrelatedEntities.get(entityId).put("total_entity_count", String.valueOf(fileCount + totalFileCount));
		}
		return mapOfCorrelatedEntities;
	}

	// check if at least one threshold is available.
	public boolean isEntitiesThresholdsAvailable(DataCatalogTO inputData) {
		return inputData.getTestCaseThreshold() > 0 || inputData.getDefectThreshold() > 0
				|| inputData.getUserStoryThreshold() > 0 || inputData.getTaskThreshold() > 0
				|| inputData.getFeatureThreshold() > 0 || inputData.getEpicThreshold() > 0
				|| inputData.getThemeThreshold() > 0 || inputData.getFileThreshold() > 0
				|| inputData.getCommitThreshold() > 0 || inputData.getMethodThreshold() > 0;
	}

	public boolean checkEntitiesThresholds(DataCatalogTO inputData) {
		if (inputData.getThreshold() > 0)
			return inputData.getTestCaseThreshold() > inputData.getThreshold()
					|| inputData.getDefectThreshold() > inputData.getThreshold()
					|| inputData.getUserStoryThreshold() > inputData.getThreshold()
					|| inputData.getTaskThreshold() > inputData.getThreshold()
					|| inputData.getFeatureThreshold() > inputData.getThreshold()
					|| inputData.getEpicThreshold() > inputData.getThreshold()
					|| inputData.getThemeThreshold() > inputData.getThreshold()
					|| inputData.getFileThreshold() > inputData.getThreshold()
					|| inputData.getCommitThreshold() > inputData.getThreshold()
					|| inputData.getMethodThreshold() > inputData.getThreshold();

		return false;
	}

	public boolean checkNumberOfCorrelatedEntitiesAgainstThreshold(DataCatalogTO inputData,
			Map<String, Integer> entityMap) {
		if (entityMap.get(CommonConstants.TOTAL_ENTITY_COUNT) >= inputData.getThreshold()
				&& inputData.getThreshold() != 0) {
			return true;
		} else if (!isEntitiesThresholdsAvailable(inputData)) {
			return false;
		}

		if ((inputData.getTestCaseThreshold() != 0
				&& entityMap.get(CommonConstants.TEST_CASE) >= inputData.getTestCaseThreshold())
				|| (inputData.getDefectThreshold() != 0
						&& entityMap.get(CommonConstants.BUG) >= inputData.getDefectThreshold())
				|| (inputData.getUserStoryThreshold() != 0
						&& entityMap.get(CommonConstants.USER_STORY) >= inputData.getUserStoryThreshold())
				|| (inputData.getTaskThreshold() != 0
						&& entityMap.get(CommonConstants.TASK) >= inputData.getTaskThreshold())
				|| (inputData.getFeatureThreshold() != 0
						&& entityMap.get(CommonConstants.FEATURE) >= inputData.getFeatureThreshold())
				|| (inputData.getEpicThreshold() != 0
						&& entityMap.get(CommonConstants.EPIC) >= inputData.getEpicThreshold())
				|| (inputData.getThemeThreshold() != 0
						&& entityMap.get(CommonConstants.THEME) >= inputData.getThemeThreshold())
				|| (inputData.getFileThreshold() != 0
						&& entityMap.get(CommonConstants.FILE) >= inputData.getFileThreshold())
				|| (inputData.getCommitThreshold() != 0
						&& entityMap.get(CommonConstants.COMMIT) >= inputData.getCommitThreshold())
				|| (inputData.getMethodThreshold() != 0
						&& entityMap.get(CommonConstants.METHOD) >= inputData.getMethodThreshold())
				|| (inputData.getTestPlanThreshold() != 0
						&& entityMap.get(CommonConstants.TEST_PLAN) >= inputData.getTestPlanThreshold())
				|| (inputData.getSubTaskThreshold() != 0
						&& entityMap.get(CommonConstants.SUB_TASK) >= inputData.getSubTaskThreshold())) {
			return true;
		}

		return false;
	}

	/**
	 * method to get the correlations for a list of IDs of a particular entity with
	 * other entity
	 * 
	 * @param inputData
	 * @param accessToken
	 * @return
	 * @throws CustomException
	 */
	@SuppressWarnings({ "unchecked", "rawtypes" })
	public List<String> getListOfEntitiesMappedToEntitiesWithThreshold(DataCatalogTO inputData,
			List<String> entitiesIdList, String accessToken, String baseApiUrl, String collectionName)
			throws CustomException {

		Map<String, Object> result = null;
		HttpEntity<Object> entity = null;

		HttpHeaders header = getHeader(accessToken);
		String url = getUrl(baseApiUrl);

		List<SearchQueryTO> queryList = new ArrayList<>();
		boolean flag = false;
		// check if e.score is present in correlation query :: To filter it based on
		// e.score
		if (inputData.getCorrelationQuery() != null) {
			List<SearchOutputQueryTO> queries = new ArrayList<>();
			List<Integer> count = new ArrayList<>();
			for (int i = 0; i < inputData.getCorrelationQuery().size(); i++) {
				// check if e.score is present
				if (inputData.getCorrelationQuery().get(i).getKey().equals("e.score")) {
					SearchOutputQueryTO originalQuery = new SearchOutputQueryTO();
					originalQuery.setKey(inputData.getCorrelationQuery().get(i).getKey());
					originalQuery.setOp(inputData.getCorrelationQuery().get(i).getOp());
					originalQuery.setValue(inputData.getCorrelationQuery().get(i).getValue());
					queries.add(originalQuery);
					// if flag=true then e.score is present
					flag = true;
					// keep count of e.score indexes
					count.add(i);
				}
			}

			// if e.score is present then create an additional query for organic correlation
			if (flag) {
				SearchOutputQueryTO output = new SearchOutputQueryTO();
				SearchOutputQueryTO additionalQuery = new SearchOutputQueryTO();
				additionalQuery.setOp(CommonConstants.EQUALS);
				additionalQuery.setKey("e.score");
				additionalQuery.setValue("null");
				queries.add(additionalQuery);
				output.setOr(queries);
				queryList.add(output);

				// remove e.score queries from correlation query
				count.sort(Comparator.reverseOrder());
				for (int index : count) {
					if (index >= 0 && index < inputData.getCorrelationQuery().size()) {
						inputData.getCorrelationQuery().remove(index);
					}
				}
			}
		}
		if (inputData.getCorrelationQuery() != null && !inputData.getCorrelationQuery().isEmpty()) {
			inputData.getBaseQuery().addAll(inputData.getCorrelationQuery());
		}

		try {
			Map<String, Object> requestBody = new HashMap<>();
			requestBody.put(CommonConstants.PROJECT_ID, inputData.getProjectId());
			requestBody.put(CommonConstants.PROJECT_CONNECTOR_ID, inputData.getProjectConnectorId());
			requestBody.put(CommonConstants.NODE_ID, entitiesIdList);
			requestBody.put(CommonConstants.COLLECTION_NAME, collectionName);
			requestBody.put(CommonConstants.DEPTH, inputData.getDepth());

			List<SearchQueryTO> query = new ArrayList();
			query.addAll(inputData.getBaseQuery());
			// if e.score query is present, add it along with existing query
			if (flag) {
				query.addAll(queryList);
			}
			requestBody.put(CommonConstants.QUERY, query);
			if (inputData.getGraphOptVertexCollections() != null)
				requestBody.put(CommonConstants.GRAPH_OPT_VERTEX_COLLECTIONS, inputData.getGraphOptVertexCollections());

			requestBody.put(CommonConstants.COUNT_ONLY, true);
			requestBody.put(CommonConstants.LIMIT, inputData.getThreshold() == 0 ? 1 : -1);

			entity = new HttpEntity<>(requestBody, header);
		} catch (Exception e) {
			logger.error(CommonConstants.ERROR_MSG_002, (Object[]) e.getStackTrace());
			throw new CustomException(HttpStatus.BAD_REQUEST, CommonConstants.ERROR_MSG_002);
		}

		Date startTime = new Date();
		result = CommonRestTemplateUtil.executePostMethod(restTemplate, url, entity);
		Date endTime = new Date();
		long timeElapsedToFetchTestCases = endTime.getTime() - startTime.getTime();
		timeTakenByBaseApis += timeElapsedToFetchTestCases;

		List<Map<String, Object>> vertices = new ArrayList<>();
		try {
			Map<String, Object> data = objectMapper
					.readValue(objectMapper.writeValueAsString(result.get(CommonConstants.DATA)), Map.class);

			vertices = objectMapper.readValue(objectMapper.writeValueAsString(data.get(CommonConstants.VERTICES)),
					List.class);
		} catch (JsonProcessingException e) {
			logger.error(CommonConstants.ERROR_MSG_009, (Object[]) e.getStackTrace());
			throw new CustomException(Exceptions.ERROR004);
		}

		Map<String, String> entityCount = new HashMap<>();
		Map<Integer, List<String>> sortEntity = new TreeMap<>(Collections.reverseOrder());
		List<String> filteredIds = new ArrayList<>();
		for (Map<String, Object> temp : vertices) {
			for (Map.Entry<String, Object> entry : temp.entrySet()) {
				String key = entry.getKey();
				int relatedIdsCount = Integer.parseInt(((Map) entry.getValue()).get("total_entity_count").toString());

				if (inputData.getThreshold() == 0) {
					if (relatedIdsCount == 0) {
						filteredIds.add(key);
						if (inputData.getEntityValue() != null) {
							entityCount.put(key, String.valueOf(relatedIdsCount));
						}
					}
				} else {
					if (relatedIdsCount >= inputData.getThreshold()) {
						if (sortEntity.containsKey(relatedIdsCount)) {
							sortEntity.get(relatedIdsCount).add(key);
						} else {
							List<String> entities = new ArrayList<>();
							entities.add(key);
							sortEntity.put(relatedIdsCount, entities);
						}
						if (inputData.getEntityValue() != null) {
							entityCount.put(key, String.valueOf(relatedIdsCount));
						}
					}

				}
			}
		}

		// set entity count for entity value as defect and user story
		if (!entityCount.isEmpty()) {
			if (inputData.getEntityCountMap() != null && !inputData.getEntityCountMap().isEmpty())
				inputData.getEntityCountMap().putAll(entityCount);
			else
				inputData.setEntityCountMap(entityCount);
		}
		// to keep the entity in descending order of their correlated entities
		if (!sortEntity.isEmpty()) {
			for (Map.Entry<Integer, List<String>> entry : sortEntity.entrySet()) {
				for (String entityKey : entry.getValue()) {
					filteredIds.add(entityKey);
				}
			}
		}
		return filteredIds;

	}

	public Set<String> cKUseCaseUserStoryIdsNotMappedToTCAndFiles(List<String> testCases, List<String> files) {

		Set<String> test = new HashSet<>(testCases);
		Set<String> file = new HashSet<>(files);

		Set<String> intersection = new HashSet<>(test);
		intersection.retainAll(file);

		return intersection;
	}

	public String getUrl(String baseApi) {
		return CommonConstants.HTTPS + hostIp + CommonConstants.COLON + hostPort + baseApi;
	}

	public HttpHeaders getHeader(String wso2Token) {
		HttpHeaders header = new HttpHeaders();
		header.add(CommonConstants.ACCESS_TOKEN, wso2Token);
		header.add(CommonConstants.API_KEY, apikey);
		header.setAccept(List.of(MediaType.APPLICATION_JSON));
		return header;
	}

	public <T extends BaseTO> String getEntityCountFromHeader(T input, String url, String accessToken)
			throws CustomException {

		Map<String, Object> reqBody = new HashMap<>();
		reqBody.put(CommonConstants.PROJECT_ID, input.getProjectId());
		reqBody.put(CommonConstants.PROJECT_CONNECTOR_ID, input.getProjectConnectorId());
		reqBody.put(CommonConstants.LIMIT, 1);
		HttpHeaders header = getHeader(accessToken);
		HttpEntity<Object> entity = new HttpEntity<>(reqBody, header);
		String uri = getUrl(url);
		return CommonRestTemplateUtil.executePostMethodToFetchHeader(restTemplate, uri, entity);
	}

	public void validateCorrelationQuery(List<SearchOutputQueryTO> correlationQuery) throws CustomException {

		for (SearchOutputQueryTO query : correlationQuery) {
			if (query.getOp() == null) {
				if (query.getAnd() != null) {
					validateCorrelationQuery(query.getAnd());
				}
				if (query.getOr() != null) {
					validateCorrelationQuery(query.getOr());
				}
			} else {
				if (query.getKey().equals("v.type")) {
					throw new CustomException(HttpStatus.BAD_REQUEST,
							"Correlation query for entity type (v.type) is not allowed as its preconfigured for this API");
				}
				if (query.getAnd() != null) {
					throw new CustomException(HttpStatus.BAD_REQUEST,
							"Invalid query format, either provide $and,$or or the actual query");
				}
				if (query.getOr() != null) {
					throw new CustomException(HttpStatus.BAD_REQUEST,
							"Invalid query format, either provide $and,$or or the actual query");
				}
			}
		}

	}

}// end of class CKUseCaseTestOptimizationServiceImpl
