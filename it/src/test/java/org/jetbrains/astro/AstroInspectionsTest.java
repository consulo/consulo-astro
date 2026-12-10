package org.jetbrains.astro;

import consulo.application.ReadAction;
import consulo.it.AllowLogError;
import consulo.it.CodeInsightTestFixture;
import consulo.it.HeadlessProjectExtension;
import consulo.language.editor.impl.internal.inspection.scheme.InspectionProfileImpl;
import consulo.language.editor.inspection.InspectionTool;
import consulo.language.editor.inspection.scheme.InspectionProjectProfileManager;
import consulo.language.editor.intention.IntentionAction;
import consulo.language.editor.rawHighlight.HighlightInfo;
import consulo.language.psi.PsiDocumentManager;
import consulo.language.psi.PsiFile;
import consulo.project.Project;
import consulo.undoRedo.CommandProcessor;
import org.jetbrains.astro.inspections.AstroMissingComponentImportInspection;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The missing component import inspection and its quick fix (the inspection tests with the component file of the
 * project).
 */
@ExtendWith(HeadlessProjectExtension.class)
@AllowLogError({
    "consulo.language.impl.internal.psi.resolve.reference.ReferenceProvidersRegistryImpl",
    "consulo.xml.impl.internal.ExternalResource",
    "consulo.component.internal.NewExtensionPointImpl"
})
public class AstroInspectionsTest {
    private static final String MESSAGE = "missing.component.import";

    private static final String COMPONENT = """
        ---
        export interface Props {
          title: string,
          version: number
        }
        """;

    @Test
    public void testMissingComponentImport(CodeInsightTestFixture fixture) throws Exception {
        fixture.addFileToProject("src/Component.astro", COMPONENT);
        String after = applyFix(fixture, """
            <div>
              { 123 + <Component></> }
            </div>""", "Component");
        assertEquals("""
            ---
            import Component from "./Component.astro";
            ---
            <div>
              { 123 + <Component></> }
            </div>""", after);
    }

    @Test
    public void testMissingComponentImportIntoFrontmatter(CodeInsightTestFixture fixture) throws Exception {
        fixture.addFileToProject("src/components/Card.astro", COMPONENT);
        String after = applyFix(fixture, """
            ---
            const title = "x";
            ---
            <Card title={title} />""", "Card");
        assertEquals("""
            ---
            import Card from "./components/Card.astro";
            const title = "x";
            ---
            <Card title={title} />""", after);
    }

    @Test
    public void testMissingComponentImportFalsePositive(CodeInsightTestFixture fixture) throws Exception {
        fixture.addFileToProject("src/Nav.astro", "---\n---\n<div>Nav</div>");
        assertTrue(highlight(fixture, """
            <div>
              <nav></nav>
            </div>""").isEmpty());
    }

    @Test
    public void testImportedComponent(CodeInsightTestFixture fixture) throws Exception {
        fixture.addFileToProject("src/Component.astro", COMPONENT);
        assertTrue(highlight(fixture, """
            ---
            import Component from './Component.astro';
            ---
            <Component title="x" version={1} />""").isEmpty());
    }

    @Test
    public void testUnknownComponentWithoutFile(CodeInsightTestFixture fixture) throws Exception {
        assertTrue(highlight(fixture, "<Unknown />").isEmpty());
    }

    static void enable(CodeInsightTestFixture fixture, List<Class<? extends InspectionTool>> inspections) {
        Project project = fixture.getProject();
        fixture.enableInspections(inspections);
        InspectionProfileImpl profile = (InspectionProfileImpl) InspectionProjectProfileManager.getInstance(project).getCurrentProfile();
        for (Class<? extends InspectionTool> inspection : inspections) {
            profile.enableTool(fixture.getInspectionToolWrapper(inspection).getShortName(), project);
        }
    }

    private static List<String> highlight(CodeInsightTestFixture fixture, String text) throws Exception {
        enable(fixture, List.of(AstroMissingComponentImportInspection.class));
        PsiFile file = fixture.configureByText("Page.astro", text);
        List<String> problems = new ArrayList<>();
        for (HighlightInfo info : fixture.doHighlighting()) {
            if (String.valueOf(info.getDescription().get()).contains(MESSAGE)) {
                problems.add(file.getText().substring(info.getStartOffset(), info.getEndOffset()));
            }
        }
        return problems;
    }

    private static String applyFix(CodeInsightTestFixture fixture, String text, String problemText) throws Exception {
        enable(fixture, List.of(AstroMissingComponentImportInspection.class));
        Project project = fixture.getProject();
        PsiFile file = fixture.configureByText("Page.astro", text);
        List<IntentionAction> actions = new ArrayList<>();
        for (HighlightInfo info : fixture.doHighlighting()) {
            if (file.getText().substring(info.getStartOffset(), info.getEndOffset()).equals(problemText)
                && String.valueOf(info.getDescription().get()).contains(MESSAGE)) {
                info.forEachQuickFix((action, range) -> {
                    if (action.getText().get().contains("import.component") && !actions.contains(action)) {
                        actions.add(action);
                    }
                });
            }
        }
        assertEquals(1, actions.size(), "fixes of " + problemText + ": " + actions);
        IntentionAction action = actions.get(0);
        project.getUIAccess().giveAndWait(() -> CommandProcessor.getInstance().newCommand().project(project).inWriteAction().run(() -> {
            action.invoke(project, null, file);
            PsiDocumentManager.getInstance(project).commitAllDocuments();
        }));
        return ReadAction.compute(file::getText);
    }
}
