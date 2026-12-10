package org.jetbrains.astro.codeInsight.attributes;

import com.intellij.xml.XmlAttributeDescriptorsProvider;
import com.intellij.xml.impl.schema.AnyXmlAttributeDescriptor;
import consulo.annotation.component.ExtensionImpl;
import consulo.xml.descriptor.XmlAttributeDescriptor;
import consulo.xml.language.psi.XmlTag;
import org.jetbrains.astro.lang.AstroFileImpl;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * The directives of Astro on the HTML tags of a component ({@code class:list}, {@code client:load}, {@code is:inline}
 * of {@code <script>}, ...), and the spread / shorthand attributes ({@code {...props}}, {@code {title}}: attributes
 * without a name).
 */
@ExtensionImpl
public class AstroAttributeDescriptorsProvider implements XmlAttributeDescriptorsProvider {
    @Override
    public XmlAttributeDescriptor[] getAttributeDescriptors(XmlTag context) {
        if (!(context.getContainingFile() instanceof AstroFileImpl)) {
            return XmlAttributeDescriptor.EMPTY;
        }
        List<AstroDirectives.Directive> directives = AstroDirectives.getApplicable(context);
        XmlAttributeDescriptor[] result = new XmlAttributeDescriptor[directives.size()];
        for (int i = 0; i < directives.size(); i++) {
            result[i] = new AnyXmlAttributeDescriptor(directives.get(i).name());
        }
        return result;
    }

    @Override
    public @Nullable XmlAttributeDescriptor getAttributeDescriptor(String attributeName, XmlTag context) {
        if (!(context.getContainingFile() instanceof AstroFileImpl)) {
            return null;
        }
        if (attributeName.isEmpty() || AstroDirectives.find(attributeName, context) != null
            || attributeName.startsWith(AstroDirectives.CLIENT_PREFIX)) {
            return new AnyXmlAttributeDescriptor(attributeName);
        }
        return null;
    }
}
