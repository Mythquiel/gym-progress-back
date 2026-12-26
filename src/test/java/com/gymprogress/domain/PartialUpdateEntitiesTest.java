package com.gymprogress.domain;

import org.hibernate.boot.Metadata;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.mapping.PersistentClass;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The frontend sends partial updates (PUT /api/sets/{id}, /api/workouts/{id}, /api/profile): the service loads the
 * entity, applies the non-null fields and saves it. Without @DynamicUpdate Hibernate writes every column, so two
 * concurrent requests that change different fields overwrite each other with the stale value they read earlier
 * (a set lost its weight when the reps request committed second). With it, only changed columns are in the UPDATE.
 *
 * This builds the real Hibernate mapping (no database needed) and checks what Hibernate will do at runtime, so it
 * also proves the enum/array custom-typed entities still bootstrap with @DynamicUpdate.
 */
class PartialUpdateEntitiesTest {

    private static StandardServiceRegistry registry;
    private static Metadata metadata;

    @BeforeAll
    static void buildMapping() {
        registry = new StandardServiceRegistryBuilder()
                .applySetting("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect")
                .applySetting("hibernate.boot.allow_jdbc_metadata_access", "false")
                .build();
        MetadataSources sources = new MetadataSources(registry);
        for (Class<?> c : new Class<?>[]{SetEntity.class, WorkoutEntity.class, WorkoutExerciseEntity.class,
                UserEntity.class, ExerciseEntity.class, InviteCodeEntity.class}) {
            sources.addAnnotatedClass(c);
        }
        metadata = sources.buildMetadata();
    }

    @AfterAll
    static void close() {
        if (registry != null) StandardServiceRegistryBuilder.destroy(registry);
    }

    private static void assertDynamicUpdate(Class<?> entity) {
        PersistentClass pc = metadata.getEntityBinding(entity.getName());
        assertNotNull(pc, entity.getSimpleName() + " is not mapped");
        assertTrue(pc.useDynamicUpdate(),
                entity.getSimpleName() + " is updated with partial PUTs and must be @DynamicUpdate, "
                        + "otherwise concurrent requests overwrite each other's fields");
    }

    @Test
    void setIsUpdatedColumnByColumn() {
        assertDynamicUpdate(SetEntity.class);
    }

    @Test
    void workoutIsUpdatedColumnByColumn() {
        assertDynamicUpdate(WorkoutEntity.class);
    }

    @Test
    void workoutExerciseIsUpdatedColumnByColumn() {
        assertDynamicUpdate(WorkoutExerciseEntity.class);
    }

    @Test
    void userProfileIsUpdatedColumnByColumn() {
        // UserEntity also has text[] columns (hiddenBodyParts, hiddenEquipment)
        assertDynamicUpdate(UserEntity.class);
    }

    @Test
    void entityWithEnumAndArrayColumnsStillMaps() {
        // ExerciseEntity has the custom enum UserType and text[] columns; mapping must keep building.
        assertNotNull(metadata.getEntityBinding(ExerciseEntity.class.getName()));
    }
}
