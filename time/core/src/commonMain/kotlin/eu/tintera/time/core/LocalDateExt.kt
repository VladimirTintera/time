package eu.tintera.time.core

import kotlinx.datetime.*

fun LocalDate.moveTo(
    target: DayOfWeek,
    direction: MoveDirection = MoveDirection.Backward
): LocalDate {
    val currentIsoValue = this.dayOfWeek.isoDayNumber
    val firstIsoValue = target.isoDayNumber

    val diff = (currentIsoValue - firstIsoValue + 7) % 7

    return when (direction) {
        MoveDirection.Backward -> {
            val daysToSubtract = if (diff == 0) 7 else diff
            minus(daysToSubtract, DateTimeUnit.DAY)
        }

        MoveDirection.Forward -> {
            val daysToPlus = if (diff == 0) 7 else (7 - diff)
            plus(daysToPlus, DateTimeUnit.DAY)
        }
    }
}


fun LocalDate.moveToOrCurrent(
    target: DayOfWeek,
    direction: MoveDirection = MoveDirection.Backward
): LocalDate {
    if (this.dayOfWeek == target) return this
    return moveTo(target, direction)
}