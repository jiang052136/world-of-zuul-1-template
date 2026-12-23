/**
 * 该类是“World-of-Zuul”应用程序的主类。
 * 《World of Zuul》是一款简单的文本冒险游戏。用户可以在一些房间组成的迷宫中探险。
 * 你们可以通过扩展该游戏的功能使它更有趣!.
 *
 * 如果想开始执行这个游戏，用户需要创建Game类的一个实例并调用“play”方法。
 *
 * Game类的实例将创建并初始化所有其他类:它创建所有房间，并将它们连接成迷宫；它创建解析器
 * 接收用户输入，并将用户输入转换成命令后开始运行游戏。
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.0
 */
package cn.edu.whut.sept.zuul;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.ArrayList;

public class Game
{
    private Parser parser;
    private Player player;
    private ArrayList<Room> history;
    private Map<String, CommandAction> actions;

    /**
     * 一条命令对应的处理动作。
     */
    private interface CommandAction
    {
        boolean execute(Command command);
    }

    /**
     * 创建游戏并初始化内部数据和解析器.
     */
    public Game()
    {
        createRooms();
        history = new ArrayList<>();
        actions = new LinkedHashMap<>();
        actions.put("go", command -> { goRoom(command); return false; });
        actions.put("quit", command -> quit(command));
        actions.put("help", command -> { printHelp(); return false; });
        actions.put("look", command -> { look(command); return false; });
        actions.put("back", command -> { goBack(command); return false; });
        actions.put("take", command -> { take(command); return false; });
        actions.put("drop", command -> { drop(command); return false; });
        actions.put("items", command -> { showItems(command); return false; });
        actions.put("eat", command -> { eat(command); return false; });
        parser = new Parser(actions.keySet().toArray(new String[0]));
    }

    /**
     * 创建所有房间对象并连接其出口用以构建迷宫.
     */
    private void createRooms()
    {
        Room outside, theater, pub, lab, office;

        // create the rooms
        outside = new Room("outside the main entrance of the university");
        theater = new Room("in a lecture theater");
        pub = new Room("in the campus pub");
        lab = new Room("in a computing lab");
        office = new Room("in the computing admin office");

        // initialise room exits
        outside.setExit("east", theater);
        outside.setExit("south", lab);
        outside.setExit("west", pub);

        theater.setExit("west", outside);

        pub.setExit("east", outside);

        lab.setExit("north", outside);
        lab.setExit("east", office);

        office.setExit("west", lab);

        outside.addItem(new Item("map", "a campus map", 1));
        theater.addItem(new Item("ticket", "an old lecture ticket", 1));
        pub.addItem(new Item("beer", "a bottle of beer", 3));
        lab.addItem(new Item("laptop", "a broken laptop", 8));
        lab.addItem(new Item("monitor", "a heavy monitor", 6));
        lab.addItem(new Item("cookie", "a magic cookie", 1));
        office.addItem(new Item("key", "an office key", 1));

        player = new Player("Student", outside);  // start game outside
    }

    /**
     *  游戏主控循环，直到用户输入退出命令后结束整个程序.
     */
    public void play()
    {
        printWelcome();

        // Enter the main command loop.  Here we repeatedly read commands and
        // execute them until the game is over.

        boolean finished = false;
        while (! finished) {
            Command command = parser.getCommand();
            finished = processCommand(command);
        }
        System.out.println("Thank you for playing.  Good bye.");
    }

    /**
     * 向用户输出欢迎信息.
     */
    private void printWelcome()
    {
        System.out.println();
        System.out.println("Welcome to the World of Zuul!");
        System.out.println("World of Zuul is a new, incredibly boring adventure game.");
        System.out.println("Type 'help' if you need help.");
        System.out.println();
        System.out.println(player.getCurrentRoom().getLongDescription());
    }

    /**
     * 执行用户输入的游戏指令.
     * @param command 待处理的游戏指令，由解析器从用户输入内容生成.
     * @return 如果执行的是游戏结束指令，则返回true，否则返回false.
     */
    private boolean processCommand(Command command)
    {
        if(command.isUnknown()) {
            System.out.println("I don't know what you mean...");
            return false;
        }

        CommandAction action = actions.get(command.getCommandWord());
        if(action == null) {
            System.out.println("I don't know what you mean...");
            return false;
        }
        return action.execute(command);
    }

    // implementations of user commands:

    /**
     * 执行help指令，在终端打印游戏帮助信息.
     * 此处会输出游戏中用户可以输入的命令列表
     */
    private void printHelp()
    {
        System.out.println("You are lost. You are alone. You wander");
        System.out.println("around at the university.");
        System.out.println();
        System.out.println("Your command words are:");
        parser.showCommands();
    }

