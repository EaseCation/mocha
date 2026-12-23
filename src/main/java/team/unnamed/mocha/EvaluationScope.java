/*
 * This file is part of mocha, licensed under the MIT license
 *
 * Copyright (c) 2021-2025 Unnamed Team
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */
package team.unnamed.mocha;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import team.unnamed.mocha.runtime.Scope;
import team.unnamed.mocha.runtime.value.MutableObjectBinding;
import team.unnamed.mocha.runtime.value.ObjectProperty;
import team.unnamed.mocha.runtime.value.Value;

import java.util.Collections;
import java.util.Map;

/**
 * The read-only scope of one evaluation: the engine scope with fresh {@code temp}/{@code t} bindings on top.
 * Copying the whole engine scope instead would cost more than most expressions.
 */
final class EvaluationScope implements Scope {
    private final Scope parent;
    private final ObjectProperty temp = ObjectProperty.property(new MutableObjectBinding(), false);

    EvaluationScope(final @NotNull Scope parent) {
        this.parent = parent;
    }

    @Override
    public @Nullable ObjectProperty getProperty(final @NotNull String name) {
        return name.equalsIgnoreCase("t") || name.equalsIgnoreCase("temp") ? temp : parent.getProperty(name);
    }

    @Override
    public @NotNull Map<String, ObjectProperty> entries() {
        return Collections.unmodifiableMap(copy().entries());
    }

    @Override
    public @NotNull Scope copy() {
        final Scope copy = parent.copy();
        copy.set("temp", temp.value());
        copy.set("t", temp.value());
        return copy;
    }

    @Override
    public boolean set(final @NotNull String name, final @Nullable Value value) {
        return false;
    }

    @Override
    public void readOnly(final boolean readOnly) {
        if (!readOnly) {
            throw new UnsupportedOperationException("An evaluation scope is always read-only");
        }
    }

    @Override
    public boolean readOnly() {
        return true;
    }
}
