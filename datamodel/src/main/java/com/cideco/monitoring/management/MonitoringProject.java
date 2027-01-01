package com.cideco.monitoring.management;

import java.time.Instant;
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
import com.cideco.monitoring.management.specs.ProjectSpecifications;
import com.cideco.monitoring.install.Installation;
import com.cideco.monitoring.utils.serialization.ProjectSpecificationsDeserializer;
import com.cideco.ref.security.Protectable;
import com.cideco.ref.utils.CommonUtils;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

@Document(collection = "monitoringProjects")
public class MonitoringProject implements Updatable<MonitoringProject>, PreSavable, Protectable {

	@Id
	protected String guid;
	
	@Indexed
	protected String locationGuid;
	
	@Indexed
	protected String companyId;
	
	@Indexed
	protected String agencyId;
	
	@Indexed
	protected String clientGuid;
	
	protected String name;
	
	@Indexed
	protected List<String> aliases;
	
	protected String contractNumber;
	
	protected Instant start;
	protected Instant end;
	
	protected Installation installation;
	
	@JsonDeserialize(using = ProjectSpecificationsDeserializer.class)
	protected ProjectSpecifications specifications;
	
	@Indexed
	protected MonitoringProjectStatus status;
	
	@Indexed
	protected MonitoringProjectType type;
	
	protected Instant creation;
	protected Instant lastModification;
	
	@Indexed
	@JsonIgnore
	protected List<String> permissions;
	
	@Indexed
	@JsonIgnore
	protected HashSet<String> searchingLabels;
	
	@JsonIgnore
	@Transient
	protected transient List<String> searchingFacilities;
	
	@Override
	public void onSave() {
		this.lastModification = Instant.now();
		if(this.creation == null) this.creation = this.lastModification;
		this.permissions = CommonUtils.generatePermissions(this);
		if(this.searchingLabels == null) {
			this.searchingLabels = new HashSet<String>();
		}
		Collections.addAll(this.searchingLabels, CommonUtils.cleanNormalizeAndSplitStringLowerCase(this.name, CommonUtils.DEFAULT_SPLIT_CHARACTER));
		if(this.searchingFacilities != null) {
			for(String facility : this.searchingFacilities) {
				Collections.addAll(this.searchingLabels, CommonUtils.cleanNormalizeAndSplitStringLowerCase(facility, CommonUtils.DEFAULT_SPLIT_CHARACTER));
			}
		}
		if(aliases != null && !aliases.isEmpty()) {
			this.searchingLabels .addAll(aliases);
			for(String alias : this.aliases) {
				Collections.addAll(this.searchingLabels, CommonUtils.cleanNormalizeAndSplitStringLowerCase(alias, CommonUtils.DEFAULT_SPLIT_CHARACTER));
			}
		}
		if(this.contractNumber != null) this.searchingLabels.add(this.contractNumber);
	}
	
	@Override
	public MonitoringProject update(MonitoringProject update) {
		this.name = update.name;
		this.contractNumber = update.contractNumber;
		this.aliases = update.aliases;
		return this;
	}
	
	
	public MonitoringProject() {}
	
	public MonitoringProject(String guid) {
		this.guid = guid;
	}

	public String getGuid() {
		return guid;
	}

	public void setGuid(String guid) {
		this.guid = guid;
	}

	public String getCompanyId() {
		return companyId;
	}

	public void setCompanyId(String companyId) {
		this.companyId = companyId;
	}

	public String getAgencyId() {
		return agencyId;
	}

	public void setAgencyId(String agencyId) {
		this.agencyId = agencyId;
	}
	
	public String getContractNumber() {
		return contractNumber;
	}

	public void setContractNumber(String contractNumber) {
		this.contractNumber = contractNumber;
	}

	public Instant getStart() {
		return start;
	}

	public void setStart(Instant start) {
		this.start = start;
	}

	public Instant getEnd() {
		return end;
	}

	public void setEnd(Instant end) {
		this.end = end;
	}

	public MonitoringProjectStatus getStatus() {
		return status;
	}

	public void setStatus(MonitoringProjectStatus status) {
		this.status = status;
	}

	public Instant getLastModification() {
		return lastModification;
	}

	public void setLastModification(Instant lastModification) {
		this.lastModification = lastModification;
	}

	public HashSet<String> getSearchingLabels() {
		return searchingLabels;
	}

	public void setSearchingLabels(HashSet<String> searchingLabels) {
		this.searchingLabels = searchingLabels;
	}

	public List<String> getSearchingFacilities() {
		return searchingFacilities;
	}

	public void setSearchingFacilities(List<String> searchingFacilities) {
		this.searchingFacilities = searchingFacilities;
	}

	public MonitoringProjectType getType() {
		return type;
	}

	public void setType(MonitoringProjectType type) {
		this.type = type;
	}

	public String getLocationGuid() {
		return locationGuid;
	}

	public void setLocationGuid(String locationGuid) {
		this.locationGuid = locationGuid;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public ProjectSpecifications getSpecifications() {
		return specifications;
	}

	public void setSpecifications(ProjectSpecifications specifications) {
		this.specifications = specifications;
	}

	public String getClientGuid() {
		return clientGuid;
	}

	public void setClientGuid(String clientGuid) {
		this.clientGuid = clientGuid;
	}

	public List<String> getPermissions() {
		return permissions;
	}

	public void setPermissions(List<String> permissions) {
		this.permissions = permissions;
	}

	public Installation getInstallation() {
		return installation;
	}

	public void setInstallation(Installation installation) {
		this.installation = installation;
	}

	public Instant getCreation() {
		return creation;
	}

	public void setCreation(Instant creation) {
		this.creation = creation;
	}

	public List<String> getAliases() {
		return aliases;
	}

	public void setAliases(List<String> aliases) {
		this.aliases = aliases;
	}

	@Override
	public List<String> getPermissionsFields() {
		if(Objects.nonNull(this.guid)) {
			return List.of(clientGuid, guid);
		}
		return List.of(clientGuid);
	}

}
