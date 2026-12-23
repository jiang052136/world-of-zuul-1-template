package cn.edu.whut.sept.zuul;

import java.util.Scanner;
import java.io.InputStream;

/**
 * 读取用户输入并解析成命令对象。
 */
public class Parser
{
    private CommandWords commands;
    private Scanner reader;

    /**
     * 用给定的命令词创建解析器。
     * @param words 有效命令词
     */
    public Parser(String[] words)
    {
        this(words, System.in);
    }

    /**
     * 从指定输入流读取命令，便于测试。
     * @param words 有效命令词
     * @param source 输入流
     */
    public Parser(String[] words, InputStream source)
    {
        commands = new CommandWords(words);
        reader = new Scanner(source);
    }

    /**
     * 读取一行输入，返回解析出的命令。
     */
    public Command getCommand()
    {
        String inputLine;
        String word1 = null;
        String word2 = null;

        System.out.print("> ");

        inputLine = reader.nextLine();

        Scanner tokenizer = new Scanner(inputLine);
        if(tokenizer.hasNext()) {
            word1 = tokenizer.next();   
            if(tokenizer.hasNext()) {
                word2 = tokenizer.next();
            }
        }

        if(commands.isCommand(word1)) {
            return new Command(word1, word2);
        }
        else {
            return new Command(null, word2);
        }
    }

    /**
     * 显示所有有效命令。
     */
    public void showCommands()
    {
        commands.showAll();
    }
}
