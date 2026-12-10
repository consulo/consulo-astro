package org.jetbrains.astro;

import consulo.application.ReadAction;
import consulo.it.AllowLogError;
import consulo.it.CodeInsightTestFixture;
import consulo.it.HeadlessProjectExtension;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiFile;
import consulo.language.psi.PsiNamedElement;
import consulo.language.psi.util.PsiTreeUtil;
import consulo.typescript.language.impl.psi.mixin.TypeScriptImportBindingMixin;
import consulo.xml.descriptor.XmlAttributeDescriptor;
import consulo.xml.descriptor.XmlElementDescriptor;
import consulo.xml.language.psi.XmlTag;
import org.jetbrains.astro.codeInsight.tags.AstroComponentDescriptor;
import org.jetbrains.astro.lang.AstroFileImpl;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.Collection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Component tags resolve to the declarations of the frontmatter; the props of an Astro component are attributes of its
 * tags navigating to the props.
 */
@ExtendWith(HeadlessProjectExtension.class)
@AllowLogError({
    "consulo.language.impl.internal.psi.resolve.reference.ReferenceProvidersRegistryImpl",
    "consulo.xml.impl.internal.ExternalResource",
    "consulo.component.internal.NewExtensionPointImpl"
})
public class AstroComponentTagTest {
    private static final String CARD_WITH_INTERFACE = """
        ---
        export interface Props {
          title: string,
          version?: number,
          "data-kind": string
        }
        const { title } = Astro.props;
        ---
        <div>{title}</div>
        """;

    private static final String CARD_WITH_DESTRUCTURING = """
        ---
        const { title, items = [], label: text } = Astro.props;
        ---
        <div>{title} {text}</div>
        """;

    @Test
    public void testImportedComponentTag(CodeInsightTestFixture fixture) throws Exception {
        fixture.addFileToProject("src/components/Card.astro", CARD_WITH_INTERFACE);
        XmlTag tag = configureTag(fixture, """
            ---
            import Card from './components/Card.astro';
            ---
            <Card title="Hi" />
            """, "Card");
        ReadAction.run(() -> {
            XmlElementDescriptor descriptor = tag.getDescriptor();
            assertInstanceOf(AstroComponentDescriptor.class, descriptor);
            PsiElement declaration = descriptor.getDeclaration();
            assertInstanceOf(TypeScriptImportBindingMixin.class, declaration);
            assertEquals("Card", ((PsiNamedElement) declaration).getName());
            // the binding imports the component file (the default export of an Astro file)
            List<PsiElement> targets = ((TypeScriptImportBindingMixin) declaration).resolveTargets();
            assertEquals(1, targets.size(), targets.toString());
            assertInstanceOf(AstroFileImpl.class, targets.get(0));
            assertEquals("Card.astro", ((PsiFile) targets.get(0)).getName());
        });
    }

    @Test
    public void testPropsOfInterface(CodeInsightTestFixture fixture) throws Exception {
        fixture.addFileToProject("src/components/Card.astro", CARD_WITH_INTERFACE);
        XmlTag tag = configureTag(fixture, """
            ---
            import Card from './components/Card.astro';
            ---
            <Card title="Hi" version={2} />
            """, "Card");
        ReadAction.run(() -> {
            XmlElementDescriptor descriptor = tag.getDescriptor();
            assertNotNull(descriptor);
            assertProp(descriptor, tag, "title", "title: string");
            assertProp(descriptor, tag, "version", "version?: number");
            assertProp(descriptor, tag, "data-kind", "\"data-kind\": string");
            List<String> names = java.util.Arrays.stream(descriptor.getAttributesDescriptors(tag)).map(XmlAttributeDescriptor::getName).toList();
            assertTrue(names.containsAll(List.of("title", "version", "data-kind", "client:load")), names.toString());
            // any other attribute is allowed, without a declaration
            XmlAttributeDescriptor other = descriptor.getAttributeDescriptor("class", tag);
            assertNotNull(other);
            assertNull(other.getDeclaration());
        });
    }

    @Test
    public void testPropsOfAstroPropsDestructuring(CodeInsightTestFixture fixture) throws Exception {
        fixture.addFileToProject("src/components/Card.astro", CARD_WITH_DESTRUCTURING);
        XmlTag tag = configureTag(fixture, """
            ---
            import Card from './components/Card.astro';
            ---
            <Card title="Hi" items={[]} label="x" />
            """, "Card");
        ReadAction.run(() -> {
            XmlElementDescriptor descriptor = tag.getDescriptor();
            assertNotNull(descriptor);
            assertProp(descriptor, tag, "title", "title");
            assertProp(descriptor, tag, "items", "items");
            assertProp(descriptor, tag, "label", "label");
            assertNull(descriptor.getAttributeDescriptor("text", tag).getDeclaration());
        });
    }

