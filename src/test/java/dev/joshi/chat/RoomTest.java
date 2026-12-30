package dev.joshi.chat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties="spring.datasource.url=jdbc:h2:mem:room")
class RoomTest {
    @Autowired Room room;
    @Test void sessionAndHistory(){
        assertTrue(new ClassPathResource("META-INF/resources/webjars/stomp-websocket/2.3.4/stomp.min.js").exists());
        room.post("unknown",new Room.Input("ignored"));
        assertTrue(room.history().isEmpty());
        room.join("one",new Room.Input("Jay"));
        room.post("one",new Room.Input("Hello"));
        assertEquals("Jay",room.history().get(0).author());
        assertEquals("Hello",room.history().get(0).body());
    }
}
