package dev.joshi.chat;

import java.util.Set;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.*;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessageType;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
class Inbound implements WebSocketMessageBrokerConfigurer {
    public void configureClientInboundChannel(ChannelRegistration channel){
        channel.interceptors(new ChannelInterceptor(){
            public Message<?> preSend(Message<?> message,MessageChannel channel){
                var headers=message.getHeaders();
                var type=SimpMessageHeaderAccessor.getMessageType(headers);
                String path=SimpMessageHeaderAccessor.getDestination(headers);
                if(type==SimpMessageType.MESSAGE &&
                    (path==null || !Set.of("/app/join","/app/post").contains(path)))return null;
                if(type==SimpMessageType.SUBSCRIBE &&
                    (path==null || !Set.of("/topic/posts","/topic/people").contains(path)))return null;
                return message;
            }
        });
    }
}
