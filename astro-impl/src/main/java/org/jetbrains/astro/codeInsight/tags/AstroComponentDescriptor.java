package org.jetbrains.astro.codeInsight.tags;

import com.intellij.xml.impl.schema.AnyXmlAttributeDescriptor;
import consulo.annotation.access.RequiredReadAction;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiFile;
import consulo.language.psi.PsiManager;
import consulo.project.DumbService;
import consulo.virtualFileSystem.VirtualFile;
import consulo.xml.descriptor.XmlAttributeDescriptor;
import consulo.xml.descriptor.XmlElementDescriptor;
import consulo.xml.descriptor.XmlElementsGroup;
import consulo.xml.descriptor.XmlNSDescriptor;
import consulo.xml.language.psi.XmlAttribute;
import consulo.xml.language.psi.XmlTag;
import org.jetbrains.astro.codeInsight.AstroComponentPropElement;
import org.jetbrains.astro.codeInsight.AstroComponentProps;
import org.jetbrains.astro.codeInsight.AstroComponents;
import org.jetbrains.astro.codeInsight.attributes.AstroAttributeDescriptor;
import org.jetbrains.astro.codeInsight.attributes.AstroDirectives;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The descriptor of a component tag ({@code <Card>}, {@code <Icons.Star>}): navigates to the declaration of the
 * component in the frontmatter (an import, a variable), knows the props of an Astro component as attributes
 * (navigating to the props) and the client directives, accepts any other attribute (the props of components of other
 * frameworks) and leaves the descriptors of the children to the HTML namespace.
 */
public class AstroComponentDescriptor implements XmlElementDescriptor {
    private final String myName;
    private final @Nullable PsiElement myDeclaration;
    private final XmlTag myTag;
    private final @Nullable XmlNSDescriptor myNsDescriptor;

    /**
     * @param declaration the declaration of the component in the frontmatter, {@code null} for a built-in
     *                    ({@code <slot>}, {@code <Fragment>}) or an undeclared component: the tag declares itself
     */
    public AstroComponentDescriptor(String name, @Nullable PsiElement declaration, XmlTag tag, @Nullable XmlNSDescriptor nsDescriptor) {
        myName = name;
        myDeclaration = declaration;
        myTag = tag;
        myNsDescriptor = nsDescriptor;
    }

    /**
     * The declaration of the component in the frontmatter.
     */
    public @Nullable PsiElement getComponentDeclaration() {
        return myDeclaration;
    }

    /**
     * The props of the component (of an Astro component file), by their names.
     */
    @RequiredReadAction
    public Map<String, PsiElement> getProps() {
        if (myDeclaration == null || myName.indexOf('.') >= 0 || DumbService.isDumb(myDeclaration.getProject())) {
            return Map.of();
        }
        VirtualFile componentFile = AstroComponents.findComponentFile(myDeclaration);
        PsiFile componentPsi = componentFile != null ? PsiManager.getInstance(myDeclaration.getProject()).findFile(componentFile) : null;
        if (componentFile == null || componentPsi == null) {
            return Map.of();
        }
        Map<String, PsiElement> result = new LinkedHashMap<>();
        AstroComponentProps.getProps(myDeclaration.getProject(), componentFile)
            .forEach((name, offset) -> result.put(name, new AstroComponentPropElement(name, componentPsi, offset)));
        return result;
    }

    /**
     * The declaration of the component in the frontmatter, the tag itself for a component without one.
     */
    @Override
    public PsiElement getDeclaration() {
        return myDeclaration != null ? myDeclaration : myTag;
    }

    @Override
    public String getName(PsiElement context) {
        return myName;
    }

    @Override
    public String getName() {
        return myName;
    }

    @Override
    public void init(PsiElement element) {
    }

    @Override
    public Object[] getDependences() {
        return myDeclaration != null ? new Object[]{myDeclaration} : new Object[]{myTag};
    }

    @Override
    public String getQualifiedName() {
        return myName;
    }

    @Override
    public String getDefaultName() {
        return myName;
    }

    @Override
    public XmlElementDescriptor[] getElementsDescriptors(XmlTag context) {
        return myNsDescriptor != null ? myNsDescriptor.getRootElementsDescriptors(null) : EMPTY_ARRAY;
    }

    @Override
    public @Nullable XmlElementDescriptor getElementDescriptor(XmlTag childTag, XmlTag contextTag) {
        return myNsDescriptor != null ? myNsDescriptor.getElementDescriptor(childTag) : null;
    }

    @Override
    @RequiredReadAction
    public XmlAttributeDescriptor[] getAttributesDescriptors(@Nullable XmlTag context) {
        List<XmlAttributeDescriptor> result = new ArrayList<>();
        getProps().forEach((name, declaration) -> result.add(new AstroAttributeDescriptor(name, declaration)));
        for (AstroDirectives.Directive directive : AstroDirectives.DIRECTIVES) {
            if (directive.target() == AstroDirectives.Target.ANY) {
                result.add(new AnyXmlAttributeDescriptor(directive.name()));
            }
        }
        return result.toArray(XmlAttributeDescriptor.EMPTY);
    }

    @Override
    @RequiredReadAction
    public XmlAttributeDescriptor getAttributeDescriptor(String attributeName, @Nullable XmlTag context) {
        PsiElement prop = getProps().get(attributeName);
        return prop != null ? new AstroAttributeDescriptor(attributeName, prop) : new AnyXmlAttributeDescriptor(attributeName);
    }

    @Override
    @RequiredReadAction
    public XmlAttributeDescriptor getAttributeDescriptor(XmlAttribute attribute) {
        return getAttributeDescriptor(attribute.getName(), attribute.getParent());
    }

    @Override
    public @Nullable XmlNSDescriptor getNSDescriptor() {
        return myNsDescriptor;
    }

    @Override
    public @Nullable XmlElementsGroup getTopGroup() {
        return null;
    }

    @Override
    public int getContentType() {
        return CONTENT_TYPE_MIXED;
    }

    @Override
    public @Nullable String getDefaultValue() {
        return null;
    }
}
