package com.ltimindtree.knowledge.service;

import java.util.List;
import java.util.Map;

import com.ltimindtree.common.exception.CustomException;
import com.ltimindtree.knowledge.to.DataCatalogTO;

public interface CKUCEntityCorrelationService {

	public List<Map<String, Object>> getEntitiesWithHighCorrelatedEntities(DataCatalogTO inputData, String accessToken,
			String collectionName) throws CustomException;
}