    /**
     * A tag of a component of another framework: the declaration is the import, no props are known, any attribute.
     */
    @Test
    public void testNamedImportComponent(CodeInsightTestFixture fixture) throws Exception {
        fixture.addFileToProject("src/react-component.tsx", "export function MyReactComponent() { return null; }\n");
        XmlTag tag = configureTag(fixture, """
            ---
            import { MyReactComponent } from './react-component';
            ---
            <MyReactComponent client:load />
            """, "MyReactComponent");
        ReadAction.run(() -> {
            XmlElementDescriptor descriptor = tag.getDescriptor();
            assertInstanceOf(AstroComponentDescriptor.class, descriptor);
            assertEquals("MyReactComponent", ((PsiNamedElement) descriptor.getDeclaration()).getName());
            assertTrue(((AstroComponentDescriptor) descriptor).getProps().isEmpty());
            assertNotNull(descriptor.getAttributeDescriptor("client:load", tag));
        });
    }

    @Test
    public void testLocalVariableComponent(CodeInsightTestFixture fixture) throws Exception {
        XmlTag tag = configureTag(fixture, """
            ---
            const Element = 'div';
            ---
            <Element>Hello!</Element>
            """, "Element");
        ReadAction.run(() -> {
            PsiElement declaration = tag.getDescriptor().getDeclaration();
            assertNotNull(declaration);
            assertEquals("Element", ((PsiNamedElement) declaration).getName());
        });
    }

    @Test
    public void testNamespacedComponent(CodeInsightTestFixture fixture) throws Exception {
        fixture.addFileToProject("src/icons.ts", "export function Star() { return null; }\n");
        XmlTag tag = configureTag(fixture, """
            ---
            import * as Icons from './icons';
            ---
            <Icons.Star />
            """, "Icons.Star");
        ReadAction.run(() -> {
            XmlElementDescriptor descriptor = tag.getDescriptor();
            assertInstanceOf(AstroComponentDescriptor.class, descriptor);
            assertEquals("Icons", ((PsiNamedElement) descriptor.getDeclaration()).getName());
        });
    }

    @Test
    public void testUndeclaredComponent(CodeInsightTestFixture fixture) throws Exception {
        XmlTag tag = configureTag(fixture, "<Missing />\n", "Missing");
        ReadAction.run(() -> {
            XmlElementDescriptor descriptor = tag.getDescriptor();
            assertInstanceOf(AstroComponentDescriptor.class, descriptor);
            assertNull(((AstroComponentDescriptor) descriptor).getComponentDeclaration());
            // the tag declares itself: no unresolved tag name
            assertEquals(tag, descriptor.getDeclaration());
        });
    }

    @Test
    public void testHtmlTagIsNotComponent(CodeInsightTestFixture fixture) throws Exception {
        XmlTag tag = configureTag(fixture, """
            ---
            const div = 1;
            ---
            <div class:list={["a"]} set:html={"<b>"}></div>
            """, "div");
        ReadAction.run(() -> {
            XmlElementDescriptor descriptor = tag.getDescriptor();
            assertTrue(!(descriptor instanceof AstroComponentDescriptor), String.valueOf(descriptor));
            assertNotNull(tag.getAttribute("class:list").getDescriptor());
            assertNotNull(tag.getAttribute("set:html").getDescriptor());
        });
    }

    /**
     * The attribute name of a prop navigates to the prop of the component file.
     */
    @Test
    public void testGotoPropDeclaration(CodeInsightTestFixture fixture) throws Exception {
        fixture.addFileToProject("src/component.astro", """
            ---
            export interface Props {
              title: string,
              version: number,
              complex: 'one' | 'two' | 'three'
            }
            ---
            """);
        XmlTag tag = configureTag(fixture, """
            ---
            import Component from './component.astro'
            ---
            <Component title="" />
            """, "Component");
        ReadAction.run(() -> {
            XmlAttributeDescriptor descriptor = tag.getAttribute("title").getDescriptor();
            assertNotNull(descriptor);
            PsiElement navigation = descriptor.getDeclaration().getNavigationElement();
            assertEquals("component.astro", navigation.getContainingFile().getName());
            assertEquals("title: string", navigation.getText());
        });
    }

    private static void assertProp(XmlElementDescriptor descriptor, XmlTag tag, String attribute, String declarationText) {
        XmlAttributeDescriptor attributeDescriptor = descriptor.getAttributeDescriptor(attribute, tag);
        assertNotNull(attributeDescriptor, attribute);
        PsiElement declaration = attributeDescriptor.getDeclaration();
        assertNotNull(declaration, "no declaration of " + attribute);
        assertEquals(attribute, ((PsiNamedElement) declaration).getName());
        PsiElement navigation = declaration.getNavigationElement();
        assertEquals("Card.astro", navigation.getContainingFile().getName());
        assertEquals(declarationText, navigation.getText(), attribute);
    }

    private static XmlTag configureTag(CodeInsightTestFixture fixture, String text, String tagName) throws Exception {
        PsiFile file = fixture.configureByText("Page.astro", text);
        return ReadAction.compute(() -> {
            Collection<XmlTag> tags = PsiTreeUtil.findChildrenOfType(file, XmlTag.class);
            @Nullable XmlTag found = tags.stream().filter(tag -> tagName.equals(tag.getName())).findFirst().orElse(null);
            assertNotNull(found, "no tag " + tagName + " in " + tags);
            return found;
        });
    }
}
