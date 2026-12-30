package dev.joshi.chat;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class RulesTest {
 @Test void trim(){assertEquals("Hello",Rules.body(" Hello "));}
 @Test void reject(){assertThrows(IllegalArgumentException.class,()->Rules.name("<script>"));
 assertThrows(IllegalArgumentException.class,()->Rules.body(" ".repeat(5)));
 assertThrows(IllegalArgumentException.class,()->Rules.body("x".repeat(1501)));}
}
