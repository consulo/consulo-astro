// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package org.jetbrains.astro.lang.parser;

import consulo.javascript.language.JavaScriptLanguage;
import consulo.language.ast.ASTNode;
import consulo.language.ast.ILazyParseableElementType;
import consulo.language.version.LanguageVersion;
import org.jetbrains.astro.lang.expr.AstroExpressionLanguageVersion;
import org.jetbrains.astro.lang.psi.AstroEmbeddedExpressionImpl;

/**
 * An expression of the template embedded by the lexer: parsed lazily as JavaScript of the
 * {@link AstroExpressionLanguageVersion} of its kind.
 */
public final class AstroEmbeddedExpressionElementType extends ILazyParseableElementType {
    private final AstroExpressionLanguageVersion.Kind myKind;

    AstroEmbeddedExpressionElementType(String debugName, AstroExpressionLanguageVersion.Kind kind) {
        super(debugName, JavaScriptLanguage.INSTANCE);
        myKind = kind;
    }

    public AstroExpressionLanguageVersion.Kind getKind() {
        return myKind;
    }

    @Override
    public ASTNode createNode(CharSequence text) {
        AstroEmbeddedExpressionImpl element = new AstroEmbeddedExpressionImpl(this, text);
        // the parser of the kind, and the version of the JavaScript elements in it (JavaScriptLanguageVersionResolver)
        element.putUserData(LanguageVersion.KEY, AstroExpressionLanguageVersion.getInstance(myKind));
        return element;
    }
}
