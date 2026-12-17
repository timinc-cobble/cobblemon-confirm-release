package us.timinc.mc.cobblemon.confirmrelease.fabric

import net.fabricmc.api.ClientModInitializer
import us.timinc.mc.cobblemon.confirmrelease.ConfirmRelease
import us.timinc.mc.cobblemon.confirmrelease.fabric.network.ConfirmReleaseFabricNetworkManager

object ConfirmReleaseFabricClient: ClientModInitializer {
    override fun onInitializeClient() {
        (ConfirmRelease.Network.manager as ConfirmReleaseFabricNetworkManager).registerClientHandlers()
    }
}
