@file:JvmName("KotlinMastery")
@file:OptIn(ExperimentalContracts::class)
@file:Suppress("unused", "UNUSED_VARIABLE", "UNUSED_PARAMETER", "MemberVisibilityCanBePrivate")

/*
 * ============================================================================
 *  KOTLIN MASTERY — every language feature in one runnable file
 * ============================================================================
 *  Targets Kotlin 2.2+ (this project uses 2.4.20) + kotlinx.coroutines 1.11.
 *  This file lives at the project root, OUTSIDE any source set, so it never
 *  affects the app build. Read it top to bottom, or jump to a section:
 *
 *   01 Basics: variables, types, literals, strings
 *   02 Null safety
 *   03 Control flow: if / when / loops / ranges / labels
 *   04 Functions: defaults, varargs, infix, tailrec, local, extensions
 *   05 Lambdas & higher-order functions, function types, references
 *   06 inline / noinline / crossinline / reified
 *   07 Classes: constructors, properties, inheritance, interfaces
 *   08 Special classes: data, enum, sealed, object, companion, value, nested
 *   09 Delegation: class delegation + delegated properties
 *   10 Generics: variance, constraints, star projection, T & Any
 *   11 Collections, arrays, sequences
 *   12 Scope functions: let / run / with / apply / also
 *   13 Exceptions, Nothing, Result, preconditions
 *   14 Operator overloading & destructuring
 *   15 Type-safe builders (DSLs)
 *   16 Coroutines: structured concurrency, cancellation, errors
 *   17 Flow, StateFlow, SharedFlow, Channel, Mutex
 *   18 Annotations, opt-in, contracts, reflection, JVM interop, time
 *   19 Newer / preview features (context parameters etc.)
 * ============================================================================
 */

package kotlinmastery

import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.InvocationKind
import kotlin.contracts.contract
import kotlin.coroutines.resume
import kotlin.math.PI
import kotlin.properties.Delegates
import kotlin.properties.ReadWriteProperty
import kotlin.reflect.KProperty
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.measureTime
import kotlin.time.measureTimedValue
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineName
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.cancel
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.zip
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

fun main() {
    section("01 Basics", ::basics)
    section("02 Null safety", ::nullSafety)
    section("03 Control flow", ::controlFlow)
    section("04 Functions", ::functions)
    section("05 Lambdas & higher-order", ::lambdas)
    section("06 Inline & reified", ::inlineAndReified)
    section("07 Classes", ::classes)
    section("08 Special classes", ::specialClasses)
    section("09 Delegation", ::delegation)
    section("10 Generics", ::generics)
    section("11 Collections", ::collections)
    section("12 Scope functions", ::scopeFunctions)
    section("13 Exceptions", ::exceptions)
    section("14 Operators & destructuring", ::operatorsAndDestructuring)
    section("15 DSL builders", ::dslBuilders)
    section("16 Coroutines", ::coroutines)
    section("17 Flow & channels", ::flowsAndChannels)
    section("18 Annotations, contracts, reflection, time", ::metaFeatures)
}

private fun section(title: String, body: () -> Unit) {
    println("\n===== $title =====")
    body()
}

// ============================================================================
// 01 BASICS
// ============================================================================

const val APP_NAME = "KotlinMastery"   // compile-time constant: primitives/String only
val topLevelVal = "top-level property" // top-level declarations need no class

private fun basics() {
    // val = read-only reference, var = reassignable. Prefer val.
    val language = "Kotlin"            // type inferred: String
    var version: Double = 2.4          // explicit type
    version += 0.1

    // Numeric types & literals. There is NO implicit widening: convert explicitly.
    val int = 42                       // Int (32-bit)
    val long = 42L                     // Long (64-bit)
    val million = 1_000_000            // underscores for readability
    val hex = 0xFF                     // 255
    val binary = 0b1010                // 10
    val double = 3.14                  // Double
    val float = 3.14f                  // Float
    val sci = 1.5e3                    // 1500.0
    val byte: Byte = 127
    val short: Short = 32_000
    val widened: Long = int.toLong()   // val bad: Long = int  // does not compile
    val uInt: UInt = 42u               // unsigned types: UByte, UShort, UInt, ULong
    val uLong = 42uL
    println("7 / 2 = ${7 / 2}, 7 / 2.0 = ${7 / 2.0}, 7 % 2 = ${7 % 2}")

    // Bitwise operations are named infix functions, not symbols.
    println("shl=${1 shl 3} and=${6 and 3} or=${6 or 3} xor=${6 xor 3} inv=${0.inv()}")

    // Char & Boolean
    val ch = 'a'
    println("code=${ch.code} next=${ch + 1} digit=${'7'.digitToInt()} upper=${ch.uppercaseChar()}")
    val bool = true && !false || false

    // Strings: templates, raw strings, common operations
    println("Hello, $language! Length = ${language.length}")
    val raw = """
        |SELECT *
        |FROM characters   -- no escaping needed: \n stays literal
    """.trimMargin()
    println(raw)
    val json = $$"""{"$schema": "v1", "lang": "$$language"}"""  // multi-dollar interpolation (2.2+)
    println(json)
    println("%.2f | %5d | %s".format(3.14159, 42, "fmt"))
    println("  pad ".trim().padStart(6, '*') + " " + "a,b,c".split(",") + " " + "abc".reversed())
    println(buildString { append("built "); repeat(3) { append(it) } })

    // Equality: == is structural (calls equals), === is referential.
    val a = listOf(1, 2)
    val b = listOf(1, 2)
    println("a == b: ${a == b}, a === b: ${a === b}")

    // Conversions
    println("${"42".toInt()} ${"x".toIntOrNull()} ${3.99.toInt()} ${65.toChar()} ${int.toString(2)}")

    // Type hierarchy: Any (root), Unit (no meaningful value), Nothing (never returns).
    val anything: Any = 1
    val unit: Unit = println("println returns Unit")
}

// ============================================================================
// 02 NULL SAFETY
// ============================================================================

private class Address(val city: String?)
private class Customer(val name: String, val address: Address?)

