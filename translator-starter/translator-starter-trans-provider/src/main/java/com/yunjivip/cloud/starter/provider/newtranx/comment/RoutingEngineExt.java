package com.yunjivip.cloud.starter.provider.newtranx.comment;/*
package com.asr.comment;

import com.newtranx.core.trace.Console;
import com.newtranx.meeting.components.KafkaSender;
import com.newtranx.meeting.netty.Room;
import com.newtranx.meeting.routing.RoutingEngine;

*/
/**
 * ${DESCRIPTION}
 *
 * @author wangweibin
 * @create 2019-04-08 5:15 PM
 **//*

public class RoutingEngineExt extends RoutingEngine {

    public RoutingEngineExt(Room room, KafkaSender kafka) {
        this.room = room;
        this.kafka = kafka;
    }

    @Override
    public void route(String channelId, String text, String srcLang, boolean paragraph, long begin, long end) {
        super.route(channelId, text, srcLang, paragraph, begin, end);
        if (paragraph) {
            Console.DANGER.REWRITE(String.valueOf(this.index), text);
        } else {
            Console.DANGER.REWRITE(String.valueOf(this.index), text);
        }
    }
}
*/