    /**
     * 执行go指令，向房间的指定方向出口移动，如果该出口连接了另一个房间，则会进入该房间，
     * 否则打印输出错误提示信息.
     */
    private void goRoom(Command command)
    {
        if(!command.hasSecondWord()) {
            // if there is no second word, we don't know where to go...
            System.out.println("Go where?");
            return;
        }

        String direction = command.getSecondWord();

        // Try to leave current room.
        Room nextRoom = player.getCurrentRoom().getExit(direction);

        if (nextRoom == null) {
            System.out.println("There is no door!");
        }
        else {
            history.add(player.getCurrentRoom());
            player.setCurrentRoom(nextRoom);
            System.out.println(player.getCurrentRoom().getLongDescription());
        }
    }

    /**
     * 执行back指令，回到上一个房间，可连续回退到起点.
     */
    private void goBack(Command command)
    {
        if(history.isEmpty()) {
            System.out.println("You are already at the starting point.");
            return;
        }
        player.setCurrentRoom(history.remove(history.size() - 1));
        System.out.println(player.getCurrentRoom().getLongDescription());
    }

    /**
     * 执行look指令，查看当前房间及房间内的物品.
     */
    private void look(Command command)
    {
        Room room = player.getCurrentRoom();
        System.out.println(room.getLongDescription());
        ArrayList<Item> items = room.getItems();
        if(items.isEmpty()) {
            System.out.println("There is nothing here.");
        }
        else {
            System.out.println("Items here:");
            for(Item item : items) {
                System.out.println("  " + item.getLongDescription());
            }
            System.out.println("Total weight: " + room.getTotalWeight());
        }
    }

    /**
     * 执行take指令，拾取房间里的指定物品.
     */
    private void take(Command command)
    {
        if(!command.hasSecondWord()) {
            System.out.println("Take what?");
            return;
        }
        Room room = player.getCurrentRoom();
        Item item = room.getItem(command.getSecondWord());
        if(item == null) {
            System.out.println("There is no such item here.");
            return;
        }
        if(player.take(item)) {
            room.removeItem(item);
            System.out.println("Taken: " + item.getName());
        }
        else {
            System.out.println("Too heavy to carry. Drop something first.");
        }
    }

    /**
     * 执行drop指令，丢下身上的指定物品或全部物品.
     */
    private void drop(Command command)
    {
        if(!command.hasSecondWord()) {
            System.out.println("Drop what?");
            return;
        }
        Room room = player.getCurrentRoom();
        if(command.getSecondWord().equalsIgnoreCase("all")) {
            for(Item item : player.dropAll()) {
                room.addItem(item);
            }
            System.out.println("Dropped everything.");
            return;
        }
        Item item = player.drop(command.getSecondWord());
        if(item == null) {
            System.out.println("You don't have that item.");
        }
        else {
            room.addItem(item);
            System.out.println("Dropped: " + item.getName());
        }
    }

    /**
     * 执行items指令，列出房间和玩家携带的物品及重量.
     */
    private void showItems(Command command)
    {
        Room room = player.getCurrentRoom();
        System.out.println("Items here:");
        for(Item item : room.getItems()) {
            System.out.println("  " + item.getLongDescription());
        }
        System.out.println("Room total weight: " + room.getTotalWeight());
        System.out.println("You are carrying:");
        for(Item item : player.getItems()) {
            System.out.println("  " + item.getLongDescription());
        }
        System.out.println("Carrying weight: " + player.getTotalWeight()
                + " / " + player.getMaxWeight());
    }

    /**
     * 执行eat指令，吃掉魔法饼干以提升负重上限.
     */
    private void eat(Command command)
    {
        if(!command.hasSecondWord()) {
            System.out.println("Eat what?");
            return;
        }
        if(!command.getSecondWord().equalsIgnoreCase("cookie")) {
            System.out.println("You can't eat that.");
            return;
        }
        Item cookie = player.getItem("cookie");
        if(cookie == null) {
            System.out.println("You don't have a magic cookie.");
            return;
        }
        player.getItems().remove(cookie);
        player.addMaxWeight(10);
        System.out.println("You ate the magic cookie. Carrying limit is now "
                + player.getMaxWeight() + ".");
    }

    /**
     * 执行Quit指令，用户退出游戏。如果用户在命令中输入了其他参数，则进一步询问用户是否真的退出.
     * @return 如果游戏需要退出则返回true，否则返回false.
     */
    private boolean quit(Command command)
    {
        if(command.hasSecondWord()) {
            System.out.println("Quit what?");
            return false;
        }
        else {
            return true;  // signal that we want to quit
        }
    }
}