private fun nullSafety() {
    var nonNull: String = "never null"
    var nullable: String? = null       // '?' makes a type nullable

    println(nullable?.length)          // ?.  safe call -> null
    println(nullable?.length ?: 0)     // ?:  Elvis operator: default value
    // nullable!!.length               // !!  throws NullPointerException if null — avoid

    val customer: Customer? = Customer("Rick", Address(null))
    println(customer?.address?.city ?: "no city")  // safe-call chain

    // Smart cast: after a null check the compiler treats it as non-null.
    nullable = "now set"
    if (nullable != null) println(nullable.length)

    // let runs only for non-null values
    nullable?.let { println("non-null value: $it") }

    // Elvis with return/throw: early exit
    fun cityOf(c: Customer?): String {
        val address = c?.address ?: return "no address"

        return address.city ?: throw IllegalStateException("city missing")
    }
    println(cityOf(null))

    // Safe cast: as? returns null instead of throwing ClassCastException
    val any: Any = "text"
    val number: Int? = any as? Int
    val text: String = any as String   // unsafe cast
    println("as? -> $number")

    // Nullable collections & helpers
    val mixed: List<Int?> = listOf(1, null, 3)
    println(mixed.filterNotNull() + listOfNotNull(null, 4))
    println("".ifEmpty { "fallback" } + " " + null.orEmpty().isEmpty() + " " + " ".isNullOrBlank())

    // Extension on a nullable receiver: callable on null
    fun String?.orDash() = this ?: "-"
    println(null.orDash())

    // lateinit: non-null var initialised later (see Temperature.label in section 07)
    // Platform types (String!) come from Java: the compiler cannot know nullability — declare it yourself.
}

// ============================================================================
// 03 CONTROL FLOW
// ============================================================================

private fun describe(x: Any?): String = when (x) {     // when as an expression
    null -> "null"
    0, 1 -> "zero or one"                              // multiple values
    in 2..9 -> "single digit"                          // range check
    is Int -> "int $x"                                 // type check + smart cast
    is String if x.isBlank() -> "blank string"         // guard condition (2.2+)
    is String -> "string of length ${x.length}"
    is List<*> -> "list of ${x.size}"
    !is Number -> "not a number"
    else -> "other number"
}

private fun controlFlow() {
    // if is an expression (no ternary operator in Kotlin)
    val max = if (3 > 2) 3 else 2

    println(listOf(null, 1, 5, 42, " ", "hi", listOf(1), 2.5, 'c').map(::describe))

    // when without a subject = cleaner if/else-if chain
    val temp = 25
    val feel = when {
        temp < 10 -> "cold"
        temp < 28 -> "nice"
        else -> "hot"
    }
    // capture the subject in a variable scoped to the when
    val parity = when (val r = temp % 2) {
        0 -> "even"
        else -> "odd (remainder $r)"
    }
    println("$feel, $parity")

    // Ranges & progressions
    print("ranges: ")
    for (i in 1..3) print(i)                 // 1 2 3   closed range
    for (i in 1..<3) print(i)                // 1 2     open-ended (same as until)
    for (i in 6 downTo 0 step 3) print(i)    // 6 3 0
    for (c in 'a'..'c') print(c)
    println(" | 5 in 1..10 = ${5 in 1..10}, 15.coerceIn(1, 10) = ${15.coerceIn(1, 10)}")

    // Iterating collections
    val items = listOf("a", "b", "c")
    for (item in items) print(item)
    for (i in items.indices) print(i)
    for ((index, value) in items.withIndex()) print("$index=$value ")
    items.forEachIndexed { i, v -> print("$i:$v ") }
    repeat(2) { print("r$it ") }
    println()

    // while / do-while
    var n = 3
    while (n > 0) n--
    do { n++ } while (n < 3)

    // Labels: break/continue an outer loop
    outer@ for (i in 1..3) {
        for (j in 1..3) {
            if (j == 2) continue@outer
            if (i == 3) break@outer
            print("($i,$j)")
        }
    }
    // return@label: return from the lambda only, not the enclosing function
    items.forEach {
        if (it == "b") return@forEach        // acts like 'continue'
        print(it)
    }
    run loop@{
        items.forEach {
            if (it == "b") return@loop       // acts like 'break'
            print(it)
        }
    }
    // Non-local break/continue inside inline lambdas (2.2+)
    for (raw in listOf("1", "x", "3", "stop", "5")) {
        val num = raw.toIntOrNull() ?: run { if (raw == "stop") break else continue }
        print(" n=$num")
    }
    println()
}

// ============================================================================
// 04 FUNCTIONS
// ============================================================================

fun add(a: Int, b: Int): Int { return a + b }                  // block body
fun multiply(a: Int, b: Int) = a * b                           // expression body, inferred return type
fun greet(name: String = "World", punctuation: String = "!") = "Hello, $name$punctuation" // defaults
fun sumAll(vararg numbers: Int): Int = numbers.sum()           // vararg -> IntArray
infix fun Int.pow(exp: Int): Int = (1..exp).fold(1) { acc, _ -> acc * this } // infix call: 2 pow 10
tailrec fun gcd(a: Int, b: Int): Int = if (b == 0) a else gcd(b, a % b)     // compiled to a loop
fun fail(message: String): Nothing = throw IllegalStateException(message)   // never returns

// Extension function: adds a method to a type without inheritance (resolved statically).
fun String.isPalindrome(): Boolean = this == reversed()
// Extension property (no backing field allowed)
val String.lastChar: Char get() = this[lastIndex]
// Generic extension
fun <T> List<T>.secondOrNull(): T? = if (size >= 2) this[1] else null

