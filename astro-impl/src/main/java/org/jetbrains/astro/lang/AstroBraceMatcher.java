// Copyright 2000-2023 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package org.jetbrains.astro.lang;

import com.intellij.xml.impl.XmlBaseBraceMatcher;
import consulo.annotation.component.ExtensionImpl;
import consulo.codeEditor.HighlighterIterator;
import consulo.language.ast.IElementType;
import consulo.virtualFileSystem.fileType.FileType;
import consulo.xml.language.psi.XmlTokenType;
import org.jetbrains.astro.lang.lexer.AstroTokenTypes;

/**
 * The braces of Astro components: the tags, and the braces of the expressions ({@code {...}}).
 */
@ExtensionImpl
public class AstroBraceMatcher extends XmlBaseBraceMatcher {
    @Override
    public FileType getFileType() {
        return AstroFileType.INSTANCE;
    }

    @Override
    protected boolean isFileTypeWithSingleHtmlTags(FileType fileType) {
        return true;
    }

    @Override
    public boolean isPairBraces(IElementType tokenType1, IElementType tokenType2) {
        return tokenType1 == AstroTokenTypes.XML_LBRACE && tokenType2 == AstroTokenTypes.XML_RBRACE
            || super.isPairBraces(tokenType1, tokenType2);
    }

    @Override
    public boolean isLBraceToken(HighlighterIterator iterator, CharSequence fileText, FileType fileType) {
        IElementType type = (IElementType) iterator.getTokenType();
        return type == AstroTokenTypes.XML_LBRACE
            || (type == XmlTokenType.XML_DATA_CHARACTERS || type == XmlTokenType.XML_ATTRIBUTE_VALUE_TOKEN)
            && "{".contentEquals(fileText.subSequence(iterator.getStart(), iterator.getEnd()))
            || super.isLBraceToken(iterator, fileText, fileType);
    }

    @Override
    public boolean isRBraceToken(HighlighterIterator iterator, CharSequence fileText, FileType fileType) {
        IElementType type = (IElementType) iterator.getTokenType();
        return type == AstroTokenTypes.XML_RBRACE
            || (type == XmlTokenType.XML_DATA_CHARACTERS || type == XmlTokenType.XML_ATTRIBUTE_VALUE_TOKEN)
            && "}".contentEquals(fileText.subSequence(iterator.getStart(), iterator.getEnd()))
            || super.isRBraceToken(iterator, fileText, fileType);
    }

    @Override
    public IElementType getOppositeBraceTokenType(IElementType type) {
        if (type == AstroTokenTypes.XML_LBRACE) {
            return AstroTokenTypes.XML_RBRACE;
        }
        if (type == AstroTokenTypes.XML_RBRACE) {
            return AstroTokenTypes.XML_LBRACE;
        }
        return super.getOppositeBraceTokenType(type);
    }
}
