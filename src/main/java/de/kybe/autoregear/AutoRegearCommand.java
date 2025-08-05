package de.kybe.autoregear;

import org.rusherhack.client.api.feature.command.Command;
import org.rusherhack.client.api.utils.ChatUtils;
import org.rusherhack.core.command.annotations.CommandExecutor;

import java.io.File;

public class AutoRegearCommand extends Command {
    public AutoRegearCommand() {
        super("auto-regear", "Auto Regear Command");
    }

    @CommandExecutor(subCommand = "add-kit")
    @CommandExecutor.Argument("string")
    @SuppressWarnings("unused")
    private void add(String name) {
        if (name == null || name.isEmpty()) {
            ChatUtils.print("Please provide a valid kit name.");
            return;
        }
        KitManager.saveFromInventory(name);
        ChatUtils.print("Saved current inventory as kit: " + name);
    }

    @CommandExecutor(subCommand = "remove-kit")
    @CommandExecutor.Argument("string")
    @SuppressWarnings("unused")
    private String remove(String name) {
        if (name == null || name.isEmpty()) {
            return "Please provide a valid kit name to remove.";
        }
        File kitFile = new File("rusherhack/autokit", name + ".json");
        if (!kitFile.exists()) {
            return "No kit found with name: " + name;
        }
        if (kitFile.delete()) {
            return "Kit removed: " + name;
        } else {
            return "Failed to remove kit: " + name;
        }
    }

    @CommandExecutor(subCommand = "rename-kits")
    @CommandExecutor.Argument({"string", "string"})
    @SuppressWarnings("unused")
    private String rename(String from, String to) {
        if (from == null || from.isEmpty() || to == null || to.isEmpty()) {
            return "Please provide both original and new kit names.";
        }
        KitManager.rename(from, to);
        return"Renamed kit from '" + from + "' to '" + to + "'.";
    }

    @CommandExecutor(subCommand = "list-kits")
    @SuppressWarnings("unused")
    private String list() {
        return String.join(", ", KitManager.listKits());
    }
}
