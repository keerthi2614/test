package com.ltimindtree.knowledge.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ltimindtree.common.constants.CommonConstants;
import com.ltimindtree.common.exception.CustomException;
import com.ltimindtree.common.utils.CommonUtil;
import com.ltimindtree.knowledge.service.CKUCEntityCorrelationDefectsService;
import com.ltimindtree.knowledge.to.DataCatalogTO;

@Service
public class CKUCEntityCorrelationDefectsServiceImpl implements CKUCEntityCorrelationDefectsService {

	private static final Logger logger = LoggerFactory.getLogger(CKUCEntityCorrelationDefectsServiceImpl.class);

	@Autowired
	CKUCEntityCorrelationServiceImpl cKUCEntityCorrelationService;

	@Override
	public Map<String, Object> getDefectsWithHighestCorrelatedEntities(DataCatalogTO inputData, String accessToken)
			throws CustomException {
		String collectionName = CommonConstants.DEFECTS;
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

		int threshold = 0;
		if (inputData.getThreshold() != 0)
			threshold = inputData.getThreshold();
		else if (inputData.getTestCaseThreshold() != 0)
			threshold = inputData.getTestCaseThreshold();
		else if (inputData.getDefectThreshold() != 0)
			threshold = inputData.getDefectThreshold();
		else if (inputData.getUserStoryThreshold() != 0)
			threshold = inputData.getUserStoryThreshold();
		else if (inputData.getTaskThreshold() != 0)
			threshold = inputData.getTaskThreshold();
		else if (inputData.getFeatureThreshold() != 0)
			threshold = inputData.getFeatureThreshold();
		else if (inputData.getEpicThreshold() != 0)
			threshold = inputData.getEpicThreshold();
		else if (inputData.getThemeThreshold() != 0)
			threshold = inputData.getThemeThreshold();
		else if (inputData.getFileThreshold() != 0)
			threshold = inputData.getFileThreshold();
		else if (inputData.getCommitThreshold() != 0)
			threshold = inputData.getCommitThreshold();
		else if (inputData.getMethodThreshold() != 0)
			threshold = inputData.getMethodThreshold();

		return CommonUtil.createFinalResultWithMetadata(entitiesWithHighCorrelatedEntities,
				Map.of(CommonConstants.TOTAL_RECORD_COUNT, Integer.valueOf(totalRecordCount),
						CommonConstants.RECORD_COUNT, entitiesWithHighCorrelatedEntities.size(),
						CommonConstants.THRESHOLD, threshold));
	}

}
