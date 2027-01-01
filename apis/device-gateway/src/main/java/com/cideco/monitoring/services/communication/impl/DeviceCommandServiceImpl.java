package com.cideco.monitoring.services.communication.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import com.cideco.monitoring.communication.DeviceCommand;
import com.cideco.monitoring.communication.DeviceCommandMetadata;
import com.cideco.monitoring.communication.enums.DeviceCommandStatus;
import com.cideco.monitoring.model.dto.filters.DeviceCommandFilter;
import com.cideco.monitoring.services.communication.DeviceCommandService;
import com.mongodb.client.result.UpdateResult;

@Service
public class DeviceCommandServiceImpl implements DeviceCommandService {

	private final MongoTemplate mongoTemplate;

	public DeviceCommandServiceImpl(MongoTemplate mongoTemplate) {
		this.mongoTemplate = mongoTemplate;
	}
	
	private static final String COLLECTION = "deviceCommands";
	private static final String FIELD_GUID = "_id";
	private static final String FIELD_TIME = "timestamp";
	private static final String FIELD_STATUS = "status";
	private static final String FIELD_DEVICEID = "metadata.deviceId";
	private static final String FIELD_COLPTGUID = "metadata.collectingPointGuid";
	private static final String FIELD_TYPE = "metadata.type";
	
	protected Criteria generateSearchCriteria(DeviceCommandFilter filter) {
		Criteria criteria = new Criteria();

		if(filter.getGuid() != null) {
			criteria.and(FIELD_GUID).is(filter.getGuid());
		} else if(filter.getGuids() != null) {
			criteria.and(FIELD_GUID).in(filter.getGuids());
		}
		
		if(filter.getTimestamp() != null) {
			criteria.and(FIELD_TIME).is(filter.getTimestamp());
		} else if(filter.getTimeFilter() != null) {
			if(filter.getTimeFilter().getFrom() != null) {
				if(filter.getTimeFilter().isIncludeLowerTimeBound()) {
					criteria = criteria.and(FIELD_TIME).gte(filter.getTimeFilter().getFrom());
				} else {
					criteria = criteria.and(FIELD_TIME).gt(filter.getTimeFilter().getFrom());
				}
			}
			if(filter.getTimeFilter().getTo() != null) {
				if(filter.getTimeFilter().isIncludeUpperTimeBound()) {
					criteria = criteria.and(FIELD_TIME).lte(filter.getTimeFilter().getTo());
				} else {
					criteria = criteria.and(FIELD_TIME).lt(filter.getTimeFilter().getTo());
				}
			}
		}
		
		if(filter.getStatus() != null) {
			criteria.and(FIELD_STATUS).is(filter.getStatus().toString());
		}
		
		if(filter.getMetadata() != null) {
			DeviceCommandMetadata meta = filter.getMetadata();
			
			if(meta.getDeviceId() != null) {
				criteria.and(FIELD_DEVICEID).is(meta.getDeviceId());
			} else if(filter.getDevicesIds() != null) {
				criteria.and(FIELD_DEVICEID).in(filter.getDevicesIds());
			}
			
			if(meta.getCollectingPointGuid() != null) {
				criteria.and(FIELD_COLPTGUID).is(meta.getDeviceId());
			}
			
			if(meta.getType() != null) {
				criteria.and(FIELD_TYPE).is(meta.getType());
			}
		}

		return criteria;
	}
	
	
	@Override
	public Optional<DeviceCommand> findOne(DeviceCommandFilter filter) {
		Assert.notNull(filter, "Filter must not be null!");

		Query query = new Query(generateSearchCriteria(filter));
		DeviceCommand point = mongoTemplate.findOne(query, DeviceCommand.class, COLLECTION);
		
		return Optional.ofNullable(point);
	}

	@Override
	public List<DeviceCommand> list(DeviceCommandFilter filter) {
		Assert.notNull(filter, "Filter must not be null!");
		Query query = new Query(generateSearchCriteria(filter));
		return mongoTemplate.find(query, DeviceCommand.class, COLLECTION);
	}
	
	
	@Override
	public Long count(DeviceCommandFilter filter) {
		Query q = new Query(generateSearchCriteria(filter));
		return mongoTemplate.count(q, "deviceCommands");
	}
	

	@Override
	public boolean setStatus(String guid, DeviceCommandStatus status) {
		Query query = new Query(Criteria.where(FIELD_GUID).is(guid));
		Update update = new Update().set(FIELD_STATUS, status);
		UpdateResult result = this.mongoTemplate.updateFirst(query, update, COLLECTION);
		return result.wasAcknowledged() && result.getModifiedCount()==1;
	}
	
	@Override
	public long setStatus(DeviceCommandFilter filter, DeviceCommandStatus status) {
		Query query = new Query(generateSearchCriteria(filter));
		Update update = new Update().set(FIELD_STATUS, status);
		UpdateResult result = this.mongoTemplate.updateFirst(query, update, COLLECTION);
		return result.getModifiedCount();
	}

}
