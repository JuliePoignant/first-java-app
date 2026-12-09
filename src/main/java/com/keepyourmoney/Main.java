package com.keepyourmoney;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import com.keepyourmoney.ui.ConsoleMenu;
import com.keepyourmoney.ui.InputReader;
import com.keepyourmoney.util.DataDir;

public class Main {

    public static void main(String[] args) {
        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        AppContext ctx = AppContext.create(DataDir.resolve());

        new ConsoleMenu(new InputReader(System.in, out), out, ctx.categories(), ctx.transactions(),
                ctx.fixedCharges(), ctx.budgets(), ctx.statistics(), ctx.budgetRepository()).run();
    }
}
