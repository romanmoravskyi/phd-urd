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

import java.util.List;
import org.junit.jupiter.api.Test;
import org.romanmoravskyi.phd.provenance.ProvenanceLevel;

class DefaultLevelsTest {

    @Test
    void setOrder() {
        LevelSet<ProvenanceLevel> set = DefaultLevels.SET;
        assertEquals(List.of(ProvenanceLevel.DETAILED, ProvenanceLevel.SUMMARY, ProvenanceLevel.NONE),
                set.ordered());
        assertSame(ProvenanceLevel.DETAILED, set.highest());
        assertSame(ProvenanceLevel.NONE, set.lowest());
        assertEquals(0, set.rank(ProvenanceLevel.NONE));
        assertEquals(2, set.rank(ProvenanceLevel.DETAILED));
        assertSame(ProvenanceLevel.SUMMARY, set.parse("summary"));
    }

    @Test
    void enumUnchanged() {
        assertEquals(0, ProvenanceLevel.DETAILED.ordinal());
        assertEquals(1, ProvenanceLevel.SUMMARY.ordinal());
        assertEquals(2, ProvenanceLevel.NONE.ordinal());
        assertEquals(List.of(ProvenanceLevel.DETAILED, ProvenanceLevel.SUMMARY, ProvenanceLevel.NONE),
                List.of(ProvenanceLevel.values()));
    }

    @Test
    void enumIsDetailLevel() {
        DetailLevel level = ProvenanceLevel.SUMMARY;
        assertEquals("SUMMARY", level.name());
    }

    @Test
    void javaSerializationRoundTrip() throws Exception {
        LevelSet<ProvenanceLevel> copy = OrderedLevelSetTest.roundTrip(DefaultLevels.SET);
        assertEquals(DefaultLevels.SET.ordered(), copy.ordered());
        assertSame(ProvenanceLevel.SUMMARY, copy.stepDown(ProvenanceLevel.DETAILED));
    }
}
