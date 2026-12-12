package io.github.kotlinmania.untrusted

import io.github.kotlinmania.rustlang.core.ptr.nonnull.NonNull
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.asPtr
import io.github.kotlinmania.untrusted.input.Input
import io.github.kotlinmania.untrusted.reader.Reader

/**
 * Calls `read` with the given input as a `Reader`, ensuring that `read`
 * consumed the entire input. When `input` is `None`, `read` will be
 * called with `None`.
 */
public fun <R, E> readAllOptional(input: Input?, incompleteRead: E, read: (Reader?) -> Result<R, E>): Result<R, E> {
    return when (input) {
        null -> read(null)
        else -> {
            val input1 = input
            var input2 = Reader.new(input1)
            val result = when (val tryResult = read(NonNull.from(input2).asPtr().asConstPtr())) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err<R, E>(tryResult.errValue()) }
            if (input2.atEnd()) {
                Result.Ok<R, E>(result)
            } else {
                Result.Err<R, E>(incompleteRead)
            }
        }
    }
}
