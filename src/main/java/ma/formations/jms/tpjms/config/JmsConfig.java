package ma.formations.jms.tpjms.config;


import jakarta.jms.ConnectionFactory;
//import org.springframework.boot.autoconfigure.jms.DefaultJmsListenerContainerFactoryConfigurer;
import org.springframework.boot.jms.autoconfigure.DefaultJmsListenerContainerFactoryConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jms.config.DefaultJmsListenerContainerFactory;
import org.springframework.jms.core.JmsTemplate;
//import org.springframework.jms.support.converter.MappingJackson2MessageConverter;
//import org.springframework.jms.support.converter.MappingJackson2MessageConverter;
import org.springframework.jms.support.converter.JacksonJsonMessageConverter;
import org.springframework.jms.support.converter.MessageConverter;
import org.springframework.jms.support.converter.MessageType;

@Configuration
public class JmsConfig {

    /**
     * Convertisseur JSON. Spring Boot le détecte automatiquement
     * et l'applique au JmsTemplate et aux listeners par défaut.
     */
    @Bean
    public MessageConverter jacksonJmsMessageConverter() {
        //MappingJackson2MessageConverter converter = new MappingJackson2MessageConverter();
        JacksonJsonMessageConverter converter = new
                JacksonJsonMessageConverter();
        converter.setTargetType(MessageType.TEXT);      // le message est un TextMessage (JSON)
        converter.setTypeIdPropertyName("_type");       // propriété JMS qui indique la classe d'origine
        return converter;
    }

    /**
     * JmsTemplate dédié aux queue.
     */
    @Bean
    public JmsTemplate queueJmsTemplate(ConnectionFactory
                                                connectionFactory,
                                        MessageConverter
                                                messageConverter) {
        JmsTemplate template = new JmsTemplate(connectionFactory);
        template.setMessageConverter(messageConverter);
        return template;
    }

/**
 * JmsTemplate dédié aux TOPICS.
 * Le JmsTemplate par défaut cible les queues ;
 setPubSubDomain(true) bascule en mode topic.
 */
@Bean
public JmsTemplate topicJmsTemplate(ConnectionFactory
                                            connectionFactory,
                                    MessageConverter
                                            messageConverter) {
    JmsTemplate template = new JmsTemplate(connectionFactory);
    template.setPubSubDomain(true);
    template.setMessageConverter(messageConverter);
    return template;
}

    /**
     * Factory de listeners pour les TOPICS.
     * La factory par défaut (auto-configurée par Boot) écoute les
     queues.
     */
    @Bean
    public DefaultJmsListenerContainerFactory topicListenerFactory(
            ConnectionFactory connectionFactory,
            DefaultJmsListenerContainerFactoryConfigurer configurer)
    {
        DefaultJmsListenerContainerFactory factory = new
                DefaultJmsListenerContainerFactory();
        configurer.configure(factory, connectionFactory); // reprend les propriétés spring.jms.*
            factory.setPubSubDomain(true);
        return factory;
    }
}
