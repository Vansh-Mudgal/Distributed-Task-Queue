package com.vansh.worker.handlers;

import org.springframework.stereotype.Component;

import com.vansh.domain.Job;
import com.vansh.domain.JobHandler;

import tools.jackson.databind.ObjectMapper;

@Component
public class EmailJobHandler implements JobHandler {
 
    //private final EmailService emailService;
    private final ObjectMapper mapper = new ObjectMapper();
 
    @Override
    public String getJobType() { return "SEND_EMAIL"; }
 
    @Override
    public void handle(Job job) throws Exception {
        EmailPayload payload = mapper.readValue(job.payload(), EmailPayload.class);
        //emailService.send(payload.to(), payload.subject(), payload.body());
       
    }

}
 
record EmailPayload(String to, String subject, String body) {}

