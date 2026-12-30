package dev.joshi.chat;

import java.util.*;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.messaging.handler.annotation.*;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

@Controller
public class Room {
    private final Map<String,String> members=new HashMap<>();
    private final JdbcTemplate db;
    private final SimpMessagingTemplate bus;
    public Room(JdbcTemplate db,SimpMessagingTemplate bus){this.db=db;this.bus=bus;}

    @GetMapping("/") String page(){return "index";}
    record Input(String text){}
    record Post(long id,String author,String body,long sent){}
    @GetMapping("/history") @ResponseBody
    public List<Post> history(){
        return db.query("SELECT * FROM posts ORDER BY id DESC LIMIT 100",
            (rs,i)->new Post(rs.getLong(1),rs.getString(2),rs.getString(3),rs.getLong(4)));
    }
    private void presence(){
        bus.convertAndSend("/topic/people",members.values().stream().sorted().toList());
    }
    @MessageMapping("/join")
    public synchronized void join(@Header("simpSessionId") String id,@Payload Input input){
        members.put(id,Rules.name(input.text()));
        presence();
    }
    @EventListener
    public synchronized void disconnect(SessionDisconnectEvent event){
        if(members.remove(event.getSessionId())!=null) presence();
    }
    @MessageMapping("/post")
    public synchronized void post(@Header("simpSessionId") String id,@Payload Input input){
        String from=members.get(id);
        if(from==null)return;
        String body=Rules.body(input.text());
        long sent=System.currentTimeMillis();
        Long key=db.queryForObject("SELECT NEXT VALUE FOR post_id",Long.class);
        db.update("INSERT INTO posts VALUES(?,?,?,?)",key,from,body,sent);
        bus.convertAndSend("/topic/posts",new Post(key,from,body,sent));
    }
}
