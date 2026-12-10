package org.jetbrains.astro;

import consulo.it.AllowLogError;
import consulo.it.CodeInsightTestFixture;
import consulo.it.HeadlessProjectExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The frontmatter folds; the HTML regions of the template fold like HTML.
 */
@ExtendWith(HeadlessProjectExtension.class)
@AllowLogError({
    "consulo.language.impl.internal.psi.resolve.reference.ReferenceProvidersRegistryImpl",
    "consulo.xml.impl.internal.ExternalResource",
    "consulo.component.internal.NewExtensionPointImpl"
})
public class AstroFoldingTest {
    @Test
    public void testFrontmatter(CodeInsightTestFixture fixture) throws Exception {
        String text = """
            ---
            const a = 1;
            const b = 2;
            ---
            <div>{a + b}</div>
            """;
        fixture.configureByText("Folding.astro", text);
        String folding = AstroItTestUtil.getFoldingDescription(fixture);
        assertTrue(folding.startsWith("<fold text='---...---'>---\nconst a = 1;\nconst b = 2;\n---</fold>"), folding);
    }

    @Test
    public void testSingleLineFrontmatter(CodeInsightTestFixture fixture) throws Exception {
        fixture.configureByText("Folding.astro", "------\n<div></div>\n");
        String folding = AstroItTestUtil.getFoldingDescription(fixture);
        assertTrue(!folding.contains("<fold text='---...---'>"), folding);
    }
}
