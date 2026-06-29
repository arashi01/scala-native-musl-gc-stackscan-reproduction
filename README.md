# scala-native musl GC stack-scan crash repro

## Prerequisites

A musl host with the native toolchain (tested on Alpine edge, musl 1.2.6, JDK 17).
The crash is racy. Reproduces readily on a 32-core machine. May need more runs on lower
core counts.

## Reproduce the failure (against published `sbt-scala-native 0.5.12`)

```bash
BIN=target/scala-native-musl-gc-stackscan-reproduction
SN_STATIC=true sbt nativeLink
file "$BIN"   # must report "statically linked" (a dynamic build cannot reproduce it)
ldd  "$BIN"   # "Not a valid dynamic program"
for i in $(seq 1 10); do GC_MAXIMUM_HEAP_SIZE=64m "$BIN" 32 60 3000 200 || break; done
```

Expected: `ScalaNative: Unhandled signal 11, si_addr=0x...` on at least one run.

## Verify the fix

- Checkout PR fix branch
- `sbt publish-local-dev 3.8.3`
- update `project/plugins.sbt` to point to locally published `0.5.13-SNAPSHOT`
- rebuild and re-run the loop (repeat with `SN_GC=commix`, and without `SN_STATIC`
  for the dynamic build)

Expected: `REPRO-DONE` on every run.
