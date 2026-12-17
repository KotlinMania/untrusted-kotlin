// port-lint: source reader.rs
package io.github.kotlinmania.untrusted.reader

import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.fmt.DebugStruct
import io.github.kotlinmania.rustlang.core.fmt.Error
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout
import io.github.kotlinmania.rustlang.core.num.checkedAdd
import io.github.kotlinmania.rustlang.core.ops.range.Range
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.toUsize
import io.github.kotlinmania.untrusted.input.Input
import io.github.kotlinmania.untrusted.nopanic.Slice

/**
 * A read-only, forward-only cursor into the data in an `Input`.
 *
 * Using `Reader` to parse input helps to ensure that no byte of the input
 * will be accidentally processed more than once. Using `Reader` in
 * conjunction with `readAll` and `readAllOptional` helps ensure that no
 * byte of the input is accidentally left unprocessed. The methods of `Reader`
 * never panic, so `Reader` also assists the writing of panic-free code.
 *
 * Intentionally avoids implementing `PartialEq` and `Eq` to avoid implicit
 * non-constant-time comparisons.
 */
public open class Reader(
    public var input: Slice,
    public var i: Usize,
) {
    /**
     * Avoids writing the value or position to avoid creating a side channel,
     * though `Reader` can't avoid leaking the position via timing.
     */
    public open fun fmt(f: StringBuilder): Result<Unit, Error> =
        run {
            DebugStruct(f, "Reader").finish()
            Result.Ok<Unit, Error>(Unit)
        }

    /**
     * Returns `true` if the reader is at the end of the input, and `false`
     * otherwise.
     */
    public open fun atEnd(): Boolean = this.i == this.input.len()

    /**
     * Returns `true` if there is at least one more byte in the input and that
     * byte is equal to `b`, and false otherwise.
     */
    public open fun peek(b: UByte): Boolean =
        when (val matchVal = this.input.get(this.i)) {
            null -> false
            else -> {
                val actualB = matchVal
                b == actualB
            }
        }

    /**
     * Reads the next input byte.
     *
     * Returns `Ok(b)` where `b` is the next input byte, or `Err(EndOfInput)`
     * if the `Reader` is at the end of the input.
     */
    public open fun readByte(): Result<UByte, EndOfInput> =
        when (val matchVal = this.input.get(this.i)) {
            null -> Result.Err<UByte, EndOfInput>(EndOfInput())
            else -> {
                val b = matchVal
                this.i += 1u
                // safe from overflow; see Input.from().
                Result.Ok<UByte, EndOfInput>(b)
            }
        }

    /**
     * Skips `numBytes` of the input, returning the skipped input as an
     * `Input`.
     *
     * Returns `Ok(i)` if there are at least `numBytes` of input remaining,
     * and `Err(EndOfInput)` otherwise.
     */
    public open fun readBytes(numBytes: Usize): Result<Input, EndOfInput> {
        val newI =
            when (val tryResult = (this.i.checkedAdd(numBytes)?.let { Result.Ok<Usize, EndOfInput>(it) } ?: Result.Err<Usize, EndOfInput>(EndOfInput()))) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Input, EndOfInput>(tryResult.errValue())
            }
        val ret =
            when (
                val tryResult = (
                    this.input
                        .subslice(Range(start = this.i, end = newI))
                        ?.let({ Input.from(it) })
                        ?.let { Result.Ok<Input, EndOfInput>(it) } ?: Result.Err<Input, EndOfInput>(EndOfInput())
                )
            ) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Input, EndOfInput>(tryResult.errValue())
            }
        this.i = newI
        return Result.Ok<Input, EndOfInput>(ret)
    }

    /**
     * Skips the reader to the end of the input, returning the skipped input
     * as an `Input`.
     */
    public open fun readBytesToEnd(): Input {
        val toSkip = this.input.len() - this.i
        return this.readBytes(toSkip).unwrap()
    }

    /**
     * Calls `read()` with the given input as a `Reader`. On success, returns a
     * pair `(bytesRead, r)` where `bytesRead` is what `read()` consumed and
     * `r` is `read()`s return value.
     */
    public open fun <R, E> readPartial(read: (Reader) -> Result<R, E>): Result<Pair<Input, R>, E> {
        val start = this.i
        val r =
            when (val tryResult = read(this)) {
                is Result.Ok -> tryResult.okValue()
                is Result.Err -> return Result.Err<Pair<Input, R>, E>(tryResult.errValue())
            }
        val bytesRead = Input.from(this.input.subslice(Range(start = start, end = this.i))!!)
        return Result.Ok<Pair<Input, R>, E>(Pair(bytesRead, r))
    }

    /**
     * Skips `numBytes` of the input.
     *
     * Returns `Ok(i)` if there are at least `numBytes` of input remaining,
     * and `Err(EndOfInput)` otherwise.
     */
    public open fun skip(numBytes: Usize): Result<Unit, EndOfInput> = this.readBytes(numBytes).map({})

    /**
     * Skips the reader to the end of the input.
     */
    public open fun skipToEnd() {
        this.readBytesToEnd()
    }

    override fun toString(): String = StringBuilder().also { this.fmt(it) }.toString()

    public companion object {
        /**
         * Construct a new Reader for the given input. Use `readAll` or
         * `readAllOptional` instead of `Reader.new` whenever possible.
         */
        public fun new(input: Input): Reader = Reader(input = input.intoValue(), i = 0u.toUsize())
    }
}

/**
 * The error type used to indicate the end of the input was reached before the
 * operation could be completed.
 */
public open class EndOfInput {
    public open fun clone(): EndOfInput = EndOfInput()

    override fun equals(other: Any?): Boolean = other is EndOfInput

    override fun hashCode(): Int = 0

    override fun toString(): String = "EndOfInput"

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<EndOfInput> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "EndOfInput",
                    fields = emptyList(),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    EndOfInput()
                },
                { addr, value ->
                },
            )

        public fun typeLayout(): StructTypeLayout<EndOfInput> = TYPE_LAYOUT
    }
}
