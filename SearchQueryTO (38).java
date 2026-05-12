package com.ltimindtree.knowledge.service.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ltimindtree.common.constants.CommonConstants;
import com.ltimindtree.common.exception.CustomException;
import com.ltimindtree.common.exception.Exceptions;
import com.ltimindtree.common.utils.CommonRestTemplateUtil;
import com.ltimindtree.common.utils.CustomValidators;
import com.ltimindtree.knowledge.service.CKUseCaseCorrelationCorrectionService;
import com.ltimindtree.knowledge.to.AddCorrelationTO;
import com.ltimindtree.knowledge.to.CorrelationCorrectionTO;
import com.ltimindtree.knowledge.to.DeleteRestoreCorrelationListTO;
import com.ltimindtree.knowledge.to.DeleteRestoreCorrelationTO;

@Service
public class CKUseCaseCorrelationCorrectionServiceImpl implements CKUseCaseCorrelationCorrectionService {

	private static final Logger logger = LoggerFactory.getLogger(CKUseCaseCorrelationCorrectionServiceImpl.class);

	private static final ObjectMapper objectMapper = new ObjectMapper();

	@Autowired
	private RestTemplate restTemplate;

	@Value("${host.ip}")
	private String hostIp;

	@Value("${host.port}")
	private String hostPort;

	@Value("${apikey}")
	private String apikey;

	@Override
	public Object makeCorrelationsCorrections(CorrelationCorrectionTO correctionInputTO, String accessToken)
			throws CustomException {

		// Validate the input TO
		CustomValidators.validateNull(correctionInputTO,
				Map.of("action", "Action to be performed ", "oldFrom", "Old value of the _from node", "projectId",
						"Project ID", "actionBy", "Name of the user editing the correlation", "comment", "Comment"));

		// A
		boolean isOldToNull = correctionInputTO.getOldTo() == null || correctionInputTO.getOldTo().isBlank();

		// B
		boolean isNewFromNull = correctionInputTO.getNewFrom() == null || correctionInputTO.getNewFrom().isBlank();

		// C
		boolean isNewToNull = correctionInputTO.getNewTo() == null || correctionInputTO.getNewTo().isBlank();

		// AC + BC'
		boolean incorrectInput = (isOldToNull && isNewToNull) || (isNewFromNull && !isNewToNull);
		if (incorrectInput) {
			logger.error(CommonConstants.ERROR_MSG_024);
			throw new CustomException(HttpStatus.BAD_REQUEST, CommonConstants.ERROR_MSG_024);
		}

		Object correctionResult = null;
		if (isOldToNull && !isNewFromNull && !isNewToNull) { // AB'C'
			correctionResult = addCorrelation(correctionInputTO, accessToken, false);
		} else if (!isOldToNull && !isNewFromNull && !isNewToNull) { // A'B'C'
			correctionResult = editCorrelation(correctionInputTO, accessToken);
		} else if (!isOldToNull && !isNewFromNull && isNewToNull) { // A'B'C
			correctionResult = deleteCorrelation(correctionInputTO, accessToken, false);
		} else if (!isOldToNull && isNewFromNull && isNewToNull) { // A'BC
			correctionResult = restoreCorrelation(correctionInputTO, accessToken);
		}

		return correctionResult;
	}

