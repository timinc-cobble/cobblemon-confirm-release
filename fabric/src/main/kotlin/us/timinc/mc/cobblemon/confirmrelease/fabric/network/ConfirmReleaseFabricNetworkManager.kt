package us.timinc.mc.cobblemon.confirmrelease.fabric.network

import com.cobblemon.mod.common.NetworkManager
import com.cobblemon.mod.common.api.net.NetworkPacket
import com.cobblemon.mod.fabric.net.FabricPacketInfo
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking
import net.minecraft.server.level.ServerPlayer
import us.timinc.mc.cobblemon.confirmrelease.ConfirmRelease

object ConfirmReleaseFabricNetworkManager : NetworkManager {
    fun registerMessages() {
        ConfirmRelease.Network.s2cPayloads.map { FabricPacketInfo(it) }.forEach { it.registerPacket(client = true) }
        ConfirmRelease.Network.c2sPayloads.map { FabricPacketInfo(it) }.forEach { it.registerPacket(client = false) }
    }

    fun registerClientHandlers() = ConfirmRelease.Network.s2cPayloads.map { FabricPacketInfo(it) }.forEach { it.registerClientHandler() }

    fun registerServerHandlers() = ConfirmRelease.Network.c2sPayloads.map { FabricPacketInfo(it) }.forEach { it.registerServerHandler() }

    override fun sendPacketToPlayer(player: ServerPlayer, packet: NetworkPacket<*>) = ServerPlayNetworking.send(player, packet)

    override fun sendToServer(packet: NetworkPacket<*>) = ClientPlayNetworking.send(packet)
}
