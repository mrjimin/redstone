---
sidebar_position: 7
title: 에러 처리
---

# 에러 처리

빈의 `@ExceptionHandler` 함수가 명령어, 이벤트, `@Scheduled`에서 난 에러를 받아요. 가장 가까운 예외 타입이 선택돼요. `CommandException`은 지금처럼 메시지로 전달돼요.

```kotlin
@Component
class ErrorAdvice(private val lang: ErrorLang) {
    @ExceptionHandler
    fun database(error: SQLException, context: ErrorContext) {
        context.sender?.let { lang.database(it) }
    }
}
```
