package com.ltimindtree.knowledge.service;

import com.ltimindtree.common.exception.CustomException;
import com.ltimindtree.knowledge.to.ClusterCorrelationTO;

public interface CKUCEntityCorrelationClusterStrengthService {

	String getCorrelationStrengthTestCaseClusterDefectHotspot(ClusterCorrelationTO inputData, String accessToken)
			throws CustomException;

}
