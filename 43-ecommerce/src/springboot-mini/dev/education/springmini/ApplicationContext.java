package dev.education.springmini;

/** The beans of an application, for code that is not itself a bean: a main method or a test. */
public final class ApplicationContext {
    private final BeanFactory beans;

    ApplicationContext(BeanFactory beans) {
        this.beans = beans;
    }

    /** The one bean that can be used where the given class or interface is asked for. */
    public <T> T getBean(Class<T> requiredType) {
        return beans.get(requiredType);
    }
}
