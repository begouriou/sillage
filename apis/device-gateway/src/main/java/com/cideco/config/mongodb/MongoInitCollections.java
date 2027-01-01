package com.cideco.config.mongodb;
import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;
import org.springframework.data.mongodb.core.CollectionOptions;
import org.springframework.data.mongodb.core.MongoTemplate;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Indexes;

@Configuration
@DependsOn("mongoTemplate")
public class MongoInitCollections implements InitializingBean {

	private final MongoTemplate mongoTemplate;

	public MongoInitCollections(MongoTemplate mongoTemplate) {
		this.mongoTemplate = mongoTemplate;
	}
	
	private static final Logger log = LoggerFactory.getLogger(MongoInitCollections.class);

	@Override
	public void afterPropertiesSet() {
		initStandardCollections();
	}
	
	/**
	 * To use during use of mongodb 5 with no update/deletion capabilities of time series data (with filters)
	 */
    public void initStandardCollections() {
		
		IndexOptions uniqueOpts = new IndexOptions().unique(true);
		log.info("Init MongoDB collections");
		MongoCollection<Document> collection = null;
		
		if(!mongoTemplate.collectionExists("deviceMessages")) {
			collection = mongoTemplate.createCollection("deviceMessages", CollectionOptions.empty());
			log.info("deviceMessages collection created");
		} else {
			collection = mongoTemplate.getCollection("deviceMessages");
		}
		collection.createIndex(Indexes.ascending("timestamp"), new IndexOptions().name("timestamp"));
		collection.createIndex(Indexes.ascending("metadata.gatewayPointGuid"), new IndexOptions().name("metadata.gatewayPointGuid"));
		collection.createIndex(Indexes.ascending("metadata.monitoringProjectGuid", "metadata.type"), new IndexOptions().name("monitoringProjectGuidByType"));
		collection.createIndex(Indexes.descending("metadata.collectingPointGuid", "metadata.type", "timestamp"), uniqueOpts.name("messageSortAndUnicity"));
		
		//DEVICECOMMANDS
		if(!mongoTemplate.collectionExists("deviceCommands")) {
			collection = mongoTemplate.createCollection("deviceCommands", CollectionOptions.empty());
			log.info("deviceCommands collection created");
		} else {
			collection = mongoTemplate.getCollection("deviceCommands");
		}
		collection.createIndex(Indexes.ascending("timestamp"), new IndexOptions().name("timestamp"));
		collection.createIndex(Indexes.ascending("metadata.collectingPointGuid"), new IndexOptions().name("metadata.collectingPointGuid"));
		
		//REJECTEDMESSAGES
		if(!mongoTemplate.collectionExists("rejectedMessages")) {
			collection = mongoTemplate.createCollection("rejectedMessages", CollectionOptions.empty());
			log.info("rejectedMessages collection created");
		} else {
			collection = mongoTemplate.getCollection("rejectedMessages");
		}
		collection.createIndex(Indexes.ascending("timestamp"), new IndexOptions().name("timestamp"));
		collection.createIndex(Indexes.ascending("metadata.status"), new IndexOptions().name("metadata.status"));
		collection.createIndex(Indexes.ascending("metadata.gatewayPointGuid"), new IndexOptions().name("metadata.gatewayPointGuid"));
		
		//MEASUREMENTS - TIME SERIE
		
    }

}