private fun functions() {
    println(add(1, 2) + multiply(3, 4))
    println(greet() + " " + greet("Morty") + " " + greet(punctuation = "?"))   // named arguments
    println(sumAll(1, 2, 3) + sumAll(*intArrayOf(4, 5)))                        // * = spread operator
    println("${2 pow 10} ${gcd(48, 18)} ${"level".isPalindrome()} ${"abc".lastChar} ${listOf(1, 2).secondOrNull()}")

    // Local function: can access variables of the enclosing function (closure)
    val prefix = ">> "
    fun log(msg: String) = println(prefix + msg)
    log("local functions capture outer variables")

    // Unit-returning function; Unit is optional in the signature
    fun sideEffect(): Unit = println("returns Unit")
    sideEffect()

    // Member functions win over extensions with the same signature.
    // Overloads are resolved at compile time by the static type.
}

// ============================================================================
// 05 LAMBDAS & HIGHER-ORDER FUNCTIONS
// ============================================================================

typealias Predicate<T> = (T) -> Boolean                         // typealias: a new name, not a new type

fun <T> List<T>.customFilter(predicate: Predicate<T>): List<T> { // takes a function
    val result = mutableListOf<T>()
    for (item in this) if (predicate(item)) result += item
    return result
}

fun multiplier(factor: Int): (Int) -> Int = { it * factor }      // returns a function
fun counter(): () -> Int { var count = 0; return { ++count } }   // closure captures & mutates state
fun isEven(n: Int) = n % 2 == 0

private fun lambdas() {
    val square: (Int) -> Int = { x -> x * x }                    // lambda with explicit type
    val sum = { a: Int, b: Int -> a + b }                        // parameter types inside
    val anonymous = fun(x: Int): Int { return x + 1 }            // anonymous function ('return' is local)
    val nullableFn: ((Int) -> Int)? = null
    println("${square(4)} ${sum(1, 2)} ${anonymous(1)} ${nullableFn?.invoke(1)}")

    val nums = listOf(1, 2, 3, 4, 5, 6)
    println(nums.customFilter { it > 3 })                        // trailing lambda + implicit 'it'
    println(nums.fold(0) { acc, n -> acc + n })

    // Function references
    println(nums.filter(::isEven))                               // top-level function
    println(listOf("a", "bb").map(String::length))               // member reference (unbound)
    val bound: () -> String = "hello"::uppercase                 // bound reference (type picks the overload)
    val ctor = ::Person                                          // constructor reference
    println(bound() + " " + ctor("Summer", 17, "Earth"))

    // Function type with receiver: 'this' inside the lambda is the receiver
    val double: Int.() -> Int = { this * 2 }
    println(5.double())

    val triple = multiplier(3)
    val next = counter()
    println("${triple(5)} ${next()} ${next()}")

    // Destructuring & unused params in lambdas
    mapOf("a" to 1).forEach { (key, value) -> print("$key=$value ") }
    mapOf("b" to 2).forEach { (_, value) -> println(value) }

    // SAM conversion: a lambda where a single-method interface is expected
    val runnable = Runnable { println("Java SAM") }              // Java interface
    runnable.run()
    val validator = Validator { it.isNotEmpty() }                // Kotlin 'fun interface'
    println(validator.validate(""))
}

fun interface Validator { fun validate(input: String): Boolean }

// ============================================================================
// 06 INLINE / NOINLINE / CROSSINLINE / REIFIED
// ============================================================================

// inline: the function body AND the lambda are copied to the call site -> no lambda object allocated.
inline fun <T> timed(label: String, block: () -> T): T {
    val (value, took) = measureTimedValue(block)
    println("$label took $took")
    return value
}

inline fun callbacks(
    inlined: () -> Unit,
    noinline stored: () -> Unit,        // noinline: stays a real object, can be stored/passed on
    crossinline deferred: () -> Unit,   // crossinline: used in another context -> non-local return forbidden
) {
    inlined()
    val keep: () -> Unit = stored
    keep()
    Runnable { deferred() }.run()
}

// Non-local return: 'return' in an inlined lambda returns from the ENCLOSING function.
fun firstNegative(list: List<Int>): Int? {
    list.forEach { if (it < 0) return it }
    return null
}

// reified: the type argument is available at runtime (only possible in inline functions).
inline fun <reified T> List<*>.onlyOf(): List<T> = filterIsInstance<T>()
inline fun <reified T> typeName(): String = T::class.simpleName ?: "?"

private fun inlineAndReified() {
    println(timed("sum") { (1..1_000_000).sum() })
    callbacks({ print("inlined ") }, { print("noinline ") }, { println("crossinline") })
    println(firstNegative(listOf(1, -2, 3)))
    println(listOf(1, "a", 2.0, "b").onlyOf<String>() + typeName<Int>())
}

// ============================================================================
// 07 CLASSES
// ============================================================================

// Primary constructor with properties; classes and members are FINAL and PUBLIC by default.
class Rectangle(val width: Int, val height: Int) {
    val area: Int = width * height                 // property initialiser
    init { require(width > 0 && height > 0) { "sides must be positive" } }  // init block
    constructor(side: Int) : this(side, side)      // secondary constructor must delegate to primary
    override fun toString() = "Rectangle(${width}x$height)"
}

class Temperature(celsius: Double) {               // plain constructor parameter (no val/var)
    var celsius: Double = celsius
        set(value) {                               // custom setter
            require(value >= -273.15) { "below absolute zero" }
            field = value                          // 'field' = the backing field
        }
    val fahrenheit: Double get() = celsius * 9 / 5 + 32   // computed property, no backing field
    var readCount = 0
        private set                                // public getter, private setter
    lateinit var label: String                     // late initialisation of a non-null var
    val isLabelSet get() = ::label.isInitialized
    val expensive: String by lazy { println("computing…"); "computed once" }
    fun read(): Double { readCount++; return celsius }
}

// Visibility: public (default) | internal (same module) | protected (subclasses) | private
internal class ModuleOnly
private class FileOnly

// Inheritance: 'open' allows subclassing/overriding; 'abstract' requires it.
abstract class Animal(val name: String) {
    abstract fun sound(): String
    open fun describe() = "$name says ${sound()}"
    protected fun secret() = "only subclasses"
}

class Dog(name: String) : Animal(name) {
    override fun sound() = "Woof"
    final override fun describe() = super.describe() + "!"   // final: stops further overriding
}

