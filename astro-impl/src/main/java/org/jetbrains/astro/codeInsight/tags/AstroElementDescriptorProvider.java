package org.jetbrains.astro.codeInsight.tags;

import consulo.annotation.access.RequiredReadAction;
import consulo.annotation.component.ExtensionImpl;
import consulo.language.psi.PsiElement;
import consulo.xml.descriptor.XmlElementDescriptor;
import consulo.xml.language.psi.XmlTag;
import consulo.xml.psi.impl.source.xml.XmlElementDescriptorProvider;
import org.jetbrains.astro.codeInsight.AstroUtil;
import org.jetbrains.astro.lang.AstroFileImpl;
import org.jspecify.annotations.Nullable;

/**
 * The component tags of a component's template: capitalized ({@code <Card>}) or namespaced ({@code <Icons.Star>})
 * tags, known by the declarations of the frontmatter, and {@code <slot>}. A component tag without a declaration
 * gets a descriptor too: it isn't an unknown HTML tag ({@code AstroMissingComponentImportInspection} reports a missing
 * import).
 */
@ExtensionImpl
public class AstroElementDescriptorProvider implements XmlElementDescriptorProvider {
    /**
     * The placeholder of the content of a component ({@code <slot name="..." />}).
     */
    private static final String SLOT = "slot";

    @Override
    @RequiredReadAction
    public @Nullable XmlElementDescriptor getDescriptor(XmlTag tag) {
        if (!(tag.getContainingFile() instanceof AstroFileImpl)) {
            return null;
        }
        String name = tag.getName();
        if (SLOT.equals(name)) {
            return new AstroComponentDescriptor(name, null, tag, tag.getNSDescriptor(tag.getNamespace(), true));
        }
        if (!AstroUtil.isComponentName(name)) {
            return null;
        }
        PsiElement declaration = AstroUtil.findComponentDeclaration(tag, name);
        return new AstroComponentDescriptor(name, declaration, tag, tag.getNSDescriptor(tag.getNamespace(), true));
    }
}
