package edu.sharif.sqrlab.more_coverage.coverages.logic

import com.intellij.codeInsight.intention.PsiElementBaseIntentionAction
import com.intellij.codeInsight.intention.preview.IntentionPreviewInfo
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.DialogWrapper
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBRadioButton
import com.intellij.util.ui.FormBuilder
import edu.sharif.sqrlab.more_coverage.logic.criteria.LogicCoverageCriterion
import java.awt.BorderLayout
import javax.swing.ButtonGroup
import javax.swing.JComponent
import javax.swing.JPanel

/**
 * Generic logic coverage action that shows a dialog to select the coverage criterion.
 */
class GenericLogicCoverage : PsiElementBaseIntentionAction() {

    override fun getText(): String = "More coverage: Generate Logic Coverage Tests"

    override fun getFamilyName(): String = "More coverage"

    override fun isAvailable(project: Project, editor: Editor?, element: PsiElement): Boolean {
        return true
    }

    override fun invoke(project: Project, editor: Editor?, element: PsiElement) {
        // Show dialog to select criterion
        val dialog = LogicCoverageCriterionDialog(project)
        if (dialog.showAndGet()) {
            val selectedCriterion = dialog.selectedCriterion
            if (selectedCriterion != null) {
                // Create the appropriate action based on selection
                val action = when (selectedCriterion) {
                    LogicCoverageCriterion.PC -> PredicateCoverage()
                    LogicCoverageCriterion.CC -> ClauseCoverage()
                    LogicCoverageCriterion.CoC -> CombinatorialCoverage()
                    LogicCoverageCriterion.GACC -> GeneralActiveClauseCoverage()
                    LogicCoverageCriterion.CACC -> CorrelatedActiveClauseCoverage()
                    LogicCoverageCriterion.RACC -> RestrictedActiveClauseCoverage()
                    LogicCoverageCriterion.GICC -> GeneralInactiveClauseCoverage()
                    LogicCoverageCriterion.RICC -> RestrictedInactiveClauseCoverage()
                }
                // Invoke the selected action
                action.invoke(project, editor, element)
            }
        }
    }

    /**
     * This intention opens a dialog and generates external test files, so it does not
     * have a meaningful in‑editor preview. Returning EMPTY prevents the IDE from
     * trying to run [invoke] on a background thread against a copy of the file.
     */
    override fun generatePreview(project: Project, editor: Editor, file: PsiFile): IntentionPreviewInfo {
        return IntentionPreviewInfo.EMPTY
    }
}

/**
 * Dialog for selecting a logic coverage criterion.
 */
class LogicCoverageCriterionDialog(project: Project) : DialogWrapper(project) {

    private val buttonGroup = ButtonGroup()
    private val radioButtons = mutableMapOf<LogicCoverageCriterion, JBRadioButton>()
    var selectedCriterion: LogicCoverageCriterion? = null
        private set

    init {
        title = "Select Logic Coverage Criterion"
        init()

        // Create radio buttons for each criterion
        LogicCoverageCriterion.values().forEach { criterion ->
            val radioButton = JBRadioButton(getCriterionDescription(criterion))
            radioButtons[criterion] = radioButton
            buttonGroup.add(radioButton)
            if (criterion == LogicCoverageCriterion.CACC) {
                // Default to CACC (most practical)
                radioButton.isSelected = true
                selectedCriterion = criterion
            }

            radioButton.addActionListener {
                selectedCriterion = criterion
            }
        }
    }

    override fun createCenterPanel(): JComponent {
        val panel = JPanel(BorderLayout())

        val formBuilder = FormBuilder.createFormBuilder()
        formBuilder.addComponent(JBLabel("Select the logic coverage criterion to use:"))
        formBuilder.addVerticalGap(10)

        // Add radio buttons in a logical order
        val orderedCriteria = listOf(
            LogicCoverageCriterion.PC,
            LogicCoverageCriterion.CC,
            LogicCoverageCriterion.CoC,
            LogicCoverageCriterion.GACC,
            LogicCoverageCriterion.CACC,
            LogicCoverageCriterion.RACC,
            LogicCoverageCriterion.GICC,
            LogicCoverageCriterion.RICC
        )

        orderedCriteria.forEach { criterion ->
            radioButtons[criterion]?.let { radioButton ->
                formBuilder.addComponent(radioButton)
            }
        }

        panel.add(formBuilder.panel, BorderLayout.CENTER)
        return panel
    }

    private fun getCriterionDescription(criterion: LogicCoverageCriterion): String {
        return when (criterion) {
            LogicCoverageCriterion.PC -> "PC - Predicate Coverage (Decision Coverage)"
            LogicCoverageCriterion.CC -> "CC - Clause Coverage (Condition Coverage)"
            LogicCoverageCriterion.CoC -> "CoC - Combinatorial Coverage (Multiple Condition Coverage)"
            LogicCoverageCriterion.GACC -> "GACC - General Active Clause Coverage"
            LogicCoverageCriterion.CACC -> "CACC - Correlated Active Clause Coverage (Recommended)"
            LogicCoverageCriterion.RACC -> "RACC - Restricted Active Clause Coverage"
            LogicCoverageCriterion.GICC -> "GICC - General Inactive Clause Coverage"
            LogicCoverageCriterion.RICC -> "RICC - Restricted Inactive Clause Coverage"
        }
    }
}
