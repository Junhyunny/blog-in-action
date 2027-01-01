// 블로그 글 "코틀린의 Nothing과 바텀 타입(Bottom Type)"의 실행 가능한 예제.
// 컴파일되는 스니펫만 모아 ./gradlew run 으로 동작을 확인할 수 있다.
// 일부러 컴파일되지 않는 예시(변성/타입 에러)는 README.md의 "컴파일 에러 예시"에 정리했다.

// 0. 예제 공통 클래스
open class Animal
class Dog : Animal()
class Cat : Animal()

// 2. Nothing 을 반환하는 함수 (정상적으로 끝나지 않는다)
fun fail(message: String): Nothing = throw IllegalArgumentException(message)

// 3.1 throw 는 Nothing 타입의 표현식이라 엘비스 연산자 오른쪽에 올 수 있다
fun getUsername(username: String?): String =
    username ?: throw IllegalArgumentException("Username is required")

// 3.1 when 의 한 분기에서 Nothing 함수를 호출해도 전체 타입은 String 이다
fun describe(animal: Animal): String = when (animal) {
    is Dog -> "dog"
    is Cat -> "cat"
    else -> fail("Unknown animal")
}

// 3.2 fail(): Nothing 덕분에 null 체크 이후 String 으로 스마트 캐스트된다
fun printLength(text: String?) {
    if (text == null) {
        fail("Text is required")
    }
    println("length = ${text.length}")
}

// 4.1 out T 로 선언한 공변 인터페이스
interface Producer<out T> {
    fun produce(): T
}

class FailingProducer : Producer<Nothing> {
    override fun produce(): Nothing = error("Cannot produce a value")
}

// 5. API 응답 결과 타입: out T 와 Nothing 의 조합
data class ApiError(val message: String)
data class AuthResponse(val token: String)
data class UserResponse(val name: String)

sealed interface ApiResult<out T> {
    data class Success<T>(val response: T) : ApiResult<T>
    data class Failure(val error: ApiError) : ApiResult<Nothing>
}

// 5.2 Failure 가 ApiResult<Nothing> 이므로 map 에서 그대로 전달할 수 있다
fun <T, R> ApiResult<T>.map(transform: (T) -> R): ApiResult<R> = when (this) {
    is ApiResult.Success -> ApiResult.Success(transform(response))
    is ApiResult.Failure -> this
}

fun main() {
    // 1.2 탑 타입 Any? — 모든 값을 담는다
    val anyText: Any? = "Hello"
    val anyAnimal: Any? = Dog()
    val anyNull: Any? = null
    println("[탑 타입] Any? 에 String/Dog/null 모두 대입 가능 -> $anyText, $anyAnimal, $anyNull")

    // 2. null 리터럴의 타입은 Nothing?. null 을 허용하는 모든 타입에 대입된다
    val nothingNull: Nothing? = null
    val nText: String? = nothingNull
    val nInt: Int? = nothingNull
    val nAnimal: Animal? = nothingNull
    println("[Nothing?] null 을 String?/Int?/Animal? 에 대입 -> $nText, $nInt, $nAnimal")

    // 3.1 엘비스 + throw
    println("[Elvis+throw] getUsername(\"junhyunny\") = ${getUsername("junhyunny")}")

    // 3.1 when
    println("[when] describe(Dog)=${describe(Dog())}, describe(Cat)=${describe(Cat())}")

    // 3.2 스마트 캐스트
    print("[smart cast] "); printLength("hello")

    // 3. Nothing 함수가 실제로 제어 흐름을 끊는 모습 (else 분기 → fail)
    try {
        describe(object : Animal() {})
    } catch (e: IllegalArgumentException) {
        println("[Nothing 함수] describe(알 수 없는 동물) → 예외: ${e.message}")
    }

    // 4.1 Producer<Nothing> 은 모든 Producer<T> 의 하위 타입
    val producer: Producer<Nothing> = FailingProducer()
    val stringProducer: Producer<String> = producer
    val intProducer: Producer<Int> = producer
    println("[공변성] Producer<Nothing> 을 Producer<String>/Producer<Int> 로 대입 -> ${stringProducer::class.simpleName}, ${intProducer::class.simpleName}")

    // 4.2 emptyList() 는 List<Nothing> 싱글톤이라 타입이 달라도 같은 객체다
    val names: List<String> = emptyList()
    val animals: List<Animal> = emptyList()
    println("[emptyList] 서로 다른 타입의 빈 리스트가 같은 객체인가? ${(names as Any) === (animals as Any)}")

    // 5. Failure(ApiResult<Nothing>) 는 어떤 응답 타입의 결과로도 쓸 수 있다
    val failure = ApiResult.Failure(ApiError("Network error"))
    val authResult: ApiResult<AuthResponse> = failure
    val userResult: ApiResult<UserResponse> = failure
    println("[ApiResult] Failure 를 AuthResponse/UserResponse 결과로 대입 -> $authResult, $userResult")

    // 5.2 map: Success 는 변환하고, Failure 는 그대로 전달
    val success: ApiResult<Int> = ApiResult.Success(10)
    val mappedSuccess: ApiResult<String> = success.map { "값은 $it" }
    val mappedFailure: ApiResult<String> = failure.map { "never" }
    println("[map] success.map -> $mappedSuccess")
    println("[map] failure.map -> $mappedFailure")
}