// Interfaces: abstract members, default implementations, properties (no state).
interface Named {
    val name: String
    val greeting: String get() = "Hi, $name"
}
interface Flyer { fun move() = "fly" }
interface Swimmer { fun move() = "swim" }
class Duck(override val name: String) : Named, Flyer, Swimmer {
    override fun move() = super<Flyer>.move() + " & " + super<Swimmer>.move()  // resolve the conflict
}

private fun classes() {
    println("${Rectangle(2, 3)} area=${Rectangle(4).area}")
    val t = Temperature(20.0)
    t.celsius = 25.0
    println("${t.read()}°C = ${t.fahrenheit}°F, reads=${t.readCount}, labelSet=${t.isLabelSet}")
    t.label = "outdoor"
    println("${t.expensive} ${t.expensive} ${t.isLabelSet}")   // lazy block runs once

    val animal: Animal = Dog("Snuffles")
    println(animal.describe())
    val duck = Duck("Donald")
    println("${duck.greeting}: ${duck.move()}")

    // Type checks & casts
    if (animal is Dog) println("smart cast to Dog: ${animal.sound()}")

    // Anonymous object (object expression)
    val byLength = object : Comparator<String> {
        override fun compare(a: String, b: String) = a.length - b.length
    }
    println(listOf("ccc", "a", "bb").sortedWith(byLength))
    val adHoc = object { val x = 1; val y = 2 }   // ad-hoc object, usable locally
    println(adHoc.x + adHoc.y)
}

// ============================================================================
// 08 SPECIAL CLASSES
// ============================================================================

// data class: equals/hashCode/toString/copy/componentN generated from the PRIMARY constructor properties.
data class Person(val name: String, val age: Int, val city: String = "Unknown")

// enum class: fixed set of instances; can hold state, methods, and per-constant overrides.
enum class Planet(val massE24: Double) {
    EARTH(5.97), MARS(0.64), JUPITER(1898.0);
    val isGiant get() = massE24 > 100
}
enum class Op(val symbol: String) {
    PLUS("+") { override fun apply(a: Int, b: Int) = a + b },
    TIMES("*") { override fun apply(a: Int, b: Int) = a * b };
    abstract fun apply(a: Int, b: Int): Int
}

// sealed: closed hierarchy known at compile time -> exhaustive 'when' without 'else'.
sealed interface Shape {
    data class Circle(val radius: Double) : Shape
    data class Rect(val w: Double, val h: Double) : Shape
    data object Empty : Shape                       // data object: nice toString/equals for singletons
}
fun area(shape: Shape): Double = when (shape) {
    is Shape.Circle -> PI * shape.radius * shape.radius
    is Shape.Rect -> shape.w * shape.h
    Shape.Empty -> 0.0
}

// The classic generic UI/network state (covariant: Failure is a NetResult<Nothing>, usable as any NetResult<T>)
sealed class NetResult<out T> {
    data class Success<T>(val data: T) : NetResult<T>()
    data class Failure(val error: Throwable) : NetResult<Nothing>()
    data object Loading : NetResult<Nothing>()
}

// object: thread-safe lazy singleton
object Registry {
    private val names = mutableListOf<String>()
    fun register(name: String) { names += name }
    val count get() = names.size
}

// companion object: "static-like" members + factories; private constructor forces the factory.
class User private constructor(val id: Int, val name: String) {
    companion object Factory {
        const val MAX_NAME = 20
        private var nextId = 1
        fun create(name: String) = User(nextId++, name.take(MAX_NAME))
    }
}
fun User.Factory.guest() = create("guest")          // extension on a companion

// value class: type-safe wrapper with no runtime allocation (inlined to the wrapped value).
@JvmInline
value class Email(val value: String) {
    init { require('@' in value) { "invalid email" } }
    val domain get() = value.substringAfter('@')
}

// nested (no outer reference, like Java static) vs inner (holds a reference to the outer instance)
class Outer {
    private val secret = 42
    class Nested { fun hi() = "nested: no access to Outer" }
    inner class Inner { fun reveal() = "inner sees $secret via ${this@Outer::class.simpleName}" }
}

private fun specialClasses() {
    val rick = Person("Rick", 70)
    val older = rick.copy(age = 71)                              // copy with changes
    val (name, age) = rick                                       // destructuring via componentN
    println("$rick ${rick == Person("Rick", 70)} $older $name $age")

    println(Planet.entries.filter { it.isGiant })                // entries replaces values()
    println("${Planet.valueOf("MARS").ordinal} ${Planet.EARTH.name} ${Op.PLUS.apply(2, 3)} ${Op.TIMES.symbol}")

    println(listOf(Shape.Circle(1.0), Shape.Rect(2.0, 3.0), Shape.Empty).map(::area))
    val result: NetResult<List<String>> = NetResult.Success(listOf("Rick"))
    val message = when (result) {
        is NetResult.Success -> "got ${result.data}"
        is NetResult.Failure -> "error ${result.error.message}"
        NetResult.Loading -> "loading"
    }
    println(message)

    Registry.register("a")
    println("${Registry.count} ${User.create("Morty").id} ${User.guest().name} ${User.MAX_NAME}")
    println(Email("rick@c137.com").domain)
    println(Outer.Nested().hi() + " | " + Outer().Inner().reveal())
}

// ============================================================================
// 09 DELEGATION
// ============================================================================

// Class delegation: implement an interface by forwarding to another object ("composition over inheritance").
class LoggingList<T>(private val inner: MutableList<T> = mutableListOf()) : MutableList<T> by inner {
    override fun add(element: T): Boolean {
        println("adding $element")
        return inner.add(element)
    }
}

// Custom property delegate: getValue/setValue operators (or implement ReadWriteProperty).
class Trimmed : ReadWriteProperty<Any?, String> {
    private var value = ""
    override fun getValue(thisRef: Any?, property: KProperty<*>) = value
    override fun setValue(thisRef: Any?, property: KProperty<*>, value: String) { this.value = value.trim() }
}

