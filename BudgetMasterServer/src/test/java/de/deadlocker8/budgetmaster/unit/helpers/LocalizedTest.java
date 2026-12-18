package de.deadlocker8.budgetmaster.unit.helpers;

import org.junit.jupiter.api.extension.ExtendWith;

import java.lang.annotation.*;

@Documented
@Inherited
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@ExtendWith(LocalizationHelpers.class)
public @interface LocalizedTest
{

}
