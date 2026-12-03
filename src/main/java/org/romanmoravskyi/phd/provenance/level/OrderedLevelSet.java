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

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class OrderedLevelSet<L extends DetailLevel> implements LevelSet<L> {

    private static final long serialVersionUID = 1L;

    private final List<L> ordered;

    private OrderedLevelSet(List<L> ordered) {
        this.ordered = ordered;
    }

    public static <L extends DetailLevel> Builder<L> builder() {
        return new Builder<>();
    }

    @Override
    public List<L> ordered() {
        return ordered;
    }

    @Override
    public L highest() {
        return ordered.get(0);
    }

    @Override
    public L lowest() {
        return ordered.get(ordered.size() - 1);
    }

    @Override
    public int rank(L level) {
        int index = indexOf(level);
        if (index < 0) {
            throw new IllegalArgumentException("Level is not in the set: " + level);
        }
        return ordered.size() - 1 - index;
    }

    @Override
    public L lower(L a, L b) {
        return rank(a) <= rank(b) ? a : b;
    }

    @Override
    public L higher(L a, L b) {
        return rank(a) >= rank(b) ? a : b;
    }

    @Override
    public L stepDown(L level) {
        int index = rank(level) == 0 ? ordered.size() - 1 : indexOf(level) + 1;
        return ordered.get(index);
    }

    @Override
    public L stepUp(L level) {
        int index = indexOf(level);
        if (index < 0) {
            throw new IllegalArgumentException("Level is not in the set: " + level);
        }
        return ordered.get(Math.max(index - 1, 0));
    }

    @Override
    public L parse(String name) {
        if (name != null) {
            for (L level : ordered) {
                if (level.name().equalsIgnoreCase(name)) {
                    return level;
                }
            }
        }
        throw new IllegalArgumentException("Unknown level name: " + name);
    }

    private int indexOf(L level) {
        return level == null ? -1 : ordered.indexOf(level);
    }

    public static final class Builder<L extends DetailLevel> {

        private final List<L> levels = new ArrayList<>();

        private Builder() {
        }

        /** Add levels from the most detailed to the least detailed. */
        public Builder<L> level(L level) {
            levels.add(level);
            return this;
        }

        public OrderedLevelSet<L> build() {
            if (levels.isEmpty()) {
                throw new IllegalArgumentException("A level set needs at least one level");
            }
            List<String> seen = new ArrayList<>();
            for (L level : levels) {
                Objects.requireNonNull(level, "Level must not be null");
                String name = level.name().toUpperCase();
                if (seen.contains(name)) {
                    throw new IllegalArgumentException("Duplicate level name: " + level.name());
                }
                seen.add(name);
            }
            return new OrderedLevelSet<>(List.copyOf(levels));
        }
    }
}
