package org.jetbrains.astro.lang;

import consulo.javascript.language.JavaScriptLanguage;
import consulo.language.ast.IElementType;
import consulo.language.lexer.LayeredLexer;
import consulo.language.lexer.Lexer;
import consulo.language.parser.ParserDefinition;
import consulo.language.version.LanguageVersion;
import consulo.language.version.LanguageVersionUtil;
import consulo.test.junit.impl.extension.ConsuloApplicationLoader;
import consulo.typescript.language.TypeScriptLanguage;
import org.jetbrains.astro.AstroTestUtil;
import org.jetbrains.astro.lang.lexer.AstroLexer;
import org.jetbrains.astro.lang.lexer.AstroTokenTypes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.Objects;

/**
 * The tokens of {@link AstroLexer}, with the frontmatter lexed by the TypeScript lexer. JavaScript / TypeScript token
 * names are printed with a {@code JS:} prefix.
 */
@ExtendWith(ConsuloApplicationLoader.class)
public class AstroLexerTest {
    private String myName = "";

    @BeforeEach
    public void setUp(TestInfo info) {
        myName = info.getTestMethod().orElseThrow().getName().substring("test".length());
    }

    protected Lexer createLexer() {
        return frontmatterAsTypeScript(new AstroLexer(false));
    }

    protected String getDirPath() {
        return "lexer";
    }

    protected static Lexer frontmatterAsTypeScript(Lexer lexer) {
        LanguageVersion version = LanguageVersionUtil.findDefaultVersion(TypeScriptLanguage.INSTANCE);
        Lexer typeScript = Objects.requireNonNull(ParserDefinition.forLanguage(TypeScriptLanguage.INSTANCE)).createLexer(version);
        LayeredLexer layered = new LayeredLexer(lexer);
        layered.registerSelfStoppingLayer(typeScript, new IElementType[]{AstroTokenTypes.FRONTMATTER_SCRIPT}, IElementType.EMPTY_ARRAY);
        return layered;
    }

    protected void doTest() throws Exception {
        String text = AstroTestUtil.load(getDirPath() + "/" + myName + ".astro");
        AstroTestUtil.assertSameAsFile(getDirPath() + "/" + myName + ".txt", printTokens(createLexer(), text));
    }

    public static String printTokens(Lexer lexer, CharSequence text) {
        StringBuilder result = new StringBuilder();
        lexer.start(text);
        while (lexer.getTokenType() != null) {
            IElementType type = lexer.getTokenType();
            String tokenText = text.subSequence(lexer.getTokenStart(), lexer.getTokenEnd()).toString()
                .replace("\n", "\\n");
            String prefix = type.getLanguage() == JavaScriptLanguage.INSTANCE || type.getLanguage() == TypeScriptLanguage.INSTANCE ? "JS:" : "";
            result.append(prefix).append(type).append(" ('").append(tokenText).append("')\n");
            lexer.advance();
        }
        return result.toString();
    }

    @Test
    public void testBasic1() throws Exception {
        doTest();
    }

    @Test
    public void testBasic2() throws Exception {
        doTest();
    }

    @Test
    public void testBasicComments() throws Exception {
        doTest();
    }

    @Test
    public void testBasicExpressions() throws Exception {
        doTest();
    }

    @Test
    public void testBasicAttributeExpressions() throws Exception {
        doTest();
    }

    @Test
    public void testBasicStyle() throws Exception {
        doTest();
    }

    @Test
    public void testScssStyle() throws Exception {
        doTest();
    }

    @Test
    public void testLessStyle() throws Exception {
        doTest();
    }

    @Test
    public void testSassStyle() throws Exception {
        doTest();
    }

    @Test
    public void testBasicScript() throws Exception {
        doTest();
    }

    @Test
    public void testLessThanTokenInsideScript() throws Exception {
        doTest();
    }

    @Test
    public void testHtmlInScript() throws Exception {
        doTest();
    }

    @Test
    public void testScriptEmbedding() throws Exception {
        doTest();
    }

    @Test
    public void testScriptInScript() throws Exception {
        doTest();
    }

    @Test
    public void testMultipleScriptBlocks() throws Exception {
        doTest();
    }

    @Test
    public void testEmptyFrontmatter1() throws Exception {
        doTest();
    }

    @Test
    public void testEmptyFrontmatter2() throws Exception {
        doTest();
    }

    @Test
    public void testEmptyFrontmatter3() throws Exception {
        doTest();
    }

    @Test
    public void testFrontmatterOnly1() throws Exception {
        doTest();
    }

    @Test
    public void testFrontmatterOnly2() throws Exception {
        doTest();
    }

    @Test
    public void testFrontmatterOnly3() throws Exception {
        doTest();
    }

    @Test
    public void testFrontmatterOnly4() throws Exception {
        doTest();
    }

    @Test
    public void testFrontmatterOnly5() throws Exception {
        doTest();
    }

    @Test
    public void testFrontmatterOnly6() throws Exception {
        doTest();
    }

    @Test
    public void testFrontmatterOnly7() throws Exception {
        doTest();
    }

    @Test
    public void testNoFrontmatter1() throws Exception {
        doTest();
    }

    @Test
    public void testNoFrontmatter2() throws Exception {
        doTest();
    }

    @Test
    public void testNoFrontmatter3() throws Exception {
        doTest();
    }

    @Test
    public void testNoFrontmatter4() throws Exception {
        doTest();
    }

    @Test
    public void testNoFrontmatter5() throws Exception {
        doTest();
    }

    @Test
    public void testNoFrontmatter6() throws Exception {
        doTest();
    }

    @Test
    public void testNoFrontmatter7() throws Exception {
        doTest();
    }

