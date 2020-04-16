package com.groth.android.videotoserver.helpers;

import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Comparator;
import java.util.function.Function;

/*
 This interface automatically implements the comparable Interface by comparing among all
 fields marked by the annotation ComparableField. The fields must be comparable itself.

 If no sufficient fields are found all elements are regarded as equal.
 */
public interface AutoComparable<T> extends Comparable<T> {


    /* Compare (in somehow arbitrary order among all fields of the class
     * marked by the annotation ComparableField.  */

    @Override
    default int compareTo(T other) {
        Comparator<T> comp = Comparator.comparing(i -> 0);
        Arrays.stream(getClass().getDeclaredFields())
                .filter(field -> field.isAnnotationPresent(ComparableField.class))
                .filter(field -> field.getAnnotation(ComparableField.class).value())
                .forEach(field -> comp.thenComparing(getGetterAsFunction(field)));

        return comp.compare((T) this, other);
    }


    /*
    Returns the getter for the given field as function, if the return type of
    the getter implements the Comparable interface.

    If the getter does not exists, does not follow the name convention `getFieldName` or
    has a return type that is not comparable the `null` function i->null is returned.
     */
    default Function<T, Comparable> getGetterAsFunction(Field field) {
        // Find the correct getter
        for (Method method : getClass().getMethods()) {
            if ((method.getName().startsWith("get")) && (method.getName().length() == (field.getName().length() + 3))) {
                if (method.getName().toLowerCase().endsWith(field.getName().toLowerCase())
                        && Arrays.asList(method.getReturnType().getGenericInterfaces()).contains(Comparable.class)) {
                    return (T ob) -> {
                        try {
                            return (Comparable) method.invoke(ob);
                        } catch (IllegalAccessException | InvocationTargetException e) {
                            Log.e(getClass().getName(), "Error invoking getter of object", e);
                        }
                        return null;
                    };
                }
            }
        }
        return (T ob) -> null;
    }
}
