package mate.academy.lib;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;
import java.util.Map;
import mate.academy.service.FileReaderService;
import mate.academy.service.ProductParser;
import mate.academy.service.ProductService;
import mate.academy.service.impl.FileReaderServiceImpl;
import mate.academy.service.impl.ProductParserImpl;
import mate.academy.service.impl.ProductServiceImpl;

public class Injector {
    private static final Injector injector = new Injector();
    private Map<Class<?>, Object> instances = new HashMap<>();

    public static Injector getInjector() {
        return injector;
    }

    public Object getInstance(Class<?> interfaceClazz) {
        Object classImplementationInstance = null;
        Class<?> clazzImplementation = getImplementationOfInterface(interfaceClazz);
        if (!clazzImplementation.isAnnotationPresent(Component.class)) {
            throw new RuntimeException(
                    "Class " + clazzImplementation.getName() + " is not annotated with @Component");
        }
        Field[] fields = clazzImplementation.getDeclaredFields();
        for (Field field : fields) {
            if (field.isAnnotationPresent(Inject.class)) {
                Object object = getInstance(field.getType());
                classImplementationInstance = createNewInstance(clazzImplementation);
                field.setAccessible(true);
                try {
                    field.set(classImplementationInstance, object);
                } catch (IllegalAccessException e) {
                    throw new RuntimeException("Can't initialize field value. " + "Class: "
                            + clazzImplementation.getName() + ". Field: " + field.getName());
                }
            }
        }
        if (classImplementationInstance == null) {
            classImplementationInstance = createNewInstance(clazzImplementation);
        }
        return classImplementationInstance;
    }

    private Object createNewInstance(Class<?> clazz) {
        if (instances.containsKey(clazz)) {
            return instances.get(clazz);
        }
        try {
            Constructor<?> constructor = clazz.getConstructor();
            Object instance = constructor.newInstance();
            instances.put(clazz, instance);
            return instance;
        } catch (NoSuchMethodException | InvocationTargetException | InstantiationException
                 | IllegalAccessException e) {
            throw new RuntimeException("failed to create object.", e);
        }
    }

    private Class<?> getImplementationOfInterface(Class<?> clazzInterface) {
        Map<Class<?>, Class<?>> classMap = new HashMap<>();
        classMap.put(FileReaderService.class, FileReaderServiceImpl.class);
        classMap.put(ProductService.class, ProductServiceImpl.class);
        classMap.put(ProductParser.class, ProductParserImpl.class);
        return classMap.get(clazzInterface);
    }
}
