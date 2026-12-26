@file:Command("fuy")
@file:Alias("fy")

package com.busted_moments.client.commands

import com.busted_moments.client.commands.args.war.WarFilter
import com.busted_moments.client.framework.config.Config
import com.busted_moments.client.framework.text.FUY_PREFIX
import com.busted_moments.client.framework.text.Text
import com.busted_moments.client.framework.text.Text.invoke
import com.busted_moments.client.framework.text.Text.send
import com.busted_moments.client.framework.util.Numbers.escapeCommas
import com.busted_moments.client.framework.util.Numbers.toCommaString
import com.busted_moments.client.framework.wynntils.Ticks
import com.busted_moments.client.models.territories.war.WarModel
import com.essentuan.acf.core.annotations.Alias
import com.essentuan.acf.core.annotations.Argument
import com.essentuan.acf.core.annotations.Command
import com.essentuan.acf.core.annotations.Subcommand
import com.mojang.brigadier.context.CommandContext
import com.wynntils.utils.mc.McUtils.mc
import net.essentuan.esl.time.TimeUnit
import net.essentuan.esl.time.duration.FormatFlag
import net.minecraft.network.chat.ClickEvent
import net.minecraft.network.chat.HoverEvent
import kotlin.math.ceil

private const val WARS_PER_PAGE = 3

@Alias("cf")
@Subcommand("config")
private fun CommandContext<*>.config() {
    Ticks.schedule {
        mc().setScreen(Config.open(mc().screen).build())
    }
}

@Subcommand("wars")
private fun CommandContext<*>.wars(
    @Argument("Filter") filter: WarFilter
) {
    FUY_PREFIX {
        +"You have done ".gray

        val wars = WarModel.asSequence().filter { filter.test(it) }.count()

        +wars.toCommaString().escapeCommas().aqua

        +" war".gray

        if (wars != 1)
            +"s".gray

        +" matching the given ".gray
        +"filter".aqua
        +"!".gray
    }.send()
}

@Subcommand("wars details")
private fun CommandContext<*>.warDetails(
    @Argument("Filter") filter: WarFilter
) = warDetails(0, filter)

@Subcommand("wars details page")
private fun CommandContext<*>.warDetails(
    @Argument("Page") page: Int,
    @Argument("Filter") filter: WarFilter
) {
    val total = WarModel.filter { filter.test(it) }
    val wars = total.asReversed().asSequence().drop(page * WARS_PER_PAGE).take(WARS_PER_PAGE).toList()

    FUY_PREFIX {
        newLine()
        newLine()

        if (wars.isEmpty()) {
            line {
                center {
                    +"There is nothing to display!".white.underline
                }
            }
        } else {
            for (war in wars) {
                val damaged = war.initial != war.final

                center {
                    +war.territory.aqua.underline
                }

                newLine()

                center {
                    +"Controlled by ".gray
                    +war.owner.name.aqua
                    +" [".gray
                    +war.owner.tag.aqua
                    +"]".gray
                }

                newLine()

                center {
                    if (damaged) {
                        +"DPS: ".gray
                        +war.dps.toCommaString().aqua
                        +" | ".gray
                    }

                    +"Duration: ".gray

                    if (war.duration.toSeconds() < 1)
                        +war.duration.print(FormatFlag.COMPACT, TimeUnit.MILLISECONDS).aqua
                    else
                        +war.duration.print(FormatFlag.COMPACT, TimeUnit.SECONDS).aqua
                }

                newLine()
                newLine()

                center {
                    +"${if (damaged) "Initial " else ""}Tower Stats: ".reset.lightPurple
                        .onClick(
                            ClickEvent.Action.COPY_TO_CLIPBOARD,
                            Text { war.initial.appendTo(this) }.stringWithoutFormatting
                        )
                        .onHover(
                            HoverEvent.Action.SHOW_TEXT,
                            Text.component("Click to copy ${if (damaged) "initial " else ""}tower stats")
                        )

                    war.initial.appendTo(this)
                }

                if (damaged) {
                    newLine()

                    val final = war.final

                    center {
                        +"Final Tower Stats: ".reset.lightPurple
                            .onClick(
                                ClickEvent.Action.COPY_TO_CLIPBOARD,
                                Text { final.appendTo(this) }.stringWithoutFormatting
                            )
                            .onHover(
                                HoverEvent.Action.SHOW_TEXT,
                                Text.component("Click to copy final tower stats")
                            )

                        final.appendTo(this)
                    }
                }

                newLine()
            }
        }

        newLine()

        center {
            val maxPages = ceil(total.size / WARS_PER_PAGE.toDouble()).toInt()
            val hasNext = page < maxPages - 1
            val hasPrevious = page > 0

            if (hasPrevious) {
                +"⋘".white.onClick(ClickEvent.Action.RUN_COMMAND, "/fuy wars details page ${page - 1} $filter")
            } else {
                +"⋘".darkGray.strikethrough
            }

            +"   ".reset

            +(page + 1).toString().white
            +"/".gray
            +maxPages.coerceAtLeast(1).toString().white
            +"   ".reset

            if (hasNext) {
                +"⋙".white.onClick(ClickEvent.Action.RUN_COMMAND, "/fuy wars details page ${page + 1} $filter")
            } else {
                +"⋙".darkGray.strikethrough
            }
        }
    }.send()
}
