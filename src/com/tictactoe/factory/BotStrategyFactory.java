package com.tictactoe.factory;

import com.tictactoe.model.enums.BotStrategyLevel;
import com.tictactoe.strategy.bot.BotStrategy;
import com.tictactoe.strategy.bot.EasyBotStrategy;
import com.tictactoe.strategy.bot.HardBotStrategy;
import com.tictactoe.strategy.bot.MediumBotStrategy;

import java.util.HashMap;
import java.util.Map;

public class BotStrategyFactory {
    private static final Map<BotStrategyLevel, BotStrategy> botStrategyRegistry = new HashMap<>();

    static {
        botStrategyRegistry.put(BotStrategyLevel.EASY, new EasyBotStrategy());
        botStrategyRegistry.put(BotStrategyLevel.MEDIUM, new MediumBotStrategy());
        botStrategyRegistry.put(BotStrategyLevel.HARD, new HardBotStrategy());
    }

    public static BotStrategy getBotStrategy(BotStrategyLevel botStrategyLevel) {
        return botStrategyRegistry.get(botStrategyLevel);
    }
}
