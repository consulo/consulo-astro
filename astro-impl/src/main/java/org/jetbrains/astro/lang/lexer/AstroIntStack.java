// Copyright 2000-2023 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package org.jetbrains.astro.lang.lexer;

import java.util.Arrays;

/**
 * The stack of expression kinds of {@code _AstroLexer}.
 */
public final class AstroIntStack implements Cloneable {
    private int[] myElements;
    private int mySize;

    public AstroIntStack(int capacity) {
        myElements = new int[Math.max(capacity, 1)];
    }

    private AstroIntStack(int[] elements, int size) {
        myElements = elements;
        mySize = size;
    }

    public void push(int value) {
        if (mySize == myElements.length) {
            myElements = Arrays.copyOf(myElements, mySize * 2);
        }
        myElements[mySize++] = value;
    }

    public int popInt() {
        if (mySize == 0) {
            throw new IllegalStateException("Empty stack");
        }
        return myElements[--mySize];
    }

    /**
     * @param depth 0 for the top of the stack
     */
    public int peekInt(int depth) {
        return myElements[mySize - 1 - depth];
    }

    public int size() {
        return mySize;
    }

    public boolean isEmpty() {
        return mySize == 0;
    }

    public void clear() {
        mySize = 0;
    }

    /**
     * The backing array: the elements up to {@link #size()} are valid.
     */
    public int[] elements() {
        return myElements;
    }

    @Override
    public AstroIntStack clone() {
        return new AstroIntStack(Arrays.copyOf(myElements, myElements.length), mySize);
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof AstroIntStack other && Arrays.equals(myElements, 0, mySize, other.myElements, 0, other.mySize);
    }

    @Override
    public int hashCode() {
        int result = 1;
        for (int i = 0; i < mySize; i++) {
            result = 31 * result + myElements[i];
        }
        return result;
    }
}
