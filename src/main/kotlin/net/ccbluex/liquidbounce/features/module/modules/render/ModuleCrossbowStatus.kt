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
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.CrossbowItem
import net.minecraft.world.item.Item
import net.minecraft.world.item.Items
import org.lwjgl.glfw.GLFW.GLFW_KEY_V

/**
 * A V-toggleable crossbow setup checklist.
 *
 * This module is informational only. It never places blocks, uses items,
 * changes the selected hotbar slot, selects targets, or fires a weapon.
 */
object ModuleCrossbowStatus : ClientModule(
    "CrossbowStatus",
    ModuleCategories.RENDER,
    bind = GLFW_KEY_V
) {

    private val showAmmo by boolean("ShowAmmo", true)
    private val showDurability by boolean("ShowDurability", true)

    private fun count(player: Player, item: Item): Int =
        player.inventory.items.sumOf { stack -> if (stack.item == item) stack.count else 0 }

    @Suppress("unused")
    private val renderHandler = handler<OverlayRenderEvent> { event ->
        val player = mc.player ?: return@handler
        val crossbow = player.mainHandItem.takeIf { it.item is CrossbowItem }
            ?: player.offhandItem.takeIf { it.item is CrossbowItem }

        val lines = mutableListOf(
            "Crossbow setup guide [V]",
            when {
                crossbow == null -> "Crossbow: not in either hand"
                CrossbowItem.isCharged(crossbow) -> "Crossbow: loaded"
                else -> "Crossbow: not loaded"
            },
            "Rail: ${count(player, Items.RAIL)}",
            "Minecart: ${count(player, Items.MINECART)}",
            "Flint & steel: ${count(player, Items.FLINT_AND_STEEL)}"
        )

        if (showAmmo) {
            val arrows = count(player, Items.ARROW)
            val fireworks = count(player, Items.FIREWORK_ROCKET)
            lines += "Ammo: $arrows arrows | $fireworks fireworks"
        }

        if (showDurability && crossbow != null && crossbow.maxDamage > 0) {
            val remaining = crossbow.maxDamage - crossbow.damageValue
            lines += "Durability: $remaining/${crossbow.maxDamage}"
        }

        lines.forEachIndexed { index, line ->
            event.context.drawString(mc.font, line, 6, 6 + index * 10, 0xFFFFFFFF.toInt(), true)
        }
    }
}