    @Test
    public void testNoFrontmatter8() throws Exception {
        doTest();
    }

    @Test
    public void testNoFrontmatter9() throws Exception {
        doTest();
    }

    @Test
    public void testExpressionUnterminated() throws Exception {
        doTest();
    }

    @Test
    public void testExpressionNotClosedIfBraceIsAttribute() throws Exception {
        doTest();
    }

    @Test
    public void testExpressionNoNestedTemplateExpressions() throws Exception {
        doTest();
    }

    @Test
    public void testExpressionDoubleQuoteEscape() throws Exception {
        doTest();
    }

    @Test
    public void testExpressionSingleQuoteEscape() throws Exception {
        doTest();
    }

    @Test
    public void testExpressionHtmlStyleComment() throws Exception {
        doTest();
    }

    @Test
    public void testExpressionMultilineComment() throws Exception {
        doTest();
    }

    @Test
    public void testExpressionSingleLineComment() throws Exception {
        doTest();
    }

    @Test
    public void testShorthandAttribute() throws Exception {
        doTest();
    }

    @Test
    public void testShorthandAttributeBeforeAndAfterContent() throws Exception {
        doTest();
    }

    @Test
    public void testNoShorthandAttributeIfValue() throws Exception {
        doTest();
    }

    @Test
    public void testShorthandAttributeUnterminated() throws Exception {
        doTest();
    }

    @Test
    public void testShorthandAttributeRegexBoundaryAndUnterminated() throws Exception {
        doTest();
    }

    @Test
    public void testSpreadAttribute() throws Exception {
        doTest();
    }

    @Test
    public void testSpreadAttributeContentBeforeAndAfter() throws Exception {
        doTest();
    }

    @Test
    public void testNoSpreadAttributeIfValue() throws Exception {
        doTest();
    }

    @Test
    public void testSpreadAttributeManyAttributes() throws Exception {
        doTest();
    }

    @Test
    public void testAttributeExpression() throws Exception {
        doTest();
    }

    @Test
    public void testAttributeExpressionNestedTemplateLiteralsSupported() throws Exception {
        doTest();
    }

    @Test
    public void testAttributeExpressionNoEscapeTemplateLiteral() throws Exception {
        doTest();
    }

    @Test
    public void testAttributeExpressionNoEscapeMultilineComment() throws Exception {
        doTest();
    }

    @Test
    public void testAttributeExpressionSingleQuoteEscape() throws Exception {
        doTest();
    }

    @Test
    public void testAttributeExpressionDoubleQuoteEscape() throws Exception {
        doTest();
    }

    @Test
    public void testAttributeExpressionEscapeRegex() throws Exception {
        doTest();
    }

    @Test
    public void testAttributeExpressionRegexBoundary() throws Exception {
        doTest();
    }

    @Test
    public void testAttributeExpressionSingleLineCommentBoundary() throws Exception {
        doTest();
    }

    @Test
    public void testTemplateLiteralInFrontmatter() throws Exception {
        doTest();
    }

    @Test
    public void testTemplateInterpolationInFrontmatter() throws Exception {
        doTest();
    }

    @Test
    public void testTemplateLiteralAttribute() throws Exception {
        doTest();
    }

    @Test
    public void testTemplateLiteralAttributeNoEscape() throws Exception {
        doTest();
    }

    @Test
    public void testTemplateLiteralAttributeNoStacking() throws Exception {
        doTest();
    }

    @Test
    public void testTemplateLiteralAttributeUnterminated() throws Exception {
        doTest();
    }

    @Test
    public void testCharEntity() throws Exception {
        doTest();
    }

    @Test
    public void testNestedExpressionEmptyTag() throws Exception {
        doTest();
    }

    @Test
    public void testNestedExpressionEmptyTagRandomBraces() throws Exception {
        doTest();
    }

    @Test
    public void testComplexBroken() throws Exception {
        doTest();
    }

    @Test
    public void testAutoClosing() throws Exception {
        doTest();
    }

    @Test
    public void testAutoClosingNested() throws Exception {
        doTest();
    }

    @Test
    public void testEmptyTags() throws Exception {
        doTest();
    }

    @Test
    public void testWhitespaceBeforeFrontmatter() throws Exception {
        doTest();
    }

    @Test
    public void testContentWithWhitespacesBeforeFrontmatter() throws Exception {
        doTest();
    }

    @Test
    public void testWhitespaceBeforeContent1() throws Exception {
        doTest();
    }

    @Test
    public void testWhitespaceBeforeContent2() throws Exception {
        doTest();
    }

    @Test
    public void testWhitespaceOnly() throws Exception {
        doTest();
    }

    @Test
    public void testDoctype() throws Exception {
        doTest();
    }

    @Test
    public void testXmlPi() throws Exception {
        doTest();
    }

    @Test
    public void testIsRaw() throws Exception {
        doTest();
    }

    @Test
    public void testEmptyExpression() throws Exception {
        doTest();
    }

    @Test
    public void testEmptyTag() throws Exception {
        doTest();
    }

    @Test
    public void testTitleComponent() throws Exception {
        doTest();
    }

    @Test
    public void testLexerStateLoss() throws Exception {
        doTest();
    }

    @Test
    public void testPDoesntCloseUl() throws Exception {
        doTest();
    }

    @Test
    public void testUlClosesP() throws Exception {
        doTest();
    }

    @Test
    public void testRawTextWithInterpolation() throws Exception {
        doTest();
    }

    @Test
    public void testJsxWithAndOperator() throws Exception {
        doTest();
    }

    @Test
    public void testJsxWithAndOperatorBroken1() throws Exception {
        doTest();
    }

    @Test
    public void testJsxWithAndOperatorBroken2() throws Exception {
        doTest();
    }
}
