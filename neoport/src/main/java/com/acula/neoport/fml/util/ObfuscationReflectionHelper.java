package com.acula.neoport.fml.util;

import java.lang.reflect.Method;

public final class ObfuscationReflectionHelper {
    private ObfuscationReflectionHelper() {}

    public static <T, E> Method findMethod(Class<? super T> clazz, String name, Class<?>... parameterTypes) {
        try {
            Method method = clazz.getDeclaredMethod(name, parameterTypes);
            method.setAccessible(true);
            return method;
        } catch (NoSuchMethodException e) {
            throw new RuntimeException("Cannot find method " + name + " in " + clazz, e);
        }
    }
}
