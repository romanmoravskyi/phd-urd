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

import java.io.Serializable;
import java.util.List;

public interface LevelSet<L extends DetailLevel> extends Serializable {

    /** Levels from the most detailed to the least detailed, as an unmodifiable list. */
    List<L> ordered();

    L highest();

    L lowest();

    /** Rank of the level: {@link #lowest()} has 0, each step up adds 1. */
    int rank(L level);

    /** The less detailed of the two levels. */
    L lower(L a, L b);

    /** The more detailed of the two levels. */
    L higher(L a, L b);

    /** One step less detailed; {@link #lowest()} stays itself. */
    L stepDown(L level);

    /** One step more detailed; {@link #highest()} stays itself. */
    L stepUp(L level);

    /** Finds a level by {@link DetailLevel#name()}, ignoring case. */
    L parse(String name);
}
