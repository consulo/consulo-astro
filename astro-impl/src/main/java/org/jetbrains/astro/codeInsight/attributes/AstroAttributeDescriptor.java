// Copyright 2000-2023 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package org.jetbrains.astro.codeInsight.attributes;

import com.intellij.xml.impl.schema.AnyXmlAttributeDescriptor;
import consulo.language.psi.PsiElement;

/**
 * An attribute of a component tag setting a prop: navigates to the declaration of the prop.
 */
public class AstroAttributeDescriptor extends AnyXmlAttributeDescriptor {
    private final PsiElement myDeclaration;

    public AstroAttributeDescriptor(String attributeName, PsiElement declaration) {
        super(attributeName);
        myDeclaration = declaration;
    }

    @Override
    public PsiElement getDeclaration() {
        return myDeclaration;
    }
}
