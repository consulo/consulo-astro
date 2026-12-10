package org.jetbrains.astro.index;

import consulo.annotation.component.ExtensionImpl;
import consulo.index.io.DataIndexer;
import consulo.index.io.EnumeratorIntegerDescriptor;
import consulo.index.io.EnumeratorStringDescriptor;
import consulo.index.io.ID;
import consulo.index.io.KeyDescriptor;
import consulo.index.io.data.DataExternalizer;
import consulo.language.psi.stub.DefaultFileTypeSpecificInputFilter;
import consulo.language.psi.stub.FileBasedIndex;
import consulo.language.psi.stub.FileBasedIndexExtension;
import consulo.language.psi.stub.FileContent;
import org.jetbrains.astro.codeInsight.AstroComponentProps;
import org.jetbrains.astro.lang.AstroFileImpl;
import org.jetbrains.astro.lang.AstroFileType;
import org.jetbrains.astro.lang.psi.AstroFrontmatterScript;

import java.util.Map;

/**
 * The props of the Astro components ({@link AstroComponentProps#computeProps}): the key is the name of a prop, the value
 * the offset of its name in the component file. Component tags of other files ask a component file's data
 * ({@code getFileData}) instead of parsing it.
 */
@ExtensionImpl
public class AstroComponentPropsIndex extends FileBasedIndexExtension<String, Integer> {
    public static final ID<String, Integer> INDEX_ID = ID.create("astro.component.props");

    @Override
    public ID<String, Integer> getName() {
        return INDEX_ID;
    }

    @Override
    @SuppressWarnings("RequiredXAction")
    public DataIndexer<String, Integer, FileContent> getIndexer() {
        return inputData -> {
            if (!(inputData.getPsiFile() instanceof AstroFileImpl file)) {
                return Map.of();
            }
            AstroFrontmatterScript frontmatter = file.getFrontmatterScript();
            return frontmatter != null ? AstroComponentProps.computeProps(frontmatter) : Map.of();
        };
    }

    @Override
    public KeyDescriptor<String> getKeyDescriptor() {
        return EnumeratorStringDescriptor.INSTANCE;
    }

    @Override
    public DataExternalizer<Integer> getValueExternalizer() {
        return EnumeratorIntegerDescriptor.INSTANCE;
    }

    @Override
    public FileBasedIndex.InputFilter getInputFilter() {
        return new DefaultFileTypeSpecificInputFilter(AstroFileType.INSTANCE);
    }

    @Override
    public boolean dependsOnFileContent() {
        return true;
    }

    @Override
    public int getVersion() {
        return 1;
    }
}
