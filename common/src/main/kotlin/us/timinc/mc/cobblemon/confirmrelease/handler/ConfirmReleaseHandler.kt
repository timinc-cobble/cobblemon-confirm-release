package us.timinc.mc.cobblemon.confirmrelease.handler

import com.cobblemon.mod.common.Cobblemon
import com.cobblemon.mod.common.api.events.CobblemonEvents
import com.cobblemon.mod.common.api.events.storage.ReleasePokemonEvent
import com.cobblemon.mod.common.api.storage.party.PartyStore
import com.cobblemon.mod.common.client.settings.ServerSettings
import com.cobblemon.mod.common.pokemon.Pokemon
import net.minecraft.server.level.ServerPlayer
import us.timinc.mc.cobblemon.confirmrelease.ConfirmRelease.Holders.CONFIRM_RELEASE
import us.timinc.mc.cobblemon.confirmrelease.ConfirmRelease.TranslationComponents.releaseConfirmed
import us.timinc.mc.cobblemon.confirmrelease.ConfirmRelease.debugger
import us.timinc.mc.cobblemon.confirmrelease.data.ReleaseGuard
import us.timinc.mc.cobblemon.confirmrelease.network.ConfirmReleaseReceipt
import us.timinc.mc.cobblemon.timcore.AbstractHandler
import us.timinc.mc.cobblemon.timcore.getIdentifier
import java.util.*

object ConfirmReleaseHandler : AbstractHandler<ReleasePokemonEvent.Pre>() {
    override fun handle(evt: ReleasePokemonEvent.Pre) {
        val caseDebugger = debugger.getCaseDebugger()
        val pokemon = evt.pokemon

        val storage = pokemon.storeCoordinates.get()?.store ?: return
        // TODO: I shouldn't have to make this check. Cobblemon shouldn't fire the event if this is the case, but it do.
        if (storage is PartyStore && ServerSettings.preventCompletePartyDeposit && storage.occupied() <= 1) return

        val identifier = pokemon.getIdentifier()
        val releaseGuard = ReleaseGuard.Manager.findMatching(pokemon)
        if (releaseGuard == null) {
            caseDebugger.debug("$identifier does not match any confirm release warnings.")
            return
        }

        caseDebugger.debug("$identifier requires confirmation before release due to release guard ${releaseGuard.id}.")
        evt.cancel()

        val player = evt.player
        val receipt = ConfirmReleaseReceipt.Data(pokemon, releaseGuard)
        val packetId = CONFIRM_RELEASE.hangReceipt(player, receipt)
        caseDebugger.debug("Sending confirm release request to client for ${player.name}. ($packetId)")
        val packet = receipt.toPacket(packetId)
        packet.sendToPlayer(player)
    }

    fun finishRelease(player: ServerPlayer, pokemon: Pokemon, id: UUID) {
        val caseDebugger = debugger.getCaseDebugger(id.toString())
        caseDebugger.debug("Finishing release.")

        val storage = pokemon.storeCoordinates.get()?.store ?: return
        // TODO: I shouldn't have to make this check. Cobblemon shouldn't fire the event if this is the case, but it do. Maybe add that as a fix in TimCore.
        if (storage is PartyStore && Cobblemon.config.preventCompletePartyDeposit && storage.occupied() <= 1) return
        if (!storage.remove(pokemon)) return

        player.sendSystemMessage(releaseConfirmed(pokemon))

        CobblemonEvents.POKEMON_RELEASED_EVENT_POST.post(ReleasePokemonEvent.Post(player, pokemon, storage))
    }
}
