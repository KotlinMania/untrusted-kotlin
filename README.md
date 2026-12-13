# untrusted-kotlin in Kotlin

[![GitHub link](https://img.shields.io/badge/GitHub-KotlinMania%2Funtrusted--kotlin-blue.svg)](https://github.com/KotlinMania/untrusted-kotlin)
[![Maven Central](https://img.shields.io/maven-central/v/io.github.kotlinmania/untrusted-kotlin)](https://central.sonatype.com/artifact/io.github.kotlinmania/untrusted-kotlin)
[![Build status](https://img.shields.io/github/actions/workflow/status/KotlinMania/untrusted-kotlin/ci.yml?branch=main)](https://github.com/KotlinMania/untrusted-kotlin/actions)

This is a Kotlin Multiplatform line-by-line transliteration port of [`briansmith/untrusted`](https://github.com/briansmith/untrusted).

**Original Project:** This port is based on [`briansmith/untrusted`](https://github.com/briansmith/untrusted). All design credit and project intent belong to the upstream authors; this repository is a faithful port to Kotlin Multiplatform with no behavioural changes intended.

### Porting status

This is an **in-progress port** at its first step. The Kotlin here is the unedited output of `rust-kotlin.kexe` over `untrusted` `0.9.0`. This repository keeps no copy of the Rust crate. The library and its tests compile for every target; twelve of the thirteen upstream tests pass and one fails. The goal is feature parity with the upstream Rust crate while providing a native Kotlin Multiplatform API. Where a Kotlin file carries a `// port-lint: source <path>` header, it names the upstream Rust file it was translated from, so the AST-distance tool can track provenance.

- The library and the tests translated from `tests/tests.rs` compile for all seventeen targets (`./gradlew publicationCheck --continue`).
- Twelve of the thirteen upstream tests pass on the JVM, JS (Node and a browser), wasmJs, wasmWasi, macOS arm64, the iOS, tvOS and watchOS simulators, the Android host and an Android emulator. `size_assumptions` fails on each: it asserts that a pointer and `usize` have the same size, and the translator lays `usize` out in 4 bytes and a pointer in 8 (board card `t_8ad6c6cb`). The Linux and Windows tests are compiled and not run on this host.
- `publicationCheck` does not pass: besides that test, detekt reports unused imports and unused or needlessly mutable locals in the generated code (board card `t_93ab68f9`), and the code is the translator's output as written, before `ktlintFormat`.
- Version 0.1.1 is in Maven Local on the machine that built it, published with that check skipped (`./gradlew publishToMavenLocal -x publicationCheck`) so the ports that depend on it can be built there. It is not on Maven Central.
- It resolves `rust-lang-kotlin` 0.4.6 from Maven Local (`maven.properties`), where that version is published until Maven Central takes releases again.

---

## Upstream README — `briansmith/untrusted`

> The text below is reproduced and lightly edited from [`https://github.com/briansmith/untrusted`](https://github.com/briansmith/untrusted). It is the upstream project's own description and remains under the upstream authors' authorship; links have been rewritten to absolute upstream URLs so they continue to resolve from this repository.

THE SOFTWARE IS PROVIDED "AS IS" AND THE AUTHORS DISCLAIM ALL WARRANTIES WITH
REGARD TO THIS SOFTWARE INCLUDING ALL IMPLIED WARRANTIES OF MERCHANTABILITY
AND FITNESS. IN NO EVENT SHALL THE AUTHORS BE LIABLE FOR ANY SPECIAL, DIRECT,
INDIRECT, OR CONSEQUENTIAL DAMAGES OR ANY DAMAGES WHATSOEVER RESULTING FROM
LOSS OF USE, DATA OR PROFITS, WHETHER IN AN ACTION OF CONTRACT, NEGLIGENCE OR
OTHER TORTIOUS ACTION, ARISING OUT OF OR IN CONNECTION WITH THE USE OR
PERFORMANCE OF THIS SOFTWARE.



untrusted.rs
============

Safe, fast, zero-panic, zero-crashing, zero-allocation parsing of untrusted
inputs in Rust.

untrusted.rs is 100% Rust with no use of `unsafe`. It never uses the heap.
No part of untrusted.rs's API will ever panic or cause a crash. It is
`#![no_std]` and so it works perfectly with both libcore- and libstd- based
projects. It does not depend on any crates other than libcore.

untrusted.rs is intended to be used with the latest version of Rust Stable.
It should usually work with the latest Rust Beta and Rust Nightly versions
too. Using a version of untrusted.rs other than the latest release available
on crates.io is not recommended.



Documentation
-------------

See the documentation at
https://briansmith.org/rustdoc/untrusted/.

To use untrusted.rs in your project, add a dependency to your
Cargo.toml like this:

```
[dependencies]
untrusted = "0.2"
```



Examples
--------

[*ring*](https://github.com/briansmith/ring)'s parser for the subset of ASN.1
DER it needs to understand,
[`ring::der`](https://github.com/briansmith/ring/blob/master/src/der.rs), is
built on top of untrusted.rs. *ring* also uses untrusted.rs to parse ECC public
keys, RSA PKCS#1 1.5 padding, and everything else.

All of [webpki](https://github.com/briansmith/webpki)'s parsing of X.509
certificates (also ASN.1 DER) is done using untrusted.rs.



Contributing
------------

Patches welcome!

When contributing changes, state that you agree to license your contribution
under the same terms as the existing code by putting this at the bottom of your
commit message:

```

I agree to license my contributions to each file under the terms given
at the top of each file I changed.
```

Currently, the biggest needs for this library are:

* Unit tests.
* Documentation.
* More examples.
* Static analysis and fuzzing.



Online Automated Testing
------------------------

Travis CI is used for Android, Linux, and Mac OS X. The tests are run for the
current release of each Rust channel (Stable, Beta, Nightly). Since
untrusted.rs only depends on libcore and it only uses 100% cross-platform code
without using `unsafe`, it should work anywhere as long as these platforms are
passing.

<a title="Build Status" href=https://travis-ci.org/briansmith/untrusted><img src=https://travis-ci.org/briansmith/untrusted.svg?branch=master></a>



Bug Reporting
-------------

Please report bugs either as pull requests or as issues in [the issue
tracker](https://github.com/briansmith/untrusted/issues). untrusted.rs has a
**full disclosure** vulnerability policy. **Please do NOT attempt to report
any security vulnerability in this code privately to anybody.**



License
-------

See [LICENSE.txt](https://github.com/briansmith/untrusted/blob/HEAD/LICENSE.txt), an ISC-style (simplified MIT) license.

---

## About this Kotlin port

### Installation

Not yet published to Maven Central. Once it is, the coordinates are:

```kotlin
dependencies {
    implementation("io.github.kotlinmania:untrusted-kotlin:0.1.1")
}
```

The Kotlin package is `io.github.kotlinmania.untrusted`.

### Building

```bash
./gradlew build
./gradlew test
```

The build uses Kotlin `2.4.21` (`versions.kotlin` in `gradle.properties`). This port does not build yet.

### Targets

The build configures the workspace's 17 targets:

- `jvm`
- `android`
- `js`
- `wasmJs`
- `wasmWasi`
- `macosArm64`
- `linuxX64`
- `linuxArm64`
- `mingwX64`
- `androidNativeArm64`
- `androidNativeX64`
- `iosArm64`
- `iosSimulatorArm64`
- `tvosArm64`
- `tvosSimulatorArm64`
- `watchosDeviceArm64`
- `watchosSimulatorArm64`

### Porting guidelines

See [AGENTS.md](AGENTS.md) for translator discipline, port-lint header convention, and Rust → Kotlin idiom mapping.

### License

This Kotlin port is distributed under the same `ISC` terms as the upstream [`briansmith/untrusted`](https://github.com/briansmith/untrusted). See [LICENSE.txt](LICENSE.txt) (and [NOTICE](NOTICE)) for the full text.

Original work copyrighted by the untrusted authors.  
Kotlin port: Copyright (c) 2026 Sydney Renee and The Solace Project.

### Acknowledgments

Thanks to the [`briansmith/untrusted`](https://github.com/briansmith/untrusted) maintainers and contributors for the original Rust implementation. This port reproduces their work in Kotlin Multiplatform; bug reports about upstream design or behavior should go to the upstream repository.
