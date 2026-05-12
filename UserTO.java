package com.ltimindtree.knowledge.controller;

import java.util.Map;

import com.ltimindtree.common.to.ResponseTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import com.ltimindtree.common.exception.CustomException;
import com.ltimindtree.common.utils.CustomValidators;
import com.ltimindtree.common.constants.CommonConstants;
import com.ltimindtree.knowledge.service.CKUseCaseCorrelationFilterPrimaryService;
import com.ltimindtree.knowledge.to.CorrelationFilterTO;

@RestController
public class CKUseCaseCorrelationFilterPrimaryController {

	private static final Logger logger = LoggerFactory.getLogger(CKUseCaseCorrelationFilterPrimaryController.class);

	@Autowired
	CKUseCaseCorrelationFilterPrimaryService cKUseCaseCorrelationFilterPrimaryService;

	@SuppressWarnings({ "rawtypes" })
	@PostMapping(path = "/correlation-filter-primary", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity getCorrelationsFilteringPrimary(@RequestBody CorrelationFilterTO payLoadUI,
			@RequestHeader(CommonConstants.ACCESS_TOKEN) String authToken) {
		logger.info(
				"------------------------------------- Started correlation-filter API-----------------------------------------");

		try {
			CustomValidators.validateNull(payLoadUI, CommonConstants.REQUEST_BODY);
			CustomValidators.validateNull(payLoadUI,
					Map.of(CommonConstants.PROJECT_ID, CommonConstants.PROJECT_ID2,
							CommonConstants.INPUT_ENTITY, "InputEntity"));
			CustomValidators.validateOrBetweenTwoProperties(payLoadUI.getInputQuery(), payLoadUI.getIds(), "inputQuery", "ids");

			Map<String, Object> resultObjWithMetaData = cKUseCaseCorrelationFilterPrimaryService
					.getCorrelationsFilteringPrimary(authToken, payLoadUI);

			ResponseTO result = new ResponseTO();

			if (resultObjWithMetaData != null) {
				result.setStatus(CommonConstants.SUCCESS);
				result.setData(resultObjWithMetaData.get(CommonConstants.DATA));
				result.setMetadata(resultObjWithMetaData.get(CommonConstants.METADATA));
			} else {
				result.setStatus(CommonConstants.NO_DATA_FOUND);
			}
			logger.info(
					"-------------------------------------End of correlation-filter Api-----------------------------------------");

			return ResponseEntity.status(HttpStatus.OK).body(result);
		} catch (Exception e) {
			return CustomException.handleException(e);
		}
	}

}
