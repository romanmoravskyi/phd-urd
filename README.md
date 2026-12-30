# phd-urd

[![DOI](https://zenodo.org/badge/DOI/10.5281/zenodo.25597394.svg)](https://doi.org/10.5281/zenodo.25597394)

URD (named after the Norn who tends the past in Norse mythology) is a small Java library for
**runtime control of data-provenance granularity** in stream-processing pipelines. It provides:

- a provenance-level model (`ProvenanceLevel`: `DETAILED`, `SUMMARY`, `NONE`);
- per-level aggregation strategies (`ListAggregateStrategy` keeps the full list of contributing
  tuples, `SummaryAggregateStrategy` keeps only their count, `NoProvenanceAggregateStrategy` keeps
  nothing), all behind the `ProvenanceAggregateStrategy` interface;
- a level-set package (`org.romanmoravskyi.phd.provenance.level`) that makes the order of detail
  levels data, so an application can define its own set of levels (see "Custom level sets");
- the tuple and accumulator types that carry provenance (`UrdTuple`, `UrdData`, `UrdAccumulator`
  and the base tuple interfaces).

A pipeline can pick the strategy per window and so change lineage granularity while it runs, without
restarting. The library has no stream-processing engine dependency: it uses only the JDK and
[Lombok](https://projectlombok.org/) (compile-time only, not shipped in the jar).

It was extracted from the author's research code used in published studies of adaptive
data-provenance control in Apache Flink jobs. The Java package is `org.romanmoravskyi.phd.provenance`.

## Research context

URD is the shared provenance-control framework of the PhD dissertation by Roman Moravskyi,
"Methods and tools for data-provenance control in distributed stream-processing software systems"
(«Методи та засоби керування відстеженням походження даних у розподілених програмних системах потокового
оброблення», Lviv Polytechnic National University, scientific supervisor Ye. V. Levus). The
dissertation describes the framework in subsection 3.2. The Flink jobs of the articles below
use it:

- R. Moravskyi, Y. Levus. Development of an Adaptive Data Provenance Control Method for
  Resource-Aware Real-Time Stream Processing. *Technology Audit and Production Reserves*,
  vol. 3, no. 2(89), pp. 60–65, 2026. doi:10.15587/2706-5448.2026.362294
  Journal page: https://journals.uran.ua/tarp/article/view/362294
  Code: https://github.com/romanmoravskyi/phd-tapr-csit-2026-provenance-level-control
  (tag `tapr-2026`)
- R. Moravskyi, Y. Levus. Control Signal Selection for Real-Time Provenance-Granularity in
  Apache Flink. IEEE 20th International Conference on Computer Science and Information
  Technologies (CSIT 2026), accepted.
  Code and data: https://github.com/romanmoravskyi/phd-tapr-csit-2026-provenance-level-control
  (tag `csit-2026`)
- R. Moravskyi, Y. Levus. Improvement of a Data Provenance Storage Method by Staged Reduction of
  Detail in Stored Records. *Information Technology: Computer Science, Software Engineering and
  Cyber Security*, no. 4, pp. 308–315, 2026. doi:10.32782/IT/2026-4-32
  Journal page: https://journals.politehnica.dp.ua/index.php/it/article/view/1311
  Code and data: https://github.com/romanmoravskyi/phd-ntu-dp-2026-provenance-staged-reduction
- R. Moravskyi, Y. Levus. Improvement of a Lifecycle Control Method for Provenance Metadata
  Indices in Stream Processing Software. *Scientific Bulletin of UNFU*, vol. 36, no. 6,
  pp. 30–38, 2026. doi:10.36930/40360603
  Journal page: https://nv.nltu.edu.ua/index.php/journal/article/view/3028
  Code and data: https://github.com/romanmoravskyi/phd-nltu-2027-provenance-index-sealing

This repository holds the framework library only. The controllers, pipelines and experiment
harnesses of those studies are not part of it. Their code is in the repositories linked
above.

## Prerequisites

- JDK 17
- Maven 3.6 or newer

## Build and install

The library is not published to a remote Maven repository. Install it into the local cache:

```bash
git clone https://github.com/romanmoravskyi/phd-urd.git
cd phd-urd
mvn install
```

To install version 1.0.0 instead (the code of the published studies pins it), check out its tag:

```bash
git checkout v1.0.0
mvn install
git checkout main
```

Version 1.1.0 only adds types; the 1.0.0 API is unchanged. Version 1.1.1 has the code of 1.1.0 and
adds only documentation and `CITATION.cff`. The versions can sit in the local Maven cache side by
side. The jar built from a tag may differ in bytes from one installed earlier from `main`.

## Maven coordinates

```xml
<dependency>
    <groupId>org.romanmoravskyi.phd</groupId>
    <artifactId>phd-urd</artifactId>
    <version>1.1.1</version>
</dependency>
```

## Usage

A tuple type extends `BaseTuple` and implements `UrdTuple`. An aggregate extends `UrdAccumulator`
and receives the strategy that decides how much provenance each window keeps.

```java
import org.romanmoravskyi.phd.provenance.ProvenanceLevel;
import org.romanmoravskyi.phd.provenance.UrdAccumulator;
import org.romanmoravskyi.phd.provenance.model.UrdData;
import org.romanmoravskyi.phd.provenance.strategy.*;
import org.romanmoravskyi.phd.provenance.tuple.*;

import java.util.function.Supplier;

public class Example {

    static class Reading extends BaseTuple implements UrdTuple {
        private final UrdData urdData = new UrdData();
        double value;

        @Override public void initUrd(UrdTupleType type) { urdData.init(type); }
        @Override public UrdData getUrdData() { return urdData; }
    }

    static class SumAccumulator extends UrdAccumulator<Reading, Reading> {
        private double sum;

        SumAccumulator(Supplier<ProvenanceAggregateStrategy> strategy) { super(strategy); }

        @Override protected void doAdd(Reading in) { sum += in.value; }

        @Override protected Reading doGetAggregatedResult() {
            Reading out = new Reading();
            out.value = sum;
            return out;
        }
    }

    static ProvenanceAggregateStrategy forLevel(ProvenanceLevel level) {
        switch (level) {
            case DETAILED: return new ListAggregateStrategy();
            case SUMMARY: return new SummaryAggregateStrategy();
            default: return new NoProvenanceAggregateStrategy();
        }
    }

    public static void main(String[] args) {
        SumAccumulator acc = new SumAccumulator(() -> forLevel(ProvenanceLevel.SUMMARY));
        Reading r = new Reading();
        r.value = 2.5;
        acc.add(r);
        Reading sum = acc.getAggregatedResult();
        System.out.println(sum.getUrdData().getSummaryProvenance()); // SummaryProvenance(tupleCount=1)
    }
}
```

## Custom level sets

`ProvenanceLevel` is closed to three values. An application that needs more levels implements
`DetailLevel` on its own enum and lists the levels from the most to the least detailed in an
`OrderedLevelSet`. The set answers rank, lower/higher of two levels, one step up or down, and
parsing by name. `DefaultLevels.SET` is the set for `ProvenanceLevel` itself
(`DETAILED > SUMMARY > NONE`). A `LevelTransitionPolicy` can hold the rule that moves a source
between levels.

```java
import org.romanmoravskyi.phd.provenance.level.DetailLevel;
import org.romanmoravskyi.phd.provenance.level.LevelSet;
import org.romanmoravskyi.phd.provenance.level.OrderedLevelSet;

public class LevelsExample {

    enum FourLevel implements DetailLevel { DETAILED, CONTEXT, SUMMARY, NONE }

    static final LevelSet<FourLevel> SET = OrderedLevelSet.<FourLevel>builder()
            .level(FourLevel.DETAILED)
            .level(FourLevel.CONTEXT)
            .level(FourLevel.SUMMARY)
            .level(FourLevel.NONE)
            .build();

    public static void main(String[] args) {
        System.out.println(SET.rank(FourLevel.NONE));                          // 0
        System.out.println(SET.lower(FourLevel.DETAILED, FourLevel.SUMMARY));  // SUMMARY
        System.out.println(SET.stepUp(FourLevel.SUMMARY));                     // CONTEXT
        System.out.println(SET.parse("context"));                              // CONTEXT
    }
}
```

## Ancestry

The provenance model (levels, aggregation strategies, lineage graph tuples) follows the design of
**GeneaLog** (Palyvos-Giannas et al., 2018) and its successor **Ananke** (Palyvos-Giannas et al.,
*PVLDB* 14(3), 2021, https://github.com/dmpalyvos/ananke), both licensed under the Apache License
2.0. Source files derived from Ananke carry a note to that effect in their header. See `NOTICE` for
the attribution required by that license.

## Citation

To cite this software, use [`CITATION.cff`](CITATION.cff). Releases are archived on Zenodo:
https://doi.org/10.5281/zenodo.25597394

## License

Apache License 2.0. See `LICENSE` and `NOTICE`.
