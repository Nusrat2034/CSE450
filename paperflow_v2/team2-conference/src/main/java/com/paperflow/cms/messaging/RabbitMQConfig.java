package com.paperflow.cms.messaging;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.DefaultJackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String IDENTITY_QUEUE = "conference.user.sync";

    @Bean
    public Queue conferenceUserSyncQueue() {
        return new Queue("conference.user.sync", true);
    }

    @Bean
    public TopicExchange identityExchange() {
        return new TopicExchange("identity.exchange");
    }

    @Bean
    public Binding conferenceUserSyncBinding(Queue conferenceUserSyncQueue, TopicExchange identityExchange) {
        // Catches user.created, user.updated, user.deleted from identity-service
        return BindingBuilder.bind(conferenceUserSyncQueue).to(identityExchange).with("user.*");
    }

    @Bean
    public TopicExchange conferenceExchange() {
        return new TopicExchange("conference.exchange");
    }

    @Bean
    public Queue conferenceDeleteRequestsQueue() {
        return new Queue("conference.conference.delete.requests", true);
    }

    @Bean
    public Binding conferenceDeleteRequestsBinding(Queue conferenceDeleteRequestsQueue,
                                                   TopicExchange conferenceExchange) {
        return BindingBuilder.bind(conferenceDeleteRequestsQueue).to(conferenceExchange).with("conference.delete.requested");
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter();
        DefaultJackson2JavaTypeMapper typeMapper = new DefaultJackson2JavaTypeMapper();
        typeMapper.setTrustedPackages("*");
        converter.setJavaTypeMapper(typeMapper);
        return converter;
    }

    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(ConnectionFactory connectionFactory) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(jsonMessageConverter());
        factory.setDefaultRequeueRejected(false);
        return factory;
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        final RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(jsonMessageConverter());
        return rabbitTemplate;
    }
}