	public Map<String, Object> addCorrelation(CorrelationCorrectionTO correctionInputTO, String accessToken,
			boolean addForEdit) throws CustomException {

		if (addForEdit)
			correctionInputTO.setAction(CommonConstants.ADD);
		if (!correctionInputTO.getAction().equalsIgnoreCase(CommonConstants.ADD)) {
			logger.error(CommonConstants.ERROR_MSG_024);
			throw new CustomException(HttpStatus.BAD_REQUEST, CommonConstants.ERROR_MSG_024);
		}
		if (!correctionInputTO.getOldFrom().equals(correctionInputTO.getNewFrom())) {
			logger.error(CommonConstants.ERROR_MSG_025);
			throw new CustomException(HttpStatus.BAD_REQUEST, CommonConstants.ERROR_MSG_025);
		}

		AddCorrelationTO addCorrelationInputTo = new AddCorrelationTO();
		addCorrelationInputTo.setFrom(correctionInputTO.getNewFrom());
		addCorrelationInputTo.setTo(correctionInputTO.getNewTo());
		addCorrelationInputTo.setProjectId(correctionInputTO.getProjectId());
		addCorrelationInputTo.setActionBy(correctionInputTO.getActionBy());
		addCorrelationInputTo.setComment(correctionInputTO.getComment());

		HttpHeaders header = getHeader(accessToken);
		HttpEntity<Object> entity = new HttpEntity<>(addCorrelationInputTo, header);

		String url = getUrl(CommonConstants.USER_CREATED_CORRELATION_API, CommonConstants.ADD_USER_CREATED_CORRELATION);

		String correlationId = correctionInputTO.getCorrelationId();
		if (addForEdit) {
			CustomValidators.validateNull(correlationId, "Id of the correlation being edited");
			url += getRequestParam(null, correctionInputTO.getCorrelationId());
		} else if (correlationId != null && !correlationId.isBlank()) {
			logger.error(CommonConstants.ERROR_MSG_024);
			throw new CustomException(HttpStatus.BAD_REQUEST, CommonConstants.ERROR_MSG_024);
		}

		return CommonRestTemplateUtil.executePostMethod(restTemplate, url, entity);
	}

	public Map<String, Object> editCorrelation(CorrelationCorrectionTO correctionInputTO, String accessToken)
			throws CustomException {

		if (!correctionInputTO.getAction().equalsIgnoreCase(CommonConstants.EDIT)) {
			logger.error(CommonConstants.ERROR_MSG_024);
			throw new CustomException(HttpStatus.BAD_REQUEST, CommonConstants.ERROR_MSG_024);
		}
		if (!correctionInputTO.getOldFrom().equals(correctionInputTO.getNewFrom())) {
			logger.error(CommonConstants.ERROR_MSG_025);
			throw new CustomException(HttpStatus.BAD_REQUEST, CommonConstants.ERROR_MSG_025);
		}
		if (correctionInputTO.getOldTo().equals(correctionInputTO.getNewTo())) {
			logger.error(CommonConstants.ERROR_MSG_014);
			throw new CustomException(HttpStatus.BAD_REQUEST, CommonConstants.ERROR_MSG_014);
		}

		CustomValidators.validateNull(correctionInputTO, Map.of("correlationId", "Id of the correlation being edited"));

		checkProjectIdOldFromAndOldTo(correctionInputTO, accessToken, false);

		Map<String, Object> editResultData = new HashMap<String, Object>();

		Map<String, Object> addForEditResult = addCorrelation(correctionInputTO, accessToken, true);
		String addStatus = (String) addForEditResult.get(CommonConstants.STATUS);
		if (addStatus.equalsIgnoreCase(CommonConstants.SUCCESS)) {
			Object addedCorrelation = addForEditResult.get(CommonConstants.DATA);
			editResultData.put("added_correlation", addedCorrelation);
		} else {
			throw new CustomException(HttpStatus.BAD_REQUEST, CommonConstants.ERROR_MSG_015);
		}

		Map<String, Object> deleteForEditResult = deleteCorrelation(correctionInputTO, accessToken, true);
		String deleteStatus = (String) deleteForEditResult.get(CommonConstants.STATUS);
		if (deleteStatus.equals(CommonConstants.SUCCESS)) {
			Object deletedCorrelation = deleteForEditResult.get(CommonConstants.DATA);
			editResultData.put("deleted_correlation", deletedCorrelation);
		} else {
			throw new CustomException(HttpStatus.BAD_REQUEST, CommonConstants.ERROR_MSG_016);
		}

		Map<String, Object> editResult = new HashMap<String, Object>();
		editResult.put(CommonConstants.STATUS, CommonConstants.SUCCESS);
		editResult.put(CommonConstants.DATA, editResultData);

		return editResult;
	}

