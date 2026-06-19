package com.studlgu.vkbot.service.handler.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.util.Optional;
import java.util.concurrent.locks.ReentrantReadWriteLock;

@Component
public class CanteenTextRepository {

    private final String storagePath;
    private final ObjectMapper objectMapper;
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();
    private File storageFile;

    public CanteenTextRepository() {
        this.storagePath = "./canteen_text.json";
        this.objectMapper = new ObjectMapper();
    }

    @PostConstruct
    public void init() throws IOException {
        storageFile = new File(storagePath);
        if (!storageFile.exists()) {
            File parent = storageFile.getParentFile();
            if (parent != null && !parent.exists() && !parent.mkdirs()) {
                throw new IOException("Failed to create directories: " + parent);
            }
            objectMapper.writeValue(storageFile, "");
        }
    }

    public Optional<String> findText() {
        lock.readLock().lock();
        try {
            String text = objectMapper.readValue(storageFile, String.class);
            if (text == null || text.isBlank()) {
                return Optional.empty();
            }
            return Optional.of(text);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read canteen text", e);
        } finally {
            lock.readLock().unlock();
        }
    }

    public void replace(String text) {
        lock.writeLock().lock();
        try {
            objectMapper.writeValue(storageFile, text == null ? "" : text.trim());
        } catch (IOException e) {
            throw new RuntimeException("Failed to save canteen text", e);
        } finally {
            lock.writeLock().unlock();
        }
    }
}
