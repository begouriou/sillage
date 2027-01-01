package com.cideco.monitoring.services.install;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.cideco.monitoring.install.CollectingPoint;
import com.cideco.monitoring.model.dto.filters.CollectingPointFilter;

public interface CollectingPointService {
	
	public Optional<CollectingPoint> findOne(CollectingPointFilter filter);
	
	public Optional<CollectingPoint> findFirst(CollectingPointFilter filter);
	
	public Optional<CollectingPoint> findFirst(CollectingPointFilter filter, Sort sort);

	public Page<CollectingPoint> search(CollectingPointFilter filter, Pageable pageable);
	
	public List<CollectingPoint> list(CollectingPointFilter filter);
	
	public boolean setLastReception(String guid, Instant lastComm);
	
	public boolean setToken(String collectingPointGuid, String token);
}
