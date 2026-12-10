package org.jetbrains.astro.codeInsight;

import com.intellij.lang.javascript.psi.JSNamedElement;
import consulo.annotation.access.RequiredReadAction;
import consulo.language.impl.psi.FakePsiElement;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiFile;
import consulo.language.psi.PsiNamedElement;
import consulo.language.util.IncorrectOperationException;
import org.jspecify.annotations.Nullable;

/**
 * A prop of a component file, known from {@link org.jetbrains.astro.index.AstroComponentPropsIndex}: its name and the
 * offset of the name in the component file. The component file is parsed only to navigate to the declaration.
 */
public class AstroComponentPropElement extends FakePsiElement implements JSNamedElement {
    private final String myName;
    private final PsiFile myComponentFile;
    private final int myOffset;

    public AstroComponentPropElement(String name, PsiFile componentFile, int offset) {
        myName = name;
        myComponentFile = componentFile;
        myOffset = offset;
    }

    @Override
    public String getName() {
        return myName;
    }

    @Override
    public PsiElement setName(String name) throws IncorrectOperationException {
        throw new IncorrectOperationException();
    }

    @Override
    public PsiElement getParent() {
        return myComponentFile;
    }

    /**
     * The declaration of the prop (a property signature of {@code Props}, a destructured name of {@code Astro.props}).
     */
    @Override
    @RequiredReadAction
    public PsiElement getNavigationElement() {
        PsiElement leaf = myComponentFile.getViewProvider().findElementAt(myOffset, consulo.typescript.language.TypeScriptLanguage.INSTANCE);
        if (leaf == null) {
            leaf = myComponentFile.findElementAt(myOffset);
        }
        if (leaf == null) {
            return myComponentFile;
        }
        // the outermost named element of the prop starting at its name: a property signature, a destructured name
        PsiElement result = leaf;
        for (PsiElement current = leaf.getParent(); current != null && !(current instanceof PsiFile); current = current.getParent()) {
            if (current.getTextRange().getStartOffset() != myOffset) {
                break;
            }
            if (current instanceof PsiNamedElement) {
                result = current;
            }
        }
        return result;
    }

    @Override
    public @Nullable PsiElement getNameIdentifier() {
        return null;
    }

    @Override
    public PsiFile getContainingFile() {
        return myComponentFile;
    }

    @Override
    public boolean isValid() {
        return myComponentFile.isValid();
    }

    @Override
    public int getTextOffset() {
        return myOffset;
    }

    @Override
    @RequiredReadAction
    public boolean isEquivalentTo(@Nullable PsiElement another) {
        if (this == another || equals(another)) {
            return true;
        }
        return another != null && another.getContainingFile() == myComponentFile && another.getTextOffset() == myOffset;
    }

    @Override
    public boolean equals(@Nullable Object o) {
        return o instanceof AstroComponentPropElement other && myName.equals(other.myName) && myOffset == other.myOffset
            && myComponentFile.equals(other.myComponentFile);
    }

    @Override
    public int hashCode() {
        return 31 * myName.hashCode() + myOffset;
    }

    @Override
    public String toString() {
        return "AstroComponentProp(" + myName + ")";
    }
}
