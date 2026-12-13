// port-lint: tests tests/tests.rs
package io.github.kotlinmania.untrusted.tests.tests

import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
import io.github.kotlinmania.rustlang.alloc.vec.Vec
import io.github.kotlinmania.rustlang.core.clone.clone
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.sizeOf
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.len
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.len
import io.github.kotlinmania.untrusted.input.Input
import io.github.kotlinmania.untrusted.reader.EndOfInput

public class TestsTests {
    // Copyright 2015-2019 Brian Smith.
    //
    // Permission to use, copy, modify, and/or distribute this software for any
    // purpose with or without fee is hereby granted, provided that the above
    // copyright notice and this permission notice appear in all copies.
    //
    // THE SOFTWARE IS PROVIDED "AS IS" AND THE AUTHORS DISCLAIM ALL WARRANTIES
    // WITH REGARD TO THIS SOFTWARE INCLUDING ALL IMPLIED WARRANTIES OF
    // MERCHANTABILITY AND FITNESS. IN NO EVENT SHALL THE AUTHORS BE LIABLE FOR
    // ANY SPECIAL, DIRECT, INDIRECT, OR CONSEQUENTIAL DAMAGES OR ANY DAMAGES
    // WHATSOEVER RESULTING FROM LOSS OF USE, DATA OR PROFITS, WHETHER IN AN
    // ACTION OF CONTRACT, NEGLIGENCE OR OTHER TORTIOUS ACTION, ARISING OUT OF
    // OR IN CONNECTION WITH THE USE OR PERFORMANCE OF THIS SOFTWARE.
    @kotlin.test.Test
    public fun testDebug() {
        val INPUTS: List<List<UByte>> = listOf("".encodeToByteArray().map { it.toUByte() }, "foo".encodeToByteArray().map { it.toUByte() })
        for (input in INPUTS) {
            val input1 = Input.from(input)
            check((RustAllocString.from("$input1")).asStr() == "Input")
            input1
                .readAll(EndOfInput(), { r ->
                    check((RustAllocString.from("$r")).asStr() == "Reader")
                    r.skipToEnd()
                    check((RustAllocString.from("$r")).asStr() == "Reader")
                    Result.Ok<Unit, Any?>(Unit)
                })
                .unwrap()
        }
    }

    @kotlin.test.Test
    public fun testInputCloneAndCopy() {
        val INPUTS: List<List<UByte>> = listOf("".encodeToByteArray().map { it.toUByte() }, "a".encodeToByteArray().map { it.toUByte() }, "foo".encodeToByteArray().map { it.toUByte() })
        for (input in INPUTS) {
            val input1 = Input.from(input)
            val copy = input1
            check(input1.asSliceLessSafe() == copy.asSliceLessSafe())
            check(input1.asSliceLessSafe() == input1.clone().asSliceLessSafe())
        }
    }

    @kotlin.test.Test
    public fun testInputFrom() {
        Input.from("foo".encodeToByteArray().map { it.toUByte() })
    }

    @kotlin.test.Test
    public fun testInputIsEmpty() {
        val input = Input.from("".encodeToByteArray().map { it.toUByte() })
        check(input.isEmpty())
        val input1 = Input.from("foo".encodeToByteArray().map { it.toUByte() })
        check(!input1.isEmpty())
    }

    @kotlin.test.Test
    public fun testInputLen() {
        val input = Input.from("foo".encodeToByteArray().map { it.toUByte() })
        check(input.len() == 3)
    }

    @kotlin.test.Test
    public fun testInputReadAll() {
        val input = Input.from("foo".encodeToByteArray().map { it.toUByte() })
        val result = input.readAll(EndOfInput(), closure@{ input1 ->
            check(102u.toUByte() == when (val tryResult = input1.readByte()) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return@closure Result.Err(tryResult.errValue()) })
            check(111u.toUByte() == when (val tryResult = input1.readByte()) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return@closure Result.Err(tryResult.errValue()) })
            check(111u.toUByte() == when (val tryResult = input1.readByte()) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return@closure Result.Err(tryResult.errValue()) })
            check(input1.atEnd())
            Result.Ok<Unit, Any?>(Unit)
        })
        check((result).rustEquals(Result.Ok<Unit, Any?>(Unit)))
    }

    @kotlin.test.Test
    public fun testInputReadAllUnconsume() {
        val input = Input.from("foo".encodeToByteArray().map { it.toUByte() })
        val result = input.readAll(EndOfInput(), closure1@{ input1 ->
            check(102u.toUByte() == when (val tryResult = input1.readByte()) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return@closure1 Result.Err(tryResult.errValue()) })
            check(!input1.atEnd())
            Result.Ok<Unit, Any?>(Unit)
        })
        check((result).rustEquals(Result.Err(EndOfInput())))
    }

    @kotlin.test.Test
    public fun testInputAsSliceLessSafe() {
        val slice = "foo".encodeToByteArray().map { it.toUByte() }
        val input = Input.from(slice)
        check(input.asSliceLessSafe() == slice)
    }

    @kotlin.test.Test
    public fun usingReaderAfterSkipAndGetErrorReturnsErrorMustNotPanic() {
        val input = Input.from(listOf())
        val r = input.readAll(EndOfInput(), { input1 ->
            val r = input1.readBytes(1)
            check(r.unwrapErr() == EndOfInput())
            Result.Ok(input1.readBytesToEnd())
        })
        // "Use" r. The value of `r` is undefined here.
    }

    @kotlin.test.Test
    public fun sizeAssumptions() {
        // Assume that a pointer can address any point in the address space, and
        // infer that this implies that a byte slice will never be
        // `core.Int.MAX` bytes long.
        check(sizeOf<ConstPtr>(typeLayoutT = PrimitiveLayouts.constPtrLayout(64L)) == sizeOf<Int>(typeLayoutT = PrimitiveLayouts.USIZE32))
    }

    @kotlin.test.Test
    public fun constFn() {
        val INPUT: Input = Input.from(listOf())
    }

    @kotlin.test.Test
    public fun testVecInto() {
        val vec = Vec.fromElem(0u.toUByte(), 0, PrimitiveLayouts.U8)
        val x: Input = Input.fromUByteSlice(((vec).asSlice()))
    }

    @kotlin.test.Test
    public fun testFromSlice() {
        val slice: List<UByte> = listOf(0u.toUByte())
        val x: Input = Input.fromUByteSlice(slice)
    }
}
