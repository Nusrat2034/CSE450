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
    public TopicExchange identityExchange() {
        return new TopicExchange("identity.exchange");
    }

    @Bean
    public TopicExchange submissionExchange() {
        return new TopicExchange("submission.exchange");
    }

    @Bean
    public TopicExchange reviewExchange() {
        return new TopicExchange("review.exchange");
    }

    @Bean
    public Queue reviewUserSyncQueue() {
        return new Queue("review.user.sync", true);
    }

    @Bean
    public Queue reviewPaperSyncQueue() {
        return new Queue("review.paper.sync", true);
    }

    @Bean
    public Binding reviewUserSyncBinding(Queue reviewUserSyncQueue, TopicExchange identityExchange) {
        return BindingBuilder.bind(reviewUserSyncQueue).to(identityExchange).with("user.*");
    }

    @Bean
    public Binding reviewPaperSyncBinding(Queue reviewPaperSyncQueue, TopicExchange submissionExchange) {
        // catches paper.submitted and paper.deleted
        return BindingBuilder.bind(reviewPaperSyncQueue).to(submissionExchange).with("paper.*");
    }

    @Bean
    public TopicExchange conferenceExchange() {
        return new TopicExchange("conference.exchange");
    }

    @Bean
    public Queue reviewConferenceSyncQueue() {
        return new Queue("review.conference.sync", true);
    }

    @Bean
    public Binding reviewConferenceSyncBinding(Queue reviewConferenceSyncQueue,
                                               TopicExchange conferenceExchange) {
        return BindingBuilder.bind(reviewConferenceSyncQueue).to(conferenceExchange).with("conference.*");
    }
}
