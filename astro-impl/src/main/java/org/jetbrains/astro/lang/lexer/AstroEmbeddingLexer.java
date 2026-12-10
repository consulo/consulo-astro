package org.jetbrains.astro.lang.lexer;

import com.intellij.lang.javascript.JSTokenTypes;
import consulo.language.ast.IElementType;
import consulo.language.lexer.Lexer;
import consulo.language.lexer.LexerBase;
import consulo.xml.language.psi.XmlTokenType;
import org.jetbrains.astro.lang.parser.AstroElementTypes;
import org.jetbrains.astro.lang.parser.AstroStubElementTypes;
import org.jspecify.annotations.Nullable;

/**
 * The tokens of {@link AstroLexer} with the code embedded as lazily parsed tokens:
 * <ul>
 * <li>the frontmatter becomes {@link AstroStubElementTypes#FRONTMATTER_SCRIPT} (TypeScript),</li>
 * <li>an expression of the template — from its opening {@code {} to the matching {@code }}, with the tags nested in
 * it — becomes one {@link AstroElementTypes embedded expression} token of the kind given by its place: the content,
 * an attribute value, a spread / shorthand attribute, a template literal attribute value.</li>
 * </ul>
 * The token of an expression has the state of its first token.
 */
public class AstroEmbeddingLexer extends LexerBase {
    private final Lexer myDelegate;

    private @Nullable IElementType myTokenType;
    private int myTokenStart;
    private int myTokenEnd;
    private int myState;

    private boolean myInTag;
    private @Nullable IElementType myPreviousTagToken;

    public AstroEmbeddingLexer(Lexer delegate) {
        myDelegate = delegate;
    }

    public AstroEmbeddingLexer(boolean highlightMode) {
        this(new AstroLexer(highlightMode));
    }

    @Override
    public void start(CharSequence buffer, int startOffset, int endOffset, int initialState) {
        myDelegate.start(buffer, startOffset, endOffset, initialState);
        myInTag = false;
        myPreviousTagToken = null;
        locateToken();
    }

    private void locateToken() {
        IElementType type = myDelegate.getTokenType();
        myTokenType = type;
        if (type == null) {
            myTokenStart = myTokenEnd = myDelegate.getBufferEnd();
            myState = 0;
            return;
        }
        myTokenStart = myDelegate.getTokenStart();
        myTokenEnd = myDelegate.getTokenEnd();
        myState = myDelegate.getState();

        if (type == AstroTokenTypes.FRONTMATTER_SCRIPT) {
            myTokenType = AstroStubElementTypes.FRONTMATTER_SCRIPT;
            myDelegate.advance();
            return;
        }
        if (type == AstroTokenTypes.XML_LBRACE) {
            myTokenType = myInTag
                ? myPreviousTagToken == XmlTokenType.XML_EQ ? AstroElementTypes.ASTRO_ATTRIBUTE_EXPRESSION : AstroElementTypes.ASTRO_SHORTHAND_ATTRIBUTE_EXPRESSION
                : AstroElementTypes.ASTRO_EMBEDDED_EXPRESSION;
            myTokenEnd = skipBraces();
            myPreviousTagToken = myTokenType;
            return;
        }
        if (type == JSTokenTypes.BACKQUOTE && myInTag && myPreviousTagToken == XmlTokenType.XML_EQ) {
            myTokenType = AstroElementTypes.ASTRO_TEMPLATE_LITERAL_EXPRESSION;
            myTokenEnd = skipTemplateLiteral();
            myPreviousTagToken = myTokenType;
            return;
        }

        if (type == XmlTokenType.XML_START_TAG_START || type == XmlTokenType.XML_END_TAG_START) {
            myInTag = true;
        }
        else if (type == XmlTokenType.XML_TAG_END || type == XmlTokenType.XML_EMPTY_ELEMENT_END) {
            myInTag = false;
        }
        if (myInTag && !XmlTokenType.WHITESPACES.contains(type) && type != XmlTokenType.TAG_WHITE_SPACE) {
            myPreviousTagToken = type;
        }
        myDelegate.advance();
    }

    /**
     * Skips the tokens up to the {@code }} matching the current {@code {}.
     *
     * @return the end of the expression
     */
    private int skipBraces() {
        int depth = 0;
        int end = myDelegate.getTokenEnd();
        while (myDelegate.getTokenType() != null) {
            IElementType type = myDelegate.getTokenType();
            end = myDelegate.getTokenEnd();
            myDelegate.advance();
            if (type == AstroTokenTypes.XML_LBRACE) {
                depth++;
            }
            else if (type == AstroTokenTypes.XML_RBRACE) {
                depth--;
                if (depth == 0) {
                    break;
                }
            }
        }
        return end;
    }

    /**
     * Skips the tokens of a template literal attribute value up to its closing backquote.
     */
    private int skipTemplateLiteral() {
        int end = myDelegate.getTokenEnd();
        myDelegate.advance();
        int depth = 0;
        while (myDelegate.getTokenType() != null) {
            IElementType type = myDelegate.getTokenType();
            end = myDelegate.getTokenEnd();
            myDelegate.advance();
            if (type == JSTokenTypes.LBRACE || type == AstroTokenTypes.XML_LBRACE) {
                depth++;
            }
            else if (type == JSTokenTypes.RBRACE || type == AstroTokenTypes.XML_RBRACE) {
                depth--;
            }
            else if (type == JSTokenTypes.BACKQUOTE && depth <= 0) {
                break;
            }
        }
        return end;
    }

    @Override
    public int getState() {
        return myState;
    }

    @Override
    public @Nullable IElementType getTokenType() {
        return myTokenType;
    }

    @Override
    public int getTokenStart() {
        return myTokenStart;
    }

    @Override
    public int getTokenEnd() {
        return myTokenEnd;
    }

    @Override
    public void advance() {
        locateToken();
    }

    @Override
    public CharSequence getBufferSequence() {
        return myDelegate.getBufferSequence();
    }

    @Override
    public int getBufferEnd() {
        return myDelegate.getBufferEnd();
    }
}
