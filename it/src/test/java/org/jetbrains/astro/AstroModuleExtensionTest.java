package org.jetbrains.astro;

import consulo.application.ReadAction;
import consulo.application.WriteAction;
import consulo.it.AllowLogError;
import consulo.it.CodeInsightTestFixture;
import consulo.it.HeadlessProjectExtension;
import consulo.module.Module;
import consulo.module.content.ModuleRootManager;
import consulo.module.content.layer.ModifiableRootModel;
import consulo.nodejs.packages.detect.NpmModuleExtensionDetector;
import consulo.nodejs.packages.detect.NpmModuleExtensions;
import org.jetbrains.astro.module.extension.AstroModuleExtension;
import org.jetbrains.astro.module.extension.AstroNpmModuleExtensionDetector;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The Astro module extension is detected from the npm dependencies and enabled with its parent (Web).
 */
@ExtendWith(HeadlessProjectExtension.class)
@AllowLogError({
    "consulo.language.impl.internal.psi.resolve.reference.ReferenceProvidersRegistryImpl",
    "consulo.xml.impl.internal.ExternalResource",
    "consulo.component.internal.NewExtensionPointImpl"
})
public class AstroModuleExtensionTest {
    @Test
    public void testDetectAndEnable(CodeInsightTestFixture fixture) throws Exception {
        fixture.addFileToProject("package.json", "{\"name\": \"site\", \"dependencies\": {\"astro\": \"^5.0.0\"}}");
        Module module = fixture.getModule();
        List<String> missing = ReadAction.compute(() -> NpmModuleExtensions.findMissing(module).stream()
            .map(NpmModuleExtensionDetector::getExtensionId).toList());
        assertEquals(List.of(AstroModuleExtension.ID), missing);
        WriteAction.run(() -> {
            ModifiableRootModel model = ModuleRootManager.getInstance(module).getModifiableModel();
            NpmModuleExtensions.enableWithParents(model, AstroModuleExtension.ID);
            model.commit();
        });
        ReadAction.run(() -> {
            assertNotNull(module.getExtension(AstroModuleExtension.ID));
            assertNotNull(module.getExtension("client-javascript"));
            assertTrue(NpmModuleExtensions.findMissing(module).isEmpty());
        });
    }

    @Test
    public void testNotDetectedWithoutAstro(CodeInsightTestFixture fixture) throws Exception {
        fixture.addFileToProject("package.json", "{\"name\": \"site\", \"dependencies\": {\"react\": \"^19.0.0\"}}");
        Module module = fixture.getModule();
        List<String> missing = ReadAction.compute(() -> NpmModuleExtensions.findMissing(module).stream()
            .map(NpmModuleExtensionDetector::getExtensionId).filter(AstroModuleExtension.ID::equals).toList());
        assertTrue(missing.isEmpty(), missing.toString());
    }

    @Test
    public void testRelevantFiles(CodeInsightTestFixture fixture) throws Exception {
        AstroNpmModuleExtensionDetector detector = new AstroNpmModuleExtensionDetector();
        var config = fixture.addFileToProject("astro.config.mjs", "export default {};\n").getVirtualFile();
        var other = fixture.addFileToProject("vite.config.mjs", "export default {};\n").getVirtualFile();
        assertTrue(detector.isRelevantFile(config));
        assertTrue(!detector.isRelevantFile(other));
    }
}
