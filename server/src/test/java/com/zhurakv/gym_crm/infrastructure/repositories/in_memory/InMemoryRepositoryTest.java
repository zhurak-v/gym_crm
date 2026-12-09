package com.zhurakv.gym_crm.infrastructure.repositories.in_memory;

import com.zhurakv.gym_crm.core.models.entities.trainer.Trainer;
import com.zhurakv.gym_crm.core.models.entities.user.User;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.user.InMemoryUserRepositoryReader;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.user.InMemoryUserRepositoryWriter;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.zhurakv.gym_crm.infrastructure.repositories.in_memory.EntityFixtures.user;
import static org.junit.jupiter.api.Assertions.*;

class InMemoryRepositoryTest extends InMemoryRepositoryTestSupport {

    private final InMemoryRepository.Storage<Long, User> storage = new InMemoryRepository.Storage<>();

    @Test
    void repositoriesOfSameEntityTypeShareStorage() {
        // Arrange
        final InMemoryUserRepositoryReader reader = new InMemoryUserRepositoryReader();
        final InMemoryUserRepositoryWriter writer = new InMemoryUserRepositoryWriter();
        final InMemoryUserRepositoryReader anotherReader = new InMemoryUserRepositoryReader();

        // Act
        final InMemoryRepository.Storage<Long, User> readerStorage = reader.storage();
        final InMemoryRepository.Storage<Long, User> writerStorage = writer.storage();
        final InMemoryRepository.Storage<Long, User> anotherReaderStorage = anotherReader.storage();

        // Assert
        assertSame(readerStorage, writerStorage);
        assertSame(readerStorage, anotherReaderStorage);
    }

    @Test
    void repositoriesOfDifferentEntityTypesUseSeparateStorages() {
        // Arrange
        final InMemoryUserRepositoryReader reader = new InMemoryUserRepositoryReader();

        // Act
        final InMemoryRepository.Storage<Long, User> userStorage = reader.storage();
        final InMemoryRepository.Storage<Long, Trainer> trainerStorage = reader.storage(Trainer.class);

        // Assert
        assertNotSame(userStorage, trainerStorage);
    }

    @Test
    void putReturnsNullWhenKeyIsAbsent() {
        // Arrange
        final User value = user(1L);

        // Act
        final User previous = this.storage.put(1L, value);

        // Assert
        assertNull(previous);
    }

    @Test
    void putReplacesValueAndReturnsPreviousValueWhenKeyExists() {
        // Arrange
        final User first = user(1L);
        final User second = user(1L);
        this.storage.put(1L, first);

        // Act
        final User previous = this.storage.put(1L, second);

        // Assert
        assertSame(first, previous);
        assertSame(second, this.storage.get(1L));
        assertEquals(1, this.storage.size());
    }

    @Test
    void putThrowsNullPointerExceptionAndStoresNothingWhenKeyIsNull() {
        // Arrange
        final User value = user(1L);

        // Act
        assertThrows(NullPointerException.class, () -> this.storage.put(null, value));

        // Assert
        assertTrue(this.storage.isEmpty());
    }

    @Test
    void putThrowsNullPointerExceptionAndStoresNothingWhenValueIsNull() {
        // Act
        assertThrows(NullPointerException.class, () -> this.storage.put(1L, null));

        // Assert
        assertTrue(this.storage.isEmpty());
    }

    @Test
    void putIfAbsentReturnsAndKeepsExistingValueWhenKeyIsPresent() {
        // Arrange
        final User existing = user(1L);
        this.storage.put(1L, existing);
        final User candidate = user(1L);

        // Act
        final User result = this.storage.putIfAbsent(1L, candidate);

        // Assert
        assertSame(existing, result);
        assertSame(existing, this.storage.get(1L));
    }

    @Test
    void putIfAbsentReturnsNullAndStoresValueWhenKeyIsAbsent() {
        // Arrange
        final User value = user(1L);

        // Act
        final User result = this.storage.putIfAbsent(1L, value);

        // Assert
        assertNull(result);
        assertSame(value, this.storage.get(1L));
    }

    @Test
    void replaceReturnsNullAndDoesNotInsertWhenKeyIsAbsent() {
        // Arrange
        final User value = user(1L);

        // Act
        final User previous = this.storage.replace(1L, value);

        // Assert
        assertNull(previous);
        assertFalse(this.storage.containsKey(1L));
    }

    @Test
    void replaceReturnsPreviousValueAndStoresReplacementWhenKeyExists() {
        // Arrange
        final User original = user(1L);
        final User replacement = user(1L);
        this.storage.put(1L, original);

        // Act
        final User previous = this.storage.replace(1L, replacement);

        // Assert
        assertSame(original, previous);
        assertSame(replacement, this.storage.get(1L));
    }

    @Test
    void conditionalReplaceReturnsFalseAndKeepsValueWhenOldValueDoesNotMatch() {
        // Arrange
        final User original = user(1L);
        final User replacement = user(1L);
        final User nonMatchingOldValue = user(2L);
        this.storage.put(1L, original);

        // Act
        final boolean replaced = this.storage.replace(1L, nonMatchingOldValue, replacement);

        // Assert
        assertFalse(replaced);
        assertSame(original, this.storage.get(1L));
    }

    @Test
    void conditionalReplaceReturnsTrueAndStoresReplacementWhenOldValueMatches() {
        // Arrange
        final User original = user(1L);
        final User replacement = user(1L);
        this.storage.put(1L, original);

        // Act
        final boolean replaced = this.storage.replace(1L, original, replacement);

        // Assert
        assertTrue(replaced);
        assertSame(replacement, this.storage.get(1L));
    }

