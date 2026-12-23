package cn.edu.whut.sept.zuul;

import java.util.ArrayList;

/**
 * 玩家，保存姓名、所在房间和随身物品。
 */
public class Player
{
    private String name;
    private Room currentRoom;
    private ArrayList<Item> items;
    private int maxWeight;

    public Player(String name, Room room)
    {
        this.name = name;
        currentRoom = room;
        items = new ArrayList<>();
        maxWeight = 10;
    }

    public String getName()
    {
        return name;
    }

    public Room getCurrentRoom()
    {
        return currentRoom;
    }

    public void setCurrentRoom(Room room)
    {
        currentRoom = room;
    }

    public ArrayList<Item> getItems()
    {
        return items;
    }

    public int getMaxWeight()
    {
        return maxWeight;
    }

    public void addMaxWeight(int amount)
    {
        maxWeight += amount;
    }

    /**
     * 返回随身物品的总重量。
     */
    public int getTotalWeight()
    {
        int total = 0;
        for(Item item : items) {
            total += item.getWeight();
        }
        return total;
    }

    /**
     * 按名称查找随身物品，找不到返回null。
     */
    public Item getItem(String itemName)
    {
        for(Item item : items) {
            if(item.getName().equalsIgnoreCase(itemName)) {
                return item;
            }
        }
        return null;
    }

    /**
     * 拾取物品，超过负重上限返回false。
     */
    public boolean take(Item item)
    {
        if(getTotalWeight() + item.getWeight() > maxWeight) {
            return false;
        }
        items.add(item);
        return true;
    }

    /**
     * 丢下指定物品并返回它，找不到返回null。
     */
    public Item drop(String itemName)
    {
        Item item = getItem(itemName);
        if(item != null) {
            items.remove(item);
        }
        return item;
    }

    /**
     * 丢下全部物品并返回它们。
     */
    public ArrayList<Item> dropAll()
    {
        ArrayList<Item> dropped = new ArrayList<>(items);
        items.clear();
        return dropped;
    }
}
