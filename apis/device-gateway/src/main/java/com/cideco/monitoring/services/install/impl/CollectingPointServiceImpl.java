package com.cideco.monitoring.services.install.impl;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import com.cideco.monitoring.install.CollectingPoint;
import com.cideco.monitoring.model.dto.filters.CollectingPointFilter;
import com.cideco.monitoring.services.install.CollectingPointService;
import com.mongodb.client.result.UpdateResult;

@Service
public class CollectingPointServiceImpl implements CollectingPointService {

	private final MongoTemplate mongoTemplate;

	public CollectingPointServiceImpl(MongoTemplate mongoTemplate) {
		this.mongoTemplate = mongoTemplate;
	}
	
	private static final String FIELD_GUID = "_id";
	private static final String FIELD_LASTRECEPT = "lastReception";
	private static final String FIELD_STATUS = "status";
	private static final String FIELD_DEVICEID = "deviceId";
	private static final String FIELD_TRANSMITTERGUID = "transmitterPointGuid";
	private static final String FIELD_GATEWAYGUID = "gatewayPointGuid";
	private static final String FIELD_TOKEN = "token";
	
	@Override
	public boolean setLastReception(String guid, Instant lastComm) {
		Query query = new Query(Criteria.where(FIELD_GUID).is(guid));
		Update update = new Update().max(FIELD_LASTRECEPT, lastComm);
		UpdateResult result = this.mongoTemplate.updateFirst(query, update, CollectingPoint.class);
		return result.wasAcknowledged();
	}
	
	@Override
	public boolean setToken(String collectingPointGuid, String token) {
		Query queryCheck = new Query(Criteria.where(FIELD_TOKEN).is(token));
		long prevNb = mongoTemplate.count(queryCheck, CollectingPoint.class);
		if(prevNb == 0) {
			Query query = new Query(Criteria.where(FIELD_GUID).is(collectingPointGuid));
			Update update = new Update().set(FIELD_TOKEN, token);
			UpdateResult result = this.mongoTemplate.updateFirst(query, update, CollectingPoint.class);
			return result.wasAcknowledged();
		}
		return false;
	}
	
	
	@Override
	public Optional<CollectingPoint> findOne(CollectingPointFilter filter) {
		Assert.notNull(filter, "Filter must not be null!");

		Query query = new Query(generateSearchCriteria(filter));
		CollectingPoint point = mongoTemplate.findOne(query, CollectingPoint.class);
		
		return Optional.ofNullable(point);
	}
	
	@Override
	public Optional<CollectingPoint> findFirst(CollectingPointFilter filter) {
		return findFirst(filter, Sort.by(Direction.DESC, FIELD_GUID));
	}
	
	@Override
	public Optional<CollectingPoint> findFirst(CollectingPointFilter filter, Sort sort) {
		Assert.notNull(sort, "Sort must not be null!");
		Query query = new Query(generateSearchCriteria(filter)).with(sort).limit(1);
		return Optional.ofNullable(mongoTemplate.findOne(query, CollectingPoint.class));
	}
	
	@Override
	public Page<CollectingPoint> search(CollectingPointFilter filter, Pageable pageable) {
		Assert.notNull(pageable, "Pageable must not be null!");
		
		Query q = new Query(generateSearchCriteria(filter));
		long total = mongoTemplate.count(q, CollectingPoint.class);
		List<CollectingPoint> list = mongoTemplate.find(q.with(pageable), CollectingPoint.class);
		
		return new PageImpl<>(list, pageable, total);
	}
	
	@Override
	public List<CollectingPoint> list(CollectingPointFilter filter) {
		Assert.notNull(filter, "Filter must not be null!");
		Query query = new Query(generateSearchCriteria(filter));
		return mongoTemplate.find(query, CollectingPoint.class, "collectingPoints");
	}
	
	protected Criteria generateSearchCriteria(CollectingPointFilter filter) {
		Criteria criteria = new Criteria();

		if(filter.getStatus() != null) {
			criteria.and(FIELD_STATUS).is(filter.getStatus().toString());
		}
		
		if(filter.getDeviceId() != null) {
			criteria.and(FIELD_DEVICEID).is(filter.getDeviceId());
		} else if(filter.getDevicesIds() != null) {
			criteria.and(FIELD_DEVICEID).in(filter.getDevicesIds());
		}
		
		if(filter.getTransmitterPointGuid() != null) {
			criteria.and(FIELD_TRANSMITTERGUID).is(filter.getTransmitterPointGuid());
		}
		
		if(filter.getToken() != null) {
			criteria.and(FIELD_TOKEN).is(filter.getToken());
		}
		
		if(filter.getGatewayPointGuid() != null) {
			criteria.and(FIELD_GATEWAYGUID).is(filter.getGatewayPointGuid());
		}
		
		if(filter.getGuid() != null) {
			criteria.and(FIELD_GUID).is(filter.getGuid());
		} else if(filter.getGuids() != null) {
			criteria.and(FIELD_GUID).in(filter.getGuids());
		}
		
		return criteria;
	}
	
}
