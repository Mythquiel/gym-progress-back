package com.gymprogress.app;

import org.junit.jupiter.api.Test;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * spring.jpa.open-in-view=false, so a WorkoutService method that runs outside a transaction fails with
 * LazyInitializationException as soon as it touches a lazy association. That broke updating and deleting
 * sets, finishing a workout and listing workouts. Guard against it coming back.
 */
class WorkoutServiceTransactionTest {

    @Test
    void everyPublicMethodRunsInATransaction() {
        boolean classLevel = WorkoutService.class.isAnnotationPresent(Transactional.class);
        for (Method m : WorkoutService.class.getDeclaredMethods()) {
            if (!Modifier.isPublic(m.getModifiers())) continue;
            assertTrue(classLevel || m.isAnnotationPresent(Transactional.class),
                    m.getName() + " must be @Transactional");
        }
    }
}
