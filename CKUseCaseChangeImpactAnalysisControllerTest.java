package com.ltimindtree.knowledge.service;

import com.ltimindtree.common.exception.CustomException;
import com.ltimindtree.knowledge.to.DefectClusterTO;
import com.ltimindtree.knowledge.to.MLContextualSearchTO;
import com.ltimindtree.knowledge.to.XhotspotTO;

import java.text.ParseException;
import java.util.List;
import java.util.Map;

public interface CKUseCaseChangeImpactAnalysisService {

	/**
	 * UC1.2L1 - All Cluster names and respective Weightage for each cluster
	 * @param xHotSpotTO
	 * @param authToken
	 * @return
	 * @throws CustomException
	 */
	public Map<Integer, Object> getHotspotClusters(String authToken, XhotspotTO xHotSpotTO) throws CustomException;

	/**
	 * UC1.2L2 - Entity ID associated with each of the cluster names
	 * @param xHotSpotTO
	 * @param authToken
	 * @return
	 * @throws CustomException
	 */
	public Object getHotspotClustersEntities(String authToken, XhotspotTO xHotSpotTO) throws CustomException;

	/**
	 * UC1.2L3 - Attributes of Entity IDs associated with each of the cluster names
	 * @param xHotSpotTO
	 * @param authToken
	 * @return
	 * @throws CustomException
	 */
	public Object getHotspotClustersEntitiesAttributes(String authToken, XhotspotTO xHotSpotTO) throws CustomException;

	/**
	 * UC1.1.1L1 - list of SDLC Entity ID correlated with the given search criteria
	 * @param mlContextualSearchTO
	 * @param authToken
	 * @return
	 */
	public Map<String, Object>getCorrelatedEntitiesForSearchCriteria(String authToken, MLContextualSearchTO mlContextualSearchTO) throws CustomException;

	/**
	 * UC1.1.1L2 - attributes of SDLC Entity ID correlated with the given search criteria
	 * @param mlContextualSearchTO
	 * @param authToken
	 * @return
	 */
	public Map<String, Object>getCorrelatedEntitiesForSearchCriteriaAttributes(String authToken, MLContextualSearchTO mlContextualSearchTO) throws CustomException;

	/**
	 * This method returns the list of clusters in all the period interval between start and end time
	 * @param accessToken
	 * @param inputData
	 * @return
	 * @throws CustomException
	 * @throws ParseException
	 */
	List<Map<String, Object>> getDefectClusterTimeLapse(String accessToken, DefectClusterTO inputData) throws CustomException, ParseException;

}
