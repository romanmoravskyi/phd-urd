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

import org.romanmoravskyi.phd.provenance.ProvenanceLevel;

public final class DefaultLevels {

    /** DETAILED, SUMMARY, NONE, from the most detailed to the least detailed. */
    public static final LevelSet<ProvenanceLevel> SET = OrderedLevelSet.<ProvenanceLevel>builder()
            .level(ProvenanceLevel.DETAILED)
            .level(ProvenanceLevel.SUMMARY)
            .level(ProvenanceLevel.NONE)
            .build();

    private DefaultLevels() {
    }
}
