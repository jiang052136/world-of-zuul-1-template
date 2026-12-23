package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;

public class GameTest
{
    private String runGame(String input)
    {
        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
            System.setOut(new PrintStream(out, true, StandardCharsets.UTF_8));
            Game game = new Game();
            game.play();
        }
        catch(Exception e) {
            fail(e);
        }
        finally {
            System.setIn(oldIn);
            System.setOut(oldOut);
        }
        return out.toString(StandardCharsets.UTF_8);
    }

    @Test
    public void testHelpAndMovement()
    {
        String output = runGame("help\ngo south\ngo east\nback\nback\nquit\n");
        assertTrue(output.contains("Your command words are:"));
        assertTrue(output.contains("go  quit  help  look  back  take  drop  items  eat"));
        assertTrue(output.contains("You are in a computing lab."));
        assertTrue(output.contains("You are in the computing admin office."));
        assertTrue(output.contains("You are outside the main entrance of the university."));
        assertTrue(output.contains("Thank you for playing."));
    }

    @Test
    public void testLookTakeDropAndCookie()
    {
        String output = runGame("look\n"
                + "go south\n"
                + "take laptop\n"
                + "take monitor\n"
                + "take cookie\n"
                + "eat cookie\n"
                + "take monitor\n"
                + "items\n"
                + "drop all\n"
                + "quit\n");
        assertTrue(output.contains("Items here:"));
        assertTrue(output.contains("map (a campus map, weight 1)"));
        assertTrue(output.contains("Too heavy to carry."));
        assertTrue(output.contains("You ate the magic cookie. Carrying limit is now 20."));
        assertTrue(output.contains("Carrying weight: 14 / 20"));
        assertTrue(output.contains("Dropped everything."));
    }

    @Test
    public void testInvalidInput()
    {
        String output = runGame("jump\ngo\nquit now\nquit\n");
        assertTrue(output.contains("I don't know what you mean..."));
        assertTrue(output.contains("Go where?"));
        assertTrue(output.contains("Quit what?"));
    }
}
