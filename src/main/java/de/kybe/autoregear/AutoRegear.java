package de.kybe.autoregear;

import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.plugin.Plugin;

public class AutoRegear extends Plugin {
	@Override
	public void onLoad() {
		final AutoRegearModule autoRegearModule = new AutoRegearModule();
		RusherHackAPI.getModuleManager().registerFeature(autoRegearModule);

		final AutoRegearCommand autoRegearCommand = new AutoRegearCommand();
		RusherHackAPI.getCommandManager().registerFeature(autoRegearCommand);
	}
	
	@Override
	public void onUnload() {
	}
	
}