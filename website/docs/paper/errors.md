---
sidebar_position: 7
title: Error handling
---

# Error handling

An `@ExceptionHandler` function of a bean receives errors of commands, events and `@Scheduled` tasks. The closest exception type wins. `CommandException` is still sent to the sender as a message.

```kotlin
@Component
class ErrorAdvice(private val messages: Messages) {
    @ExceptionHandler
    fun database(error: SQLException, context: ErrorContext) {
        context.sender?.let { messages.send(it, "error.database") }
    }
}
```
