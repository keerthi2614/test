package com.ltimindtree.knowledge.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.ltimindtree.common.exception.CustomException;
import com.ltimindtree.common.constants.CommonConstants;
import com.ltimindtree.knowledge.service.CKUseCaseCorrelationCorrectionService;
import com.ltimindtree.knowledge.to.CorrelationCorrectionTO;

@RestController
public class CKUseCaseCorrelationCorrectionController {

	private static final Logger logger = LoggerFactory.getLogger(CKUseCaseCorrelationCorrectionController.class);
	
	
	@Autowired
	CKUseCaseCorrelationCorrectionService ckUseCaseCorrelationCorrectionService;

	@PostMapping(value = "/correlation-corrections", produces = MediaType.APPLICATION_JSON_VALUE)
	public @ResponseBody ResponseEntity<Object> makeCorrelationCorrections(
			@RequestHeader(CommonConstants.ACCESS_TOKEN) String accessToken,		
			@RequestBody CorrelationCorrectionTO correctionInputTO) {
		try {
			logger.info("Correlation Correction Started");			

			Object correlationCorrectionResult = ckUseCaseCorrelationCorrectionService.makeCorrelationsCorrections(correctionInputTO, accessToken);
			
			logger.info("Correlation Correction Successful");
			return ResponseEntity.status(HttpStatus.OK).body(correlationCorrectionResult);
		} catch (Exception e) {
			logger.info("Correlation Correction Failed");
			return CustomException.handleException(e);
		}
	}
}
