package com.cideco.ref.monitoring;

import java.time.Instant;

import org.springframework.format.annotation.DateTimeFormat;

import com.cideco.ref.Constants;

public class TimeFilter {
	
	@DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
	private Instant from;
	
	@DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
	private Instant to;
	
	private boolean includeLowerTimeBound = true;
	private boolean includeUpperTimeBound = false;
	
	public TimeFilter() {}
	
	public TimeFilter(Instant from, Instant to) {
		this.from = from;
		this.to = to;
	}
	
	public TimeFilter(TimeFilter base) {
		this.from = base.from;
		this.to = base.to;
	}
	
	public long calculateDuration() {
		if(this.from != null) {
			if(this.to != null) {
				return ( this.to.getEpochSecond()-this.from.getEpochSecond() );
			} else {
				return (Instant.now().getEpochSecond()-this.from.getEpochSecond());
			}
		}
		return Instant.now().getEpochSecond();
	}
	
	public boolean isIntervalUpperThanThreshold() {
		if(this.from != null) {
			if(this.to != null) {
				return ( (this.to.getEpochSecond()-this.from.getEpochSecond()) > Constants.GRAPH_INTERVAL_THRESHOLD);
			} else {
				return ( (Instant.now().getEpochSecond()-this.from.getEpochSecond()) > Constants.GRAPH_INTERVAL_THRESHOLD);
			}
		}
		return true;
	}

	public Instant getFrom() {
		return from;
	}

	public void setFrom(Instant from) {
		this.from = from;
	}

	public Instant getTo() {
		return to;
	}

	public void setTo(Instant to) {
		this.to = to;
	}

	public boolean isIncludeLowerTimeBound() {
		return includeLowerTimeBound;
	}

	public void setIncludeLowerTimeBound(boolean includeLowerTimeBound) {
		this.includeLowerTimeBound = includeLowerTimeBound;
	}

	public boolean isIncludeUpperTimeBound() {
		return includeUpperTimeBound;
	}

	public void setIncludeUpperTimeBound(boolean includeUpperTimeBound) {
		this.includeUpperTimeBound = includeUpperTimeBound;
	}
	
}
