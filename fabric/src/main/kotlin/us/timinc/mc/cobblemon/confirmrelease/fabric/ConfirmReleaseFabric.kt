package us.timinc.mc.cobblemon.confirmrelease.fabric

import us.timinc.mc.cobblemon.confirmrelease.ConfirmRelease
import us.timinc.mc.cobblemon.confirmrelease.fabric.network.ConfirmReleaseFabricNetworkManager
import us.timinc.mc.cobblemon.timcore.fabric.AbstractFabricMod

object ConfirmReleaseFabric : AbstractFabricMod(ConfirmRelease) {
    override fun onInitialize() {
        with(ConfirmReleaseFabricNetworkManager) {
            registerMessages()
            registerServerHandlers()
            ConfirmRelease.Network.manager = this
        }
    }
}
