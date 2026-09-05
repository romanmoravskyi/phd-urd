# phd-urd

URD (named after the Norn who tends the past in Norse mythology) is the shared **runtime
data-provenance-control framework** used by the Apache Flink studies in Roman Moravskyi's PhD
(Lviv Polytechnic). It provides the provenance-level model, the per-level aggregation strategies,
and the tuple/accumulator types that let a Flink pipeline switch between `DETAILED`, `SUMMARY`,
and `NONE` lineage granularity at runtime, without restarting the job.

Extracted 2026-08-26 from `phd-adaptive-provenance` (renamed from `adaptive-provenance` on GitHub on
2026-09-05; the resource-signal, control-signal, and graph-storage studies) so that
`phd-query-demand-provenance` (the fourth study) can depend on the
same framework without duplicating or forking it. The Java package path is unchanged:
`org.romanmoravskyi.phd.provenance`.

## Maven coordinates

```
org.romanmoravskyi.phd:phd-urd:1.0.0
```

## Usage

This library is not published to any remote repository (no JitPack, no Maven Central). Consumers
install it into their local `.m2` cache before building:

```bash
git clone git@github.com:romanmoravskyi/phd-urd.git
cd phd-urd
mvn install
```

Then declare the dependency as usual:

```xml
<dependency>
    <groupId>org.romanmoravskyi.phd</groupId>
    <artifactId>phd-urd</artifactId>
    <version>1.0.0</version>
</dependency>
```

**Fresh-clone consequence:** a consumer repo does not build until `phd-urd` has been installed
locally first. There is no remote artifact to fall back to.

## Ancestry

The provenance model (levels, aggregation strategies, lineage graph tuples) follows the design of
**GeneaLog** (Palyvos-Giannas et al., 2018) and its successor **Ananke** (Palyvos-Giannas et al.,
*PVLDB* 14(3), 2021, https://github.com/dmpalyvos/ananke), both licensed under the Apache License
2.0. See `NOTICE` for the attribution required by that license.

## Deferred

Publishing this library via JitPack (or an equivalent lightweight Maven registry) so consumers
don't need a local `mvn install` step is deferred, not planned for a fixed date.
