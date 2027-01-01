package com.cideco.monitoring.gears;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.cideco.basics.PreSavable;
import com.cideco.basics.Updatable;
import com.cideco.ref.monitoring.DataOutputType;
import com.cideco.ref.monitoring.DataType;
import com.cideco.ref.utils.CommonUtils;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Document(collection = "deviceModels")
public class DeviceModel implements Updatable<DeviceModel>, PreSavable {

	@Id
	private String id;

	private String name;

	@Indexed
	private String supplierGuid;

	private String abbreviation;

	private String supplierName;

	private String comments;

	private List<String> keywords;

	private List<DataType> dataTypes;

	private List<DataOutputType> outputs;

	private List<DataInput> inputs;

	protected String deviceTypeCode;

	private String mainPictureGuid;

	private String decodingScriptId;

	private String metricsDecodingScriptId;

	private Boolean externalCollectProcess;

	@Indexed
	@JsonIgnore
	protected HashSet<String> searchingLabels;

	@JsonIgnore
	@Transient
	protected transient List<String> searchingFacilities;

	public void onSave() {
		if (this.searchingLabels == null) {
			this.searchingLabels = new HashSet<String>();
		}
		if (this.name != null) {
			Collections.addAll(this.searchingLabels,
					CommonUtils.cleanNormalizeAndSplitStringLowerCase(this.name, CommonUtils.DEFAULT_SPLIT_CHARACTER));
		}
		if (this.id != null) {
			this.searchingLabels.add(this.id);
		}
		if (this.deviceTypeCode != null && !this.deviceTypeCode.isBlank()) {
			this.searchingLabels.add(this.deviceTypeCode.toLowerCase());
		}
		if (this.keywords != null && !this.keywords.isEmpty()) {
			this.searchingLabels.addAll(this.keywords);
		}
		if (this.searchingFacilities != null) {
			for (String facility : this.searchingFacilities) {
				if (facility != null)
					Collections.addAll(this.searchingLabels, CommonUtils.cleanNormalizeAndSplitStringLowerCase(facility,
							CommonUtils.DEFAULT_SPLIT_CHARACTER));
			}
		}

	}

	public void addSearchingFacility(String facility) {
		if (this.searchingFacilities == null) {
			this.searchingFacilities = new ArrayList<>();
		}
		this.searchingFacilities.add(facility);
	}

	@Override
	public DeviceModel update(DeviceModel update) {
		if (update.getName() != null)
			this.setName(update.getName());
		if (update.getDecodingScriptId() != null)
			this.setDecodingScriptId(decodingScriptId);
		if (update.getAbbreviation() != null)
			this.setAbbreviation(update.getAbbreviation());
		if (update.getDeviceTypeCode() != null)
			this.setDeviceTypeCode(update.getDeviceTypeCode());
		if (update.getKeywords() != null)
			this.setKeywords(update.getKeywords());
		if (update.getMainPictureGuid() != null)
			this.setMainPictureGuid(update.getMainPictureGuid());
		if (update.getMetricsDecodingScriptId() != null)
			this.setMetricsDecodingScriptId(update.getMetricsDecodingScriptId());
		this.setComments(update.getComments());
		return this;
	}

	@Override
	public int hashCode() {
		return Objects.hash(deviceTypeCode, id);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		DeviceModel other = (DeviceModel) obj;
		return Objects.equals(deviceTypeCode, other.deviceTypeCode) && Objects.equals(id, other.id);
	}

	// GETTERS AND SETTERS
	public String getComments() {
		return comments;
	}

	public void setComments(String comments) {
		this.comments = comments;
	}

	public List<DataType> getDataTypes() {
		return dataTypes;
	}

	public void setDataTypes(List<DataType> dataTypes) {
		this.dataTypes = dataTypes;
	}

	public List<String> getKeywords() {
		return keywords;
	}

	public void setKeywords(List<String> keywords) {
		this.keywords = keywords;
	}

	public String getMainPictureGuid() {
		return mainPictureGuid;
	}

	public void setMainPictureGuid(String mainPictureGuid) {
		this.mainPictureGuid = mainPictureGuid;
	}

	public List<DataOutputType> getOutputs() {
		return outputs;
	}

	public void setOutputs(List<DataOutputType> outputs) {
		this.outputs = outputs;
	}

	public List<DataInput> getInputs() {
		return inputs;
	}

	public void setInputs(List<DataInput> inputs) {
		this.inputs = inputs;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getSupplierName() {
		return supplierName;
	}

	public void setSupplierName(String supplierName) {
		this.supplierName = supplierName;
	}

	public String getDeviceTypeCode() {
		return deviceTypeCode;
	}

	public void setDeviceTypeCode(String deviceTypeCode) {
		this.deviceTypeCode = deviceTypeCode;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public HashSet<String> getSearchingLabels() {
		return searchingLabels;
	}

	public void setSearchingLabels(HashSet<String> searchingLabels) {
		this.searchingLabels = searchingLabels;
	}

	public String getSupplierGuid() {
		return supplierGuid;
	}

	public void setSupplierGuid(String supplierGuid) {
		this.supplierGuid = supplierGuid;
	}

	public String getDecodingScriptId() {
		return decodingScriptId;
	}

	public void setDecodingScriptId(String decodingScriptId) {
		this.decodingScriptId = decodingScriptId;
	}

	public String getMetricsDecodingScriptId() {
		return metricsDecodingScriptId;
	}

	public void setMetricsDecodingScriptId(String metricsDecodingScriptId) {
		this.metricsDecodingScriptId = metricsDecodingScriptId;
	}

	public String getAbbreviation() {
		return abbreviation;
	}

	public void setAbbreviation(String abbreviation) {
		this.abbreviation = abbreviation;
	}

	public Boolean getExternalCollectProcess() {
		return externalCollectProcess;
	}

	public void setExternalCollectProcess(Boolean externalCollectProcess) {
		this.externalCollectProcess = externalCollectProcess;
	}

}
