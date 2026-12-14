/*
 * This file is part of LiquidBounce (https://github.com/CCBlueX/LiquidBounce)
 *
 * Copyright (c) 2015 - 2026 CCBlueX
 *
 * LiquidBounce is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with LiquidBounce. If not, see <https://www.gnu.org/licenses/>.
 */
package net.ccbluex.liquidbounce.features.module.modules.render

import net.ccbluex.liquidbounce.event.events.OverlayRenderEvent
import net.ccbluex.liquidbounce.event.handler
import net.ccbluex.liquidbounce.features.module.ClientModule
import net.ccbluex.liquidbounce.features.module.ModuleCategories
import net.minecraft.world.item.MaceItem

/**
 * Displays mace smash readiness and useful timing information.
 *
 * Informational only: this module does not aim, select targets, or attack.
 */
object ModuleMaceHelper : ClientModule("MaceHelper", ModuleCategories.RENDER) {

    private val showDurability by boolean("ShowDurability", true)
    private val showCooldown by boolean("ShowCooldown", true)

    @Suppress("unused")
    private val renderHandler = handler<OverlayRenderEvent> { event ->
        val player = mc.player ?: return@handler
        val mace = player.mainHandItem.takeIf { it.item is MaceItem }
            ?: player.offhandItem.takeIf { it.item is MaceItem }

        val lines = mutableListOf(
            "Mace Helper",
            if (mace == null) "Mace: not equipped" else "Mace: equipped",
            "Fall distance: %.2f blocks".format(player.fallDistance),
            if (MaceItem.canSmashAttack(player)) "Smash: READY" else "Smash: not ready"
        )

        if (showCooldown) {
            val cooldown = player.getAttackStrengthScale(0.0f).coerceIn(0.0f, 1.0f)
            lines += "Attack cooldown: ${(cooldown * 100).toInt()}%"
        }

        if (showDurability && mace != null && mace.maxDamage > 0) {
            val remaining = mace.maxDamage - mace.damageValue
            val percent = remaining * 100 / mace.maxDamage
            lines += "Durability: $remaining/${mace.maxDamage} ($percent%)"
        }

        lines.forEachIndexed { index, line ->
            event.context.drawString(mc.font, line, 6, 6 + index * 10, 0xFFFFFFFF.toInt(), true)
        }
    }
}
