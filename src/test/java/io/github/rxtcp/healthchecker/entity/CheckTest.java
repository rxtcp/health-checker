package io.github.rxtcp.healthchecker.entity;

import io.github.rxtcp.healthchecker.domain.CheckType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CheckTest {

    @Test
    @DisplayName("attachProfile: attaches profile, sets type and back reference")
    void attachProfile_shouldAttachProfileAndSetTypeAndBackReference() {
        // Given
        Check check = new Check();
        RestApiProfile profile = new RestApiProfile();
        CheckType type = CheckType.REST_API;

        // When
        RestApiProfile result = check.attachProfile(profile, type);

        // Then
        assertSame(profile, result);
        assertSame(profile, check.getProfile());
        assertSame(check, profile.getCheck());
        assertEquals(type, check.getType());
    }

    @Test
    @DisplayName("Getters and setters: correctly store and return values")
    void gettersAndSetters_shouldWorkCorrectly() {
        // Given
        Check check = new Check();
        Long id = 1L;
        String name = "name";
        String description = "desc";
        boolean enabled = true;
        int runIntervalMin = 15;
        LocalDateTime nextRunAt = LocalDateTime.now();
        CheckType type = CheckType.REST_API;
        RestApiProfile profile = new RestApiProfile();

        // When
        check.setId(id);
        check.setName(name);
        check.setDescription(description);
        check.setEnabled(enabled);
        check.setRunIntervalMin(runIntervalMin);
        check.setNextRunAt(nextRunAt);
        check.setType(type);
        check.setProfile(profile);

        // Then
        assertEquals(id, check.id());
        assertEquals(name, check.getName());
        assertEquals(description, check.getDescription());
        assertTrue(check.isEnabled());
        assertEquals(runIntervalMin, check.getRunIntervalMin());
        assertEquals(nextRunAt, check.getNextRunAt());
        assertEquals(type, check.getType());
        assertSame(profile, check.getProfile());
    }

    @Test
    @DisplayName("equals: same instance -> true")
    void equals_shouldReturnTrue_whenSameInstance() {
        // Given
        Check check = new Check();

        // When
        boolean result = check.equals(check);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("equals: null -> false")
    void equals_shouldReturnFalse_whenOtherIsNull() {
        // Given
        Check check = new Check();

        // When
        boolean result = check.equals(null);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("equals: different class -> false")
    void equals_shouldReturnFalse_whenOtherIsDifferentClass() {
        // Given
        Check check = new Check();
        Object other = new Object();

        // When
        boolean result = check.equals(other);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("equals: both without id -> false")
    void equals_shouldReturnFalse_whenBothIdsAreNull() {
        // Given
        Check first = new Check();
        Check second = new Check();

        // When
        boolean result = first.equals(second);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("equals: equal ids -> true")
    void equals_shouldReturnTrue_whenIdsAreEqual() {
        // Given
        Check first = new Check();
        first.setId(10L);
        Check second = new Check();
        second.setId(10L);

        // When
        boolean result = first.equals(second);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("equals: different ids -> false")
    void equals_shouldReturnFalse_whenIdsAreDifferent() {
        // Given
        Check first = new Check();
        first.setId(10L);
        Check second = new Check();
        second.setId(20L);

        // When
        boolean result = first.equals(second);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("hashCode: based on the actual Hibernate class")
    void hashCode_shouldBeBasedOnHibernateClass() {
        // Given
        Check check = new Check();

        // When
        int result = check.hashCode();

        // Then
        assertEquals(Check.class.hashCode(), result);
    }

    @Test
    @DisplayName("toString: contains main fields and profileId")
    void toString_shouldContainFieldsAndProfileId() {
        // Given
        Check check = new Check();
        check.setId(1L);
        check.setName("n");
        check.setDescription("d");
        check.setEnabled(true);
        check.setRunIntervalMin(5);
        check.setNextRunAt(LocalDateTime.of(2024, 1, 2, 3, 4));
        check.setType(CheckType.REST_API);

        RestApiProfile profile = new RestApiProfile();
        profile.setId(99L);
        check.setProfile(profile);

        // When
        String result = check.toString();

        // Then
        assertNotNull(result);
        assertTrue(result.contains("Check{"));
        assertTrue(result.contains("id=1"));
        assertTrue(result.contains("name='n'"));
        assertTrue(result.contains("description='d'"));
        assertTrue(result.contains("enabled=true"));
        assertTrue(result.contains("runIntervalMin=5"));
        assertTrue(result.contains("type=REST_API"));
        assertTrue(result.contains("profileId=99"));
    }

    @Test
    @DisplayName("toString: correctly handles null profile")
    void toString_shouldHandleNullProfile() {
        // Given
        Check check = new Check();
        check.setId(2L);

        // When
        String result = check.toString();

        // Then
        assertNotNull(result);
        assertTrue(result.contains("id=2"));
        assertTrue(result.contains("profileId=null"));
    }
}
