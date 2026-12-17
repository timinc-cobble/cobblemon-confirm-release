package us.timinc.mc.cobblemon.confirmrelease.neoforge

import net.neoforged.fml.common.Mod
import us.timinc.mc.cobblemon.confirmrelease.ConfirmRelease
import us.timinc.mc.cobblemon.confirmrelease.MOD_ID
import us.timinc.mc.cobblemon.confirmrelease.neoforge.network.ConfirmReleaseNeoForgeNetworkManager
import us.timinc.mc.cobblemon.timcore.neoforge.AbstractNeoForgeMod
import thedarkcolour.kotlinforforge.neoforge.forge.MOD_BUS

@Mod(MOD_ID)
object ConfirmReleaseNeoForge : AbstractNeoForgeMod(ConfirmRelease) {
    init {
        ConfirmRelease.Network.manager = ConfirmReleaseNeoForgeNetworkManager
        MOD_BUS.addListener((ConfirmRelease.Network.manager as ConfirmReleaseNeoForgeNetworkManager)::registerMessages)
    }
}
