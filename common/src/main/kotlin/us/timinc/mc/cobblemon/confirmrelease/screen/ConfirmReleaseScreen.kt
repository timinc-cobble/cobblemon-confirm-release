package us.timinc.mc.cobblemon.confirmrelease.screen

import com.cobblemon.mod.common.api.gui.blitk
import com.cobblemon.mod.common.client.gui.CobblemonRenderable
import com.cobblemon.mod.common.client.gui.summary.widgets.ModelWidget
import com.cobblemon.mod.common.util.cobblemonResource
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.screens.Screen
import net.minecraft.util.FormattedCharSequence
import org.lwjgl.glfw.GLFW
import us.timinc.mc.cobblemon.confirmrelease.ConfirmRelease.TranslationComponents.confirmRelease
import us.timinc.mc.cobblemon.confirmrelease.ConfirmRelease.modResource
import us.timinc.mc.cobblemon.confirmrelease.network.ConfirmReleaseReceipt

// Adapted from Gitoido's Catch On Defeat confirmation screen.
class ConfirmReleaseScreen(private val packet: ConfirmReleaseReceipt.Packet) :
    Screen(confirmRelease(packet.name)), CobblemonRenderable {
    companion object {
        private const val BASE_WIDTH = 239
        private const val BASE_HEIGHT = 116
        private const val TEXT_SCALE = 0.5f
        private const val VISIBLE_LINES = 8

        private val base = modResource("textures/gui/confirm_screen_base.png")
        private val backgroundBallResource = cobblemonResource("textures/gui/starterselection/background_poke_ball.png")
        private val platformResource = cobblemonResource("textures/gui/starterselection/platform_base.png")
        private val platformShadow = cobblemonResource("textures/gui/pokedex/platform_shadow.png")
    }

    private var responded = false
    private var ticksElapsed = 0
    private var scrollLine = 0
    private var lines: List<FormattedCharSequence> = emptyList()

    override fun renderBlurredBackground(delta: Float) {}

    override fun renderMenuBackground(context: GuiGraphics) {}

    override fun init() {
        val x = (width - BASE_WIDTH) / 2
        val y = (height - BASE_HEIGHT) / 2
        lines = font.split(title.copy().append("\n").append(packet.message), (96 / TEXT_SCALE).toInt())
        scrollLine = scrollLine.coerceAtMost((lines.size - VISIBLE_LINES).coerceAtLeast(0))

        addRenderableWidget(
            ModelWidget(
                pX = x + 6, pY = y + 7,
                pWidth = 118, pHeight = 100,
                pokemon = packet.renderable,
                baseScale = 2.7f,
                playCryOnClick = true,
                offsetY = -12.0
            )
        )
        addRenderableWidget(ConfirmReleaseButton(x + 134, y + 63, cancel = false) {
            respond(accepted = true)
            onClose()
        })
        addRenderableWidget(ConfirmReleaseButton(x + 186, y + 63, cancel = true) {
            respond(accepted = false)
            onClose()
        })
    }

    override fun render(context: GuiGraphics, mouseX: Int, mouseY: Int, delta: Float) {
        val matrices = context.pose()
        val x = (width - BASE_WIDTH) / 2
        val y = (height - BASE_HEIGHT) / 2

        // Background
        blitk(
            matrixStack = matrices,
            texture = cobblemonResource("textures/gui/starterselection/background.png"),
            x = x + 6,
            y = y + 7,
            width = 118,
            height = 100
        )

        blitk(
            matrixStack = matrices,
            texture = backgroundBallResource,
            x = x + 10.5,
            y = y + 2.5,
            width = 109,
            height = 109,
            textureHeight = 1744,
            vOffset = (ticksElapsed / 3 % 16) * 109
        )

        // Platform
        blitk(
            matrixStack = matrices,
            texture = platformResource,
            x = x + 8.5, y = y + 78,
            width = 113, height = 32
        )

        val type = packet.renderable.form.primaryType
        blitk(
            matrixStack = matrices,
            texture = cobblemonResource("textures/gui/starterselection/starter_platform_base_${type.showdownId}.png"),
            x = x + 8.5, y = y + 72,
            width = 113, height = 30
        )

        blitk(
            matrixStack = matrices,
            texture = platformShadow,
            x = (x + 43) / 0.5F,
            y = (y + 83.5) / 0.5F,
            width = 90, height = 20,
            scale = 0.5F
        )

        // Base
        blitk(
            matrixStack = matrices,
            texture = base,
            x = x, y = y,
            width = BASE_WIDTH, height = BASE_HEIGHT
        )

        matrices.pushPose()
        matrices.scale(TEXT_SCALE, TEXT_SCALE, 1f)
        lines.drop(scrollLine).take(VISIBLE_LINES).forEachIndexed { index, line ->
            context.drawString(font, line, ((x + 136) / TEXT_SCALE).toInt(),
                ((y + 19) / TEXT_SCALE).toInt() + index * 11, 0xFFFFFF, true)
        }
        matrices.popPose()
        if (scrollLine > 0) context.drawString(font, "↑", x + 228, y + 12, 0xFFFFFF)
        if (scrollLine + VISIBLE_LINES < lines.size) context.drawString(font, "↓", x + 228, y + 54, 0xFFFFFF)

        super.render(context, mouseX, mouseY, delta)
    }

    override fun mouseScrolled(mouseX: Double, mouseY: Double, scrollX: Double, scrollY: Double): Boolean {
        val x = (width - BASE_WIDTH) / 2
        val y = (height - BASE_HEIGHT) / 2
        if (lines.size > VISIBLE_LINES && mouseX >= x + 134 && mouseX < x + 234 &&
            mouseY >= y + 12 && mouseY < y + 63 && scrollY != 0.0
        ) {
            scrollLine = (scrollLine - if (scrollY > 0) 1 else -1).coerceIn(0, lines.size - VISIBLE_LINES)
            return true
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY)
    }

    private fun respond(accepted: Boolean) {
        if (responded) return
        responded = true
        if (accepted) packet.accept() else packet.reject()
    }

    override fun removed() {
        super.removed()
        respond(accepted = false)
    }

    override fun keyPressed(keyCode: Int, scanCode: Int, modifiers: Int): Boolean {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE && shouldCloseOnEsc()) {
            respond(accepted = false)
            onClose()
            return true
        }
        return super.keyPressed(keyCode, scanCode, modifiers)
    }

    override fun tick() {
        ticksElapsed++
    }
}
