package com.ltimindtree.knowledge.service;

import java.util.Map;

import com.ltimindtree.common.exception.CustomException;
import com.ltimindtree.knowledge.to.DataCatalogTO;

public interface CKUCEntityCorrelationDefectsService {
	/**
     * Entity-360View-21 - this method returns defects with high correlated entities
     *
     * @param inputData
     * @param accessToken
     * @return
     * @throws CustomException
     */
	public Map<String, Object> getDefectsWithHighestCorrelatedEntities(DataCatalogTO inputData, String accessToken) throws CustomException;
}
