package io.github.mrjimin.redstone.paper.scheduler.annotation

/**
 * suspend 함수를 백그라운드에서 반복 실행해요.
 *
 * @param every 반복 간격(초)
 * @param delay 첫 실행 전에만 기다리는 시간(초)
 */
@Target(AnnotationTarget.FUNCTION)
annotation class Scheduled(
    val every: Long,
    val delay: Long = 0,
)