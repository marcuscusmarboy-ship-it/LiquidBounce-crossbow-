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
 * LiquidBounce is distributed in the hope that it will be useful,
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
import net.minecraft.world.item.CrossbowItem
import net.minecraft.world.item.Items

/**
 * Displays information about the crossbow currently held by the player.
 *
 * This is an informational HUD only: it never changes player input, selects targets,
 * charges the weapon, or fires it.
 */
object ModuleCrossbowStatus : ClientModule("CrossbowStatus", ModuleCategories.RENDER) {

    private val showAmmo by boolean("ShowAmmo", true)
    private val showDurability by boolean("ShowDurability", true)

    @Suppress("unused")
    private val renderHandler = handler<OverlayRenderEvent> { event ->
        val player = mc.player ?: return@handler
        val stack = player.mainHandItem.takeIf { it.item is CrossbowItem }
            ?: player.offhandItem.takeIf { it.item is CrossbowItem }
            ?: return@handler

        val lines = mutableListOf(
            "Crossbow: " + if (CrossbowItem.isCharged(stack)) "Loaded" else "Not loaded"
        )

        if (showAmmo) {
            val arrows = player.inventory.items.sumOf { itemStack ->
                if (itemStack.item == Items.ARROW) itemStack.count else 0
            }
            val fireworks = player.inventory.items.sumOf { itemStack ->
                if (itemStack.item == Items.FIREWORK_ROCKET) itemStack.count else 0
            }
            lines += "Ammo: \u0024arrows arrows | \u0024fireworks fireworks"
        }

        if (showDurability && stack.maxDamage > 0) {
            val remaining = stack.maxDamage - stack.damageValue
            lines += "Durability: \u0024remaining/\u0024{stack.maxDamage}"
        }

        lines.forEachIndexed { index, line ->
            event.context.drawString(mc.font, line, 6, 6 + index * 10, 0xFFFFFFFF.toInt(), true)
        }
    }
}
