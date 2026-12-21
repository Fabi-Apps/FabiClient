/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.velo.title;

import com.fabiclient.mod.ui.velo.util.ClientCompat;

/**
 * Everything the redesigned title / pause menus read from the game that's named differently per Minecraft
 * version - kept in this one place so the menu code itself stays version-free.
 */
public final class MenuInfo {

	private MenuInfo() {
	}

	public static int fps() {
		return net.minecraft.client.Minecraft.getInstance().getFps();
	}

	/** Players on the tab list, or -1 when not connected. */
	public static int playersOnline() {
		var handler = net.minecraft.client.Minecraft.getInstance().getConnection();
		return handler == null ? -1 : handler.getOnlinePlayers().size();
	}

	/** Your own latency in ms as the server reports it, or -1. */
	public static int ping() {
		var mc = net.minecraft.client.Minecraft.getInstance();
		var handler = mc.getConnection();
		if (handler == null || mc.player == null) {
			return -1;
		}
		var entry = handler.getPlayerInfo(mc.player.getUUID());
		return entry == null ? -1 : entry.getLatency();
	}

	/** The key that opens the Velo menu, as the player sees it ("RIGHT SHIFT"). */
	public static String menuKey() {
		try {
			return com.fabiclient.mod.ui.velo.util.VeloKeybinds.OPEN_MOD_MENU.getBoundKeyLocalizedText().getString().toUpperCase(java.util.Locale.ROOT);
		} catch (RuntimeException e) {
			return "";
		}
	}

	public static boolean singleplayer() {
		return ClientCompat.isSingleplayer();
	}

	public static String worldName() {
		return ClientCompat.singleplayerWorldName();
	}

	public static String serverName() {
		return ClientCompat.currentServerName();
	}

	public static String serverAddress() {
		return ClientCompat.currentServerAddress();
	}

	/** The signed-in account's name (also on the title screen, where there's no player yet). */
	public static String username() {
		try {
			return net.minecraft.client.Minecraft.getInstance().getUser().getName();
		} catch (RuntimeException e) {
			return null;
		}
	}

	/** The account's uuid as a string, or null. */
	public static String uuid() {
		try {
			var id = net.minecraft.client.Minecraft.getInstance().getGameProfile() == null ? "" : String.valueOf(net.minecraft.client.Minecraft.getInstance().getGameProfile().id());
			return id == null ? null : id.toString();
		} catch (RuntimeException e) {
			return null;
		}
	}

	/** The icon your saved server list has for {@code address} (case-insensitive), or null. */
	public static byte[] savedServerIcon(String address) {
		try {
			var list = new net.minecraft.client.multiplayer.ServerList(net.minecraft.client.Minecraft.getInstance());
			list.load();
			for (int i = 0; i < list.size(); i++) {
				if (address.equalsIgnoreCase(list.get(i).ip) && list.get(i).getIconBytes() != null) {
					return list.get(i).getIconBytes();
				}
			}
		} catch (RuntimeException e) {
			// no saved list
		}
		return null;
	}

	/** The name your saved server list gives {@code address} (case-insensitive), or null. */
	public static String savedServerName(String address) {
		try {
			var list = new net.minecraft.client.multiplayer.ServerList(net.minecraft.client.Minecraft.getInstance());
			list.load();
			for (int i = 0; i < list.size(); i++) {
				if (address.equalsIgnoreCase(list.get(i).ip)) {
					return list.get(i).name;
				}
			}
		} catch (RuntimeException e) {
			// no saved list
		}
		return null;
	}

	/** The first server in the multiplayer list as {name, address, icon bytes}, or null - "Jump back in" before you've joined one with Velo. */
	public static Object[] firstSavedServer() {
		try {
			var list = new net.minecraft.client.multiplayer.ServerList(net.minecraft.client.Minecraft.getInstance());
			list.load();
			if (list.size() == 0) {
				return null;
			}
			var entry = list.get(0);
			return new Object[] {entry.name, entry.ip, entry.getIconBytes()};
		} catch (RuntimeException e) {
			return null;
		}
	}
}
