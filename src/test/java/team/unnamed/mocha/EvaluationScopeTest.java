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

import org.junit.jupiter.api.Test;
import team.unnamed.mocha.runtime.Scope;
import team.unnamed.mocha.runtime.value.NumberValue;

import static org.junit.jupiter.api.Assertions.*;

class EvaluationScopeTest {
    @Test
    void layersTempOverTheEngineScope() {
        final Scope engine = Scope.create();
        engine.set("Speed", NumberValue.of(3));
        engine.set("temp", NumberValue.of(9));
        final Scope scope = new EvaluationScope(engine);

        assertEquals(3, scope.get("speed").getAsNumber());
        assertSame(scope.get("t"), scope.get("TEMP"));
        assertNotSame(scope.get("t"), new EvaluationScope(engine).get("t"));
        assertFalse(scope.set("speed", NumberValue.of(4)));
        assertEquals(3, scope.entries().size());

        final Scope copy = scope.copy();
        assertTrue(copy.set("speed", NumberValue.of(4)));
        assertSame(scope.get("t"), copy.get("t"));
        assertEquals(3, engine.get("speed").getAsNumber());
        assertEquals(9, engine.get("temp").getAsNumber());
    }

    @Test
    void tempDoesNotOutliveAnEvaluation() {
        final MochaEngine<?> engine = MochaEngine.createStandard();
        assertEquals(7, engine.eval("t.value = 7; return temp.value;"));
        assertEquals(9, engine.eval("t.value ?? 9"));
    }
}
