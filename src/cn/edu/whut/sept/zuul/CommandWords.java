package cn.edu.whut.sept.zuul;

/**
 * 保存所有有效命令单词，并提供校验和显示功能。
 */
public class CommandWords
{
    private String[] validCommands;

    /**
     * 用给定的命令词创建列表。
     * @param commands 有效命令词
     */
    public CommandWords(String[] commands)
    {
        validCommands = commands;
    }

    /**
     * 判断字符串是否为有效命令。
     * @param aString 待判断的字符串
     */
    public boolean isCommand(String aString)
    {
        for(int i = 0; i < validCommands.length; i++) {
            if(validCommands[i].equals(aString))
                return true;
        }
        return false;
    }

    /**
     * 打印所有有效命令。
     */
    public void showAll()
    {
        for(String command: validCommands) {
            System.out.print(command + "  ");
        }
        System.out.println();
    }
}