class Form(settings: Map<String, Any?>) {
    var name: String by Trimmed()                                         // custom delegate
    var age: Int by Delegates.observable(0) { prop, old, new ->           // called after each change
        println("${prop.name}: $old -> $new")
    }
    var quantity: Int by Delegates.vetoable(1) { _, _, new -> new > 0 }   // reject invalid values
    var required: Int by Delegates.notNull()                              // throws if read before set
    val host: String by settings                                          // read from a map by property name
    val port: Int by settings
    val heavy: String by lazy(LazyThreadSafetyMode.NONE) { "lazy, unsynchronised" }
    var newName: String = "new"
    var oldName: String by this::newName                                  // delegate to another property
}

private fun delegation() {
    val list = LoggingList<String>()
    list.add("x")
    println(list.size)                    // size is forwarded automatically

    val form = Form(mapOf("host" to "localhost", "port" to 8080))
    form.name = "   Rick   "
    form.age = 70
    form.quantity = -5                    // vetoed
    form.oldName = "changed"
    println("'${form.name}' q=${form.quantity} ${form.host}:${form.port} ${form.heavy} ${form.newName}")

    val local by lazy { "local delegated property" }
    println(local)
}

// ============================================================================
// 10 GENERICS
// ============================================================================

class Repo<T : Any> {                                   // upper bound: T is non-null
    private val items = mutableMapOf<Int, T>()
    fun save(id: Int, item: T) { items[id] = item }
    fun find(id: Int): T? = items[id]
}

// Declaration-site variance
class Box<out T>(val value: T)                          // out = covariant: only PRODUCES T; Box<String> is a Box<Any>
interface Sink<in T> { fun put(item: T) }               // in = contravariant: only CONSUMES T; Sink<Any> is a Sink<String>

// Use-site variance (type projection)
fun copyAll(from: Array<out Any>, to: Array<Any>) { for (i in from.indices) to[i] = from[i] }

fun <T : Comparable<T>> largest(a: T, b: T): T = if (a >= b) a else b              // single bound
fun <T> describeBoth(x: T): String where T : CharSequence, T : Comparable<T> =     // multiple bounds
    "${x.length} chars"
fun countAll(list: List<*>): Int = list.size                                        // star projection: unknown type
fun <T> T?.orDefault(default: T & Any): T & Any = this ?: default                   // T & Any = definitely non-null

private fun generics() {
    val repo = Repo<Person>().apply { save(1, Person("Beth", 34)) }
    println(repo.find(1))

    val anyBox: Box<Any> = Box("covariant")                       // allowed because of 'out'
    val anySink = object : Sink<Any> { override fun put(item: Any) = println("sink got $item") }
    val stringSink: Sink<String> = anySink                        // allowed because of 'in'
    stringSink.put("contravariant")

    val target = arrayOf<Any>(0, 0)
    copyAll(arrayOf("a", "b"), target)
    println("${target.toList()} ${largest(3, 7)} ${largest("a", "b")} ${describeBoth("abc")} ${countAll(listOf(1, "x"))}")
    val maybe: String? = null
    println(maybe.orDefault("default"))
    // Type erasure: generic type arguments are gone at runtime (List<String> is just List) -> use reified.
}

// ============================================================================
// 11 COLLECTIONS, ARRAYS, SEQUENCES
// ============================================================================

private fun collections() {
    // Read-only vs mutable interfaces
    val list = listOf(3, 1, 2)
    val mutableList = mutableListOf(1, 2).apply { add(3); this += 4; removeAt(0) }
    val set = setOf(1, 1, 2)                               // {1, 2}
    val map = mapOf("a" to 1, "b" to 2)                    // 'to' creates a Pair
    val mutableMap = mutableMapOf<String, Int>()
    mutableMap["x"] = 1
    mutableMap.getOrPut("y") { 2 }
    println("$list $mutableList $set $map $mutableMap ${map["zzz"]} ${map.getOrDefault("zzz", 0)}")

    // Builders
    println(buildList { add(1); addAll(listOf(2, 3)) } + List(3) { it * it })
    println(buildMap { put("k", "v") }.toString() + emptyList<Int>())

    // Arrays (fixed size, mutable elements). Primitive arrays avoid boxing.
    val array = arrayOf(1, 2, 3)
    val ints = IntArray(3) { it * 10 }
    val grid = Array(2) { row -> IntArray(2) { col -> row + col } }
    array[0] = 99
    println("${array.contentToString()} ${ints.contentToString()} ${grid.contentDeepToString()}")

    // Transformations
    val nums = (1..10).toList()
    println(nums.filter { it % 2 == 0 }.map { it * it })
    println(nums.take(3) + nums.drop(8) + nums.takeWhile { it < 3 } + nums.slice(4..5))
    println(listOf(listOf(1, 2), listOf(3)).flatten() + listOf("ab", "cd").flatMap { it.toList() })
    println(listOf("a", "b").zip(listOf(1, 2)) + nums.chunked(4) + nums.windowed(3, step = 3))
    println(listOf("a", null).mapNotNull { it?.uppercase() } + listOf("x", "y").mapIndexed { i, s -> "$i$s" })

    // Aggregation
    println("${nums.sum()} ${nums.average()} ${nums.max()} ${nums.count { it > 5 }} ${nums.sumOf { it * 2 }}")
    println("${nums.fold(100) { acc, n -> acc + n }} ${nums.reduce { acc, n -> acc * n % 1000 }} ${nums.runningFold(0, Int::plus).last()}")
    println(nums.joinToString(separator = "-", prefix = "[", postfix = "]", limit = 4))

    // Predicates & lookup
    println("${nums.any { it > 9 }} ${nums.all { it > 0 }} ${nums.none { it > 10 }} ${nums.first { it > 4 }} ${nums.find { it > 99 }} ${nums.getOrNull(50)} ${nums.indexOf(3)}")

    // Grouping
    val people = listOf(Person("Rick", 70, "Earth"), Person("Morty", 14, "Earth"), Person("Birdperson", 40, "Bird World"))
    println(people.groupBy { it.city }.mapValues { (_, v) -> v.map(Person::name) })
    println(people.associateBy { it.name }.keys.toString() + people.associate { it.name to it.age })
    val (adults, minors) = people.partition { it.age >= 18 }
    println("${adults.size} adults, ${minors.size} minors, by city: ${people.groupingBy { it.city }.eachCount()}")

    // Sorting & distinct
    println(people.sortedBy { it.age }.map { it.name } + people.sortedByDescending { it.age }.first().name)
    println(people.sortedWith(compareBy<Person> { it.city }.thenByDescending { it.age }).map { it.name })
    println("${people.maxByOrNull { it.age }?.name} ${people.minOf { it.age }} ${listOf(1, 1, 2).distinct()} ${people.distinctBy { it.city }.size}")

    // Set algebra & map operations
    println("${setOf(1, 2) union setOf(2, 3)} ${setOf(1, 2) intersect setOf(2, 3)} ${setOf(1, 2) subtract setOf(2)}")
    println(map.filterKeys { it != "a" } + map.mapValues { it.value * 10 }.filterValues { it > 10 })
    println(map.entries.map { (k, v) -> "$k$v" } + map.toList().unzip().first)
    println(list + 4 - 1)                                  // plus/minus create NEW lists

    // Sequences: LAZY, element-by-element evaluation -> good for big data / chains / infinite streams.
    val firstBigSquare = nums.asSequence().map { it * it }.filter { it > 20 }.first()   // stops at 25
    val powers = generateSequence(1) { it * 2 }.take(8).toList()
    val fibonacci = sequence {
        var a = 0; var b = 1
        while (true) { yield(a); val next = a + b; a = b; b = next }
    }.take(10).toList()
    println("$firstBigSquare $powers $fibonacci")

    // Pair / Triple
    val pair = "key" to 1
    val triple = Triple(1, "two", 3.0)
    println("${pair.first} ${triple.third}")
}

