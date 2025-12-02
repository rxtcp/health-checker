package io.github.rxtcp.healthchecker.entity.support;

import io.github.rxtcp.healthchecker.common.contract.Identifiable;
import org.hibernate.proxy.HibernateProxy;
import org.hibernate.proxy.LazyInitializer;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class HibernateEntityUtilTest {

    @Test
    @DisplayName("Utility class constructor is covered via reflection")
    void constructor_shouldBeCallableViaReflection() throws Exception {
        // Given
        Constructor<HibernateEntityUtil> constructor = HibernateEntityUtil.class.getDeclaredConstructor();
        constructor.setAccessible(true);

        // When
        HibernateEntityUtil instance = constructor.newInstance();

        // Then
        assertNotNull(instance);
    }

    @Test
    @DisplayName("idOf: null entity -> null")
    void idOf_shouldReturnNull_whenEntityIsNull() {
        // Given
        Object entity = null;

        // When
        Long id = HibernateEntityUtil.idOf(entity, Long.class);

        // Then
        assertNull(id);
    }

    @Test
    @DisplayName("idOf: Identifiable entity -> its id is returned")
    void idOf_shouldReturnId_whenEntityIsIdentifiable() {
        // Given
        TestEntity entity = new TestEntity(42L);

        // When
        Long id = HibernateEntityUtil.idOf(entity, Long.class);

        // Then
        assertEquals(42L, id);
    }

    @Test
    @DisplayName("idOf: HibernateProxy -> id is taken from LazyInitializer, proxy is not initialized")
    void idOf_shouldReturnId_whenEntityIsHibernateProxy() {
        // Given
        LazyInitializer lazyInitializer = mock(LazyInitializer.class);
        when(lazyInitializer.getIdentifier()).thenReturn(100L);

        HibernateProxy proxy = mock(HibernateProxy.class);
        when(proxy.getHibernateLazyInitializer()).thenReturn(lazyInitializer);

        // When
        Long id = HibernateEntityUtil.idOf(proxy, Long.class);

        // Then
        assertEquals(100L, id);
        verify(proxy).getHibernateLazyInitializer();
        verify(lazyInitializer).getIdentifier();
    }

    @Test
    @DisplayName("idOf: unsupported entity type -> IllegalArgumentException")
    void idOf_shouldThrowIllegalArgumentException_whenEntityTypeIsUnsupported() {
        // Given
        Object entity = new Object();

        // When
        Throwable throwable = assertThrows(
                IllegalArgumentException.class,
                () -> HibernateEntityUtil.idOf(entity, Long.class)
        );

        // Then
        assertTrue(throwable.getMessage().contains("Unsupported entity type"));
    }

    @Test
    @DisplayName("simpleClassName: null -> string \"null\"")
    void simpleClassName_shouldReturnNullString_whenEntityIsNull() {
        // Given
        Object entity = null;

        // When
        String result = HibernateEntityUtil.simpleClassName(entity);

        // Then
        assertEquals("null", result);
    }

    @Test
    @DisplayName("simpleClassName: regular entity -> simple name of its class")
    void simpleClassName_shouldReturnSimpleClassName_whenEntityIsNotNull() {
        // Given
        TestEntity entity = new TestEntity(7L);

        // When
        String result = HibernateEntityUtil.simpleClassName(entity);

        // Then
        assertEquals("TestEntity", result);
    }

    private record TestEntity(Long id) implements Identifiable<Long> {
    }
}
