# phd-urd

URD (named after the Norn who tends the past in Norse mythology) is a small Java library for
**runtime control of data-provenance granularity** in stream-processing pipelines. It provides:

- a provenance-level model (`ProvenanceLevel`: `DETAILED`, `SUMMARY`, `NONE`);
- per-level aggregation strategies (`ListAggregateStrategy` keeps the full list of contributing
  tuples, `SummaryAggregateStrategy` keeps only their count, `NoProvenanceAggregateStrategy` keeps
  nothing), all behind the `ProvenanceAggregateStrategy` interface;
- the tuple and accumulator types that carry provenance (`UrdTuple`, `UrdData`, `UrdAccumulator`
  and the base tuple interfaces).

A pipeline can pick the strategy per window and so change lineage granularity while it runs, without
restarting. The library has no stream-processing engine dependency: it uses only the JDK and
[Lombok](https://projectlombok.org/) (compile-time only, not shipped in the jar).

It was extracted from the author's research code used in published studies of adaptive
data-provenance control in Apache Flink jobs. The Java package is `org.romanmoravskyi.phd.provenance`.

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

## Maven coordinates

```xml
<dependency>
    <groupId>org.romanmoravskyi.phd</groupId>
    <artifactId>phd-urd</artifactId>
    <version>1.0.0</version>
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

## Ancestry

The provenance model (levels, aggregation strategies, lineage graph tuples) follows the design of
**GeneaLog** (Palyvos-Giannas et al., 2018) and its successor **Ananke** (Palyvos-Giannas et al.,
*PVLDB* 14(3), 2021, https://github.com/dmpalyvos/ananke), both licensed under the Apache License
2.0. Source files derived from Ananke carry a note to that effect in their header. See `NOTICE` for
the attribution required by that license.

## License

Apache License 2.0. See `LICENSE` and `NOTICE`.
