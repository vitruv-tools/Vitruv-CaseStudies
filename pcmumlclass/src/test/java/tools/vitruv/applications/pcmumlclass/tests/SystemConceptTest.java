package tools.vitruv.applications.pcmumlclass.tests;

import org.eclipse.uml2.uml.Package;
import org.junit.jupiter.api.Test;
import org.palladiosimulator.pcm.system.System;
import org.palladiosimulator.pcm.system.SystemFactory;
import tools.vitruv.applications.pcmumlclass.DefaultLiterals;
import tools.vitruv.applications.pcmumlclass.tests.helper.FluentUMLClassBuilder;
import tools.vitruv.applications.pcmumlclass.tests.helper.FluentUMLPackageBuilder;

/**
 * This test class tests the reactions and routines that are supposed to synchronize a pcm::System
 * with its corresponding uml::Package and uml::Class (implementation).
 * <br><br>
 * Related files:
 * 		PcmSystem.reactions,
 * 		UmlRepositoryAndSystemPackage.reactions,
 * 		UmlIPREClass.reactions,
 * 		UmlIPREConstructorOperation.reactions
 */
public class SystemConceptTest extends PcmUmlClassApplicationTest {
	private static final String SYSTEM_NAME_USC = "TestSystem";
	private static final String SYSTEM_NAME_LSC = "testSystem";

	@Test
	public void testCreateSystemConcept_PCM() throws Exception {
		createSystem(SYSTEM_NAME_USC);

		viewFactory.validateUmlView(view -> {
			org.eclipse.uml2.uml.Class expectedSystemClass = new FluentUMLClassBuilder(SYSTEM_NAME_USC
					+ PcmUmlClassApplicationTestHelper.IMPL_SUFFIX, true).addDefaultConstructor().build();
			Package expectedPackage = new FluentUMLPackageBuilder(SYSTEM_NAME_LSC).addPackagedElement(expectedSystemClass)
					.build();
			assertEqualityAndContainmentOfUmlPackage(getDefaultUmlModel(view), SYSTEM_NAME_LSC, expectedPackage);
		});
	}

	@Test
	public void testCreateSystemConcept_UML() throws Exception {
		viewFactory.changeUmlView(view -> {
			getUserInteraction().addNextSingleSelection(DefaultLiterals.USER_DISAMBIGUATE_REPOSITORY_SYSTEM__SYSTEM);
			getUserInteraction().addNextTextInput(PCM_MODEL_SYSTEM_FILE);
			getDefaultUmlModel(view).createNestedPackage(SYSTEM_NAME_USC);
		});

		viewFactory.validateUmlAndPcmSystemView(view -> {
			System actualSystem = PcmQueryUtil.claimPcmSystem(view);
			System expectedSystem = SystemFactory.eINSTANCE.createSystem();
			expectedSystem.setEntityName(SYSTEM_NAME_USC);

			assertEqualityOfPcmSystem(actualSystem, expectedSystem);
		});
	}

}
