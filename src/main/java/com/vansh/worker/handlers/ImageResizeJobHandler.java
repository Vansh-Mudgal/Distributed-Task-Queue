package com.vansh.worker.handlers;

import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.File;

import javax.imageio.ImageIO;

import org.springframework.stereotype.Component;

import com.vansh.domain.Job;
import com.vansh.domain.JobHandler;

import tools.jackson.databind.ObjectMapper;

@Component
public class ImageResizeJobHandler implements JobHandler {
 
    private ObjectMapper mapper = new ObjectMapper();
 
    @Override
    public String getJobType() { return "RESIZE_IMAGE"; }
 
    @Override
    public void handle(Job job) throws Exception {
        ImagePayload p = mapper.readValue(job.payload(), ImagePayload.class);
        BufferedImage original = ImageIO.read(new File(p.sourcePath()));
        Image scaled = original.getScaledInstance(p.targetWidth(), -1, Image.SCALE_SMOOTH);
        BufferedImage output = new BufferedImage(p.targetWidth(),
            scaled.getHeight(null), BufferedImage.TYPE_INT_RGB);
        output.getGraphics().drawImage(scaled, 0, 0, null);
        ImageIO.write(output, "png", new File(p.outputPath()));
    }
}
 
record ImagePayload(String sourcePath, String outputPath, int targetWidth) {}

