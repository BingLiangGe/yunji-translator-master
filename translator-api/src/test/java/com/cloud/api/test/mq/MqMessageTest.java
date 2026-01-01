package com.cloud.api.test.mq;

import com.alibaba.fastjson.JSON;
import com.yunjivip.cloud.api.ApiApplication;
import com.yunjivip.cloud.api.listener.DocTranslationListeners;
import com.yunjivip.cloud.api.message.TransProviderMessage;
import com.yunjivip.cloud.starter.provider.newtranx.NewTranxServer;
import com.yunjivip.cloud.starter.provider.niu.ProviderTtResponse;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.net.SocketTimeoutException;

/**
 * @author snh
 * @description: TODO
 * @date 2022/2/10
 */
@Slf4j
@RunWith(SpringRunner.class)
@SpringBootTest(classes = ApiApplication.class)
public class MqMessageTest {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private DocTranslationListeners translationListeners;

    @Autowired
    private NewTranxServer newTranxServer;

    @Test
    public void sendTransMessage() throws InterruptedException {
        for (int i = 0; i < 50; i++) {
            new Thread(()->{
                TransProviderMessage providerMessage = new TransProviderMessage();
                providerMessage.setSeq(System.currentTimeMillis() + "");
                providerMessage.setFrom(26);
                providerMessage.setTo(122);
                providerMessage.setBatchCode("111");
                providerMessage.setSerialNum(1);
//                providerMessage.setTexts(new String[]{"Based on the limited neural network translation engine independently developed by New Translation, the translation results are readable and the word order is natural. New Translation provides you with efficient language translation services, reduces your translation costs, and helps your products and businesses quickly serve the global market."});
                log.info("开始发Q");
                rabbitTemplate.setReturnCallback(translationListeners);
                rabbitTemplate.setConfirmCallback((correlationData, ack, cause) -> {
                    if (!ack) {
                        System.out.println("消息发送失败：" + cause + correlationData);
                    } else {
                        System.out.println("消息发送成功");
                    }
                });
                rabbitTemplate.convertAndSend("provider", JSON.toJSONString(providerMessage));
                log.info("发Q完成");
            }).start();
        }
        Thread.sleep(30000);
    }

    @Test
    public void newTranxTest() throws SocketTimeoutException {
        String originText="现在的互联网企业的飞速发展带动了许多行业的变革，人们的衣食住行所有方面已经全部被覆盖，人们现在正在享受足不出户就可以办理所有事情的生活方式。曾经虚拟的互联网世界已经变得非常真实，贴近人们生活中每一个细节。人类的生活和工作已经与互联网建立起无比密切的关系，例如外卖行业成为改变人们生活的行业之一。最近不少人就在讨论，官方点名美团为骑手办理社保——骑手的权益谁来保护？" +
                "外卖行业的出现解决了人们在外吃饭难的问题，同时外卖行业的崛起也给社会提供了许多工作岗位。现在在大街上不仅有许多送快递的快递小哥，还有许多穿着工装、骑着电动车、摩托车送外卖的外卖小哥。国内外卖行业发展到现在，大家最熟悉、使用最多的就是美团和饿了么。\n" +
                "\n" +
                "曾经的一些外卖平台也在这几年的行业近竞争中逐渐退出了外卖行业，而美团和饿了么也瓜分了国内的外卖市场。在发展越来越壮大的同时，在社会上也逐渐形成了垄断的形势，一旦形成垄断，将会在行业发展中形成巨大的阻力。" +
                "而美团也确实如此，近些年来美团的一些操作引起了政府部门的重视。行业丑闻频发，与饿了么之间的不良竞争，让商家和消费者来买单的行为受到了许多谴责。针对平台的不正当竞争，政府也多次发文批评并进行罚款。近段时间政府开始督促美团对员工进行社保缴纳工作。此消息一出美团的市值一天之内跌掉千亿，可见最近被负面新闻缠身的美团确实问题重重，需要立即开始整顿了。" +
                "此次美团站在风口浪尖上，人们也都关注美团外卖小哥的社保问题究竟如何解决，在政府的坚持下，人们认为美团应该立刻缴纳这部分费用。可是事情并没有人们想象的那么简单，美团作为一个平台，要想通过严格的制度去管理，最终还是要靠所有的外卖骑手去落实。\n" +
                "\n" +
                "要缴纳社保的话先要看美团目前的骑手数量，注册成为骑手的人数已经突破470万人。如果按照注册人数进行缴纳的话，每年缴纳社保的费用能够占到全年利润的10%。由此可见美团之前钻了多大的空子，人们看到了平台对骑手赤裸裸的剥削，多少骑手和商家的合法权益受到漠视。" +
                "我们都知道外卖骑手在平台注册成功后，每派送一单都会被平台抽成。在过去骑手通过送外卖一单单的派送费赚取自己的佣金，但是随着美团占据市场份额越来越大后，开始提高了对骑手和商家抽成，为了提高自己平台的收益。\n" +
                "\n" +
                "而且现在骑手在工作的时候会受到平台越来越苛刻的条件限制，许多外卖小哥只能通过不停连续的工作赚取微薄的佣金，有的外卖小哥为了节省时间不顾自己的生命安全抢红灯，一旦发生危险，生命安全没有保障，这也是人们不愿意看到的事情。很多刚开始做骑手的人员，如果路线不熟悉或者缺乏经验，不仅赚到的佣金不多，还有可能因为超时被罚款。" +
                "刚入职的骑手还能享受到平台的骑手保护政策，一旦过了这段新手保护期，就意味着失去了保护，如果经验不足或者不同时派送几个单子，将赚不到什么钱，甚至比新手过渡期赚的还少。在去年北京人社局副处长王林就在北京亲身体验了一次当外卖骑手，全程有记者跟拍当时的状况。\n" +
                "\n" +
                "我们可以看到真实的骑手面临的现状如何残酷，外卖平台的制度对骑手多么严苛。因此，王林在体验完之后立刻约谈了美团负责人，就美团平台对骑手的合同和保险问题进行谈话。美团负责人王兴表示已经给骑手购买了商业保险，不过只是每天三元的商业保险，与普通人员的社保有着巨大的差异。这次谈话也让人们看到了美团平台对于骑手待遇的重大问题。" +
                "在政府和社会的监督之下，美团平台必须重视骑手的社保问题，不能以三元钱的商业保险企图蒙混过去。对于美团平台而言，不能只关注如何竞争抢占外卖市场，而忽略掉骑手的待遇和利益。这样下去，美团的口碑在老百姓心中恐怕越来越差，这种缺乏社会责任感的企业如果不改正，终将会被老百姓所抛弃。也希望美团这次能够正确面对这个问题，提出可行方案尽快缴纳骑手的社保。";


        originText="6% 20 5% ";
        long start=System.currentTimeMillis();
        ProviderTtResponse response = newTranxServer.tt("en-zh", originText);
        long end=System.currentTimeMillis();
        System.out.println(String.format("翻译耗费时间：%d/ms",(end-start)));
        System.out.println("翻译结果："+response.getText());
    }


    @Test
    public void testWorkerQueue(){
        for (int i = 0; i < 10; i++) {
            rabbitTemplate.convertAndSend("worker_queue",String.format("这是发送的第%d条消息",i+1));
        }
    }

}
