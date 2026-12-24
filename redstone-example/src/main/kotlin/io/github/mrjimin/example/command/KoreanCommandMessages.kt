package io.github.mrjimin.example.command

import io.github.mrjimin.redstone.annotation.Component
import io.github.mrjimin.redstone.paper.command.CommandMessages

@Component
class KoreanCommandMessages : CommandMessages {
    override fun noPermission() = "권한이 없어요."
    override fun playersOnly() = "플레이어만 사용할 수 있어요."
    override fun consoleOnly() = "콘솔에서만 사용할 수 있어요."
    override fun unsupportedSender() = "이 대상은 사용할 수 없어요."
    override fun cooldown(seconds: Int) = "${seconds}초 뒤에 다시 사용할 수 있어요."
    override fun invalidArgument(input: String) = "잘못된 값: $input"
    override fun outOfRange(name: String, min: Long, max: Long) = "$name 값은 $min~$max 사이여야 해요."
    override fun usage(usage: String) = "사용법: $usage"
}