	@SuppressWarnings("unchecked")
	public Map<String, Object> deleteCorrelation(CorrelationCorrectionTO correctionInputTO, String accessToken,
			boolean deleteForEdit) throws CustomException {

		if (deleteForEdit)
			correctionInputTO.setAction(CommonConstants.DELETE);
		if (!correctionInputTO.getAction().equalsIgnoreCase(CommonConstants.DELETE)) {
			logger.error(CommonConstants.ERROR_MSG_024);
			throw new CustomException(HttpStatus.BAD_REQUEST, CommonConstants.ERROR_MSG_024);
		}
		if (!correctionInputTO.getOldFrom().equals(correctionInputTO.getNewFrom())) {
			logger.error(CommonConstants.ERROR_MSG_025);
			throw new CustomException(HttpStatus.BAD_REQUEST, CommonConstants.ERROR_MSG_025);
		}

		CustomValidators.validateNull(correctionInputTO,
				Map.of("correlationId", "Id of the correlation being deleted"));

		checkProjectIdOldFromAndOldTo(correctionInputTO, accessToken, false);

		String comment = (deleteForEdit ? "Deleted For : " : "") + correctionInputTO.getComment();
		DeleteRestoreCorrelationTO deleteCorrelationObject = new DeleteRestoreCorrelationTO();
		deleteCorrelationObject.setId(correctionInputTO.getCorrelationId());
		deleteCorrelationObject.setComment(comment);

		String actionBy = deleteForEdit ? "System" : correctionInputTO.getActionBy();
		DeleteRestoreCorrelationListTO deleteCorrelationPayload = new DeleteRestoreCorrelationListTO();
		deleteCorrelationPayload.setCorrelations(List.of(deleteCorrelationObject));
		deleteCorrelationPayload.setActionBy(actionBy);

		HttpHeaders headers = getHeader(accessToken);
		HttpEntity<Object> entity = new HttpEntity<>(deleteCorrelationPayload, headers);

		String url = getDeleteRestoreUrl(correctionInputTO.getCorrelationId(), true);
		Map<String, Object> deleteResult = CommonRestTemplateUtil.executePutMethod(restTemplate, url, entity);

		String deleteStatus = (String) deleteResult.get(CommonConstants.STATUS);
		if (deleteStatus.equalsIgnoreCase(CommonConstants.SUCCESS)) {
			Object data = deleteResult.get(CommonConstants.DATA);
			try {
				List<Map<String, Object>> deletedList = objectMapper.readValue(objectMapper.writeValueAsString(data),
						List.class);
				if (deletedList == null || deletedList.isEmpty()) {
					throw new CustomException(HttpStatus.BAD_REQUEST, CommonConstants.ERROR_MSG_016);
				}
				Map<String, Object> deletedObject = deletedList.get(0);
				deleteResult.put(CommonConstants.DATA, deletedObject);
			} catch (JsonProcessingException e) {
				logger.error(CommonConstants.ERROR_MSG_009, (Object[]) e.getStackTrace());
				throw new CustomException(Exceptions.ERROR004);
			}

		} else {
			throw new CustomException(HttpStatus.BAD_REQUEST, CommonConstants.ERROR_MSG_016);
		}

		return deleteResult;
	}

