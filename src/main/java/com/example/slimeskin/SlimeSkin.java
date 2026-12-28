package com.example.slimeskin;

import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.play.ClientPlayNetHandler;
import net.minecraft.client.network.play.NetworkPlayerInfo;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ExtensionPoint;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.network.FMLNetworkConstants;
import org.apache.commons.lang3.tuple.Pair;

import java.lang.reflect.Field;
import java.util.Map;

@Mod("slimeskin")
public class SlimeSkin {
    private static final ResourceLocation SKIN =
            new ResourceLocation("slimeskin", "textures/entity/skin.png");

    public SlimeSkin() {
        // Client-only mod: don't require it on servers
        ModLoadingContext.get().registerExtensionPoint(ExtensionPoint.DISPLAYTEST,
                () -> Pair.of(() -> FMLNetworkConstants.IGNORESERVERONLY, (version, network) -> true));
        MinecraftForge.EVENT_BUS.register(this);
    }

    // Reapplied every tick so a late download of your real skin can't overwrite it
    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        ClientPlayNetHandler connection = mc.getConnection();
        if (mc.player == null || connection == null) return;
        NetworkPlayerInfo info = connection.getPlayerInfo(mc.player.getUniqueID());
        if (info != null) apply(info);
    }

    // Fields are found by type, so no obfuscated names are needed
    @SuppressWarnings("unchecked")
    private static void apply(NetworkPlayerInfo info) {
        try {
            for (Field field : NetworkPlayerInfo.class.getDeclaredFields()) {
                if (field.getType() == Map.class) {
                    field.setAccessible(true);
                    ((Map<MinecraftProfileTexture.Type, ResourceLocation>) field.get(info))
                            .put(MinecraftProfileTexture.Type.SKIN, SKIN);
                } else if (field.getType() == String.class) {
                    field.setAccessible(true);
                    field.set(info, "default"); // wide (4 pixel) arms
                }
            }
        } catch (IllegalAccessException e) {
            throw new RuntimeException("Could not replace the player skin", e);
        }
    }
}
