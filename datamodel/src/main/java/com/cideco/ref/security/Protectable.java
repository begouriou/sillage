package com.cideco.ref.security;

import java.util.List;


import com.fasterxml.jackson.annotation.JsonIgnore;

public interface Protectable {

	public String getCompanyId();

	public String getAgencyId();

	public List<String> getPermissions();

	@JsonIgnore
	public List<String> getPermissionsFields();

}
