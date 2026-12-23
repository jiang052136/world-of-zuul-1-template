package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PlayerTest
{
    @Test
    public void testTakeAndWeightLimit()
    {
        Room room = new Room("outside");
        Player player = new Player("Student", room);
        Item laptop = new Item("laptop", "a broken laptop", 8);
        Item monitor = new Item("monitor", "a heavy monitor", 6);

        assertTrue(player.take(laptop));
        assertFalse(player.take(monitor));
        assertEquals(8, player.getTotalWeight());
        assertSame(laptop, player.getItem("laptop"));
        assertNull(player.getItem("monitor"));
    }

    @Test
    public void testDropAndCookie()
    {
        Room room = new Room("outside");
        Player player = new Player("Student", room);
        Item laptop = new Item("laptop", "a broken laptop", 8);
        Item cookie = new Item("cookie", "a magic cookie", 1);
        player.take(laptop);
        player.take(cookie);

        player.addMaxWeight(10);
        assertTrue(player.take(new Item("monitor", "a heavy monitor", 6)));
        assertEquals(15, player.getTotalWeight());
        assertEquals(20, player.getMaxWeight());

        assertSame(cookie, player.drop("cookie"));
        assertNull(player.drop("cookie"));
        assertEquals(2, player.dropAll().size());
        assertEquals(0, player.getTotalWeight());
    }
}
