package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class RoomTest
{
    @Test
    public void testExits()
    {
        Room lab = new Room("in a computing lab");
        Room office = new Room("in an office");
        lab.setExit("east", office);

        assertSame(office, lab.getExit("east"));
        assertNull(lab.getExit("west"));
        assertTrue(lab.getLongDescription().contains("Exits: east"));
    }

    @Test
    public void testItems()
    {
        Room lab = new Room("in a computing lab");
        Item laptop = new Item("laptop", "a broken laptop", 8);
        Item cookie = new Item("cookie", "a magic cookie", 1);
        lab.addItem(laptop);
        lab.addItem(cookie);

        assertEquals(2, lab.getItems().size());
        assertEquals(9, lab.getTotalWeight());
        assertSame(cookie, lab.getItem("COOKIE"));
        assertNull(lab.getItem("key"));

        lab.removeItem(laptop);
        assertEquals(1, lab.getTotalWeight());
    }
}
