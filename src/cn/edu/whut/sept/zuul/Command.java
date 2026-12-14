package cn.edu.whut.sept.zuul;

/**
 * 一条用户输入命令，由命令词和可选的第二单词组成。
 */
public class Command
{
    private String commandWord;
    private String secondWord;

    /**
     * 创建命令对象。
     * @param firstWord 命令词
     * @param secondWord 第二个单词，可为空
     */
    public Command(String firstWord, String secondWord)
    {
        commandWord = firstWord;
        this.secondWord = secondWord;
    }

    public String getCommandWord()
    {
        return commandWord;
    }

    public String getSecondWord()
    {
        return secondWord;
    }

    /**
     * 命令无法识别时命令词为空。
     */
    public boolean isUnknown()
    {
        return (commandWord == null);
    }

    /**
     * 是否带有第二个单词。
     */
    public boolean hasSecondWord()
    {
        return (secondWord != null);
    }
}
