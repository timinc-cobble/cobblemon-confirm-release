package us.timinc.mc.cobblemon.confirmrelease.screen

import com.cobblemon.mod.common.api.gui.blitk
import com.cobblemon.mod.common.client.CobblemonResources
import com.cobblemon.mod.common.client.gui.CobblemonRenderable
import com.cobblemon.mod.common.client.render.drawScaledText
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.Button
import net.minecraft.client.sounds.SoundManager
import net.minecraft.network.chat.CommonComponents
import us.timinc.mc.cobblemon.confirmrelease.ConfirmRelease.modResource

class ConfirmReleaseButton(x: Int, y: Int, cancel: Boolean, onPress: OnPress) :
    Button(x, y, WIDTH, HEIGHT, if (cancel) CommonComponents.GUI_CANCEL else CommonComponents.GUI_PROCEED,
        onPress, DEFAULT_NARRATION), CobblemonRenderable {
    companion object {
        private const val WIDTH = 48
        private const val HEIGHT = 16
        private val cancelTexture = modResource("textures/gui/confirm_screen_btn_cancel.png")
        private val proceedTexture = modResource("textures/gui/confirm_screen_btn_proceed.png")
    }

    private val texture = if (cancel) cancelTexture else proceedTexture

    override fun playDownSound(soundManager: SoundManager) {}

    override fun renderWidget(context: GuiGraphics, mouseX: Int, mouseY: Int, delta: Float) {
        blitk(
            matrixStack = context.pose(),
            texture = texture,
            x = x,
            y = y,
            width = WIDTH,
            height = HEIGHT,
            textureHeight = HEIGHT * 2,
            vOffset = if (isHoveredOrFocused) HEIGHT else 0
        )
        drawScaledText(
            context = context,
            font = CobblemonResources.DEFAULT_LARGE,
            text = message.copy(),
            x = x + WIDTH / 2,
            y = y + HEIGHT / 2 - 5,
            shadow = true,
            centered = true
        )
    }
}
