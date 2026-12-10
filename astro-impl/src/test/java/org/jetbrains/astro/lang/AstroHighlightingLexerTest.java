package org.jetbrains.astro.lang;

import consulo.language.lexer.Lexer;
import org.jetbrains.astro.lang.lexer.AstroLexer;

/**
 * The lexer tests in the highlighting mode.
 */
public class AstroHighlightingLexerTest extends AstroLexerTest {
    @Override
    protected Lexer createLexer() {
        return frontmatterAsTypeScript(new AstroLexer(true));
    }

    @Override
    protected String getDirPath() {
        return "highlighting";
    }
}
