package com.zhurakv.gym_crm.infrastructure.repositories.in_memory;

import com.zhurakv.gym_crm.core.models.entities.permission.Permission;
import com.zhurakv.gym_crm.core.models.entities.role.Role;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.permission.InMemoryPermissionRepositoryReader;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.permission.InMemoryPermissionRepositoryWriter;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.zhurakv.gym_crm.infrastructure.repositories.in_memory.EntityFixtures.permission;
import static org.junit.jupiter.api.Assertions.*;

class InMemoryRepositoryTest extends InMemoryRepositoryTestSupport {

    private final InMemoryRepository.Storage<Long, Permission> storage = new InMemoryRepository.Storage<>();

    @Test
    void repositoriesOfSameEntityTypeShareStorage() {
        // Arrange
        final InMemoryPermissionRepositoryReader reader = new InMemoryPermissionRepositoryReader();
        final InMemoryPermissionRepositoryWriter writer = new InMemoryPermissionRepositoryWriter();
        final InMemoryPermissionRepositoryReader anotherReader = new InMemoryPermissionRepositoryReader();

        // Act
        final InMemoryRepository.Storage<Long, Permission> readerStorage = reader.storage();
        final InMemoryRepository.Storage<Long, Permission> writerStorage = writer.storage();
        final InMemoryRepository.Storage<Long, Permission> anotherReaderStorage = anotherReader.storage();

        // Assert
        assertSame(readerStorage, writerStorage);
        assertSame(readerStorage, anotherReaderStorage);
    }

    @Test
    void repositoriesOfDifferentEntityTypesUseSeparateStorages() {
        // Arrange
        final InMemoryPermissionRepositoryReader reader = new InMemoryPermissionRepositoryReader();

        // Act
        final InMemoryRepository.Storage<Long, Permission> permissionStorage = reader.storage();
        final InMemoryRepository.Storage<Long, Role> roleStorage = reader.storage(Role.class);

        // Assert
        assertNotSame(permissionStorage, roleStorage);
    }

    @Test
    void putReturnsNullWhenKeyIsAbsent() {
        // Arrange
        final Permission value = permission(1L);

        // Act
        final Permission previous = this.storage.put(1L, value);

        // Assert
        assertNull(previous);
    }

    @Test
    void putReplacesValueAndReturnsPreviousValueWhenKeyExists() {
        // Arrange
        final Permission first = permission(1L);
        final Permission second = permission(1L);
        this.storage.put(1L, first);

        // Act
        final Permission previous = this.storage.put(1L, second);

        // Assert
        assertSame(first, previous);
        assertSame(second, this.storage.get(1L));
        assertEquals(1, this.storage.size());
    }

    @Test
    void putThrowsNullPointerExceptionAndStoresNothingWhenKeyIsNull() {
        // Arrange
        final Permission value = permission(1L);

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
        final Permission existing = permission(1L);
        this.storage.put(1L, existing);
        final Permission candidate = permission(1L);

        // Act
        final Permission result = this.storage.putIfAbsent(1L, candidate);

        // Assert
        assertSame(existing, result);
        assertSame(existing, this.storage.get(1L));
    }

    @Test
    void putIfAbsentReturnsNullAndStoresValueWhenKeyIsAbsent() {
        // Arrange
        final Permission value = permission(1L);

        // Act
        final Permission result = this.storage.putIfAbsent(1L, value);

        // Assert
        assertNull(result);
        assertSame(value, this.storage.get(1L));
    }

    @Test
    void replaceReturnsNullAndDoesNotInsertWhenKeyIsAbsent() {
        // Arrange
        final Permission value = permission(1L);

        // Act
        final Permission previous = this.storage.replace(1L, value);

        // Assert
        assertNull(previous);
        assertFalse(this.storage.containsKey(1L));
    }

    @Test
    void replaceReturnsPreviousValueAndStoresReplacementWhenKeyExists() {
        // Arrange
        final Permission original = permission(1L);
        final Permission replacement = permission(1L);
        this.storage.put(1L, original);

        // Act
        final Permission previous = this.storage.replace(1L, replacement);

        // Assert
        assertSame(original, previous);
        assertSame(replacement, this.storage.get(1L));
    }