	@SuppressWarnings("unchecked")
	public Map<String, Object> restoreCorrelation(CorrelationCorrectionTO correctionInputTO, String accessToken)
			throws CustomException {

		if (!correctionInputTO.getAction().equalsIgnoreCase(CommonConstants.RESTORE)) {
			logger.error(CommonConstants.ERROR_MSG_024);
			throw new CustomException(HttpStatus.BAD_REQUEST, CommonConstants.ERROR_MSG_024);
		}

		CustomValidators.validateNull(correctionInputTO,
				Map.of("correlationId", "Id of the correlation being restored"));

		checkProjectIdOldFromAndOldTo(correctionInputTO, accessToken, true);

		DeleteRestoreCorrelationTO restoreCorrelationObject = new DeleteRestoreCorrelationTO();
		restoreCorrelationObject.setId(correctionInputTO.getCorrelationId());
		restoreCorrelationObject.setComment(correctionInputTO.getComment());

		DeleteRestoreCorrelationListTO restoreCorrelationPayload = new DeleteRestoreCorrelationListTO();
		restoreCorrelationPayload.setCorrelations(List.of(restoreCorrelationObject));
		restoreCorrelationPayload.setActionBy(correctionInputTO.getActionBy());

		HttpHeaders headers = getHeader(accessToken);
		HttpEntity<Object> entity = new HttpEntity<>(restoreCorrelationPayload, headers);

		String url = getDeleteRestoreUrl(correctionInputTO.getCorrelationId(), false);
		Map<String, Object> restoreResult = CommonRestTemplateUtil.executePutMethod(restTemplate, url, entity);

		String restoreStatus = (String) restoreResult.get(CommonConstants.STATUS);
		if (restoreStatus.equalsIgnoreCase(CommonConstants.SUCCESS)) {
			Object data = restoreResult.get(CommonConstants.DATA);
			try {
				List<Map<String, Object>> restoredList = objectMapper.readValue(objectMapper.writeValueAsString(data),
						List.class);
				if (restoredList == null || restoredList.isEmpty()) {
					throw new CustomException(HttpStatus.BAD_REQUEST, CommonConstants.ERROR_MSG_017);
				}
				Map<String, Object> restoredObject = restoredList.get(0);
				restoreResult.put(CommonConstants.DATA, restoredObject);
			} catch (JsonProcessingException e) {
				logger.error(CommonConstants.ERROR_MSG_009, (Object[]) e.getStackTrace());
				throw new CustomException(Exceptions.ERROR004);
			}

		} else {
			throw new CustomException(HttpStatus.BAD_REQUEST, CommonConstants.ERROR_MSG_017);
		}

		return restoreResult;
	}

	@SuppressWarnings("unchecked")
	public void checkProjectIdOldFromAndOldTo(CorrelationCorrectionTO correctionInputTO, String accessToken,
			boolean fetchDeleted) throws CustomException {
		HttpEntity<Object> entityForFetch = new HttpEntity<>(null, getHeader(accessToken));

		String collectionName = correctionInputTO.getCorrelationId().split("/", 2)[0];
		String urlForFetch = switch (collectionName) {
		case CommonConstants.ML_COLLECTION -> getUrl(CommonConstants.ML_CORRELATION_API,
				fetchDeleted ? CommonConstants.FETCH_DELETED_ML_CORRELATION : CommonConstants.FETCH_ML_CORRELATION);
		case CommonConstants.ORGANIC_COLLECTION -> getUrl(CommonConstants.ORGANIC_CORRELATION_API,
				fetchDeleted ? CommonConstants.FETCH_DELETED_ORGANIC_CORRELATION
						: CommonConstants.FETCH_ORGANIC_CORRELATION);
		case CommonConstants.SESSION_COLLECTION -> getUrl(CommonConstants.SESSION_CORRELATION_API,
				fetchDeleted ? CommonConstants.FETCH_DELETED_SESSION_CORRELATION
						: CommonConstants.FETCH_SESSION_CORRELATION);
		case CommonConstants.USER_CREATED_COLLECTION -> getUrl(CommonConstants.USER_CREATED_CORRELATION_API,
				fetchDeleted ? CommonConstants.FETCH_DELETED_USER_CREATED_CORRELATION
						: CommonConstants.FETCH_USER_CREATED_CORRELATION);
		default -> throw new CustomException(HttpStatus.BAD_REQUEST, CommonConstants.ERROR_MSG_013);
		};

		urlForFetch += getRequestParam(correctionInputTO.getProjectId(), correctionInputTO.getCorrelationId());
		Map<String, Object> fetchByIdResult = CommonRestTemplateUtil.executeGetMethod(restTemplate, urlForFetch,
				entityForFetch);

		List<Map<String, Object>> correlationList = null;
		String fetchStatus = (String) fetchByIdResult.get(CommonConstants.STATUS);
		if (fetchStatus.equalsIgnoreCase(CommonConstants.SUCCESS)) {
			Object data = fetchByIdResult.get(CommonConstants.DATA);
			try {
				correlationList = objectMapper.readValue(objectMapper.writeValueAsString(data), List.class);
			} catch (JsonProcessingException e) {
				logger.error(CommonConstants.ERROR_MSG_009, (Object[]) e.getStackTrace());
				throw new CustomException(Exceptions.ERROR004);
			}
		} else {
			throw new CustomException(HttpStatus.BAD_REQUEST, CommonConstants.ERROR_MSG_018);
		}

		if (correlationList == null || correlationList.isEmpty()) {
			String errorMessage = fetchDeleted ? CommonConstants.ERROR_MSG_019 : CommonConstants.ERROR_MSG_020;
			throw new CustomException(HttpStatus.BAD_REQUEST, errorMessage);
		}

		// We will get only one correlation in the list
		Map<String, Object> oldCorrelation = correlationList.get(0);

		String projectId = (String) oldCorrelation.get("project_id");
		if (!projectId.equals(correctionInputTO.getProjectId())) {
			throw new CustomException(HttpStatus.BAD_REQUEST, CommonConstants.ERROR_MSG_021);
		}

		String fromNode = (String) oldCorrelation.get("_from");
		if (!fromNode.equals(correctionInputTO.getOldFrom())) {
			throw new CustomException(HttpStatus.BAD_REQUEST, CommonConstants.ERROR_MSG_022);
		}

		String toNode = (String) oldCorrelation.get("_to");
		if (!toNode.equals(correctionInputTO.getOldTo())) {
			throw new CustomException(HttpStatus.BAD_REQUEST, CommonConstants.ERROR_MSG_023);
		}
	}

