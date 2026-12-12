// Entry point for the project's N-API native module.
// Shared between Kotlin/JS (nodeMain) and Kotlin/WASM (wasmJsMain via Node.js).
//
// Transliterated from the libc-kotlin pattern
// (kotlinmania/libc-kotlin/native/node-libc/index.js), generalized.
//
// The addon wraps direct C library calls — no insecure NPM dependencies.
// Both JS and WASM targets load the same compiled .node binary.
//
// Note on filename: node-gyp strips a "lib" prefix from target_name on
// Unix (Unix linker convention). The default `target_name="ffi_native"` in
// binding.gyp produces `ffi_native.node` (no stripping — does not start
// with "lib"). If a project renames the target to start with "lib"
// (e.g. `libpng_native`), the emitted filename loses the prefix
// (`png_native.node`) and this loader must be updated to match. The
// libc-kotlin README documents the quirk.

const platformMap = { darwin: 'macos', linux: 'linux', win32: 'windows' };
const archMap = { arm64: 'aarch64', x64: 'x86_64' };
const hostSlug =
    platformMap[process.platform] && archMap[process.arch]
        ? `${platformMap[process.platform]}-${archMap[process.arch]}`
        : null;

const preferDebug =
    process.env.KOTLINMANIA_FFI_DEBUG === '1' ||
    String(process.env.KOTLINMANIA_FFI_DEBUG || '').toLowerCase() === 'true';

const candidates = [];
if (hostSlug) {
    if (preferDebug) {
        candidates.push(`./prebuilds/${hostSlug}/debug/ffi_native.node`);
        candidates.push(`./prebuilds/${hostSlug}/ffi_native.node`);
    } else {
        candidates.push(`./prebuilds/${hostSlug}/ffi_native.node`);
        candidates.push(`./prebuilds/${hostSlug}/debug/ffi_native.node`);
    }
}
if (preferDebug) {
    candidates.push('./build/Debug/ffi_native.node');
    candidates.push('./build/Release/ffi_native.node');
} else {
    candidates.push('./build/Release/ffi_native.node');
    candidates.push('./build/Debug/ffi_native.node');
}

let loaded = null;
const errors = [];
for (const candidate of candidates) {
    try {
        loaded = require(candidate);
        break;
    } catch (err) {
        errors.push(`${candidate}: ${err.message}`);
    }
}
if (!loaded) {
    throw new Error(
        'Could not load ffi_native addon. ' +
        'Run `npm install` or `node-gyp rebuild` in src/js/node-ffi/dist directory.\n' +
        errors.join('\n')
    );
}
module.exports = loaded;