// ============================================================================
// 12 SCOPE FUNCTIONS
// ============================================================================
//   function | object ref | returns        | typical use
//   let      | it         | lambda result  | null checks, transform
//   run      | this       | lambda result  | configure + compute
//   with     | this       | lambda result  | group calls on an object (not an extension)
//   apply    | this       | the object     | object configuration
//   also     | it         | the object     | side effects (logging, validation)

private fun scopeFunctions() {
    val name: String? = "Rick"
    val length = name?.let { it.length } ?: 0
    val sb = StringBuilder().apply { append("apply "); append("configures") }
    val described = sb.run { "$length chars in name, sb has ${this.length}" }
    val listed = with(listOf(1, 2, 3)) { "first=${first()} last=${last()}" }
    val logged = mutableListOf(1).also { println("also: created $it") }
    println("$described | $listed | $logged")
    println(5.takeIf { it > 3 } ?: "too small")            // takeIf / takeUnless
    println(5.takeUnless { it > 3 } ?: "rejected")
}

// ============================================================================
// 13 EXCEPTIONS, NOTHING, RESULT
// ============================================================================

class InsufficientFundsException(val missing: Int) : Exception("Need $missing more")

fun withdraw(balance: Int, amount: Int): Int {
    require(amount > 0) { "amount must be positive" }      // IllegalArgumentException
    check(balance >= 0) { "corrupt balance" }              // IllegalStateException
    if (amount > balance) throw InsufficientFundsException(amount - balance)
    return balance - amount
}

private fun exceptions() {
    // No checked exceptions in Kotlin. try is an expression.
    val parsed = try { "12x".toInt() } catch (e: NumberFormatException) { -1 } finally { print("finally ") }
    println(parsed)

    try {
        withdraw(10, 50)
    } catch (e: InsufficientFundsException) {
        println("${e.message} (missing=${e.missing})")
    } catch (e: IllegalArgumentException) {
        println("bad argument")
    }

    // Result & runCatching: functional error handling
    val result: Result<Int> = runCatching { withdraw(10, -1) }
    println("${result.isFailure} ${result.getOrDefault(0)} ${result.exceptionOrNull()?.message}")
    val text = runCatching { withdraw(100, 30) }
        .map { it * 2 }
        .onSuccess { println("success: $it") }
        .onFailure { println("never printed") }
        .recover { 0 }
        .fold(onSuccess = { "ok $it" }, onFailure = { "failed" })
    println(text)

    // use: closes the resource even on exception (like try-with-resources)
    println(java.io.StringReader("auto-closed").use { it.readText() })

    // Nothing-returning helpers
    val value: String? = "x"
    val sure: String = value ?: error("value was null")    // error() throws IllegalStateException
    println(requireNotNull(value) + checkNotNull(value) + sure)
    // TODO("not implemented") throws NotImplementedError
}

// ============================================================================
// 14 OPERATOR OVERLOADING & DESTRUCTURING
// ============================================================================

data class Vec(val x: Int, val y: Int) : Comparable<Vec> {
    operator fun plus(other: Vec) = Vec(x + other.x, y + other.y)       // a + b
    operator fun minus(other: Vec) = Vec(x - other.x, y - other.y)      // a - b
    operator fun times(k: Int) = Vec(x * k, y * k)                      // a * 2
    operator fun unaryMinus() = Vec(-x, -y)                             // -a
    operator fun inc() = Vec(x + 1, y + 1)                              // a++
    operator fun get(i: Int) = if (i == 0) x else y                     // a[0]
    operator fun contains(v: Int) = v == x || v == y                    // 3 in a
    operator fun invoke(scale: Int) = this * scale                      // a(3)
    override operator fun compareTo(other: Vec) =                       // a < b
        (x * x + y * y).compareTo(other.x * other.x + other.y * other.y)
}
operator fun Int.times(v: Vec) = v * this                               // 2 * a (extension operator)

class Bag {
    private val items = mutableListOf<String>()
    operator fun plusAssign(item: String) { items += item }             // bag += "x"
    operator fun set(i: Int, value: String) { items[i] = value }        // bag[0] = "y"
    operator fun iterator() = items.iterator()                          // for (x in bag)
    operator fun component1() = items.first()                           // val (first) = bag
}