	public String getDeleteRestoreUrl(String correlationId, boolean performDelete) throws CustomException {
		String collectionName = correlationId.split("/", 2)[0];
		return switch (collectionName) {
		case CommonConstants.ML_COLLECTION -> getUrl(CommonConstants.ML_CORRELATION_API,
				performDelete ? CommonConstants.DELETE_ML_CORRELATION : CommonConstants.RESTORE_ML_CORRELATION);
		case CommonConstants.ORGANIC_COLLECTION ->
			getUrl(CommonConstants.ORGANIC_CORRELATION_API, performDelete ? CommonConstants.DELETE_ORGANIC_CORRELATION
					: CommonConstants.RESTORE_ORGANIC_CORRELATION);
		case CommonConstants.SESSION_COLLECTION ->
			getUrl(CommonConstants.SESSION_CORRELATION_API, performDelete ? CommonConstants.DELETE_SESSION_CORRELATION
					: CommonConstants.RESTORE_SESSION_CORRELATION);
		case CommonConstants.USER_CREATED_COLLECTION -> getUrl(CommonConstants.USER_CREATED_CORRELATION_API,
				performDelete ? CommonConstants.DELETE_USER_CREATED_CORRELATION
						: CommonConstants.RESTORE_USER_CREATED_CORRELATION);
		default -> throw new CustomException(HttpStatus.BAD_REQUEST, CommonConstants.ERROR_MSG_013);
		};
	}

	public String getUrl(String baseApi, String endpoint) {
		return CommonConstants.HTTPS + hostIp + CommonConstants.COLON + hostPort + baseApi + endpoint;
	}

	public String getRequestParam(String projectId, String correlationId) {
		boolean projectIdNotNull = projectId != null && !projectId.isBlank();
		boolean correlationIdNotNull = correlationId != null && !correlationId.isBlank();

		String paramString = "";
		if (projectIdNotNull && correlationIdNotNull) {
			paramString += "?projectId=" + projectId;
			paramString += "&correlationId=" + correlationId;
		} else if (projectIdNotNull) {
			paramString += "?projectId=" + projectId;
		} else if (correlationIdNotNull) {
			paramString += "?correlationId=" + correlationId;
		}

		return paramString;
	}

	HttpHeaders getHeader(String wso2Token) {
		HttpHeaders header = new HttpHeaders();
		header.setAccept(List.of(MediaType.APPLICATION_JSON));
		header.add(CommonConstants.API_KEY, apikey);
		header.add(CommonConstants.ACCESS_TOKEN, wso2Token);
		return header;
	}

}
