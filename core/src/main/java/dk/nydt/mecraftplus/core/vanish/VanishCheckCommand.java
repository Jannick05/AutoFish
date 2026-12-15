package dk.nydt.mecraftplus.core.vanish;

import net.labymod.api.client.chat.command.Command;

/** /vanishcheck: samme som knappen og tasten. */
public class VanishCheckCommand extends Command {
  public VanishCheckCommand() {
    super("vanishcheck", "vanish");
  }

  @Override
  public boolean execute(String prefix, String[] arguments) {
    VanishChecker.run();
    return true;
  }
}
