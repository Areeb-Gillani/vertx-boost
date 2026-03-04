package io.github.areebgillani.boost.aspects;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a class for automatic EventBus codec registration.
 * Annotated classes must implement {@link java.io.Serializable}
 * as the codec uses Java serialization for wire encoding.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface DTO {
}
