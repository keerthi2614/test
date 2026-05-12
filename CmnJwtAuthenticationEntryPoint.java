package com.ltimindtree.knowledge.controller;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import com.ltimindtree.common.constants.CommonConstants;
import com.ltimindtree.common.exception.CustomException;
import com.ltimindtree.common.to.ResponseTO;
import com.ltimindtree.common.utils.CommonRestTemplateUtil;
import com.ltimindtree.common.utils.CustomValidators;
import com.ltimindtree.knowledge.service.CKUCEntityCorrelationTestCasesService;
import com.ltimindtree.knowledge.service.impl.CKUCEntityCorrelationServiceImpl;
import com.ltimindtree.knowledge.to.DataCatalogTO;

@RestController
public class CKUCEntityCorrelationTestcasesController {

	private static final Logger logger = LoggerFactory.getLogger(CKUCEntityCorrelationTestcasesController.class);

	@Autowired
	CKUCEntityCorrelationTestCasesService cKUCEntityCorrelationTestCasesService;

	@Autowired
	CKUCEntityCorrelationServiceImpl cKUCEntityCorrelationService;

	/**
	 * Entity-360View-35 - this end point returns test cases with high correlated
	 * entities
	 * 
	 * @param inputData
	 * @param accessToken
	 * @return
	 */
	@SuppressWarnings("rawtypes")
	@PostMapping(path = "/test-cases/with-highest-correlated-entities", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity getTestCasesWithHighestCorrelatedEntities(
			@RequestHeader(CommonConstants.ACCESS_TOKEN) String accessToken,
			@RequestBody DataCatalogTO inputData) {
		logger.info("----------------------------------UC-Entity-360View-35--------------------------------------");

		try {
			CustomValidators.validateNull(inputData, CommonConstants.REQUEST_BODY);
			CustomValidators.validateNull(inputData,
					Map.of(CommonConstants.PROJECT_ID, CommonConstants.PROJECT_ID));
			CustomValidators.validateNegative(inputData.getDepth(), CommonConstants.DEPTH);
			CustomValidators.validateNegative(inputData.getBaseLimit(), CommonConstants.BASE_LIMIT);
			validateThresholds(inputData);
			if (inputData.getCorrelationQuery() != null && !inputData.getCorrelationQuery().isEmpty()) {
				cKUCEntityCorrelationService.validateCorrelationQuery(inputData.getCorrelationQuery());
			}
			Map<String, Object> resultObjWithMetaData = cKUCEntityCorrelationTestCasesService
					.getTestCasesWithHighestCorrelatedEntities(inputData, accessToken);

			HttpHeaders responseHeader = new HttpHeaders();
			String count = CommonRestTemplateUtil.countOfTotalEntities;
			responseHeader.set("count", count);
			ResponseTO result = new ResponseTO();

			if (resultObjWithMetaData != null) {
				result.setStatus(CommonConstants.SUCCESS);
				result.setData(resultObjWithMetaData.get(CommonConstants.DATA));
				result.setMetadata(resultObjWithMetaData.get(CommonConstants.METADATA));
			} else {
				result.setStatus(CommonConstants.NO_DATA_FOUND);
			}
			return ResponseEntity.status(HttpStatus.OK).headers(responseHeader).body(result);
		} catch (Exception e) {
			return CustomException.handleException(e);
		}
	}

	@SuppressWarnings("rawtypes")
	@PostMapping(path = "/test-cases/correlated-with-most-user-stories", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity getTestCasesCorrelatedWithMostUserStories(
			@RequestHeader(CommonConstants.ACCESS_TOKEN) String accessToken,
			@RequestBody DataCatalogTO inputData) {
		logger.info("----------------------------------UC-Insight-Entity-20--------------------------------------");

		try {
			CustomValidators.validateNull(inputData, CommonConstants.REQUEST_BODY);
			CustomValidators.validateNull(inputData,
					Map.of(CommonConstants.PROJECT_ID, CommonConstants.PROJECT_ID));
			CustomValidators.validateNegative(inputData.getDepth(), CommonConstants.DEPTH);
			CustomValidators.validateNegative(inputData.getBaseLimit(), CommonConstants.BASE_LIMIT);
			if (inputData.getCorrelationQuery() != null && !inputData.getCorrelationQuery().isEmpty()) {
				cKUCEntityCorrelationService.validateCorrelationQuery(inputData.getCorrelationQuery());
			}
			Map<String, Object> resultObjWithMetaData = cKUCEntityCorrelationTestCasesService
					.getTestCasesCorrelatedWithMostUserStories(inputData, accessToken);

			HttpHeaders responseHeader = new HttpHeaders();
			String count = CommonRestTemplateUtil.countOfTotalEntities;
			responseHeader.set("count", count);
			ResponseTO result = new ResponseTO();

			if (resultObjWithMetaData != null) {
				result.setStatus(CommonConstants.SUCCESS);
				result.setData(resultObjWithMetaData.get(CommonConstants.DATA));
				result.setMetadata(resultObjWithMetaData.get(CommonConstants.METADATA));
			} else {
				result.setStatus(CommonConstants.NO_DATA_FOUND);
			}
			return ResponseEntity.status(HttpStatus.OK).headers(responseHeader).body(result);
		} catch (Exception e) {
			return CustomException.handleException(e);
		}
	}

	public void validateThresholds(DataCatalogTO inputData) throws CustomException {
		CustomValidators.validateNegative(inputData.getThreshold(), CommonConstants.THRESHOLD);
		CustomValidators.validateNegative(inputData.getDefectThreshold(),
				CommonConstants.DEFECT_THRESHOLD);
		CustomValidators.validateNegative(inputData.getEpicThreshold(), CommonConstants.EPIC_THRESHOLD);
		CustomValidators.validateNegative(inputData.getTestCaseThreshold(),
				CommonConstants.TEST_CASE_THRESHOLD);
		CustomValidators.validateNegative(inputData.getUserStoryThreshold(),
				CommonConstants.USER_STORY_THRESHOLD);
		CustomValidators.validateNegative(inputData.getFeatureThreshold(),
				CommonConstants.FEATURE_THRESHOLD);
		CustomValidators.validateNegative(inputData.getTaskThreshold(), CommonConstants.TASK_THRESHOLD);
		CustomValidators.validateNegative(inputData.getThemeThreshold(),
				CommonConstants.THEME_THRESHOLD);
		CustomValidators.validateNegative(inputData.getFileThreshold(), CommonConstants.FILE_THRESHOLD);
		CustomValidators.validateNegative(inputData.getCommitThreshold(),
				CommonConstants.COMMIT_THRESHOLD);
		CustomValidators.validateNegative(inputData.getMethodThreshold(),
				CommonConstants.METHOD_THRESHOLD);

		if (inputData.getThreshold() <= 0 && !cKUCEntityCorrelationService.isEntitiesThresholdsAvailable(inputData)) {
			throw new CustomException(HttpStatus.BAD_REQUEST, "At least one threshold value should be available.");
		}
		if (cKUCEntityCorrelationService.checkEntitiesThresholds(inputData)) {
			throw new CustomException(HttpStatus.BAD_REQUEST,
					"entities threshold values should not be greater than threshold");
		}
	}

}
