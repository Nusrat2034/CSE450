package com.paperflow.cms.messaging;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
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

    @Bean
    public MessageConverter jsonMessageConverter() {
        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter();
        DefaultJackson2JavaTypeMapper typeMapper = new DefaultJackson2JavaTypeMapper();
        typeMapper.setTrustedPackages("*");
        converter.setJavaTypeMapper(typeMapper);
        return converter;
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        final RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(jsonMessageConverter());
        return rabbitTemplate;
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
    public TopicExchange submissionExchange() {
        return new TopicExchange("submission.exchange");
    }

    @Bean
    public TopicExchange identityExchange() {
        return new TopicExchange("identity.exchange");
    }

    @Bean
    public Queue submissionUserSyncQueue() {
        return new Queue("submission.user.sync", true);
    }

    @Bean
    public Binding submissionUserSyncBinding(Queue submissionUserSyncQueue, TopicExchange identityExchange) {
        return BindingBuilder.bind(submissionUserSyncQueue).to(identityExchange).with("user.*");
    }

    @Bean
    public TopicExchange conferenceExchange() {
        return new TopicExchange("conference.exchange");
    }

    @Bean
    public Queue submissionConferenceSyncQueue() {
        return new Queue("submission.conference.sync", true);
    }

    @Bean
    public Binding submissionConferenceSyncBinding(Queue submissionConferenceSyncQueue,
                                                   TopicExchange conferenceExchange) {
        return BindingBuilder.bind(submissionConferenceSyncQueue).to(conferenceExchange).with("conference.*");
    }

    @Bean
    public Queue paperDeleteRequestsQueue() {
        return new Queue("submission.paper.delete.requests", true);
    }

    @Bean
    public Binding paperDeleteRequestsBinding(Queue paperDeleteRequestsQueue,
                                              TopicExchange submissionExchange) {
        return BindingBuilder.bind(paperDeleteRequestsQueue).to(submissionExchange).with("paper.delete.requested");
    }
}
