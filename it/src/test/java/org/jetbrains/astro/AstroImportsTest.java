package org.jetbrains.astro;

import com.intellij.lang.javascript.psi.JSReferenceExpression;
import consulo.application.ReadAction;
import consulo.it.AllowLogError;
import consulo.it.CodeInsightTestFixture;
import consulo.it.HeadlessProjectExtension;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiFile;
import consulo.language.psi.PsiNamedElement;
import consulo.language.psi.util.PsiTreeUtil;
import consulo.typescript.language.impl.psi.mixin.TypeScriptImportBindingMixin;
import consulo.xml.language.psi.XmlTag;
import consulo.xml.language.psi.XmlTokenType;
import org.jetbrains.astro.editor.AstroGotoDeclarationHandler;
import org.jetbrains.astro.lang.AstroFileImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.List;

import static org.jetbrains.astro.AstroItTestUtil.CARET;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Imports of Astro files: the component (default export), the exports of the frontmatter; navigation from a
 * component tag to the component file.
 */
@ExtendWith(HeadlessProjectExtension.class)
@AllowLogError({
    "consulo.language.impl.internal.psi.resolve.reference.ReferenceProvidersRegistryImpl",
    "consulo.xml.impl.internal.ExternalResource",
    "consulo.component.internal.NewExtensionPointImpl"
})
public class AstroImportsTest {
    private static final String HELPER = """
        ---
        export interface TestInterface {
          foo: string;
        }

        export function utilFunction(): string {
          return 'Hello';
        }

        export class Inner {
          foo = true;
        }
        ---
        <div>Helper</div>
        """;

    @Test
    public void testImportFromFrontmatterInAstro(CodeInsightTestFixture fixture) throws Exception {
        fixture.addFileToProject("src/Helper.astro", HELPER);
        String text = """
            ---
            import { TestInterface, utilFunction, Inner } from './Helper.astro';

            const result = util<caret>Function();
            ---
            <div>{result}</div>
            """;
        PsiFile file = fixture.configureByText("Usage.astro", text.replace(CARET, ""));
        ReadAction.run(() -> {
            PsiFile helper = file.getContainingDirectory().findFile("Helper.astro");
            assertNotNull(helper);
            List<String> targets = PsiTreeUtil.findChildrenOfType(file, TypeScriptImportBindingMixin.class).stream()
                .map(binding -> binding.getName() + "->" + binding.resolveTargets().stream()
                    .map(target -> target instanceof PsiNamedElement named ? named.getName() + "@" + target.getContainingFile().getName() : String.valueOf(target))
                    .toList())
                .toList();
            assertEquals(List.of("TestInterface->[TestInterface@Helper.astro]", "utilFunction->[utilFunction@Helper.astro]",
                "Inner->[Inner@Helper.astro]"), targets);
            JSReferenceExpression reference = AstroItTestUtil.findReference(file, text.indexOf(CARET));
            PsiElement resolved = reference.resolve();
            assertNotNull(resolved);
            assertEquals("utilFunction", ((PsiNamedElement) resolved).getName());
        });
    }

    @Test
    public void testImportFromFrontmatterInTs(CodeInsightTestFixture fixture) throws Exception {
        fixture.addFileToProject("src/Helper.astro", HELPER);
        PsiFile file = fixture.configureByText("usage.ts", """
            import { TestInterface, utilFunction } from './Helper.astro';

            utilFunction();
            """);
        ReadAction.run(() -> {
            List<String> targets = PsiTreeUtil.findChildrenOfType(file, TypeScriptImportBindingMixin.class).stream()
                .map(binding -> binding.getName() + "->" + binding.resolveTargets().size())
                .toList();
            assertEquals(List.of("TestInterface->1", "utilFunction->1"), targets);
        });
    }

    @Test
    public void testGotoComponentFile(CodeInsightTestFixture fixture) throws Exception {
        fixture.addFileToProject("src/MyComponent.astro", "<div>My</div>\n");
        PsiFile file = fixture.configureByText("index.astro", """
            ---
            import MyComponent from './MyComponent.astro';
            ---
            <MyComponent />
            """);
        ReadAction.run(() -> {
            XmlTag tag = PsiTreeUtil.findChildOfType(file, XmlTag.class);
            assertNotNull(tag);
            PsiElement name = tag.getNode().findChildByType(XmlTokenType.XML_NAME).getPsi();
            PsiElement[] targets = new AstroGotoDeclarationHandler().getGotoDeclarationTargets(name, name.getTextOffset(), null);
            assertEquals(1, targets.length);
            assertInstanceOf(AstroFileImpl.class, targets[0]);
            assertEquals("MyComponent.astro", ((PsiFile) targets[0]).getName());
        });
    }
}
