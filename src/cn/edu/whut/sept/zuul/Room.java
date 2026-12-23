package cn.edu.whut.sept.zuul;

import java.util.Set;
import java.util.HashMap;
import java.util.ArrayList;

/**
 * 游戏中的一个房间，保存房间描述、出口和物品。
 */
public class Room
{
    private String description;
    private HashMap<String, Room> exits;
    private ArrayList<Item> items;

    /**
     * 创建一个房间。
     * @param description 房间描述
     */
    public Room(String description)
    {
        this.description = description;
        exits = new HashMap<>();
        items = new ArrayList<>();
    }

    /**
     * 设置一个方向上的出口。
     * @param direction 方向
     * @param neighbor 该方向通往的房间
     */
    public void setExit(String direction, Room neighbor)
    {
        exits.put(direction, neighbor);
    }

    /**
     * 返回房间的简短描述。
     */
    public String getShortDescription()
    {
        return description;
    }

    /**
     * 返回房间的完整描述，包含所有出口。
     */
    public String getLongDescription()
    {
        return "You are " + description + ".\n" + getExitString();
    }

    /**
     * 拼接出口列表字符串。
     */
    private String getExitString()
    {
        String returnString = "Exits:";
        Set<String> keys = exits.keySet();
        for(String exit : keys) {
            returnString += " " + exit;
        }
        return returnString;
    }

    /**
     * 返回某个方向上的相邻房间，没有出口则返回null。
     * @param direction 方向
     */
    public Room getExit(String direction)
    {
        return exits.get(direction);
    }

    /**
     * 往房间里放一件物品。
     */
    public void addItem(Item item)
    {
        items.add(item);
    }

    /**
     * 从房间里拿走一件物品。
     */
    public void removeItem(Item item)
    {
        items.remove(item);
    }

    /**
     * 按名称查找房间里的物品，找不到返回null。
     */
    public Item getItem(String name)
    {
        for(Item item : items) {
            if(item.getName().equalsIgnoreCase(name)) {
                return item;
            }
        }
        return null;
    }

    /**
     * 返回房间里的所有物品。
     */
    public ArrayList<Item> getItems()
    {
        return items;
    }

    /**
     * 返回房间内物品的总重量。
     */
    public int getTotalWeight()
    {
        int total = 0;
        for(Item item : items) {
            total += item.getWeight();
        }
        return total;
    }
}


