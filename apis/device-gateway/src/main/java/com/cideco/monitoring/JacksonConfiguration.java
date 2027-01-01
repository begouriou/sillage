package com.cideco.monitoring;

import java.time.Instant;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;

import com.cideco.ref.utils.serialization.deserializers.InstantDeserializer;
import com.cideco.ref.utils.serialization.serializers.InstantSerializer;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.databind.ObjectMapper;

@Configuration
public class JacksonConfiguration {

	@Bean
	public Jackson2ObjectMapperBuilder jackson2ObjectMapperBuilder() {
		Jackson2ObjectMapperBuilder jacksonObjectMapperBuilder = new Jackson2ObjectMapperBuilder();
		jacksonObjectMapperBuilder.deserializerByType(Instant.class, new InstantDeserializer());
	    jacksonObjectMapperBuilder.serializerByType(Instant.class, new InstantSerializer());
	    jacksonObjectMapperBuilder.defaultViewInclusion(false).failOnUnknownProperties(false).indentOutput(true);
	    jacksonObjectMapperBuilder.serializationInclusion(Include.NON_NULL).failOnEmptyBeans(false);
	    return jacksonObjectMapperBuilder;
	}
	
	@Bean
	@Primary
	public ObjectMapper configMapper() {
	    return jackson2ObjectMapperBuilder().build();
	}
	
}
