package dev.xhyrom.neoport.fml.util;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.MappingResolver;

import java.lang.reflect.Method;
import java.util.LinkedHashSet;
import java.util.Set;

public final class ObfuscationReflectionHelper {
    private ObfuscationReflectionHelper() {}

    public static <T, E> Method findMethod(Class<? super T> clazz, String name, Class<?>... parameterTypes) {
        Method method = findMethodInHierarchy(clazz, name, parameterTypes);
        if (method != null) return method;

        MappingResolver resolver = FabricLoader.getInstance().getMappingResolver();
        if (!"named".equals(resolver.getCurrentRuntimeNamespace())) {
            Set<Class<?>> returnTypes = new LinkedHashSet<>();
            for (Class<?> current = clazz; current != null; current = current.getSuperclass()) {
                for (Method candidate : current.getDeclaredMethods()) {
                    if (sameParameters(candidate.getParameterTypes(), parameterTypes)) {
                        returnTypes.add(candidate.getReturnType());
                    }
                }
            }
            for (Class<?> returnType : returnTypes) {
                method = findMappedMethod(resolver, clazz, name, returnType, parameterTypes);
                if (method != null) return method;
            }
        }
        throw failure(clazz, name);
    }

    public static <T, E> Method findMethodWithReturnType(Class<? super T> clazz, String name, Class<?> returnType, Class<?>... parameterTypes) {
        Method method = findMethodInHierarchy(clazz, name, parameterTypes);
        if (method != null) return method;

        MappingResolver resolver = FabricLoader.getInstance().getMappingResolver();
        if (!"named".equals(resolver.getCurrentRuntimeNamespace())) {
            method = findMappedMethod(resolver, clazz, name, returnType, parameterTypes);
            if (method != null) return method;
        }
        throw failure(clazz, name);
    }

    private static Method findMappedMethod(MappingResolver resolver, Class<?> clazz, String name, Class<?> returnType, Class<?>[] parameterTypes) {
        String descriptor = descriptor(resolver, returnType, parameterTypes);
        for (Class<?> current = clazz; current != null && current != Object.class; current = current.getSuperclass()) {
            String namedOwner = resolver.unmapClassName("named", current.getName());
            String mappedName = resolver.mapMethodName("named", namedOwner, name, descriptor);
            if (mappedName.equals(name)) continue;
            Method method = findMethodInHierarchy(clazz, mappedName, parameterTypes);
            if (method != null) return method;
        }
        return null;
    }

    private static Method findMethodInHierarchy(Class<?> clazz, String name, Class<?>[] parameterTypes) {
        for (Class<?> current = clazz; current != null; current = current.getSuperclass()) {
            try {
                Method method = current.getDeclaredMethod(name, parameterTypes);
                method.setAccessible(true);
                return method;
            } catch (NoSuchMethodException ignored) {
            }
        }
        return null;
    }

    private static boolean sameParameters(Class<?>[] first, Class<?>[] second) {
        if (first.length != second.length) return false;
        for (int i = 0; i < first.length; i++) {
            if (first[i] != second[i]) return false;
        }
        return true;
    }

    private static RuntimeException failure(Class<?> clazz, String name) {
        return new RuntimeException("Cannot find method " + name + " in " + clazz, new NoSuchMethodException(clazz.getName() + "." + name));
    }

    private static String descriptor(MappingResolver resolver, Class<?> returnType, Class<?>[] parameterTypes) {
        StringBuilder builder = new StringBuilder("(");
        for (Class<?> parameterType : parameterTypes) {
            appendDescriptor(builder, resolver, parameterType);
        }
        builder.append(')');
        appendDescriptor(builder, resolver, returnType);
        return builder.toString();
    }

    private static void appendDescriptor(StringBuilder builder, MappingResolver resolver, Class<?> type) {
        if (type.isPrimitive()) {
            builder.append(primitiveDescriptor(type));
        } else if (type.isArray()) {
            builder.append('[');
            appendDescriptor(builder, resolver, type.getComponentType());
        } else {
            String named = resolver.unmapClassName("named", type.getName());
            builder.append('L').append(named.replace('.', '/')).append(';');
        }
    }

    private static char primitiveDescriptor(Class<?> type) {
        if (type == void.class) return 'V';
        if (type == boolean.class) return 'Z';
        if (type == byte.class) return 'B';
        if (type == char.class) return 'C';
        if (type == short.class) return 'S';
        if (type == int.class) return 'I';
        if (type == long.class) return 'J';
        if (type == float.class) return 'F';
        if (type == double.class) return 'D';
        throw new IllegalArgumentException("Not a primitive type: " + type);
    }
}
