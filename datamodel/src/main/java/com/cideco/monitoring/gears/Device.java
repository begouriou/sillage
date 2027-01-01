package com.cideco.monitoring.gears;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Reference;
import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.cideco.basics.PreSavable;
import com.cideco.basics.Updatable;
import com.cideco.monitoring.install.CollectingPoint;
import com.cideco.ref.monitoring.DeviceStatus;
import com.cideco.ref.utils.CommonUtils;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Document(collection = "devices")
public class Device implements Updatable<Device>, PreSavable {

	@Id
	protected String id;

	@Indexed
	protected String companyId;

	@Indexed
	protected String agencyId;

	@Indexed
	protected DeviceStatus status;

	@Indexed
	protected String deviceTypeCode;

	@Indexed
	protected String deviceModelId;

	protected String pin;

	protected GsmInfos gsm;
	protected SecurityInfos security;

	protected String name;

	protected Instant manufacturingDate;

	protected Instant commissioningDate;

	protected Instant scrappingDate;

	protected String version;

	protected String batchNum;

	protected String assembler;

	protected String comments;

	@Indexed
	@JsonIgnore
	protected HashSet<String> searchingLabels;

	@Transient
	@Reference
	private transient DeviceModel deviceModel;

	@Transient
	@Reference
	private transient CollectingPoint activeDeployment;

	@JsonIgnore
	@Transient
	protected transient List<String> searchingFacilities;

	public Device() {
	}

	public Device(String id) {
		this.id = id;
	}

	public Device(DeviceStatus status) {
		this.status = status;
	}

	@Override
	public void onSave() {
		if (this.searchingLabels == null) {
			this.searchingLabels = new HashSet<String>();
		}
		if (this.name != null) {
			Collections.addAll(this.searchingLabels, CommonUtils.cleanNormalizeAndSplitStringLowerCase(this.name,
					CommonUtils.DEFAULT_SPLIT_CHARACTER));
		}
		if (this.id != null) {
			this.searchingLabels.add(this.id);
		}
		if (this.deviceTypeCode != null && !this.deviceTypeCode.isBlank()) {
			this.searchingLabels.add(this.deviceTypeCode);
		}
		if (this.deviceModelId != null && !this.deviceModelId.isBlank()) {
			this.searchingLabels.add(this.deviceModelId);
		}
		if (this.assembler != null) {
			this.searchingLabels.add(this.assembler);
		}
		if (this.batchNum != null) {
			this.searchingLabels.add(this.batchNum);
		}
		if (this.searchingFacilities != null) {
			for (String facility : this.searchingFacilities) {
				if (facility != null)
					Collections.addAll(this.searchingLabels, CommonUtils.cleanNormalizeAndSplitStringLowerCase(facility,
							CommonUtils.DEFAULT_SPLIT_CHARACTER));
			}
		}
	}

	public void addSearchingFacilities(Collection<String> facilities) {
		if (this.searchingFacilities == null) {
			this.searchingFacilities = new ArrayList<>();
		}
		this.searchingFacilities.addAll(facilities);
	}

	@Override
	public Device update(Device update) {
		if (update.getName() != null)
			this.setName(update.getName());
		if (update.getStatus() != null)
			this.setStatus(update.getStatus());
		if (update.getScrappingDate() != null)
			this.setScrappingDate(update.getScrappingDate());
		if (update.getCommissioningDate() != null)
			this.setCommissioningDate(update.getCommissioningDate());
		this.setComments(update.getComments());
		return this;
	}

	// GETTERS AND SETTERS
	public String getComments() {
		return comments;
	}

	public void setComments(String comments) {
		this.comments = comments;
	}

	public String getCompanyId() {
		return companyId;
	}

	public void setCompanyId(String companyId) {
		this.companyId = companyId;
	}

	public DeviceStatus getStatus() {
		return status;
	}

	public void setStatus(DeviceStatus status) {
		this.status = status;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public CollectingPoint getActiveDeployment() {
		return activeDeployment;
	}

	public void setActiveDeployment(CollectingPoint activeDeployment) {
		this.activeDeployment = activeDeployment;
	}

	@JsonIgnore
	public boolean isEnabled() {
		return DeviceStatus.ACTIVE.equals(this.getStatus());
	}

	public HashSet<String> getSearchingLabels() {
		return this.searchingLabels;
	}

	public void setSearchingLabels(HashSet<String> searchingLabels) {
		this.searchingLabels = searchingLabels;
	}

	public String getDeviceTypeCode() {
		return deviceTypeCode;
	}

	public void setDeviceTypeCode(String deviceTypeCode) {
		this.deviceTypeCode = deviceTypeCode;
	}

	public Instant getManufacturingDate() {
		return manufacturingDate;
	}

	public void setManufacturingDate(Instant manufacturingDate) {
		this.manufacturingDate = manufacturingDate;
	}

	public Instant getCommissioningDate() {
		return commissioningDate;
	}

	public void setCommissioningDate(Instant commissioningDate) {
		this.commissioningDate = commissioningDate;
	}

	public Instant getScrappingDate() {
		return scrappingDate;
	}

	public void setScrappingDate(Instant scrappingDate) {
		this.scrappingDate = scrappingDate;
	}

	public DeviceModel getDeviceModel() {
		return deviceModel;
	}

	public void setDeviceModel(DeviceModel sensorModel) {
		this.deviceModel = sensorModel;
	}

	public String getBatchNum() {
		return batchNum;
	}

	public void setBatchNum(String batchNum) {
		this.batchNum = batchNum;
	}

	public String getAssembler() {
		return assembler;
	}

	public void setAssembler(String assembler) {
		this.assembler = assembler;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getDeviceModelId() {
		return deviceModelId;
	}

	public void setDeviceModelId(String deviceModelId) {
		this.deviceModelId = deviceModelId;
	}

	public String getPin() {
		return pin;
	}

	public void setPin(String pin) {
		this.pin = pin;
	}

	public String getAgencyId() {
		return agencyId;
	}

	public void setAgencyId(String agencyId) {
		this.agencyId = agencyId;
	}

	public GsmInfos getGsm() {
		return gsm;
	}

	public void setGsm(GsmInfos gsm) {
		this.gsm = gsm;
	}

	public SecurityInfos getSecurity() {
		return security;
	}

	public void setSecurity(SecurityInfos security) {
		this.security = security;
	}

	public String getVersion() {
		return version;
	}

	public void setVersion(String version) {
		this.version = version;
	}

}
