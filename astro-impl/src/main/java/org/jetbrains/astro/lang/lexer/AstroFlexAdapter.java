// Copyright 2000-2023 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package org.jetbrains.astro.lang.lexer;

import consulo.language.ast.IElementType;
import consulo.language.lexer.DelegateLexer;
import consulo.language.lexer.LexerPosition;

import org.jspecify.annotations.Nullable;

import java.util.Stack;

/**
 * The flex lexer of Astro with its stacks: a state with non-empty
 * stacks is marked {@link AstroLexer#HAS_NON_RESTARTABLE_STATE}, positions keep the stacks.
 * <p>
 * A token starts where the previous one ended (not where the skeleton's scan started):
 * {@code _AstroLexer} consumes text without returning a token (before the frontmatter) and moves its position back
 * ({@code ---}); that text belongs to the next token.
 */
public class AstroFlexAdapter extends DelegateLexer {
    private @Nullable IElementType myTokenType;
    private int myTokenStart;
    private int myTokenEnd;
    private int myState;
    private boolean myLocated;

    public AstroFlexAdapter(boolean highlightMode, boolean jsDocTypesMode) {
        super(new _AstroLexer(highlightMode, jsDocTypesMode));
    }

    public _AstroLexer getFlex() {
        return (_AstroLexer) getDelegate();
    }

    @Override
    public void start(CharSequence buffer, int startOffset, int endOffset, int initialState) {
        _AstroLexer flex = getFlex();
        flex.expressionStack.clear();
        flex.elementNameStack.clear();
        super.start(buffer, startOffset, endOffset, initialState & ~AstroLexer.HAS_NON_RESTARTABLE_STATE);
        myTokenType = null;
        myTokenStart = myTokenEnd = startOffset;
        myLocated = false;
    }

    /**
     * Lexes the current token lazily: after {@link #start} the stacks may still be replaced (restart after an embedment).
     */
    private void locateToken() {
        if (myLocated) {
            return;
        }
        myLocated = true;
        _AstroLexer flex = getFlex();
        myTokenStart = myTokenEnd;
        myState = flex.getState();
        myTokenType = flex.getTokenType();
        myTokenEnd = myTokenType == null ? flex.getBufferEnd() : flex.getTokenEnd();
        if (myTokenType == null) {
            myTokenStart = myTokenEnd;
        }
    }

    @Override
    public @Nullable IElementType getTokenType() {
        locateToken();
        return myTokenType;
    }

    @Override
    public int getTokenStart() {
        locateToken();
        return myTokenStart;
    }

    @Override
    public int getTokenEnd() {
        locateToken();
        return myTokenEnd;
    }

    @Override
    public void advance() {
        locateToken();
        if (myTokenType != null) {
            getFlex().advance();
            myLocated = false;
        }
    }

    @Override
    public int getState() {
        locateToken();
        return myState + (getFlex().isRestartable() ? 0 : AstroLexer.HAS_NON_RESTARTABLE_STATE);
    }

    @Override
    public LexerPosition getCurrentPosition() {
        _AstroLexer flex = getFlex();
        return new AstroFlexAdapterPosition(getTokenStart(), getState(), flex.expressionStack.clone(), copy(flex.elementNameStack));
    }

    @Override
    public void restore(LexerPosition position) {
        AstroFlexAdapterPosition astroPosition = (AstroFlexAdapterPosition) position;
        start(getBufferSequence(), astroPosition.getOffset(), getBufferEnd(), astroPosition.getState());
        _AstroLexer flex = getFlex();
        flex.expressionStack = astroPosition.myExpressionStack.clone();
        flex.elementNameStack = copy(astroPosition.myElementNameStack);
    }

    static Stack<String> copy(Stack<String> stack) {
        Stack<String> result = new Stack<>();
        result.addAll(stack);
        return result;
    }

    private record AstroFlexAdapterPosition(int offset, int state, AstroIntStack myExpressionStack, Stack<String> myElementNameStack)
        implements LexerPosition {
        @Override
        public int getOffset() {
            return offset;
        }

        @Override
        public int getState() {
            return state;
        }
    }
}
