package com.cideco.monitoring.install;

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
import com.cideco.monitoring.gears.Device;
import com.cideco.monitoring.gears.DeviceConfiguration;
import com.cideco.monitoring.gears.DeviceModel;
import com.cideco.monitoring.gears.SecurityInfos;
import com.cideco.monitoring.management.MonitoringProject;
import com.cideco.ref.monitoring.Coordinates;
import com.cideco.ref.monitoring.DataSourceStatus;
import com.cideco.ref.monitoring.LocationType;
import com.cideco.ref.security.Protectable;
import com.cideco.ref.utils.CommonUtils;
import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@AllArgsConstructor
@Document(collection = "collectingPoints")
public class CollectingPoint implements Updatable<CollectingPoint>, PreSavable, Protectable {

	@Id
	protected String guid;

	@Indexed
	protected String clientGuid;
	@Indexed
	protected String monitoringProjectGuid;

	@Indexed
	protected String deviceId;

	@Indexed
	protected String deviceModelId;

	@Indexed
	protected String deviceTypeCode;

	@Indexed
	protected String companyId;

	@Indexed
	protected String agencyId;

	protected String name;

	protected String target;
	@Indexed
	protected String targetExternalRef;

	protected String implantation;
	@Indexed
	protected String implantationExternalRef;

	@Indexed
	protected String gatewayPointGuid; // CollectingpointGuid of the gateway

	@Indexed
	protected String transmitterPointGuid; // CollectingpointGuid of the transmitter if needed

	@Indexed
	protected String transmitterId;

	@Indexed
	protected DataSourceStatus status;
	protected Instant installationDate;
	protected Instant startDate;
	protected Instant endDate;

	@Indexed
	protected Instant lastReception;
	protected Float signalStrength;
	protected Float batteryLevel;

	protected SecurityInfos security;
	protected DeviceConfiguration configuration;
	protected String version;

	@Indexed
	protected String token;

	protected int priority;
	protected Integer accreditationLevel;

	protected Coordinates coordinates;

	protected Integer positionNumber;
	protected LocationType locationType;
	protected List<MeasuringChannel> channels;

	protected String lastModifierUserId;
	protected Instant lastModification;

	protected Instant lastConfigurationChange;
	protected String lastConfigurationChangeUserId;

	protected Boolean doNotFailOnEquationError;

	@Indexed
	@JsonIgnore
	protected List<String> permissions;

	@Indexed
	@JsonIgnore
	protected HashSet<String> searchingLabels;

	@JsonIgnore
	@Transient
	protected transient List<String> searchingFacilities;

	@Transient
	@Reference
	private transient Device device;

	@Transient
	@Reference
	private transient DeviceModel deviceModel;

	public CollectingPoint() {
		this.status = DataSourceStatus.DISABLED;
		this.accreditationLevel = 1;
		this.priority = 2;
	}

	public CollectingPoint(boolean forFilter) {
		if (!forFilter) {
			this.status = DataSourceStatus.DISABLED;
			this.accreditationLevel = 1;
			this.priority = 2;
		}
	}

	public CollectingPoint(String deviceId) {
		this.status = DataSourceStatus.DISABLED;
		this.accreditationLevel = 1;
		this.deviceId = deviceId;
		this.priority = 2;
	}

	public CollectingPoint(Device device) {
		this.status = DataSourceStatus.ENABLED;
		this.accreditationLevel = 1;
		this.deviceId = device.getId();
		this.deviceModelId = device.getDeviceModelId();
		this.deviceTypeCode = device.getDeviceTypeCode();
		this.security = device.getSecurity();
		this.version = device.getVersion();
		this.priority = 2;
	}

	public CollectingPoint withMonitoringProject(MonitoringProject project) {
		this.companyId = project.getCompanyId();
		this.agencyId = project.getAgencyId();
		this.clientGuid = project.getClientGuid();
		this.monitoringProjectGuid = project.getGuid();
		this.permissions = project.getPermissions();
		return this;
	}

	public static CollectingPoint initTransmitterPoint(Device transmitter, MonitoringProject project,
			CollectingPoint pointToRelay) {
		CollectingPoint transmitterPoint = new CollectingPoint(transmitter);
		transmitterPoint.withMonitoringProject(project)
				.setInstallationDate(pointToRelay.getInstallationDate());
		transmitterPoint.setStartDate(pointToRelay.getStartDate());
		transmitterPoint.setName("Transmitter for " + pointToRelay.getName());
		transmitterPoint.setImplantation(pointToRelay.getImplantation());
		transmitterPoint.setConfiguration(pointToRelay.getConfiguration());
		transmitterPoint.setGatewayPointGuid(pointToRelay.getGatewayPointGuid());
		transmitterPoint.addSearchingFacilities(transmitter.getSearchingLabels());
		transmitterPoint.addSearchingFacility(transmitter.getId());
		transmitterPoint.addSearchingFacility(transmitter.getDeviceModelId());
		transmitterPoint.addSearchingFacility(transmitter.getDeviceTypeCode());
		transmitterPoint.setLocationType(pointToRelay.getLocationType());
		return transmitterPoint;
	}

	@Override
	public CollectingPoint update(CollectingPoint update) {
		this.name = update.name;
		this.transmitterPointGuid = update.transmitterPointGuid;
		if (!this.status.equals(update.status)) {
			if (update.status.equals(DataSourceStatus.DISABLED) ||
					update.status.equals(DataSourceStatus.COMPLETED)) {
				this.endDate = Instant.now();
			}
			this.status = update.status;
		}
		if (this.configuration != null) {
			this.configuration.update(update.configuration);
		} else {
			this.configuration = update.configuration;
		}
		return this;
	}

	@Override
	public void onSave() {
		this.permissions = CommonUtils.generatePermissions(this);
		if (this.searchingLabels == null) {
			this.searchingLabels = new HashSet<String>();
		}
		Collections.addAll(this.searchingLabels,
				CommonUtils.cleanNormalizeAndSplitStringLowerCase(this.name, CommonUtils.DEFAULT_SPLIT_CHARACTER));
		if (this.implantation != null) {
			Collections.addAll(this.searchingLabels, CommonUtils
					.cleanNormalizeAndSplitStringLowerCase(this.implantation, CommonUtils.DEFAULT_SPLIT_CHARACTER));
		}
		if (this.target != null) {
			Collections.addAll(this.searchingLabels, CommonUtils.cleanNormalizeAndSplitStringLowerCase(this.target,
					CommonUtils.DEFAULT_SPLIT_CHARACTER));
		}
		if (this.searchingFacilities != null) {
			for (String facility : this.searchingFacilities) {
				if (facility != null)
					Collections.addAll(this.searchingLabels, CommonUtils.cleanNormalizeAndSplitStringLowerCase(facility,
							CommonUtils.DEFAULT_SPLIT_CHARACTER));
			}
		}
	}

	@JsonIgnore
	public boolean isActive() {
		return DataSourceStatus.ENABLED.equals(this.getStatus());
	}

	public void addSearchingFacility(String facility) {
		if (this.searchingFacilities == null) {
			this.searchingFacilities = new ArrayList<>();
		}
		this.searchingFacilities.add(facility);
	}

	public void addSearchingFacilities(Collection<String> facilities) {
		if (this.searchingFacilities == null) {
			this.searchingFacilities = new ArrayList<>();
		}
		this.searchingFacilities.addAll(facilities);
	}

	@Override
	public List<String> getPermissionsFields() {
		return List.of(clientGuid, monitoringProjectGuid);
	}

}
