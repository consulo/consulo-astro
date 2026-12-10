package org.jetbrains.astro;

import com.intellij.lang.javascript.psi.JSReferenceExpression;
import consulo.application.ReadAction;
import consulo.it.AllowLogError;
import consulo.it.CodeInsightTestFixture;
import consulo.it.HeadlessProjectExtension;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiFile;
import consulo.language.psi.PsiNamedElement;
import org.jetbrains.astro.codeInsight.AstroImplicitElement;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.jetbrains.astro.AstroItTestUtil.CARET;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The expressions of the template resolve into the frontmatter.
 */
@ExtendWith(HeadlessProjectExtension.class)
@AllowLogError({
    "consulo.language.impl.internal.psi.resolve.reference.ReferenceProvidersRegistryImpl",
    "consulo.xml.impl.internal.ExternalResource",
    "consulo.component.internal.NewExtensionPointImpl"
})
public class AstroResolveTest {
    @Test
    public void testContentExpression(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, """
            ---
            const title = "Astro";
            ---
            <h1>{ti<caret>tle}</h1>
            """, "title");
    }

    @Test
    public void testTopLevelExpression(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, """
            ---
            const visible = true;
            ---
            {vis<caret>ible && <p>Show me!</p>}
            """, "visible");
    }

    @Test
    public void testAttributeExpression(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, """
            ---
            const name = "Astro";
            ---
            <h1 class={na<caret>me}>Attribute expressions are supported</h1>
            """, "name");
    }

    @Test
    public void testShorthandAttribute(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, """
            ---
            const title = "Astro";
            ---
            <h1 {tit<caret>le}></h1>
            """, "title");
    }

    @Test
    public void testSpreadAttribute(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, """
            ---
            const attrs = { id: "main" };
            ---
            <div {...at<caret>trs}></div>
            """, "attrs");
    }

    @Test
    public void testTemplateLiteralAttribute(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, """
            ---
            const site = "astro.build";
            ---
            <a href=`https://${si<caret>te}`>link</a>
            """, "site");
    }

    @Test
    public void testFunctionCall(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, """
            ---
            function format(value: string) { return value; }
            ---
            <p>{for<caret>mat("x")}</p>
            """, "format");
    }

    @Test
    public void testImportInExpression(CodeInsightTestFixture fixture) throws Exception {
        fixture.addFileToProject("src/util.ts", "export function upper(s: string) { return s.toUpperCase(); }\n");
        doTest(fixture, """
            ---
            import { upper } from './util';
            ---
            <p>{up<caret>per("x")}</p>
            """, "upper");
    }

    /**
     * The parameter of an arrow function of the expression, in an expression of a tag nested in it.
     */
    @Test
    public void testParameterInNestedTag(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, """
            ---
            const items = ["a", "b"];
            ---
            <ul>{items.map(item => <li>{it<caret>em}</li>)}</ul>
            """, "item");
    }

    @Test
    public void testFrontmatterInNestedTagAttribute(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, """
            ---
            const items = ["a", "b"];
            const kind = "x";
            ---
            <ul>{items.map(item => <li class={ki<caret>nd}>{item}</li>)}</ul>
            """, "kind");
    }

    @Test
    public void testFrontmatterOfOwnReferences(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, """
            ---
            const base = 1;
            const next = ba<caret>se + 1;
            ---
            <p>{next}</p>
            """, "base");
    }

    @Test
    public void testAstroGlobalInExpression(CodeInsightTestFixture fixture) throws Exception {
        PsiElement resolved = resolve(fixture, """
            ---
            ---
            <p>{Ast<caret>ro.url}</p>
            """);
        assertInstanceOf(AstroImplicitElement.class, resolved);
        assertEquals("Astro", ((PsiNamedElement) resolved).getName());
    }

    @Test
    public void testAstroGlobalInFrontmatter(CodeInsightTestFixture fixture) throws Exception {
        PsiElement resolved = resolve(fixture, """
            ---
            const { title } = Ast<caret>ro.props;
            ---
            <h1>{title}</h1>
            """);
        assertInstanceOf(AstroImplicitElement.class, resolved);
    }

    @Test
    public void testDefineVarsInScript(CodeInsightTestFixture fixture) throws Exception {
        doTest(fixture, """
            ---
            const color = "red";
            ---
            <script define:vars={{ color }}>
              console.log(col<caret>or);
            </script>
            """, "color");
    }

    @Test
    public void testUnresolved(CodeInsightTestFixture fixture) throws Exception {
        String text = """
            ---
            const title = "Astro";
            ---
            <h1>{subt<caret>itle}</h1>
            """;
        PsiFile file = fixture.configureByText("Unresolved.astro", text.replace(CARET, ""));
        ReadAction.run(() -> assertNull(AstroItTestUtil.findReference(file, text.indexOf(CARET)).resolve()));
    }

    private static void doTest(CodeInsightTestFixture fixture, String text, String name) throws Exception {
        PsiElement resolved = resolve(fixture, text);
        ReadAction.run(() -> {
            assertTrue(resolved instanceof PsiNamedElement, resolved + " is not named");
            assertEquals(name, ((PsiNamedElement) resolved).getName());
        });
    }

    private static PsiElement resolve(CodeInsightTestFixture fixture, String text) throws Exception {
        PsiFile file = fixture.configureByText("Page.astro", text.replace(CARET, ""));
        @Nullable PsiElement resolved = ReadAction.compute(() -> {
            JSReferenceExpression reference = AstroItTestUtil.findReference(file, text.indexOf(CARET));
            return reference.resolve();
        });
        assertNotNull(resolved, "unresolved");
        return resolved;
    }
}
