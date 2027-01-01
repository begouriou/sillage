package com.cideco.monitoring.repositories;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.cideco.monitoring.communication.Frame;

public interface FrameRepository extends MongoRepository<Frame, String> {

}
