// port-lint: source no_panic.rs
package io.github.kotlinmania.untrusted.nopanic

import io.github.kotlinmania.rustlang.core.ops.range.Range

/**
 * A wrapper around a slice that exposes no functions that can panic.
 *
 * Intentionally avoids implementing `Debug`, `Eq`, and `PartialEq` to avoid
 * creating a side channel that would leak information about the value.
 */
public open class Slice(
    public var bytes: List<UByte>,
) {
    public open fun clone(): Slice = Slice(bytes)

    public open fun get(i: Int): UByte? = this.bytes.getOrNull(i)

    public open fun subslice(r: Range<Int>): Slice? = run { val rRecv = this.bytes; val rArg = r; val rStart = rArg.start; val rEnd = rArg.end; if (rStart in 0..rEnd && rEnd <= rRecv.size) rRecv.subList(rStart, rEnd) else null }?.let({ bytes -> Slice(bytes = bytes) })

    public open fun isEmpty(): Boolean = this.bytes.isEmpty()

    public open fun len(): Int = this.bytes.size

    public open fun asSliceLessSafe(): List<UByte> = this.bytes

    public companion object {
        public fun new(bytes: List<UByte>): Slice = Slice(bytes = bytes)
    }
}
