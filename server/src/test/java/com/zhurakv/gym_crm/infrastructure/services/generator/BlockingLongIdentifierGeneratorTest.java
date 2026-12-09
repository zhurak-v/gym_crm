package com.zhurakv.gym_crm.infrastructure.services.generator;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BlockingLongIdentifierGeneratorTest {

    @TempDir
    private Path directory;

    @Test
    void generateStartsFromOneWhenFileDoesNotExist() {
        // Arrange
        final BlockingLongIdentifierGenerator generator =
                BlockingLongIdentifierGenerator.instance(this.directory.resolve("ids.txt"));

        // Act
        final Long id = generator.generate();

        // Assert
        assertEquals(1L, id);
    }

    @Test
    void generateReturnsSequentialIdentifiersAndPersistsLastOne() throws IOException {
        // Arrange
        final Path file = this.directory.resolve("ids.txt");
        final BlockingLongIdentifierGenerator generator = BlockingLongIdentifierGenerator.instance(file);

        // Act
        final Long first = generator.generate();
        final Long second = generator.generate();

        // Assert
        assertEquals(1L, first);
        assertEquals(2L, second);
        assertEquals("2", Files.readString(file));
    }

    @Test
    void generateContinuesFromLastIdentifierStoredInFile() throws IOException {
        // Arrange
        final Path file = this.directory.resolve("ids.txt");
        Files.writeString(file, "41\n");
        final BlockingLongIdentifierGenerator generator = BlockingLongIdentifierGenerator.instance(file);

        // Act
        final Long id = generator.generate();

        // Assert
        assertEquals(42L, id);
    }

    @Test
    void generateCreatesMissingParentDirectories() {
        // Arrange
        final Path file = this.directory.resolve("nested").resolve("dir").resolve("ids.txt");
        final BlockingLongIdentifierGenerator generator = BlockingLongIdentifierGenerator.instance(file);

        // Act
        generator.generate();

        // Assert
        assertTrue(Files.exists(file));
    }

    @Test
    void generateFailsWhenFileContentIsNotANumber() throws IOException {
        // Arrange
        final Path file = this.directory.resolve("ids.txt");
        Files.writeString(file, "not-a-number");
        final BlockingLongIdentifierGenerator generator = BlockingLongIdentifierGenerator.instance(file);

        // Act & Assert
        assertThrows(NumberFormatException.class, generator::generate);
    }

    @Test
    void generateThrowsIllegalStateWhenFileCannotBeRead() throws IOException {
        // Arrange
        final Path file = this.directory.resolve("ids.txt");
        Files.createDirectory(file);
        final BlockingLongIdentifierGenerator generator = BlockingLongIdentifierGenerator.instance(file);

        // Act
        final IllegalStateException exception = assertThrows(IllegalStateException.class, generator::generate);

        // Assert
        assertEquals("Failed to generate identifier", exception.getMessage());
    }

    @Test
    void instanceReturnsSameGeneratorForEquivalentPathsAndDifferentOnesOtherwise() {
        // Arrange
        final Path file = this.directory.resolve("ids.txt");
        final Path sameFile = this.directory.resolve("sub").resolve("..").resolve("ids.txt");
        final Path otherFile = this.directory.resolve("other.txt");

        // Act
        final BlockingLongIdentifierGenerator first = BlockingLongIdentifierGenerator.instance(file);
        final BlockingLongIdentifierGenerator second = BlockingLongIdentifierGenerator.instance(sameFile);
        final BlockingLongIdentifierGenerator other = BlockingLongIdentifierGenerator.instance(otherFile);

        // Assert
        assertSame(first, second);
        assertNotSame(first, other);
    }

    @Test
    void generateReturnsUniqueIdentifiersWhenCalledConcurrently() throws Exception {
        // Arrange
        final BlockingLongIdentifierGenerator generator =
                BlockingLongIdentifierGenerator.instance(this.directory.resolve("ids.txt"));
        final int calls = 50;
        final Set<Long> ids = new HashSet<>();

        // Act
        try (ExecutorService executor = Executors.newFixedThreadPool(8)) {
            final Set<Future<Long>> futures = new HashSet<>();
            for (int i = 0; i < calls; i++) {
                futures.add(executor.submit(generator::generate));
            }
            for (final Future<Long> future : futures) {
                ids.add(future.get());
            }
        }

        // Assert
        assertEquals(calls, ids.size());
        assertEquals((long) calls, ids.stream().mapToLong(Long::longValue).max().orElseThrow());
    }

}