    @Test
    void conditionalReplaceReturnsFalseAndKeepsValueWhenOldValueDoesNotMatch() {
        // Arrange
        final Permission original = permission(1L);
        final Permission replacement = permission(1L);
        final Permission nonMatchingOldValue = permission(2L);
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
        final Permission original = permission(1L);
        final Permission replacement = permission(1L);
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
        final Permission value = permission(1L);
        this.storage.put(1L, value);

        // Act
        final Permission removed = this.storage.remove(1L);

        // Assert
        assertSame(value, removed);
        assertTrue(this.storage.isEmpty());
        assertTrue(this.storage.keySet().isEmpty());
    }

    @Test
    void removeReturnsNullWhenKeyWasAlreadyRemoved() {
        // Arrange
        this.storage.put(1L, permission(1L));
        this.storage.remove(1L);

        // Act
        final Permission removed = this.storage.remove(1L);

        // Assert
        assertNull(removed);
        assertTrue(this.storage.isEmpty());
        assertTrue(this.storage.keySet().isEmpty());
    }

    @Test
    void conditionalRemoveReturnsFalseAndKeepsEntryWhenValueDoesNotMatch() {
        // Arrange
        this.storage.put(1L, permission(1L));
        final Permission nonMatchingValue = permission(2L);

        // Act
        final boolean removed = this.storage.remove(1L, nonMatchingValue);

        // Assert
        assertFalse(removed);
        assertTrue(this.storage.containsKey(1L));
    }

    @Test
    void conditionalRemoveReturnsTrueAndRemovesEntryWhenValueMatches() {
        // Arrange
        final Permission value = permission(1L);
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
        this.storage.putAll(Map.of(1L, permission(1L), 2L, permission(2L)));

        // Act
        this.storage.clear();

        // Assert
        assertTrue(this.storage.isEmpty());
        assertTrue(this.storage.values().isEmpty());
    }

    @Test
    void keySetFollowsWriteOrder() {
        // Arrange
        this.storage.put(3L, permission(3L));
        this.storage.put(1L, permission(1L));
        this.storage.put(2L, permission(2L));

        // Act
        final List<Long> keys = List.copyOf(this.storage.keySet());

        // Assert
        assertEquals(List.of(3L, 1L, 2L), keys);
    }

    @Test
    void putOfExistingKeyMovesEntryToEndOfWriteOrder() {
        // Arrange
        final Permission first = permission(1L);
        final Permission second = permission(2L);
        final Permission third = permission(3L);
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
        this.storage.put(1L, permission(1L));

        // Act
        assertThrows(UnsupportedOperationException.class, () -> this.storage.keySet().clear());

        // Assert
        assertEquals(1, this.storage.size());
    }

    @Test
    void valuesViewIsUnmodifiable() {
        // Arrange
        this.storage.put(1L, permission(1L));

        // Act
        assertThrows(UnsupportedOperationException.class, () -> this.storage.values().clear());

        // Assert
        assertEquals(1, this.storage.size());
    }

    @Test
    void entrySetViewIsUnmodifiable() {
        // Arrange
        this.storage.put(1L, permission(1L));

        // Act
        assertThrows(UnsupportedOperationException.class, () -> this.storage.entrySet().clear());

        // Assert
        assertEquals(1, this.storage.size());
    }

    @Test
    void containsValueReturnsTrueForStoredEntity() {
        // Arrange
        final Permission value = permission(1L);
        this.storage.put(1L, value);

        // Act
        final boolean contains = this.storage.containsValue(value);

        // Assert
        assertTrue(contains);
    }

    @Test
    void containsValueReturnsFalseForEntityThatIsNotStored() {
        // Arrange
        this.storage.put(1L, permission(1L));
        final Permission notStored = permission(2L);

        // Act
        final boolean contains = this.storage.containsValue(notStored);

        // Assert
        assertFalse(contains);
    }

    @Test
    void storageAndMapWithSameEntriesAreEqualInBothDirectionsAndHaveSameHashCode() {
        // Arrange
        final Permission value = permission(1L);
        this.storage.put(1L, value);
        final Map<Long, Permission> sameEntries = new HashMap<>(Map.of(1L, value));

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
        this.storage.put(1L, permission(1L));
        final Map<Long, Permission> emptyMap = Map.of();

        // Act
        final boolean equal = this.storage.equals(emptyMap);

        // Assert
        assertFalse(equal);
    }

    @Test
    void storageIsNotEqualToObjectThatIsNotMap() {
        // Arrange
        this.storage.put(1L, permission(1L));
        final Object notAMap = "not a map";

        // Act
        final boolean equal = this.storage.equals(notAMap);

        // Assert
        assertFalse(equal);
    }

}
