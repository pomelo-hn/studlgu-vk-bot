package com.studlgu.vkbot.service.handler.utils;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class CanteenTextRepositoryTest {

    @TempDir
    Path tempDir;

    @Test
    void replaceStoresTrimmedText() throws Exception {
        CanteenTextRepository repository = new CanteenTextRepository(tempDir.resolve("canteen-text.json").toString());
        repository.init();

        repository.replace("  Суп\nКаша  ");

        assertThat(repository.findText()).contains("Суп\nКаша");
    }

    @Test
    void findTextReturnsEmptyWhenStorageHasBlankText() throws Exception {
        CanteenTextRepository repository = new CanteenTextRepository(tempDir.resolve("canteen-text.json").toString());
        repository.init();

        repository.replace("   ");

        assertThat(repository.findText()).isEmpty();
    }
}