private fun operatorsAndDestructuring() {
    var a = Vec(1, 2)
    val b = Vec(3, 4)
    println("${a + b} ${b - a} ${a * 2} ${2 * a} ${-a} ${a[1]} ${3 in b} ${a(10)} ${a < b} ${maxOf(a, b)}")
    a++
    a += b                                                              // falls back to a = a + b
    println("$a ${a..b}")                                               // rangeTo comes from Comparable

    val bag = Bag()
    bag += "first"; bag += "second"
    bag[1] = "replaced"
    val (head) = bag
    for (item in bag) print("$item ")
    println("| head=$head")

    // Destructuring: data classes, Pair/Triple, map entries, lists (up to 5), '_' to skip
    val (x, y) = a
    val (one, _, three) = Triple(1, 2, 3)
    val (first, second) = listOf("a", "b", "c")
    val (major, minor) = Regex("""(\d+)\.(\d+)""").find("Kotlin 2.4")!!.destructured
    println("$x $y $one $three $first $second $major $minor")
}

// ============================================================================
// 15 TYPE-SAFE BUILDERS (DSL)
// ============================================================================

@DslMarker annotation class HtmlDsl      // stops accidentally calling outer-scope builders from inner scopes

@HtmlDsl
class Tag(private val name: String) {
    private val children = mutableListOf<Any>()
    operator fun String.unaryPlus() { children += this }               // +"text"
    fun tag(name: String, block: Tag.() -> Unit) { children += Tag(name).apply(block) }
    fun body(block: Tag.() -> Unit) = tag("body", block)
    fun p(block: Tag.() -> Unit) = tag("p", block)
    override fun toString() = "<$name>${children.joinToString("")}</$name>"
}
fun html(block: Tag.() -> Unit): Tag = Tag("html").apply(block)       // lambda with receiver = the heart of DSLs

private fun dslBuilders() {
    val page = html {
        body {
            p { +"Hello" }
            p { +"DSL" }
        }
    }
    println(page)
}

// ============================================================================
// 16 COROUTINES
// ============================================================================

suspend fun fetchUser(id: Int): String { delay(50); return "user$id" }   // suspend: can pause without blocking a thread

// coroutineScope: structured concurrency — returns when all children finish; one failure cancels the siblings.
suspend fun fetchBoth(): List<String> = coroutineScope {
    val a = async { fetchUser(1) }                  // async -> Deferred<T>, runs concurrently
    val b = async { fetchUser(2) }
    listOf(a.await(), b.await())
}

// Bridge a callback API into a suspend function
fun legacyApi(callback: (String) -> Unit) = callback("callback result")
suspend fun awaitLegacy(): String = suspendCancellableCoroutine { cont ->
    legacyApi { cont.resume(it) }
    cont.invokeOnCancellation { /* unregister the callback here */ }
}

private fun coroutines() = runBlocking {            // runBlocking bridges blocking code -> coroutines (main/tests only)
    // launch: fire-and-forget, returns a Job
    val job = launch(CoroutineName("worker")) { delay(10); println("launch done on ${Thread.currentThread().name}") }
    job.join()

    val took = measureTime { println(fetchBoth()) }          // ~50ms, not 100ms: concurrent
    println("parallel fetch took ~${took.inWholeMilliseconds / 10 * 10}ms")
    println((1..3).map { async { fetchUser(it) } }.awaitAll())

    // Dispatchers: Default (CPU), IO (blocking I/O), Main (UI, Android), Unconfined.
    val computed = withContext(Dispatchers.Default) { (1..1000).sum() }   // switch context, return a result
    println("withContext result = $computed")

    // Cancellation is cooperative: suspension points check for it; CPU loops must call ensureActive()/yield().
    val cancellable = launch {
        try {
            repeat(1000) { i -> ensureActive(); delay(20); print("tick$i ") }
        } finally {
            withContext(NonCancellable) { println("cleanup in finally") }   // suspend during cleanup
        }
    }
    delay(70)
    cancellable.cancelAndJoin()

    // Timeouts
    println(withTimeoutOrNull(30.milliseconds) { delay(1.seconds); "never" } ?: "timed out")

    // Exceptions: launch propagates to the parent / handler; async rethrows on await().
    val handler = CoroutineExceptionHandler { _, e -> println("handler caught: ${e.message}") }
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default + handler)   // SupervisorJob: children fail independently
    scope.launch { throw IllegalStateException("launch failed") }.join()
    scope.launch { println("sibling still runs thanks to SupervisorJob") }.join()
    scope.cancel()                                                                 // always cancel scopes you create

    supervisorScope {
        val failing = async { throw IllegalArgumentException("async failed") }
        try { failing.await() } catch (e: IllegalArgumentException) { println("await rethrew: ${e.message}") }
    }
    // Never swallow CancellationException: rethrow it if you catch Exception/Throwable.

    println(awaitLegacy())
}

// ============================================================================
// 17 FLOW, STATEFLOW, SHAREDFLOW, CHANNEL, MUTEX
// ============================================================================

// Flow = cold asynchronous stream: the block runs again for every collector.
fun numbers(): Flow<Int> = flow {
    for (i in 1..5) { delay(5); emit(i) }
}

class CounterViewModel {                                   // the standard ViewModel state pattern
    private val _state = MutableStateFlow(0)               // hot, always has a value, conflated
    val state: StateFlow<Int> = _state.asStateFlow()       // expose read-only
    fun increment() = _state.update { it + 1 }             // atomic update
}

