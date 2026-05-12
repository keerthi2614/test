package com.ltimindtree.knowledge.to;

import java.util.Objects;

public class InputNodeTO {
	

	private int projectConnectorId;
	private int projectId;
	private String sourceCodeFileName;
	private int limit;
	private int offset;
	public int getLimit() {
		return limit;
	}
	public void setLimit(int limit) {
		this.limit = limit;
	}
	public int getProjectConnectorId() {
		return projectConnectorId;
	}
	public void setProjectConnectorId(int projectConnectorId) {
		this.projectConnectorId = projectConnectorId;
	}
	public int getProjectId() {
		return projectId;
	}
	public void setProjectId(int projectId) {
		this.projectId = projectId;
	}
	public String getSourceCodeFileName() {
		return sourceCodeFileName;
	}
	public void setSourceCodeFileName(String nodeId) {
		this.sourceCodeFileName = nodeId;
	}
	@Override
	public int hashCode() {
		return Objects.hash(limit, offset, sourceCodeFileName, projectConnectorId, projectId);
	}
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		InputNodeTO other = (InputNodeTO) obj;
		return limit == other.limit && offset == other.offset && Objects.equals(sourceCodeFileName, other.sourceCodeFileName)
				&& projectConnectorId == other.projectConnectorId && projectId == other.projectId;
	}
	@Override
	public String toString() {
		return "InputNodeTO [baseOffset=" + offset + ", baseLimit=" + limit + ", projectConnectorId="
				+ projectConnectorId + ", projectId=" + projectId + ", nodeId=" + sourceCodeFileName + "]";
	}
	public int getOffset() {
		return offset;
	}
	public void setOffset(int offset) {
		this.offset = offset;
	}

	
}
