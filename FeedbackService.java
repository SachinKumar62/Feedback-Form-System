package com.project.feedback;

import java.io.IOException;
import java.nio.file.*;
import com.fasterxml.jackson.databind.ObjectMapper;

public class FeedbackService {
    private final FeedbackDAO dao;
    private final Path logFile;
    private final ObjectMapper mapper = new ObjectMapper();

    public FeedbackService(FeedbackDAO dao, String logFilePath) throws IOException {
        this.dao = dao;
        this.logFile = Paths.get(logFilePath);
        if (!Files.exists(logFile)) Files.createFile(logFile);
    }

    public synchronized void save(Feedback f) throws Exception {
        if (f.getName() == null || f.getName().trim().isEmpty()) throw new IllegalArgumentException("Name required");
        if (f.getEmail() == null || !f.getEmail().matches("\\S+@\\S+\\.\\S+")) throw new IllegalArgumentException("Valid email required");
        if (f.getRating() < 1 || f.getRating() > 5) throw new IllegalArgumentException("Rating 1-5");
        dao.insert(f);
        String json = mapper.writeValueAsString(f);
        try {
            Files.write(logFile, (json + System.lineSeparator()).getBytes(), StandardOpenOption.APPEND);
        } catch (IOException e) { System.err.println("Failed to write backup log: " + e.getMessage()); }
    }
}
