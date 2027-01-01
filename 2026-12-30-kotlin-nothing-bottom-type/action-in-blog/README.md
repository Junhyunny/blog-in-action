# 코틀린의 Nothing과 바텀 타입 — 예제 코드

블로그 글 [코틀린의 Nothing과 바텀 타입(Bottom Type)](https://junhyunny.github.io/kotlin/kotlin-nothing-bottom-type/)의 예제 코드다. 글에서 설명한 스니펫 가운데 **컴파일되는 것만** 모아 하나의 실행 가능한 프로그램으로 만들었다.

Kotlin/JVM, Gradle application 플러그인을 사용한다. JDK 21 이상이면 Gradle 래퍼가 필요한 도구를 알아서 내려받는다.

## 실행 방법

```bash
./gradlew run
```

## 실행 결과

```
[탑 타입] Any? 에 String/Dog/null 모두 대입 가능 -> Hello, Dog@..., null
[Nothing?] null 을 String?/Int?/Animal? 에 대입 -> null, null, null
[Elvis+throw] getUsername("junhyunny") = junhyunny
[when] describe(Dog)=dog, describe(Cat)=cat
[smart cast] length = 5
[Nothing 함수] describe(알 수 없는 동물) → 예외: Unknown animal
[공변성] Producer<Nothing> 을 Producer<String>/Producer<Int> 로 대입 -> FailingProducer, FailingProducer
[emptyList] 서로 다른 타입의 빈 리스트가 같은 객체인가? true
[ApiResult] Failure 를 AuthResponse/UserResponse 결과로 대입 -> Failure(...), Failure(...)
[map] success.map -> Success(response=값은 10)
[map] failure.map -> Failure(error=ApiError(message=Network error))
```

## 파일

| 파일 | 내용 |
| --- | --- |
| `src/main/kotlin/Main.kt` | 글의 컴파일되는 예제(탑/바텀 타입, Nothing 제어 흐름, 공변성, emptyList, ApiResult)를 모은 실행 코드 |
| `build.gradle.kts` | Kotlin/JVM + application 플러그인 설정 |

## 컴파일 에러 예시

글에는 "왜 안 되는지"를 보여주려고 **일부러 컴파일되지 않는** 예시가 섞여 있다. 아래 코드는 실행 파일에 넣지 않았다. 직접 확인하려면 `Main.kt`에 붙여 넣고 빌드하면 컴파일 오류를 볼 수 있다.

```kotlin
// 1.2 Any 는 null 을 담을 수 없다
val notNull: Any = null // 컴파일 오류

// 2. 블록 본문을 가진 함수가 끝까지 실행될 수 있으면 Nothing 을 반환할 수 없다
fun printMessage(): Nothing {
    println("Hello")
} // 컴파일 오류

// 3.2 반환 타입을 Unit 으로 추론하면 스마트 캐스트가 되지 않는다
fun fail(message: String) { // 반환 타입은 Unit
    throw IllegalArgumentException(message)
}
fun printLength(text: String?) {
    if (text == null) { fail("Text is required") }
    println(text.length) // 컴파일 오류
}

// 4.3 스타 프로젝션의 쓰기 타입은 Nothing 이라 아무 값도 전달할 수 없다
fun example(consumer: Consumer<*>) {
    consumer.consume("Hello") // 컴파일 오류
    consumer.consume(null)    // 컴파일 오류
}

// 5.1 out T 가 없으면 Failure 를 다른 응답 타입의 결과로 반환할 수 없다
sealed interface ApiResult<T> { /* ... */ }
val userResult: ApiResult<UserResponse> =
    ApiResult.Failure(ApiError("Network error")) // 컴파일 오류

// 5.2 Nothing 없이 Failure<T> 로 선언하면 map 에서 그대로 전달할 수 없다
is ApiResult.Failure -> this // 컴파일 오류
```
