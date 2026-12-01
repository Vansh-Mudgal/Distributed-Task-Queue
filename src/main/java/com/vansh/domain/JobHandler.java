package com.vansh.domain;

public interface JobHandler {
	String getJobType();
	void handle(Job job) throws Exception;
}
