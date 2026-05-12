package com.ltimindtree.knowledge.controller;

import java.util.HashMap;
import java.util.List;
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
import com.ltimindtree.common.utils.CommonRestTemplateUtil;
import com.ltimindtree.common.utils.CustomValidators;
import com.ltimindtree.knowledge.service.CKUCEntityCorrelationMethodsService;
import com.ltimindtree.knowledge.service.impl.CKUCEntityCorrelationServiceImpl;
import com.ltimindtree.knowledge.to.DataCatalogTO;


@RestController
public class CKUCEntityCorrelationMethodsController {

	private static final Logger logger = LoggerFactory.getLogger(CKUCEntityCorrelationMethodsController.class);

	@Autowired
	CKUCEntityCorrelationMethodsService cKUCEntityCorrelationMethodsService;
	
	@Autowired
	CKUCEntityCorrelationServiceImpl cKUCEntityCorrelationService;

	@PostMapping(path = "/method/correlated-with-user-stories", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Object> getMethodsCorrelatedWithUserStories(
			@RequestHeader(CommonConstants.ACCESS_TOKEN) String accessToken,
			@RequestBody DataCatalogTO inputData) {
		logger.info("Controller of Method to user story correlation: {}", inputData);
		Map<String, Object> result = new HashMap<>();
		try {
			// validate body parameters
			CustomValidators.validateNull(inputData, CommonConstants.REQUEST_BODY);
			CustomValidators.validateNull(inputData,
					Map.of(CommonConstants.PROJECT_ID, CommonConstants.PROJECT_ID,
							CommonConstants.THRESHOLD, CommonConstants.THRESHOLD));
			CustomValidators.validateNegative(inputData.getDepth(), CommonConstants.DEPTH);
			CustomValidators.validateNegative(inputData.getBaseLimit(), CommonConstants.BASE_LIMIT);
			if (inputData.getCorrelationQuery() != null && !inputData.getCorrelationQuery().isEmpty()) {
				cKUCEntityCorrelationService.validateCorrelationQuery(inputData.getCorrelationQuery());
			}
			List<Map<String, Object>> resultObj = cKUCEntityCorrelationMethodsService
					.getMethodsCorrelatedWithUserStories(inputData, accessToken);
			
			HttpHeaders responseHeader = new HttpHeaders();
			String count = CommonRestTemplateUtil.countOfTotalEntities;
			responseHeader.set(CommonConstants.COUNT, count);
			if (resultObj != null) {
				result.put(CommonConstants.STATUS, CommonConstants.SUCCESS);
				result.put(CommonConstants.DATA, resultObj);
			} else {
				result.put(CommonConstants.STATUS, CommonConstants.NO_DATA_FOUND);
			}
			return ResponseEntity.status(HttpStatus.OK).headers(responseHeader).body(result);
		} catch (Exception e) {
			return CustomException.handleException(e);
		}

	}

	@PostMapping(path = "/method/correlated-with-defects", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Object> getMethodsCorrelatedWithDefects(
			@RequestHeader(CommonConstants.ACCESS_TOKEN) String accessToken,
			@RequestBody DataCatalogTO inputData) {
		logger.info("Controller of Method to defect correlation: {}", inputData);
		Map<String, Object> result = new HashMap<>();
		try {
			// validate body parameters
			CustomValidators.validateNull(inputData, CommonConstants.REQUEST_BODY);
			CustomValidators.validateNull(inputData,
					Map.of(CommonConstants.PROJECT_ID, CommonConstants.PROJECT_ID,
							CommonConstants.THRESHOLD, CommonConstants.THRESHOLD));
			CustomValidators.validateNegative(inputData.getDepth(), CommonConstants.DEPTH);
			CustomValidators.validateNegative(inputData.getBaseLimit(), CommonConstants.BASE_LIMIT);
			if (inputData.getCorrelationQuery() != null && !inputData.getCorrelationQuery().isEmpty()) {
				cKUCEntityCorrelationService.validateCorrelationQuery(inputData.getCorrelationQuery());
			}
			List<Map<String, Object>> resultObj = cKUCEntityCorrelationMethodsService
					.getMethodsCorrelatedWithDefects(inputData, accessToken);
			
			HttpHeaders responseHeader = new HttpHeaders();
			String count = CommonRestTemplateUtil.countOfTotalEntities;
			responseHeader.set(CommonConstants.COUNT, count);
			if (resultObj != null) {
				result.put(CommonConstants.STATUS, CommonConstants.SUCCESS);
				result.put(CommonConstants.DATA, resultObj);
			} else {
				result.put(CommonConstants.STATUS, CommonConstants.NO_DATA_FOUND);
			}
			return ResponseEntity.status(HttpStatus.OK).headers(responseHeader).body(result);
		} catch (Exception e) {
			return CustomException.handleException(e);
		}

	}

}
