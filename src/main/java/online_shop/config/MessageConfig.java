package online_shop.config;

import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

@Configuration
public class MessageConfig {

        @Bean
        public MessageSource messageSource() {
            ResourceBundleMessageSource messageSource =
                    new ResourceBundleMessageSource();

            messageSource.setBasename("messages");
            messageSource.setDefaultEncoding("UTF-8");
            messageSource.setFallbackToSystemLocale(false);

            return messageSource;
        }

        @Bean
        public LocalValidatorFactoryBean validator(
                MessageSource messageSource) {

            LocalValidatorFactoryBean validator =
                    new LocalValidatorFactoryBean();

            validator.setValidationMessageSource(messageSource);

            return validator;
        }
    }

