package org.learn;

/**
 * Represents the metadata of a bean managed by the MiniSpring container.
 * It stores information about the bean's class type and its lifecycle scope.
 */
public class BeanDefinition {
    private Class<?> beanClass;
    private String scope; // e.g., "singleton" or "prototype"

    public Class<?> getBeanClass() {
        return beanClass;
    }

    public void setBeanClass(Class<?> beanClass) {
        this.beanClass = beanClass;
    }

    public String getScope() {
        return scope;
    }

    public void setScope(String scope) {
        this.scope = scope;
    }
}