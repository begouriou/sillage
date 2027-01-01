package com.cideco.monitoring.services.communication.impl;

import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import com.cideco.monitoring.communication.RejectedMessage;
import com.cideco.monitoring.services.communication.RejectedMessageService;

@Service
public class RejectedMessageServiceImpl implements RejectedMessageService {

	private static final String COLLECTION = "rejectedMessages";
	
	protected final MongoTemplate mongoTemplate;

	public RejectedMessageServiceImpl(MongoTemplate mongoTemplate) {
		this.mongoTemplate = mongoTemplate;
	}
	
	@Override
	public RejectedMessage insert(RejectedMessage rejectedMessage) {
		Assert.notNull(rejectedMessage, "RejectedMessage to insert must not be null!");
		return mongoTemplate.insert(rejectedMessage, COLLECTION);
	}

}
