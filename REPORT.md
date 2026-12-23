# 软件工程实训报告

## 一、样例工程结构

样例是一个命令行文本冒险游戏，代码集中在 cn.edu.whut.sept.zuul 包下，共 6 个类。

Game 是主类，play() 驱动主循环，不断从 Parser 读取命令，再由 processCommand() 分派执行；createRooms() 建立 5 个房间和它们之间的出口。Parser 从标准输入读一行，拆出最多两个单词，经 CommandWords 校验后封装成 Command。Command 只保存命令词和第二个词，配上 isUnknown()、hasSecondWord() 这类判断方法。Room 用 HashMap 保存“方向 → 相邻房间”的映射。Main 只有 main 方法，创建 Game 并启动。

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

## 二、设计改进：命令分派

原来的 processCommand() 用一串 if...else 判断命令词，每加一种新命令都要改这个方法，代码会越堆越长。

改法是在 Game 里放一张 actions 表，把命令词映射到对应的处理动作：

```java
actions = new LinkedHashMap<>();
actions.put("go", command -> { goRoom(command); return false; });
actions.put("quit", command -> quit(command));
actions.put("help", command -> { printHelp(); return false; });
```

processCommand() 只负责查表并执行：

```java
CommandAction action = actions.get(command.getCommandWord());
if(action == null) {
    System.out.println("I don't know what you mean...");
    return false;
}
return action.execute(command);
```

这样加新命令只要往表里注册一行、再写一个处理方法，processCommand() 本身不用动。命令词列表也直接取自 actions 的键，传给 Parser 和 CommandWords，不会出现命令加了但 help 里没列出来的情况。

行为上和原版一致：help、go、quit 的输出，以及无门、未知命令、缺少第二单词等提示都保持不变。

## 三、功能扩充

共加了三项功能，新增 Item 和 Player 两个类：

**1. 房间物品与 look 命令**

Item 保存名称、描述和重量。Room 增加 items 列表，提供 addItem、removeItem、getItem、getTotalWeight。look 打印当前房间描述、出口、物品清单及总重量。各房间预先放了地图、票、啤酒、笔记本、显示器、魔法饼干、钥匙等物品。

**2. back 命令**

Game 用 history 列表记录走过的房间，每次成功移动前把当前房间压入。back 弹出上一个房间并打印描述，可连续使用直到回到起点；已在起点时给出提示。

**3. Player 类与 take / drop / items / eat 命令**

Player 保存姓名、当前房间、随身物品和负重上限（初始 10）。take 从房间拾取指定物品，超过上限时拒绝并提示；drop 物品名 丢下指定物品，drop all 全部丢回房间；items 同时列出房间和玩家各自的物品及重量；eat cookie 需先拾取实验室里的魔法饼干，吃掉后负重上限增加 10。

扩充后的类图：

```mermaid
classDiagram
    class Game {
        -Parser parser
        -Player player
        -ArrayList~Room~ history
        -Map actions
        +play()
        -processCommand(Command) boolean
        -goRoom(Command)
        -goBack(Command)
        -look(Command)
        -take(Command)
        -drop(Command)
        -showItems(Command)
        -eat(Command)
    }
    class Player {
        -String name
        -Room currentRoom
        -ArrayList~Item~ items
        -int maxWeight
        +getTotalWeight() int
        +take(Item) boolean
        +drop(String) Item
        +dropAll() ArrayList
        +addMaxWeight(int)
    }
    class Item {
        -String name
        -String description
        -int weight
        +getLongDescription() String
    }
    class Room {
        -String description
        -HashMap exits
        -ArrayList~Item~ items
        +addItem(Item)
        +removeItem(Item)
        +getItem(String) Item
        +getTotalWeight() int
    }
    class Parser
    class CommandWords
    class Command
    class Main

    Game *-- Parser
    Game *-- Player
    Game *-- Room : history
    Player --> Room : currentRoom
    Player o-- Item : 携带
    Room o-- Item : 存放
    Room o-- Room : exits
    Parser *-- CommandWords
    Parser ..> Command : 创建
    Main ..> Game : 启动
```

## 四、单元测试

测试放在 test/cn/edu/whut/sept/zuul/，用 JUnit 5 编写，共 10 个用例：

- RoomTest
  - testExits：出口设置、查询与描述
  - testItems：物品增删、按名称查找（忽略大小写）、总重量
- PlayerTest
  - testTakeAndWeightLimit：拾取成功与超重拒绝
  - testDropAndCookie：吃饼干提升负重、drop 单个与 drop all
- ParserTest
  - testValidCommand：有效命令与第二单词
  - testUnknownCommandAndNoSecondWord：未知命令、缺少第二单词
  - testCommandWords：命令词校验
- GameTest（重定向标准输入输出跑完整命令流程）
  - testHelpAndMovement：help 命令列表、go 移动与 back 逐层回退
  - testLookTakeDropAndCookie：look、take、超重提示、eat cookie、items、drop all
  - testInvalidInput：未知命令、go 缺方向、quit 带参数的提示

为便于测试，Parser 增加了一个可传入 InputStream 的重载构造，正常运行时仍使用 System.in。

运行结果：10 个测试全部通过，0 失败、0 跳过。测试依赖 JUnit 5，在 IDE 中把 test 目录标记为测试源码后可直接运行，也可用 javac 配合 JUnit 5 的 jar 在命令行执行。
