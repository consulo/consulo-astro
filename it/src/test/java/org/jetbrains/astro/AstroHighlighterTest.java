package org.jetbrains.astro;

import consulo.application.Application;
import consulo.application.ReadAction;
import consulo.colorScheme.TextAttributesKey;
import consulo.it.AllowLogError;
import consulo.it.CodeInsightTestFixture;
import consulo.it.HeadlessProjectExtension;
import consulo.language.ast.IElementType;
import consulo.language.lexer.Lexer;
import org.jetbrains.astro.lang.highlighting.AstroFileHighlighter;
import org.jetbrains.astro.lang.highlighting.AstroHighlighterColors;
import org.jetbrains.astro.lang.lexer.AstroTokenTypes;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The highlighting lexer: the frontmatter in TypeScript tokens, the expressions in JavaScript tokens, the content of a
 * script / style in the tokens of its language.
 */
@ExtendWith(HeadlessProjectExtension.class)
@AllowLogError({
    "consulo.language.impl.internal.psi.resolve.reference.ReferenceProvidersRegistryImpl",
    "consulo.xml.impl.internal.ExternalResource",
    "consulo.component.internal.NewExtensionPointImpl"
})
public class AstroHighlighterTest {
    private static final String TEXT = """
        ---
        const title: string = "x";
        ---
        <h1 class={title}>{title.length > 1 && <b>{title}</b>}</h1>
        <script>
          let count: number = 1;
        </script>
        <style>
          h1 { color: red; }
        </style>
        """;

    @Test
    public void testLayers(CodeInsightTestFixture fixture) throws Exception {
        List<String> tokens = ReadAction.compute(() -> {
            Lexer lexer = new AstroFileHighlighter(Application.get()).getHighlightingLexer();
            lexer.start(TEXT);
            List<String> result = new ArrayList<>();
            while (lexer.getTokenType() != null) {
                IElementType type = lexer.getTokenType();
                String text = TEXT.substring(lexer.getTokenStart(), lexer.getTokenEnd());
                if (text.equals("const") || text.equals("let") || text.equals("length") || text.equals("color") || text.equals("h1")
                    || text.equals("---") || text.equals("{")) {
                    result.add(text + ":" + type.getLanguage().getID() + ":" + type);
                }
                lexer.advance();
            }
            return result;
        });
        assertEquals(List.of(
            "---:Astro:ASTRO:FRONTMATTER_SEPARATOR",
            "const:JavaScript:CONST_KEYWORD",
            "---:Astro:ASTRO:FRONTMATTER_SEPARATOR",
            "h1:HTML:XML_TAG_NAME",
            "{:JavaScript:XML_LBRACE",
            "{:JavaScript:XML_LBRACE",
            "length:JavaScript:IDENTIFIER",
            "{:JavaScript:XML_LBRACE",
            "h1:HTML:XML_TAG_NAME",
            "let:JavaScript:LET_KEYWORD",
            "h1:CSS:IDENTIFIER",
            "{:CSS:LBRACE",
            "color:CSS:IDENTIFIER"), tokens.stream().map(t -> t.replace("XML:", "HTML:")).toList());
    }

    @Test
    public void testSeparatorColor(CodeInsightTestFixture fixture) throws Exception {
        TextAttributesKey[] keys = new AstroFileHighlighter(Application.get()).getTokenHighlights(AstroTokenTypes.FRONTMATTER_SEPARATOR);
        assertTrue(Arrays.asList(keys).contains(AstroHighlighterColors.ASTRO_FRONTMATTER_SEPARATOR));
    }
}