    @Test
    void removeReturnsRemovedValueAndLeavesStorageEmptyWhenKeyExists() {
        // Arrange
        final User value = user(1L);
        this.storage.put(1L, value);

        // Act
        final User removed = this.storage.remove(1L);

        // Assert
        assertSame(value, removed);
        assertTrue(this.storage.isEmpty());
        assertTrue(this.storage.keySet().isEmpty());
    }

    @Test
    void removeReturnsNullWhenKeyWasAlreadyRemoved() {
        // Arrange
        this.storage.put(1L, user(1L));
        this.storage.remove(1L);

        // Act
        final User removed = this.storage.remove(1L);

        // Assert
        assertNull(removed);
        assertTrue(this.storage.isEmpty());
        assertTrue(this.storage.keySet().isEmpty());
    }

    @Test
    void conditionalRemoveReturnsFalseAndKeepsEntryWhenValueDoesNotMatch() {
        // Arrange
        this.storage.put(1L, user(1L));
        final User nonMatchingValue = user(2L);

        // Act
        final boolean removed = this.storage.remove(1L, nonMatchingValue);

        // Assert
        assertFalse(removed);
        assertTrue(this.storage.containsKey(1L));
    }

    @Test
    void conditionalRemoveReturnsTrueAndRemovesEntryWhenValueMatches() {
        // Arrange
        final User value = user(1L);
        this.storage.put(1L, value);

        // Act
        final boolean removed = this.storage.remove(1L, value);

        // Assert
        assertTrue(removed);
        assertFalse(this.storage.containsKey(1L));
    }

    @Test
    void clearRemovesAllEntries() {
        // Arrange
        this.storage.putAll(Map.of(1L, user(1L), 2L, user(2L)));

        // Act
        this.storage.clear();

        // Assert
        assertTrue(this.storage.isEmpty());
        assertTrue(this.storage.values().isEmpty());
    }

    @Test
    void keySetFollowsWriteOrder() {
        // Arrange
        this.storage.put(3L, user(3L));
        this.storage.put(1L, user(1L));
        this.storage.put(2L, user(2L));

        // Act
        final List<Long> keys = List.copyOf(this.storage.keySet());

        // Assert
        assertEquals(List.of(3L, 1L, 2L), keys);
    }

    @Test
    void putOfExistingKeyMovesEntryToEndOfWriteOrder() {
        // Arrange
        final User first = user(1L);
        final User second = user(2L);
        final User third = user(3L);
        this.storage.put(3L, third);
        this.storage.put(1L, first);
        this.storage.put(2L, second);

        // Act
        this.storage.put(3L, third);

        // Assert
        assertEquals(List.of(1L, 2L, 3L), List.copyOf(this.storage.keySet()));
        assertEquals(List.of(first, second, third), List.copyOf(this.storage.values()));
    }

    @Test
    void keySetViewIsUnmodifiable() {
        // Arrange
        this.storage.put(1L, user(1L));

        // Act
        assertThrows(UnsupportedOperationException.class, () -> this.storage.keySet().clear());

        // Assert
        assertEquals(1, this.storage.size());
    }

    @Test
    void valuesViewIsUnmodifiable() {
        // Arrange
        this.storage.put(1L, user(1L));

        // Act
        assertThrows(UnsupportedOperationException.class, () -> this.storage.values().clear());

        // Assert
        assertEquals(1, this.storage.size());
    }

    @Test
    void entrySetViewIsUnmodifiable() {
        // Arrange
        this.storage.put(1L, user(1L));

        // Act
        assertThrows(UnsupportedOperationException.class, () -> this.storage.entrySet().clear());

        // Assert
        assertEquals(1, this.storage.size());
    }

    @Test
    void containsValueReturnsTrueForStoredEntity() {
        // Arrange
        final User value = user(1L);
        this.storage.put(1L, value);

        // Act
        final boolean contains = this.storage.containsValue(value);

        // Assert
        assertTrue(contains);
    }

    @Test
    void containsValueReturnsFalseForEntityThatIsNotStored() {
        // Arrange
        this.storage.put(1L, user(1L));
        final User notStored = user(2L);

        // Act
        final boolean contains = this.storage.containsValue(notStored);

        // Assert
        assertFalse(contains);
    }

    @Test
    void storageAndMapWithSameEntriesAreEqualInBothDirectionsAndHaveSameHashCode() {
        // Arrange
        final User value = user(1L);
        this.storage.put(1L, value);
        final Map<Long, User> sameEntries = new HashMap<>(Map.of(1L, value));

        // Act
        final boolean mapEqualsStorage = sameEntries.equals(this.storage);
        final boolean storageEqualsMap = this.storage.equals(sameEntries);
        final int storageHashCode = this.storage.hashCode();

        // Assert
        assertTrue(mapEqualsStorage);
        assertTrue(storageEqualsMap);
        assertEquals(sameEntries.hashCode(), storageHashCode);
    }

    @Test
    void storageIsNotEqualToMapWithDifferentEntries() {
        // Arrange
        this.storage.put(1L, user(1L));
        final Map<Long, User> emptyMap = Map.of();

        // Act
        final boolean equal = this.storage.equals(emptyMap);

        // Assert
        assertFalse(equal);
    }

    @Test
    void storageIsNotEqualToObjectThatIsNotMap() {
        // Arrange
        this.storage.put(1L, user(1L));
        final Object notAMap = "not a map";

        // Act
        final boolean equal = this.storage.equals(notAMap);

        // Assert
        assertFalse(equal);
    }

}
