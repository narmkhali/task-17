package az.iktex.organization.structure.testders.component;

import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.stereotype.Component;

@Component
public class LifecycleLogPostProcessor implements BeanPostProcessor {

    private static final String BASE_PACKAGE = "az.iktex";

    @Override
    public Object postProcessBeforeInitialization(Object bean, String beanName) {
        if (isOurBean(bean)) {
            System.out.println("[BPP] before initialization: " + beanName);
        }
        return bean;
    }

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) {
        if (isOurBean(bean)) {
            System.out.println("[BPP] after initialization: " + beanName);
        }
        return bean;
    }

    private boolean isOurBean(Object bean) {
        return bean.getClass().getPackageName().startsWith(BASE_PACKAGE);
    }
}
