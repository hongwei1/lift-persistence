# lift-persistence

A maintenance fork of the [Lift Framework](https://github.com/lift/framework)'s persistence layer, stripped down to a single artifact.

Upstream Lift 4.0.0 removed all persistence modules (`lift-mapper`, `lift-db`, `lift-proto`). This fork keeps them alive — without the web framework — for projects that still rely on Mapper as their ORM.

## What's in the artifact

One module, `lift-persistence`, merging the former:

- `lift-common` — `Box`, `Logging`, and core abstractions
- `lift-util` — helpers, props, security utilities
- `lift-db` — JDBC abstraction and connection management
- `lift-proto` — `ProtoUser` and friends
- `lift-mapper` — the Mapper ORM

## What was removed

- All web modules (`lift-webkit`, templating, Comet, SiteMap, …)
- `lift-json` — consumers should migrate to [json4s](https://github.com/json4s/json4s)
- `lift-actor` and `LAFuture`
- `lift-markdown`

## Usage

Via [JitPack](https://jitpack.io):

```xml
<repositories>
  <repository>
    <id>jitpack.io</id>
    <url>https://jitpack.io</url>
  </repository>
</repositories>

<dependency>
  <groupId>com.github.OpenBankProject.lift-persistence</groupId>
  <artifactId>lift-persistence_2.13</artifactId>
  <version>TAG</version>
</dependency>
```

Replace `TAG` with a [tag of this repository](https://github.com/OpenBankProject/lift-persistence/tags).
The library is built for three Scala versions: use `lift-persistence_2.12`,
`lift-persistence_2.13` or `lift-persistence_3`. The Scala 3 artifact is
available in tags after v1.0.5.

## Upgrading from v1.0.5 or earlier

These changes can affect code that uses the library:

- `BaseKeyedMapper` and `BaseLongKeyedMapper` no longer extend `BaseMapper`. They
  require it as a self type instead, because Scala 3 rejects the old form. Entities
  that extend `KeyedMapper` or `LongKeyedMapper` need no change. Your own trait
  needs `BaseMapper` added, for example
  `trait UuidPK { self: BaseKeyedMapper with BaseMapper => ... }`. A method that
  takes a `BaseKeyedMapper` and uses members of `BaseMapper` needs the parameter
  type `BaseKeyedMapper with BaseMapper`.
- Code that was compiled against an earlier version must be compiled again. A jar
  built against v1.0.5 can fail at run time with `NoSuchMethodError`.
- `FatLazy.defined_?` now says whether the value has been read or set. It always
  returned `true` before. For a string field this means: when the first value you
  set is the default value, the field is marked as changed and is written by the
  next save.
- Scala 3 finds every field that an entity declares as a `val`. Scala 2 ignores a
  `val` whose class is declared outside the entity, unless the name of that class
  starts with the entity's name. On Scala 3 such a field becomes a column.
- On Scala 3 the `manifest` of a field is a `ClassTag`, not a `TypeTag`. It does not
  hold type arguments, so `Box[Long]` and `Box[String]` have equal tags.

## Project layout

The library lives in the `lift-persistence/` subproject on purpose: JitPack
names sbt artifacts by module, so the named subproject publishes as
`com.github.OpenBankProject.lift-persistence:lift-persistence_<scalaVersion>`.
A flattened root project would publish under the repository name without
the Scala version suffix. Do not flatten.

## Building

```
sbt clean +test +publishM2
```

Requires JDK 8+ (CI runs JDK 11).

## License

Apache License 2.0 — see [LICENSE.txt](LICENSE.txt). Original code copyright WorldWide Conferencing, LLC.
