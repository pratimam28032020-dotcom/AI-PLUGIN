package com.example.ai;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import javax.script.ScriptException;

public class AI extends JavaPlugin {

    private ScriptEngine engine;

    @Override
    public void onEnable() {
        ScriptEngineManager manager = new ScriptEngineManager();
        engine = manager.getEngineByName("JavaScript");
        getLogger().info("AI Plugin Enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info("AI Plugin Disabled!");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equalsIgnoreCase("calc")) {
            if (args.length == 0) {
                sender.sendMessage("§eUsage: /calc <expression>");
                return true;
            }

            String expr = String.join(" ", args).toLowerCase();

            expr = expr.replace("x", "*")
                       .replace("×", "*")
                       .replace("÷", "/")
                       .replace("plus", "+")
                       .replace("minus", "-")
                       .replace("times", "*")
                       .replace("divided by", "/")
                       .replace(" ", "");

            if (expr.matches(".*[^0-9+\-*/().].*")) {
                sender.sendMessage("§cInvalid characters detected! Use numbers and + - * / only.");
                return true;
            }

            try {
                Object result = engine.eval(expr);
                sender.sendMessage("§aAI Result: §f" + result.toString());
            } catch (ScriptException e) {
                String suggestion = fixExpression(expr);
                if (!suggestion.equals(expr)) {
                    sender.sendMessage("§cI couldn’t solve that, but maybe you meant: §e" + suggestion);
                } else {
                    sender.sendMessage("§cI couldn’t understand that! Try: 5+3*2 or 10 divided by 2");
                }
            }
            return true;
        }
        return false;
    }

    private String fixExpression(String expr) {
        String fixed = expr;

        fixed = fixed.replace("++", "+")
                     .replace("--", "-")
                     .replace("**", "*")
                     .replace("//", "/");

        if (fixed.startsWith("+") || fixed.startsWith("-") ||
            fixed.startsWith("*") || fixed.startsWith("/")) {
            fixed = fixed.substring(1);
        }
        if (fixed.endsWith("+") || fixed.endsWith("-") ||
            fixed.endsWith("*") || fixed.endsWith("/")) {
            fixed = fixed.substring(0, fixed.length() - 1);
        }

        return fixed;
    }
}
