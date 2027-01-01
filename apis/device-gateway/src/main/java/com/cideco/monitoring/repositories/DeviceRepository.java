package com.cideco.monitoring.repositories;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.cideco.monitoring.gears.Device;

public interface DeviceRepository extends MongoRepository<Device, String> {
    Optional<Device> findByName(String name);
}
