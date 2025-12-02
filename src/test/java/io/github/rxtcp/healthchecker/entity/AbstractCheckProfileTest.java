package io.github.rxtcp.healthchecker.entity;

import io.github.rxtcp.healthchecker.domain.CheckType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AbstractCheckProfileTest {

    @Test
    @DisplayName("Getters and setters: correctly store id, type and check")
    void gettersAndSetters_shouldWorkCorrectly() {
        // Given
        TestProfile profile = new TestProfile();
        Check check = new Check();
        check.setId(1L);
        CheckType type = CheckType.REST_API;

        // When
        profile.setId(10L);
        profile.setType(type);
        profile.setCheck(check);

        // Then
        assertEquals(10L, profile.id());
        assertEquals(type, profile.getType());
        assertSame(check, profile.getCheck());
    }

    @Test
    @DisplayName("equals: same instance -> true")
    void equals_shouldReturnTrue_whenSameInstance() {
        // Given
        TestProfile profile = new TestProfile();

        // When
        boolean result = profile.equals(profile);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("equals: null -> false")
    void equals_shouldReturnFalse_whenOtherIsNull() {
        // Given
        TestProfile profile = new TestProfile();

        // When
        boolean result = profile.equals(null);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("equals: different subclass -> false (different Hibernate classes)")
    void equals_shouldReturnFalse_whenOtherIsDifferentSubclass() {
        // Given
        TestProfile first = new TestProfile();
        OtherProfile second = new OtherProfile();
        first.setId(1L);
        second.setId(1L);

        // When
        boolean result = first.equals(second);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("equals: both without id -> false")
    void equals_shouldReturnFalse_whenBothIdsAreNull() {
        // Given
        TestProfile first = new TestProfile();
        TestProfile second = new TestProfile();

        // When
        boolean result = first.equals(second);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("equals: equal ids -> true")
    void equals_shouldReturnTrue_whenIdsAreEqual() {
        // Given
        TestProfile first = new TestProfile();
        first.setId(5L);
        TestProfile second = new TestProfile();
        second.setId(5L);

        // When
        boolean result = first.equals(second);

        // Then
        assertTrue(result);
    }

    @Test
    @DisplayName("equals: different ids -> false")
    void equals_shouldReturnFalse_whenIdsAreDifferent() {
        // Given
        TestProfile first = new TestProfile();
        first.setId(5L);
        TestProfile second = new TestProfile();
        second.setId(6L);

        // When
        boolean result = first.equals(second);

        // Then
        assertFalse(result);
    }

    @Test
    @DisplayName("hashCode: based on the actual Hibernate class")
    void hashCode_shouldBeBasedOnHibernateClass() {
        // Given
        TestProfile profile = new TestProfile();

        // When
        int result = profile.hashCode();

        // Then
        assertEquals(TestProfile.class.hashCode(), result);
    }

    @Test
    @DisplayName("toString: contains simpleClassName, id, type and checkId")
    void toString_shouldContainSimpleClassNameIdTypeAndCheckId() {
        // Given
        TestProfile profile = new TestProfile();
        profile.setId(10L);
        profile.setType(CheckType.REST_API);
        Check check = new Check();
        check.setId(3L);
        profile.setCheck(check);

        // When
        String result = profile.toString();

        // Then
        assertNotNull(result);
        assertTrue(result.startsWith("TestProfile{"));
        assertTrue(result.contains("id=10"));
        assertTrue(result.contains("type=REST_API"));
        assertTrue(result.contains("checkId=3"));
    }

    @Test
    @DisplayName("toString: correctly handles null check")
    void toString_shouldHandleNullCheck() {
        // Given
        TestProfile profile = new TestProfile();
        profile.setId(11L);
        profile.setType(CheckType.REST_API);

        // When
        String result = profile.toString();

        // Then
        assertNotNull(result);
        assertTrue(result.contains("id=11"));
        assertTrue(result.contains("checkId=null"));
    }

    // Test subclass for checking equals/hashCode/toString
    private static class TestProfile extends AbstractCheckProfile {
    }

    // Second subclass to test the "different classes" branch in equals
    private static class OtherProfile extends AbstractCheckProfile {
    }
}
