package com.vansh.worker;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Component;

import com.vansh.domain.JobHandler;

@Component
public class JobHandlerRegistry {
	
	Map<String,JobHandler> registry = new HashMap<>();
	JobHandlerRegistry(List<JobHandler> handlers){
		for(JobHandler handler : handlers) {
			registry.put(handler.getJobType(), handler);
		}
	}
	
	public JobHandler getHandler(String jobType) {
		JobHandler handler = registry.get(jobType);
		if(handler == null) {
			throw new IllegalStateException("No handler registered for the job : " + jobType);
		}
		return handler;
	}
	
    public Set<String> getSupportedTypes() {
        return Collections.unmodifiableSet(registry.keySet());
    }
	
}
