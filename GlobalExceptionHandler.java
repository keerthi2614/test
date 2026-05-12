package com.ltimindtree.knowledge.service;

import com.ltimindtree.common.exception.CustomException;
import com.ltimindtree.knowledge.to.CorrelationCorrectionTO;

public interface CKUseCaseCorrelationCorrectionService {

	Object makeCorrelationsCorrections(CorrelationCorrectionTO correctionInputTO, String accessToken) throws CustomException;
	
}
