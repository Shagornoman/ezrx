package com.example.ezrx.config;

import org.springframework.amqp.core.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    @Value("${app.exchange}")
    private String exchangeName;

    @Value("${app.queue.sales}")
    private String salesQueueName;

    @Value("${app.queue.log}")
    private String logQueueName;

    @Value("${app.queue.customer}")
    private String customerQueueName;

    @Value("${app.queue.upload}")
    private String uploadQueueName;

    @Bean
    public TopicExchange reportExchange() {
        return new TopicExchange(exchangeName, true, false);
    }

    @Bean
    public Queue salesQueue() {
        return QueueBuilder.durable(salesQueueName).build();
    }

    @Bean
    public Queue logQueue() {
        return QueueBuilder.durable(logQueueName).build();
    }

    @Bean
    public Queue customerQueue() {
        return QueueBuilder.durable(customerQueueName).build();
    }

    @Bean
    public Queue uploadQueue() {
        return QueueBuilder.durable(uploadQueueName).build();
    }

    @Bean
    public Binding salesBinding(Queue salesQueue, TopicExchange reportExchange) {
        return BindingBuilder.bind(salesQueue)
                .to(reportExchange)
                .with("report.sales.*");
    }

    @Bean
    public Binding logBinding(Queue logQueue, TopicExchange reportExchange) {
        return BindingBuilder.bind(logQueue)
                .to(reportExchange)
                .with("report.log.*");
    }

    @Bean
    public Binding customerBinding(Queue customerQueue, TopicExchange reportExchange) {
        return BindingBuilder.bind(customerQueue)
                .to(reportExchange)
                .with("report.customer.*");
    }

    @Bean
    public Binding uploadBinding(Queue uploadQueue, TopicExchange reportExchange) {
        return BindingBuilder.bind(uploadQueue)
                .to(reportExchange)
                .with("report.upload.*");
    }
}
