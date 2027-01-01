package com.cideco.monitoring.communication;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.cideco.monitoring.communication.enums.FrameType;
import com.cideco.monitoring.communication.enums.MessageStatus;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
@Document(collection = "frames")
public class Frame {

	@Id
	private String guid;

	private String transmitterId;

	private String transmitterPointGuid;

	@Indexed
	private Instant datetimeReception;

	private FrameType type;

	private MessageStatus status;

	private String body;

	private Long sequence;

	@Override
	public String toString() {
		return new StringBuilder().append("{guid: ").append(guid).append(", transmitterId: ").append(transmitterId)
				.append(", type: ").append(type).append(", status: ").append(status).append("}").toString();
	}

}
