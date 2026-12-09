package com.zhurakv.gym_crm.infrastructure.services.generator;

import com.zhurakv.gym_crm.core.services.generator.id.IdentifierGenerator;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class BlockingLongIdentifierGenerator implements IdentifierGenerator<Long> {

    public static final class BlockingLongIdentifierGeneratorFactory {

        private BlockingLongIdentifierGeneratorFactory() {}

        private static final class InstanceHolder {
            private static final ConcurrentMap<Path, BlockingLongIdentifierGenerator> INSTANCES = new ConcurrentHashMap<>();
        }

        public static BlockingLongIdentifierGenerator instance(final Path path) {
            final Path normalizedPath = path.toAbsolutePath().normalize();

            return InstanceHolder.INSTANCES.computeIfAbsent(
                    normalizedPath,
                    BlockingLongIdentifierGenerator::create
            );
        }
    }

    public static BlockingLongIdentifierGenerator instance(final Path path) {
        return BlockingLongIdentifierGeneratorFactory.instance(path);
    }

    private static BlockingLongIdentifierGenerator create(final Path path) {
        return new BlockingLongIdentifierGenerator(path);
    }

    private final Path path;

    private BlockingLongIdentifierGenerator(final Path path) {
        this.path = path;
    }

    @Override
    public synchronized Long generate() {
        try {
            final long nextId = readLastId() + 1;
            writeLastId(nextId);
            return nextId;
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to generate identifier", exception);
        }
    }

    private long readLastId() throws IOException {
        if (!Files.exists(this.path)) {
            return 0;
        }

        return Long.parseLong(Files.readString(this.path).trim());
    }

    private void writeLastId(final long id) throws IOException {
        Files.createDirectories(this.path.getParent());

        try (final FileChannel channel = FileChannel.open(
                this.path,
                StandardOpenOption.WRITE,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING
        )) {
            channel.write(StandardCharsets.UTF_8.encode(String.valueOf(id)));
            channel.force(true);
        }
    }
}