// port-lint: source input.rs
package io.github.kotlinmania.untrusted.input

import io.github.kotlinmania.rustlang.core.fmt.DebugStruct
import io.github.kotlinmania.rustlang.core.fmt.Error
import io.github.kotlinmania.rustlang.core.mem.NativeHandleTypeLayout
import io.github.kotlinmania.rustlang.core.ptr.constptr.len
import io.github.kotlinmania.rustlang.core.ptr.nonnull.NonNull
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.asPtr
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.len
import io.github.kotlinmania.untrusted.nopanic.Slice
import io.github.kotlinmania.untrusted.reader.Reader

/**
 * A wrapper around `[UByte]` that helps in writing panic-free code.
 *
 * No methods of `Input` will ever panic.
 *
 * Intentionally avoids implementing `PartialEq` and `Eq` to avoid implicit
 * non-constant-time comparisons.
 */
public open class Input(
    public var value: Slice,
) {
    public open fun clone(): Input = Input(value)

    /**
     * The value is intentionally omitted from the output to avoid leaking
     * secrets.
     */
    public open fun fmt(f: StringBuilder): Result<Unit, Error> =
        run {
            DebugStruct(f, "Input").finish()
            Result.Ok<Unit, Error>(Unit)
        }

    /**
     * Returns `true` if the input is empty and false otherwise.
     */
    public open fun isEmpty(): Boolean = this.value.isEmpty()

    /**
     * Returns the length of the `Input`.
     */
    public open fun len(): Int = this.value.len()

    /**
     * Calls `read` with the given input as a `Reader`, ensuring that `read`
     * consumed the entire input. If `read` does not consume the entire input,
     * `incompleteRead` is returned.
     */
    public open fun <R, E> readAll(incompleteRead: E, read: (Reader) -> Result<R, E>): Result<R, E> {
        val input = Reader.new(this)
        val result = when (val tryResult = read(NonNull.from(input).asPtr().asConstPtr(), typeLayoutT = NativeHandleTypeLayout<Input>())) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err<R, E>(tryResult.errValue()) }
        return if (input.atEnd()) {
            Result.Ok<R, E>(result)
        } else {
            Result.Err<R, E>(incompleteRead)
        }
    }

    /**
     * Access the input as a slice so it can be processed by functions that
     * are not written using the Input/Reader framework.
     */
    public open fun asSliceLessSafe(): List<UByte> = this.value.asSliceLessSafe()

    public open fun intoValue(): Slice = this.value

    public companion object {
        /**
         * Construct a new `Input` for the given input `bytes`.
         */
        public fun from(bytes: List<UByte>): Input {
            // This limit is important for avoiding integer overflow. In particular,
            // `Reader` assumes that an `i + 1> i` if `input.value.get(i)` does
            // not return `None`. According to the Rust language reference, the
            // maximum object size is `core.Long.MAX`, and in practice it is
            // impossible to create an object of size `core.Int.MAX` or larger.
            return Input(value = Slice.new(bytes))
        }

        public fun fromUByteSlice(value: List<UByte>): Input = Input.from(Slice.new(value))

        public fun from(value: Slice): Input = Input(value = value)
    }
}
