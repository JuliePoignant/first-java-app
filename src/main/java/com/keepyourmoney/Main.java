package com.keepyourmoney;

import com.keepyourmoney.ui.ConsoleMenu;
import com.keepyourmoney.ui.InputReader;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

public class Main {

    public static void main(String[] args) {
        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        AppContext ctx = AppContext.create(Path.of("data"));

        new ConsoleMenu(new InputReader(System.in, out), out, ctx.categories(), ctx.transactions(),
                ctx.fixedCharges(), ctx.budgets(), ctx.statistics(), ctx.budgetRepository()).run();
    }
}
