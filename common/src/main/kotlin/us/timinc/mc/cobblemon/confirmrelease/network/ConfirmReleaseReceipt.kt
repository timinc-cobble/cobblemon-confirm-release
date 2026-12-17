package us.timinc.mc.cobblemon.confirmrelease.network

import com.cobblemon.mod.common.api.net.ClientNetworkPacketHandler
import com.cobblemon.mod.common.api.net.NetworkPacket
import com.cobblemon.mod.common.api.net.ServerNetworkPacketHandler
import com.cobblemon.mod.common.pokemon.Pokemon
import com.cobblemon.mod.common.pokemon.RenderablePokemon
import net.minecraft.client.Minecraft
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.ComponentSerialization
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerPlayer
import us.timinc.mc.cobblemon.confirmrelease.ConfirmRelease
import us.timinc.mc.cobblemon.confirmrelease.ConfirmRelease.modResource
import us.timinc.mc.cobblemon.confirmrelease.ConfirmRelease.Holders.CONFIRM_RELEASE
import us.timinc.mc.cobblemon.confirmrelease.data.ReleaseGuard
import us.timinc.mc.cobblemon.confirmrelease.handler.ConfirmReleaseHandler.finishRelease
import us.timinc.mc.cobblemon.confirmrelease.screen.ConfirmReleaseScreen
import us.timinc.mc.cobblemon.timcore.Holder
import java.util.UUID

object ConfirmReleaseReceipt {
    @JvmRecord
    data class Packet(
        val uuid: UUID,
        val name: Component,
        val message: Component,
        val renderable: RenderablePokemon,
        override val id: ResourceLocation = ID,
    ) : NetworkPacket<Packet> {
        companion object {
            val ID = modResource("net.packet")
            fun decode(buffer: RegistryFriendlyByteBuf) = Packet(
                UUID.fromString(ByteBufCodecs.STRING_UTF8.decode(buffer)),
                ComponentSerialization.STREAM_CODEC.decode(buffer),
                ComponentSerialization.STREAM_CODEC.decode(buffer),
                RenderablePokemon.loadFromBuffer(buffer),
            )
        }
        override fun encode(buffer: RegistryFriendlyByteBuf) {
            ByteBufCodecs.STRING_UTF8.encode(buffer, uuid.toString())
            ComponentSerialization.STREAM_CODEC.encode(buffer, name)
            ComponentSerialization.STREAM_CODEC.encode(buffer, message)
            renderable.saveToBuffer(buffer)
        }
        fun accept() = Response(uuid, true).sendToServer()
        fun reject() = Response(uuid, false).sendToServer()
    }

    @JvmRecord
    data class Response(
        val uuid: UUID,
        val accepted: Boolean,
        override val id: ResourceLocation = ID,
    ) : NetworkPacket<Response> {
        companion object {
            val ID = modResource("net.response")
            fun decode(buffer: RegistryFriendlyByteBuf) = Response(
                UUID.fromString(ByteBufCodecs.STRING_UTF8.decode(buffer)),
                ByteBufCodecs.BOOL.decode(buffer),
            )
        }
        override fun encode(buffer: RegistryFriendlyByteBuf) {
            ByteBufCodecs.STRING_UTF8.encode(buffer, uuid.toString())
            ByteBufCodecs.BOOL.encode(buffer, accepted)
        }
    }

    class Data(val pokemon: Pokemon, val guard: ReleaseGuard) : Holder.ReceiptPacketMaker<Packet> {
        override fun toPacket(id: UUID) = Packet(
            id,
            pokemon.getDisplayName(),
            Component.translatable(guard.message),
            pokemon.asRenderablePokemon(),
        )
    }

    object HandlePacket : ClientNetworkPacketHandler<Packet> {
        override fun handle(packet: Packet, client: Minecraft) {
            client.setScreen(ConfirmReleaseScreen(packet))
        }
    }

    object HandleResponse : ServerNetworkPacketHandler<Response> {
        override fun handle(packet: Response, server: MinecraftServer, player: ServerPlayer) {
            try {
                val receipt = CONFIRM_RELEASE.pullReceipt(packet.uuid, player)
                if (!packet.accepted) {
                    receipt.player.sendSystemMessage(ConfirmRelease.TranslationComponents.releaseCancelled(receipt.data.pokemon))
                    return
                }
                finishRelease(receipt.player, receipt.data.pokemon, packet.uuid)
            } catch (e: Error) {
                ConfirmRelease.debugger.debug(e.message ?: "An error occurred while handling ConfirmReleaseReceipt on server.", true)
            }
        }
    }
}
