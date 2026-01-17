package org.learn.config;

import org.learn.BeanDefinition;
import org.learn.annotations.MyAutowired;
import org.learn.annotations.MyService;

import java.io.File;
import java.lang.reflect.Field;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.*;

/**
 * The core IoC (Inversion of Control) container for MiniSpring.
 * Responsible for scanning, managing bean definitions, and handling dependency
 * injection.
 */
public class MiniSpring {

    // Cache for singleton bean instances (Map of Class type to Instance)
    private final Map<Class<?>, Object> beans = new HashMap<>();

    // Map of Class type to its metadata (BeanDefinition)
    private final Map<Class<?>, BeanDefinition> definitions = new HashMap<>();

    /**
     * Initializes the container by scanning the given package for beans
     * and pre-instantiating singletons.
     */
    public void start(String packagePath) {
        try {
            System.out.println(">>> MiniSpring: Starting Scan...");

            // 1. Scan for classes and create BeanDefinitions
            getPackagePathFiles(packagePath);

            System.out.println(">>> MiniSpring: Found " + definitions.size() + " bean definitions.");

            // 2. Pre-instantiate singleton beans
            for (Class<?> clazz : definitions.keySet()) {
                BeanDefinition def = definitions.get(clazz);

                if ("singleton".equals(def.getScope())) {
                    getBean(clazz);
                }
            }

            System.out.println(">>> MiniSpring: Context initialized. " + beans.size() + " singletons active.");

        } catch (Exception e) {
            System.err.println("!!! MiniSpring: Failed to start !!!");
            e.printStackTrace();
        }
    }

    /**
     * Scans the specified package for classes annotated with @MyService
     * and registers them in the definitions map.
     */
    public void getPackagePathFiles(String packagePath) {
        final String absPackagePath = packagePath.replace(".", "/");
        URL url = Thread.currentThread().getContextClassLoader().getResource(absPackagePath);

        try {
            if (url == null)
                return;

            File directory = new File(url.toURI());
            if (directory.listFiles() != null) {
                List<File> files = Arrays.stream(Objects.requireNonNull(directory.listFiles())).toList();

                files.forEach(file -> {
                    try {
                        if (file.isDirectory())
                            return;

                        // Load class from file name
                        Class<?> clazz = Class.forName(packagePath + "." + file.getName().replace(".class", ""));

                        // If it's a service, create a BeanDefinition
                        if (clazz.isAnnotationPresent(MyService.class)) {
                            MyService annotation = clazz.getAnnotation(MyService.class);
                            String scope = annotation.scope();

                            BeanDefinition def = new BeanDefinition();
                            def.setBeanClass(clazz);
                            def.setScope(scope);

                            definitions.put(clazz, def);
                        }

                    } catch (ClassNotFoundException e) {
                        throw new RuntimeException(e);
                    }
                });
            }

        } catch (URISyntaxException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Scans fields of a bean for @MyAutowired and injects required dependencies.
     */
    private void injectDependencies(Object bean) throws Exception {
        Field[] fields = bean.getClass().getDeclaredFields();

        for (Field field : fields) {
            if (field.isAnnotationPresent(MyAutowired.class)) {
                Class<?> typeToInject = field.getType();

                // Recursively get or create the dependency bean
                Object dependency = getBean(typeToInject);

                // Set private field accessible to perform injection
                field.setAccessible(true);
                field.set(bean, dependency);
            }
        }
    }

    /**
     * Retrieves a bean instance from the container.
     * For singletons, it returns a cached instance; for prototypes, it creates a
     * new one.
     */
    @SuppressWarnings("unchecked")
    public <T> T getBean(Class<T> clazz) throws Exception {
        BeanDefinition def = definitions.get(clazz);

        if (def == null) {
            throw new RuntimeException("No bean found for: " + clazz.getName());
        }

        // Return existing instance if it's a singleton and already created
        if ("singleton".equals(def.getScope()) && beans.containsKey(clazz)) {
            return (T) beans.get(clazz);
        }

        // Create new instance using reflection
        T bean = (T) clazz.getDeclaredConstructor().newInstance();

        // Perform dependency injection
        injectDependencies(bean);

        // Cache the instance if it's a singleton
        if ("singleton".equals(def.getScope())) {
            beans.put(clazz, bean);
        }

        return bean;
    }

}