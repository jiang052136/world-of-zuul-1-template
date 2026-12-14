package cn.edu.whut.sept.zuul;

import java.util.Set;
import java.util.HashMap;

/**
 * 游戏中的一个房间，保存房间描述和通往其他房间的出口。
 */
public class Room
{
    private String description;
    private HashMap<String, Room> exits;

    /**
     * 创建一个房间。
     * @param description 房间描述
     */
    public Room(String description)
    {
        this.description = description;
        exits = new HashMap<>();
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
}