private fun flowsAndChannels() = runBlocking {
    numbers()
        .filter { it % 2 == 1 }
        .map { it * 10 }
        .onStart { print("start ") }
        .onEach { print("each$it ") }
        .onCompletion { print("completed ") }
        .catch { e -> println("upstream error: $e") }      // catches UPSTREAM exceptions only
        .flowOn(Dispatchers.Default)                       // changes the context of everything ABOVE it
        .collect { print("collect$it ") }                  // terminal operator: triggers the flow
    println()

    println(flowOf(1, 2, 3).zip(flowOf("a", "b", "c")) { n, s -> "$n$s" }.toList())    // pairs by index
    println(combine(flowOf(1, 2), flowOf("x")) { n, s -> "$n$s" }.toList().last())     // latest of each
    println("${listOf(1, 2, 3).asFlow().first()} ${numbers().take(2).toList()}")
    // Also know: debounce, distinctUntilChanged, flatMapLatest, buffer, conflate, collectLatest,
    // stateIn/shareIn (cold -> hot), callbackFlow (callbacks -> Flow).

    val vm = CounterViewModel()
    repeat(3) { vm.increment() }
    println("StateFlow value = ${vm.state.value}")

    // SharedFlow: hot event stream, no initial value, configurable replay
    val events = MutableSharedFlow<String>()
    val subscriber = launch(start = CoroutineStart.UNDISPATCHED) {
        events.take(2).collect { print("event:$it ") }
    }
    events.emit("click"); events.emit("scroll")
    subscriber.join()
    println()

    // Channel: hot queue for communication between coroutines (each element received once)
    val channel = Channel<Int>(capacity = Channel.BUFFERED)
    launch { for (i in 1..3) channel.send(i); channel.close() }
    for (received in channel) print("received$received ")
    println()

    // Mutex: protect shared mutable state without blocking threads
    val mutex = Mutex()
    var shared = 0
    coroutineScope {
        repeat(100) { launch(Dispatchers.Default) { mutex.withLock { shared++ } } }
    }
    println("mutex-protected counter = $shared")
}

// ============================================================================
// 18 ANNOTATIONS, OPT-IN, CONTRACTS, REFLECTION, JVM INTEROP, TIME
// ============================================================================

@Target(AnnotationTarget.CLASS, AnnotationTarget.FUNCTION, AnnotationTarget.PROPERTY)
@Retention(AnnotationRetention.RUNTIME)
annotation class Note(val text: String, val priority: Int = 0)

@RequiresOptIn(message = "This API may change.", level = RequiresOptIn.Level.WARNING)
@Retention(AnnotationRetention.BINARY)
annotation class UnstableApi

@UnstableApi fun shakyApi() = "used an opt-in API"

@Deprecated("Use newApi()", ReplaceWith("newApi()"))
fun oldApi() = newApi()
fun newApi() = "new"

// Contracts: tell the compiler facts it cannot infer -> better smart casts.
fun String?.isPresent(): Boolean {
    contract { returns(true) implies (this@isPresent != null) }
    return !isNullOrBlank()
}
inline fun runOnce(block: () -> Unit) {
    contract { callsInPlace(block, InvocationKind.EXACTLY_ONCE) }   // allows initialising a val inside the lambda
    block()
}

/**
 * KDoc comment: documents [JvmFriendly] for tools and the IDE.
 * @property id shown in generated documentation
 */
@Note("JVM interop annotations")
class JvmFriendly @JvmOverloads constructor(val id: Int, val tag: String = "default") {  // generates Java overloads
    @JvmField val rawField = 1                    // exposed as a field, no getter
    @Volatile var flag = false                    // JVM volatile
    @Synchronized fun locked() = "synchronized method"
    @Throws(java.io.IOException::class) fun risky() {}   // declares a checked exception for Java callers
    companion object {
        @JvmStatic fun create() = JvmFriendly(1)  // a real static method for Java
    }
}

@OptIn(UnstableApi::class)
private fun metaFeatures() {
    println(shakyApi())

    val input: String? = "hello"
    if (input.isPresent()) println(input.length)          // smart cast thanks to the contract
    val initialised: Int
    runOnce { initialised = 42 }
    println(initialised)

    // Reflection-lite (no kotlin-reflect dependency needed for these)
    val person = Person("Jerry", 35)
    val property = Person::name                            // KProperty1<Person, String>
    println("${Person::class.simpleName} ${property.name}=${property.get(person)} ${person::age.get()} ${::gcd.name}")
    println(JvmFriendly::class.java.getAnnotation(Note::class.java)?.text)
    println("${JvmFriendly.create().tag} ${JvmFriendly(2).locked()}")
    synchronized(person) { /* JVM monitor lock */ }

    // kotlin.time
    val duration: Duration = 1.5.seconds + 250.milliseconds
    println("$duration ${duration.inWholeMilliseconds}ms ${duration > 1.seconds}")
    println("measured: ${measureTime { Thread.sleep(5) } >= 5.milliseconds}")

    // Regex
    val regex = Regex("""\b[A-Z]\w+""")
    println(regex.findAll("Rick and Morty in Kotlin").map { it.value }.toList())
    println("a1b22".replace(Regex("""\d+""")) { "<${it.value}>" } + " " + ("abc" matches Regex("[a-c]+")))
}

// ============================================================================
// 19 NEWER / PREVIEW FEATURES — kept as comments so the file compiles everywhere
// ============================================================================
/*
 * Context parameters (replace context receivers; need -Xcontext-parameters while in preview):
 *
 *     interface Logger { fun log(msg: String) }
 *     context(logger: Logger)
 *     fun process(data: String) { logger.log("processing $data") }
 *     // call: with/context(myLogger) { process("x") }
 *
 * Kotlin Multiplatform expect/actual:
 *
 *     // commonMain
 *     expect fun platformName(): String
 *     // androidMain
 *     actual fun platformName(): String = "Android"
 *
 * Explicit backing fields (preview) — removes the _state/state pair:
 *
 *     val state: StateFlow<Int>
 *         field = MutableStateFlow(0)
 *
 * Features already used above that arrived in Kotlin 2.x:
 *   - K2 compiler with smarter smart casts
 *   - data object, enum entries, ..< open-ended ranges
 *   - guard conditions in when            (section 03)
 *   - non-local break / continue          (section 03)
 *   - multi-dollar string interpolation   (section 01)
 *
 * Kotlin serialization (compiler plugin, already in this project):
 *
 *     @Serializable data class Dto(@SerialName("full_name") val name: String, val age: Int = 0)
 *     Json.decodeFromString<Dto>(text) / Json.encodeToString(dto)
 */
