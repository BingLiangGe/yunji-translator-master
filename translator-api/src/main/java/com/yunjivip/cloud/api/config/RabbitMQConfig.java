package com.yunjivip.cloud.api.config;

import com.yunjivip.cloud.core.enums.QueueEnum;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.SerializerMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;


/**
 * @author snh
 * @description: TODO
 * @date 2022/2/10
 */
@Configuration
public class RabbitMQConfig {

    /**
     * 测试工作队列
     */
    /*@Bean
    public Queue workQueue(){
        return new Queue("worker_queue",true,false,false);
    }*/

    /**
     * 翻译提供者队列
     * @return
     */
    @Bean
    public Queue transProviderQueue(){
        return QueueBuilder.durable(QueueEnum.PROVIDER.getQueueName())
                .withArgument("x-dead-letter-exchange",QueueEnum.PROVIDER_DLX.getExchangeName())//设置死信队列交换器
                .withArgument("x-message-ttl",10*1000)
                .withArgument("x-dead-letter-routing-key",QueueEnum.PROVIDER_DLX.getRoutingKey()).build();//绑定死信队列路由key
//        return new Queue(QueueEnum.PROVIDER.getQueueName(),true,false,false);
    }


    /**
     * 翻译结果回调队列
     * @return
     */
    @Bean
    public Queue transCallbackQueue(){
        return QueueBuilder.durable(QueueEnum.CALLBACK.getQueueName())
                .withArgument("x-dead-letter-exchange",QueueEnum.CALLBACK_DLX.getExchangeName())//设置死信队列交换器
                .withArgument("x-message-ttl",10*1000)//设置超时时间
                .withArgument("x-dead-letter-routing-key",QueueEnum.CALLBACK_DLX.getRoutingKey())//设置死信队列路由key
                .build();
//        return new Queue(QueueEnum.CALLBACK.getQueueName(),true,false,false);
    }

    /**
     * 翻译死信队列
     * @return
     */
    @Bean
    public Queue transDlxQueue(){
        return new Queue(QueueEnum.PROVIDER_DLX.getQueueName(),true,false,false);
    }

    /**
     * 翻译死信交换机
     * @return
     */
    @Bean
    public DirectExchange providerDirectDlxExchange(){
        return new DirectExchange(QueueEnum.PROVIDER_DLX.getExchangeName(),true,false);
    }

    /**
     * 绑定死信队列
     * @return
     */
    @Bean
    public Binding bindingDlxDirectExchange(){
        return BindingBuilder.bind(transDlxQueue()).to(providerDirectDlxExchange()).with(QueueEnum.PROVIDER_DLX.getRoutingKey());
    }

    /**
     * 创建回调死信队列
     * @return
     */
    @Bean
    public Queue callbackDlxQueue(){
        return new Queue(QueueEnum.CALLBACK_DLX.getQueueName(),true,false,false);
    }

    /**
     * 创建回调死信交换器
     * @return
     */
    @Bean
    public DirectExchange callbackDirectDlxExchange(){
        return new DirectExchange(QueueEnum.CALLBACK_DLX.getExchangeName(),true,false);
    }

    /**
     * 绑定回调死信交换器跟路由key
     * @return
     */
    @Bean
    public Binding bindingCallbackDirectDlxExchange(){
        return BindingBuilder.bind(callbackDlxQueue()).to(callbackDirectDlxExchange()).with(QueueEnum.CALLBACK_DLX.getRoutingKey());
    }

    /**
     * 翻译回调直接交换器
     * @return
     */
//    @Bean
//    public DirectExchange directCallbackExchange(){
//        return new DirectExchange(QueueEnum.CALLBACK.getExchangeName(),true,false);
//    }

    /**
     * 翻译提供直接交换器
     * @return
     */
//    @Bean
//    public DirectExchange directProviderExchange(){
//        return new DirectExchange(QueueEnum.PROVIDER.getExchangeName(),true,false);
//    }

    /**
     * 绑定翻译提供交换器
     * @return
     */
//    @Bean
//    public Binding bindingProviderDirectExchange(){
//        return BindingBuilder.bind(transProviderQueue()).to(directProviderExchange()).with(QueueEnum.PROVIDER.getRoutingKey());
//    }

    /**
     * 绑定翻译回调交换器
     * @return
     */
//    @Bean
//    public Binding bindingCallbackDirectExchange(){
//        return BindingBuilder.bind(transCallbackQueue()).to(directCallbackExchange()).with(QueueEnum.CALLBACK.getRoutingKey());
//    }

    @Bean
    @Scope("prototype")
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory){
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMandatory(true);
        rabbitTemplate.setMessageConverter(new SerializerMessageConverter());
        return rabbitTemplate;
    }


}
