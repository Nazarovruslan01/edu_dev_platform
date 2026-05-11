package com.alanyaholidays.edu.platform.entity;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;

class EntityGetterSetterTest {

    private static final List<Class<?>> ENTITIES = List.of(
        User.class, Course.class, Lesson.class, Quiz.class,
        Question.class, AnswerOption.class, Assignment.class,
        Submission.class, Progress.class
    );

    @Test
    void allGettersAndSetters_shouldWork() throws Exception {
        for (Class<?> clazz : ENTITIES) {
            Object instance = instantiate(clazz);
            for (Method setter : findSetters(clazz)) {
                Method getter = findMatchingGetter(clazz, setter);
                if (getter == null) continue;

                Object value = sampleValue(setter.getParameterTypes()[0]);
                setter.invoke(instance, value);
                Object retrieved = getter.invoke(instance);

                assertThat(retrieved)
                    .as("%s.%s() should return set value", clazz.getSimpleName(), getter.getName())
                    .isEqualTo(value);
            }
        }
    }

    private Object instantiate(Class<?> clazz) throws Exception {
        try {
            Method builderMethod = clazz.getMethod("builder");
            Object builder = builderMethod.invoke(null);
            return builder.getClass().getMethod("build").invoke(builder);
        } catch (NoSuchMethodException e) {
            return clazz.getDeclaredConstructor().newInstance();
        }
    }

    private List<Method> findSetters(Class<?> clazz) {
        List<Method> setters = new ArrayList<>();
        for (Method m : clazz.getMethods()) {
            if (m.getName().startsWith("set") && m.getParameterCount() == 1
                && !m.getDeclaringClass().equals(Object.class)) {
                setters.add(m);
            }
        }
        return setters;
    }

    private Method findMatchingGetter(Class<?> clazz, Method setter) {
        String fieldName = setter.getName().substring(3);
        Class<?> paramType = setter.getParameterTypes()[0];
        String prefix = (paramType == boolean.class || paramType == Boolean.class) ? "is" : "get";
        String getterName = prefix + fieldName;
        try {
            return clazz.getMethod(getterName);
        } catch (NoSuchMethodException e) {
            return null;
        }
    }

    private Object sampleValue(Class<?> type) {
        if (type == String.class) return "test-value";
        if (type == int.class || type == Integer.class) return 42;
        if (type == long.class || type == Long.class) return 99L;
        if (type == boolean.class || type == Boolean.class) return true;
        if (type == UUID.class) return UUID.randomUUID();
        if (type == List.class) return new ArrayList<>();
        if (type == User.class) return User.builder().email("a@b.com").password("p").firstName("F").lastName("L").build();
        if (type == Course.class) return Course.builder().title("C").build();
        if (type == Lesson.class) return Lesson.builder().title("L").build();
        if (type == Assignment.class) return Assignment.builder().title("A").build();
        if (type == Quiz.class) return Quiz.builder().title("Q").build();
        if (type == Question.class) return Question.builder().text("Q").build();
        if (type == AnswerOption.class) return AnswerOption.builder().text("O").build();
        if (type == Submission.class) return Submission.builder().code("c").build();
        if (type == Progress.class) return Progress.builder().isCompleted(true).build();
        if (type == Integer.class) return 42;
        if (type.isEnum()) return type.getEnumConstants()[0];
        if (type == java.time.LocalDateTime.class) return java.time.LocalDateTime.now();
        return null;
    }
}
