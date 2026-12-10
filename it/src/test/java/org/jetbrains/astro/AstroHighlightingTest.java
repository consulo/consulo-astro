package org.jetbrains.astro;

import consulo.application.ReadAction;
import consulo.it.AllowLogError;
import consulo.it.CodeInsightTestFixture;
import consulo.it.HeadlessProjectExtension;
import consulo.language.editor.inspection.InspectionTool;
import consulo.language.editor.rawHighlight.HighlightInfo;
import consulo.language.editor.rawHighlight.HighlightInfoType;
import com.intellij.lang.javascript.impl.inspections.JSUnresolvedFunctionInspection;
import com.intellij.lang.javascript.impl.inspections.JSUnresolvedVariableInspection;
import consulo.language.psi.PsiFile;
import com.intellij.xml.util.CheckDtdReferencesInspection;
import consulo.xml.codeInsight.daemon.impl.analysis.XmlUnboundNsPrefixInspection;
import consulo.xml.codeInspection.htmlInspections.HtmlUnknownAttributeInspection;
import consulo.xml.codeInspection.htmlInspections.HtmlUnknownTagInspection;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * The HTML checks in components: component tags, directives and the spread / shorthand attributes aren't unknown,
 * HTML entities resolve, the template parses without errors.
 */
@ExtendWith(HeadlessProjectExtension.class)
@AllowLogError({
    "consulo.language.impl.internal.psi.resolve.reference.ReferenceProvidersRegistryImpl",
    "consulo.xml.impl.internal.ExternalResource",
    "consulo.component.internal.NewExtensionPointImpl"
})
public class AstroHighlightingTest {
    private static final List<Class<? extends InspectionTool>> HTML_INSPECTIONS =
        List.of(HtmlUnknownTagInspection.class, HtmlUnknownAttributeInspection.class, XmlUnboundNsPrefixInspection.class,
            CheckDtdReferencesInspection.class);

    @Test
    public void testClientDirectives(CodeInsightTestFixture fixture) throws Exception {
        fixture.addFileToProject("src/react-component.tsx", "export function MyReactComponent() { return null; }\n");
        assertEquals(List.of(), highlight(fixture, """
            ---
            import {MyReactComponent} from "./react-component"
            ---
            <div>
              <MyReactComponent client:load />
              <MyReactComponent client:idle />
              <MyReactComponent client:visible />
              <MyReactComponent client:media="(max-width: 50em)" />
              <MyReactComponent client:only="react" />
            </div>
            """));
    }

    @Test
    public void testSlotElement(CodeInsightTestFixture fixture) throws Exception {
        assertEquals(List.of(), highlight(fixture, """
            <html>
            <head>
              <slot name="name"/>
            </head>
            </html>
            """));
    }

    @Test
    public void testShorthandAndSpreadAttributes(CodeInsightTestFixture fixture) throws Exception {
        assertEquals(List.of(), highlight(fixture, """
            ---
            const src = 'myImage.png';
            const alt = 'placeholder';
            const attrs = { id: 'main' };
            ---
            <img {src} {alt}>
            <div {...attrs} class:list={['a', { b: true }]} set:html={'<b>x</b>'}></div>
            """));
    }

    @Test
    public void testScriptAndStyleDirectives(CodeInsightTestFixture fixture) throws Exception {
        assertEquals(List.of(), highlight(fixture, """
            ---
            const color = 'red';
            ---
            <style is:global define:vars={{ color }}>
              h1 { color: var(--color); }
            </style>
            <script is:inline>
              console.log('inline');
            </script>
            <script>
              const value: string = 'typed';
            </script>
            """));
    }

    @Test
    public void testCharEntities(CodeInsightTestFixture fixture) throws Exception {
        assertEquals(List.of(), highlight(fixture, """
            <div>
              &rarr;
              &nbsp;
            </div>
            """));
    }

    /**
     * Headless, the HTML entities aren't loaded: a plain {@code .html} file doesn't report {@code &fooBar;} either.
     */
    @Test
    @Disabled("consulo-it: the HTML entities DTD isn't available headless (no unresolved entity in .html files either)")
    public void testCharEntityResolution(CodeInsightTestFixture fixture) throws Exception {
        assertEquals(List.of("fooBar"), highlight(fixture, """
            <div>
              &rarr;
              &nbsp;
              &fooBar;
            </div>
            """));
    }

    @Test
    public void testUnknownHtmlTagIsStillReported(CodeInsightTestFixture fixture) throws Exception {
        assertEquals(List.of("unknowntag", "unknowntag"), highlight(fixture, "<div><unknowntag></unknowntag></div>\n"));
    }

    /**
     * The unresolved references of the expressions (the frontmatter is seen, {@code Astro} is known).
     */
    @Test
    public void testUnresolvedVariableInExpression(CodeInsightTestFixture fixture) throws Exception {
        AstroInspectionsTest.enable(fixture, List.of(JSUnresolvedVariableInspection.class, JSUnresolvedFunctionInspection.class));
        PsiFile file = fixture.configureByText("Page.astro", """
            ---
            const title = "x";
            function format(value) { return value; }
            function list(render) { return render("a"); }
            ---
            <h1 class={title}>{title} {format(title)} {Astro} {test} {missing()}</h1>
            <ul>{list(item => <li class={title}>{item}{other}</li>)}</ul>
            """);
        List<String> problems = new ArrayList<>();
        for (HighlightInfo info : fixture.doHighlighting()) {
            if (info.getSeverity().compareTo(consulo.language.editor.annotation.HighlightSeverity.WEAK_WARNING) >= 0) {
                problems.add(ReadAction.compute(() -> file.getText().substring(info.getStartOffset(), info.getEndOffset())));
            }
        }
        problems.sort(null);
        assertEquals(List.of("missing", "other", "test"), problems);
    }

    /**
     * The warnings and errors of the file: the texts of their ranges.
     */
    private static List<String> highlight(CodeInsightTestFixture fixture, String text) throws Exception {
        AstroInspectionsTest.enable(fixture, HTML_INSPECTIONS);
        PsiFile file = fixture.configureByText("Page.astro", text);
        List<String> problems = new ArrayList<>();
        for (HighlightInfo info : fixture.doHighlighting()) {
            if (info.getSeverity().compareTo(consulo.language.editor.annotation.HighlightSeverity.WEAK_WARNING) > 0
                && info.getType() != HighlightInfoType.INFORMATION) {
                problems.add(ReadAction.compute(() -> file.getText().substring(info.getStartOffset(), info.getEndOffset())));
            }
        }
        return problems;
    }
}
