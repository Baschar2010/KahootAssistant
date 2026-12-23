package de.quizassistent.kahoot.solver

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.round
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

/**
 * Sicherer Ausdrucksauswerter (Shunting-Yard). Kein JavaScript, kein eval, keine Reflection.
 * Unterstützt + - * / ^ %, Klammern, sqrt, sin, cos, tan, abs, ln, log, round, pi, e.
 */
object ExpressionEvaluator {

    private sealed interface Tok
    private data class Num(val value: Double) : Tok
    private data class Op(val symbol: Char) : Tok
    private data class Func(val name: String) : Tok
    private data object LParen : Tok
    private data object RParen : Tok

    private val functions1 = setOf("sqrt", "sin", "cos", "tan", "abs", "ln", "log", "round")

    private fun precedence(t: Tok): Int = when (t) {
        is Op -> when (t.symbol) {
            '+' , '-' -> 1
            '*', '/', '%' -> 2
            '^' -> 3
            else -> 0
        }
        is Func -> 4
        else -> 0
    }

    fun evaluate(expression: String): Double {
        val tokens = tokenize(expression)
        if (tokens.isEmpty()) throw IllegalArgumentException("Leerer Ausdruck")

        val output = ArrayDeque<Tok>()
        val ops = ArrayDeque<Tok>()
        for (tok in tokens) {
            when (tok) {
                is Num -> output.addLast(tok)
                is LParen -> ops.addLast(tok)
                is RParen -> {
                    while (ops.isNotEmpty() && ops.last() !is LParen) output.addLast(ops.removeLast())
                    if (ops.isEmpty()) throw IllegalArgumentException("Klammer nicht geschlossen")
                    ops.removeLast()
                    if (ops.lastOrNull() is Func) output.addLast(ops.removeLast())
                }
                is Op, is Func -> {
                    if (tok is Op && tok.symbol == '^') {
                        // rechtsassoziativ
                        while (ops.isNotEmpty() && precedence(ops.last()) > precedence(tok)) {
                            output.addLast(ops.removeLast())
                        }
                    } else {
                        while (ops.isNotEmpty() && precedence(ops.last()) >= precedence(tok) && ops.last() !is LParen) {
                            output.addLast(ops.removeLast())
                        }
                    }
                    ops.addLast(tok)
                }
            }
        }
        while (ops.isNotEmpty()) {
            val t = ops.removeLast()
            if (t is LParen) throw IllegalArgumentException("Klammer nicht geschlossen")
            output.addLast(t)
        }

        val stack = ArrayDeque<Double>()
        for (tok in output) {
            when (tok) {
                is Num -> stack.addLast(tok.value)
                is Func -> {
                    val a = stack.removeLast()
                    stack.addLast(applyFunction(tok.name, a))
                }
                is Op -> {
                    val b = stack.removeLast()
                    val a = stack.removeLast()
                    stack.addLast(applyOperator(tok.symbol, a, b))
                }
                else -> throw IllegalArgumentException("Ungültiger Token")
            }
        }
        if (stack.size != 1) throw IllegalArgumentException("Ungültiger Ausdruck")
        val result = stack.removeLast()
        if (result.isNaN() || result.isInfinite()) throw ArithmeticException("Undefiniertes Ergebnis")
        return result
    }

    fun tryEvaluate(expression: String): Double? = try {
        evaluate(expression)
    } catch (_: Exception) {
        null
    }

    private fun applyOperator(op: Char, a: Double, b: Double): Double = when (op) {
        '+' -> a + b
        '-' -> a - b
        '*' -> a * b
        '/' -> if (b == 0.0) throw ArithmeticException("Division durch null") else a / b
        '%' -> if (b == 0.0) throw ArithmeticException("Division durch null") else a % b
        '^' -> a.pow(b)
        else -> throw IllegalArgumentException("Unbekannter Operator $op")
    }

    private fun applyFunction(name: String, a: Double): Double = when (name) {
        "sqrt" -> sqrt(a)
        "sin" -> sin(a)
        "cos" -> cos(a)
        "tan" -> tan(a)
        "abs" -> abs(a)
        "ln" -> ln(a)
        "log" -> log10(a)
        "round" -> round(a)
        else -> throw IllegalArgumentException("Unbekannte Funktion $name")
    }

    private fun tokenize(input: String): List<Tok> {
        val normalized = input
            .replace('−', '-').replace('–', '-').replace('—', '-')
            .replace('×', '*').replace('·', '*').replace('÷', '/')
            .replace(',', '.')
            .lowercase()

        val raw = Regex("[a-z]+|\\d+(?:\\.\\d+)?|[()+\\-*/^%]").findAll(normalized)
            .map { it.value }.toList()

        val result = mutableListOf<Tok>()
        var expectValue = true
        for (part in raw) {
            when {
                part == "%" && result.lastOrNull() is Num -> {
                    val last = result.removeLast() as Num
                    result.add(Num(last.value / 100.0))
                    expectValue = false
                }
                part[0].isDigit() -> {
                    if (!expectValue && result.lastOrNull() !is LParen && result.lastOrNull() !is Func) result.add(Op('*'))
                    result.add(Num(part.toDouble()))
                    expectValue = false
                }
                part in functions1 || part == "pi" || part == "e" -> {
                    if (!expectValue && result.lastOrNull() !is LParen && result.lastOrNull() !is Func) result.add(Op('*'))
                    if (part == "pi") result.add(Num(Math.PI)) else if (part == "e") result.add(Num(Math.E)) else result.add(Func(part))
                    expectValue = false
                }
                part == "(" -> {
                    if (!expectValue && result.lastOrNull() !is LParen && result.lastOrNull() !is Func) result.add(Op('*'))
                    result.add(LParen)
                    expectValue = true
                }
                part == ")" -> {
                    result.add(RParen)
                    expectValue = false
                }
                part.length == 1 && part[0] in "+-*/^" -> {
                    if (expectValue && (part[0] == '-' || part[0] == '+')) {
                        result.add(Num(0.0))
                    } else if (expectValue) {
                        throw IllegalArgumentException("Operator ohne Operand")
                    }
                    result.add(Op(part[0]))
                    expectValue = true
                }
                else -> throw IllegalArgumentException("Unbekannter Token: $part")
            }
        }
        return result
    }

    /** Hexadezimal/Falsch formatierte Zahlen vermeiden unschöne Anzeigen.*/
    fun format(value: Double): String {
        if (abs(value) < 1e-9) return "0"
        val rounded = round(value * 1_000_000.0) / 1_000_000.0
        if (abs(rounded - round(rounded)) < 1e-9) return round(rounded).toLong().toString()
        return rounded.toString().trimEnd('0').trimEnd('.')
    }
}
