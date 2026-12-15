package com.project.lumina.client.game.module.impl.world

import com.project.lumina.client.R
import com.project.lumina.client.game.InterceptablePacket
import com.project.lumina.client.constructors.Element
import com.project.lumina.client.constructors.CheatCategory
import com.project.lumina.client.util.AssetManager
import org.cloudburstmc.protocol.bedrock.packet.PlayerActionPacket

class FastBreakElement(iconResId: Int = AssetManager.getAsset("ic_pickaxe")) : Element(
    name = "FastBreak",
    category = CheatCategory.World,
    iconResId,
    displayNameResId = AssetManager.getString("module_fastbreak_display_name")
) {
    private val instaBreak by boolValue("Insta Break", false)
    private val multiplier by intValue("Multiplier", 2, 1..10)

    private var breakStart = 0L
    private var lastDestroy = 0L

    override fun beforePacketBound(interceptablePacket: InterceptablePacket) {
        if (!isEnabled) return

        val packet = interceptablePacket.packet
        if (packet !is PlayerActionPacket) return

        when (packet.action) {
            PlayerActionPacket.Action.START_BREAK -> {
                breakStart = System.currentTimeMillis()

                if (instaBreak) {
                    sendDestroy(packet)
                }
            }
            else -> {}
        }

        if (!instaBreak && breakStart > 0) {
            val delay = 1000L / multiplier
            val now = System.currentTimeMillis()
            if (now - breakStart >= delay && now - lastDestroy >= delay) {
                sendDestroy(packet)
                lastDestroy = now
                breakStart = now
            }
        }
    }

    private fun sendDestroy(original: PlayerActionPacket) {
        session.serverBound(PlayerActionPacket().apply {
            runtimeEntityId = original.runtimeEntityId
            action = PlayerActionPacket.Action.PREDICT_DESTROY_BLOCK
            blockPosition = original.blockPosition
            blockFace = original.blockFace
        })
    }
}
