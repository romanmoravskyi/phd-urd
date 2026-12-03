/*
 * Copyright 2026 Roman Moravskyi
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.romanmoravskyi.phd.provenance.level;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.List;
import org.junit.jupiter.api.Test;

class OrderedLevelSetTest {

    enum Four implements DetailLevel { DETAILED, CONTEXT, SUMMARY, NONE }

    enum Other implements DetailLevel { DETAILED, EXTRA }

    private static final LevelSet<Four> SET = OrderedLevelSet.<Four>builder()
            .level(Four.DETAILED).level(Four.CONTEXT).level(Four.SUMMARY).level(Four.NONE).build();

    @Test
    void orderHighestLowest() {
        assertEquals(List.of(Four.DETAILED, Four.CONTEXT, Four.SUMMARY, Four.NONE), SET.ordered());
        assertSame(Four.DETAILED, SET.highest());
        assertSame(Four.NONE, SET.lowest());
        assertThrows(UnsupportedOperationException.class, () -> SET.ordered().add(Four.NONE));
    }

    @Test
    void rank() {
        assertEquals(0, SET.rank(Four.NONE));
        assertEquals(1, SET.rank(Four.SUMMARY));
        assertEquals(2, SET.rank(Four.CONTEXT));
        assertEquals(3, SET.rank(Four.DETAILED));
    }

    @Test
    void rankOfForeignLevelFails() {
        assertThrows(IllegalArgumentException.class, () -> SET.rank(null));
        LevelSet<Other> small = OrderedLevelSet.<Other>builder().level(Other.DETAILED).build();
        assertThrows(IllegalArgumentException.class, () -> small.rank(Other.EXTRA));
        @SuppressWarnings({"unchecked", "rawtypes"})
        LevelSet<DetailLevel> raw = (LevelSet) SET;
        assertThrows(IllegalArgumentException.class, () -> raw.rank(Other.DETAILED));
    }

    @Test
    void lowerHigher() {
        assertSame(Four.SUMMARY, SET.lower(Four.CONTEXT, Four.SUMMARY));
        assertSame(Four.SUMMARY, SET.lower(Four.SUMMARY, Four.CONTEXT));
        assertSame(Four.CONTEXT, SET.higher(Four.CONTEXT, Four.SUMMARY));
        assertSame(Four.CONTEXT, SET.higher(Four.SUMMARY, Four.CONTEXT));
        assertSame(Four.NONE, SET.lower(Four.NONE, Four.NONE));
        assertSame(Four.DETAILED, SET.higher(Four.DETAILED, Four.DETAILED));
    }

    @Test
    void stepDownAndUp() {
        assertSame(Four.CONTEXT, SET.stepDown(Four.DETAILED));
        assertSame(Four.SUMMARY, SET.stepDown(Four.CONTEXT));
        assertSame(Four.NONE, SET.stepDown(Four.SUMMARY));
        assertSame(Four.NONE, SET.stepDown(Four.NONE));
        assertSame(Four.SUMMARY, SET.stepUp(Four.NONE));
        assertSame(Four.CONTEXT, SET.stepUp(Four.SUMMARY));
        assertSame(Four.DETAILED, SET.stepUp(Four.CONTEXT));
        assertSame(Four.DETAILED, SET.stepUp(Four.DETAILED));
    }

    @Test
    void stepOnForeignLevelFails() {
        assertThrows(IllegalArgumentException.class, () -> SET.stepDown(null));
        assertThrows(IllegalArgumentException.class, () -> SET.stepUp(null));
    }

    @Test
    void parseIgnoresCase() {
        assertSame(Four.CONTEXT, SET.parse("context"));
        assertSame(Four.CONTEXT, SET.parse("CoNtExT"));
        assertSame(Four.NONE, SET.parse("NONE"));
    }

    @Test
    void parseUnknownFails() {
        assertThrows(IllegalArgumentException.class, () -> SET.parse("MISSING"));
        assertThrows(IllegalArgumentException.class, () -> SET.parse(""));
        assertThrows(IllegalArgumentException.class, () -> SET.parse(null));
    }

    @Test
    void buildFailures() {
        assertThrows(IllegalArgumentException.class, () -> OrderedLevelSet.<Four>builder().build());
        assertThrows(IllegalArgumentException.class,
                () -> OrderedLevelSet.<Four>builder().level(Four.DETAILED).level(Four.DETAILED).build());
        assertThrows(NullPointerException.class,
                () -> OrderedLevelSet.<Four>builder().level(Four.DETAILED).level(null).build());
    }

    @Test
    void duplicateNameFromDifferentTypeFails() {
        DetailLevel same = () -> "DETAILED";
        assertThrows(IllegalArgumentException.class,
                () -> OrderedLevelSet.<DetailLevel>builder().level(Four.DETAILED).level(same).build());
    }

    @Test
    void singleLevelSet() {
        LevelSet<Four> one = OrderedLevelSet.<Four>builder().level(Four.NONE).build();
        assertSame(Four.NONE, one.highest());
        assertSame(Four.NONE, one.lowest());
        assertEquals(0, one.rank(Four.NONE));
        assertSame(Four.NONE, one.stepDown(Four.NONE));
        assertSame(Four.NONE, one.stepUp(Four.NONE));
    }

    @Test
    void javaSerializationRoundTrip() throws Exception {
        LevelSet<Four> copy = roundTrip(SET);
        assertEquals(SET.ordered(), copy.ordered());
        assertEquals(3, copy.rank(Four.DETAILED));
    }

    static <T> T roundTrip(T value) throws Exception {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(value);
        }
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            @SuppressWarnings("unchecked")
            T copy = (T) in.readObject();
            return copy;
        }
    }
}
