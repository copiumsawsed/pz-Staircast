package pzmod.staircast;

import java.lang.reflect.Field;

public final class ClassField {
    private final Field field;

    public ClassField(Class<?> clazz, String name) {
        this.field = resolve(clazz, name);
    }

    public boolean exists() {
        return field != null;
    }

    @SuppressWarnings("unchecked")
    public <T> T get(Object instance, T defaultValue) {
        try {
            return field == null ? defaultValue : (T) field.get(instance);
        } catch (Exception ignore) {
            return defaultValue;
        }
    }

    public <T> T get(T defaultValue) {
        return get(null, defaultValue);
    }

    public boolean getBoolean(Object instance, boolean defaultValue) {
        try {
            return field == null ? defaultValue : field.getBoolean(instance);
        } catch (Exception ignore) {
            return defaultValue;
        }
    }

    public boolean getBoolean(boolean defaultValue) {
        return getBoolean(null, defaultValue);
    }

    public boolean setFloat(Object instance, float value) {
        try {
            if (field != null) {
                field.setFloat(instance, value);
                return true;
            }
        } catch (Exception ignore) {
        }
        return false;
    }

    private static Field resolve(Class<?> clazz, String name) {
        for (Class<?> c = clazz; c != null; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(name);
                f.trySetAccessible();
                return f;
            } catch (NoSuchFieldException ignore) {
            }
        }
        return null;
    }
}
