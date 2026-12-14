# 软件工程实训任务一报告

## 一、样例工程结构

样例是一个命令行文本冒险游戏，代码集中在 `cn.edu.whut.sept.zuul` 包下，共 6 个类。

`Game` 是主类，`play()` 驱动主循环，不断从 `Parser` 读取命令，再由 `processCommand()` 分派执行；`createRooms()` 建立 5 个房间和它们之间的出口。`Parser` 从标准输入读一行，拆出最多两个单词，经 `CommandWords` 校验后封装成 `Command`。`Command` 只保存命令词和第二个词，配上 `isUnknown()`、`hasSecondWord()` 这类判断方法。`Room` 用 `HashMap` 保存“方向 → 相邻房间”的映射。`Main` 只有 `main` 方法，创建 `Game` 并启动。

类图如下：

```mermaid
classDiagram
    class Game {
        -Parser parser
        -Room currentRoom
        +Game()
        +play()
        -createRooms()
        -printWelcome()
        -processCommand(Command) boolean
        -printHelp()
        -goRoom(Command)
        -quit(Command) boolean
    }
    class Parser {
        -CommandWords commands
        -Scanner reader
        +Parser()
        +getCommand() Command
        +showCommands()
    }
    class CommandWords {
        -String[] validCommands
        +CommandWords()
        +isCommand(String) boolean
        +showAll()
    }
    class Command {
        -String commandWord
        -String secondWord
        +Command(String, String)
        +getCommandWord() String
        +getSecondWord() String
        +isUnknown() boolean
        +hasSecondWord() boolean
    }
    class Room {
        -String description
        -HashMap exits
        +Room(String)
        +setExit(String, Room)
        +getShortDescription() String
        +getLongDescription() String
        -getExitString() String
        +getExit(String) Room
    }
    class Main {
        +main(String[]) static
    }

    Game *-- Parser
    Game *-- Room : currentRoom
    Parser *-- CommandWords
    Parser ..> Command : 创建
    Game ..> Command : 分派
    Room o-- Room : exits
    Main ..> Game : 启动
```
