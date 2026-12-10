package org.jetbrains.astro.lang;

import consulo.language.file.LanguageFileType;
import consulo.language.psi.PsiFile;
import consulo.test.junit.impl.language.SimpleParsingTest;
import org.jetbrains.astro.AstroTestUtil;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

/**
 * The PSI trees of Astro components: HTML tags, the frontmatter and the expressions as lazily parsed TypeScript /
 * JavaScript elements.
 */
public class AstroParserTest extends SimpleParsingTest<Object> {
    public AstroParserTest() {
        super("parser", "astro");
    }

    @Override
    protected LanguageFileType getFileType(Context context, @Nullable Object o) {
        return AstroFileType.INSTANCE;
    }

    @Override
    protected void checkResult(Context context, @Nullable Object o, PsiFile file) throws Exception {
        String name = getFileName(context, o);
        AstroTestUtil.assertSameAsFile("parser/" + name + ".txt", toParseTreeText(file, false, false));
    }

    @Test
    public void testBasic1(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testBasic2(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testBasicComments(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testBasicExpressions(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testBasicAttributeExpressions(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testBasicExpression(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testBasicExpressionWithTags(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testNestedExpressionsWithTags(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testNestedExpressionEmptyTag(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testNestedExpressionEmptyTagRandomBraces(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testBroken1(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testBroken2(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testBroken3(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testAttributeExpression(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testAttributeExpressionNoTags(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testAttributeExpressionNestedTemplateLiteral(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testSpreadAttribute(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testShorthandAttribute(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testTemplateLiteralAttribute(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testTemplateLiteralAttributeNoNested(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testTemplateLiteralAttributeNoTags(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testTemplateLiteralInFrontmatter(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testTemplateInterpolationInFrontmatter(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testExpressionUnterminated(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testExpressionNotClosedIfBraceIsAttribute(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testExpressionNoNestedTemplateExpressions(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testExpressionDoubleQuoteEscape(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testExpressionSingleQuoteEscape(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testExpressionHtmlStyleComment(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testExpressionMultilineComment(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testExpressionSingleLineComment(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testShorthandAttributeBeforeAndAfterContent(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testNoShorthandAttributeIfValue(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testShorthandAttributeUnterminated(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testShorthandAttributeRegexBoundaryAndUnterminated(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testSpreadAttributeContentBeforeAndAfter(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testNoSpreadAttributeIfValue(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testSpreadAttributeManyAttributes(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testAttributeExpressionNestedTemplateLiteralsSupported(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testAttributeExpressionNoEscapeTemplateLiteral(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testAttributeExpressionNoEscapeMultilineComment(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testAttributeExpressionSingleQuoteEscape(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testAttributeExpressionDoubleQuoteEscape(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testAttributeExpressionEscapeRegex(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testAttributeExpressionRegexBoundary(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testAttributeExpressionSingleLineCommentBoundary(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testTemplateLiteralAttributeNoEscape(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testTemplateLiteralAttributeUnterminated(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testCharEntity(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testComplexBroken(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testBlockStatementParsing(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testAutoClosingOverExpression(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testAutoClosing(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testAutoClosingNested(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testEmptyTags(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testMalformedExpression(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testContentBeforeFrontmatterWithWhitespace(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testIsRaw(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testAutoCloseTableWithinExpression(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testTypeScriptInTemplate(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testInlineScriptInTemplate(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testTitleHtml(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testSingleTagOverride(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testContentAfterScriptBlock(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testMultipleScriptBlocks(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testRawTextWithInterpolation(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testJsxWithAndOperator(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testJsxWithAndOperatorBroken1(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testJsxWithAndOperatorBroken2(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testRawTextUnclosedBrace(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testRawTextUnclosedTemplateLiteral(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testRawTextEmptyBraces(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testRawTextUnclosedNestedTemplateExpression(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testTextareaUnclosedBrace(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testTextareaUnclosedTemplateLiteral(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testTextareaUnclosedNestedTemplateExpression(Context context) throws Exception {
        doTest(context, null);
    }

    @Test
    public void testTextareaEmptyBraces(Context context) throws Exception {
        doTest(context, null);
    }
}
