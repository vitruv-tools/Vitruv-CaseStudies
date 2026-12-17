package tools.vitruv.applications.pcmumlclass.tests;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static tools.vitruv.applications.pcmumlclass.tests.PcmQueryUtil.claimPcmRepository;
import static tools.vitruv.applications.pcmumlclass.tests.PcmQueryUtil.claimPcmSystem;
import static tools.vitruv.applications.pcmumlclass.tests.PcmUmlClassApplicationTestHelper.toFirstUpper;
import static tools.vitruv.applications.pcmumlclass.tests.PcmUmlElementEqualityValidation.assertElementsEqual;
import static tools.vitruv.applications.testutility.uml.UmlQueryUtil.claimPackage;

import java.util.Objects;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.uml2.uml.Model;
import org.eclipse.uml2.uml.Package;
import org.junit.jupiter.api.Test;
import org.palladiosimulator.pcm.repository.Repository;
import org.palladiosimulator.pcm.system.System;
import tools.vitruv.applications.pcmumlclass.DefaultLiterals;

/**
 * This test class tests the reactions and routines that are supposed to synchronize a pcm::Repository
 * with its corresponding uml::Packages.
 * <br><br>
 * Related files: PcmRepository.reactions, UmlRepositoryAndSystemPackage.reactions
 */
public class RepositoryConceptTest extends PcmUmlClassApplicationTest {

	private static final String PACKAGE_RENAMED = "rootpackagerenamed";

	@Test
	public void testCreateRepositoryConcept_UML_System() throws Exception {
		getUserInteraction().addNextSingleSelection(DefaultLiterals.USER_DISAMBIGUATE_REPOSITORY_SYSTEM__SYSTEM);
		getUserInteraction().addNextTextInput(PCM_MODEL_SYSTEM_FILE);
		createUmlRootPackage(PACKAGE_NAME);

		viewFactory.validateUmlAndPcmSystemView(view -> {
			Package umlPackage = claimPackage(getDefaultUmlModel(view), PACKAGE_NAME);
			System pcmPackage = claimPcmSystem(view);
			assertElementsEqual(umlPackage, pcmPackage);
		});
	}

	@Test
	public void testCreateRepositoryConcept_UML_Repository() throws Exception {
		initUMLModel();

		viewFactory.validateUmlAndPcmPackagesView(view -> {
			Package umlPackage = claimPackage(getDefaultUmlModel(view), PACKAGE_NAME);
			Repository pcmPackage = claimPcmRepository(view, PACKAGE_NAME_FIRST_UPPER);
			assertElementsEqual(umlPackage, pcmPackage);
		});
	}

	@Test
	public void testCreateRepositoryConcept_PCM() throws Exception {
		getUserInteraction().addNextTextInput(UML_MODEL_FILE);

		createRepository(PACKAGE_NAME_FIRST_UPPER);

		viewFactory.validateUmlAndPcmPackagesView(view -> {
			Package umlPackage = claimPackage(getDefaultUmlModel(view), PACKAGE_NAME);
			Repository pcmPackage = getDefaultPcmRepository(view);
			assertElementsEqual(umlPackage, pcmPackage);
		});
	}

	@Test
	public void testRenameRepositoryConcept_UML() throws Exception {
		getUserInteraction().addNextSingleSelection(DefaultLiterals.USER_DISAMBIGUATE_REPOSITORY_SYSTEM__REPOSITORY);
		getUserInteraction().addNextTextInput(PCM_MODEL_FILE);
		createUmlRootPackage(PACKAGE_NAME);

		viewFactory.changeUmlView(view -> {
			getDefaultUmlModel(view).getPackagedElement(PACKAGE_NAME).setName(PACKAGE_RENAMED);
		});

		viewFactory.validateUmlAndPcmPackagesView(view -> {
			Package umlPackage = claimPackage(getDefaultUmlModel(view), PACKAGE_RENAMED);
			Repository pcmPackage = claimPcmRepository(view, toFirstUpper(PACKAGE_RENAMED));
			assertElementsEqual(umlPackage, pcmPackage);
		});
	}

	@Test
	public void testRenameRepositoryConcept_PCM() throws Exception {
		getUserInteraction().addNextTextInput(UML_MODEL_FILE);

		createRepository(PACKAGE_NAME_FIRST_UPPER);

		viewFactory.changePcmView(view -> {
			getDefaultPcmRepository(view).setEntityName(toFirstUpper(PACKAGE_RENAMED));
		});

		viewFactory.validateUmlAndPcmPackagesView(view -> {
			Package umlPackage = claimPackage(getDefaultUmlModel(view), PACKAGE_RENAMED);
			Repository pcmPackage = claimPcmRepository(view, toFirstUpper(PACKAGE_RENAMED));
			assertElementsEqual(umlPackage, pcmPackage);
		});
	}

	@Test
	public void testDeleteRepositoryConcept_PCM() throws Exception {
		getUserInteraction().addNextTextInput(UML_MODEL_FILE);

		createRepository(PACKAGE_NAME_FIRST_UPPER);

		viewFactory.validateUmlAndPcmPackagesView(view -> {
			assertNotNull(getDefaultPcmRepository(view));
			assertNotNull(getDefaultUmlModel(view));
		});
		assertModelExists(UML_MODEL_NAME);

		getUserInteraction().addNextConfirmationInput(true);
		viewFactory.changePcmView(view -> {
			EcoreUtil.delete(getDefaultPcmRepository(view));
		});

		viewFactory.validateUmlAndPcmPackagesView(view -> {
			Model umlModel = getDefaultUmlModel(view);

			assertModelNotExists(PCM_MODEL_FILE);
			assertModelNotExists(UML_MODEL_FILE);
			assertTrue(umlModel.getPackagedElements().isEmpty());
		});
	}

	@Test
	public void testDeleteRepositoryConcept_UMLModel() throws Exception {
		getUserInteraction().addNextSingleSelection(DefaultLiterals.USER_DISAMBIGUATE_REPOSITORY_SYSTEM__REPOSITORY);
		getUserInteraction().addNextTextInput(PCM_MODEL_FILE);
		createUmlRootPackage(PACKAGE_NAME);

		viewFactory.validateUmlAndPcmPackagesView(view -> {
			assertNotNull(getDefaultPcmRepository(view));
			assertNotNull(getDefaultUmlModel(view));
		});

		viewFactory.changeUmlView(view -> {
			EcoreUtil.delete(getDefaultUmlModel(view));
		});

		viewFactory.validateUmlAndPcmPackagesView(view -> {
			assertModelNotExists(PCM_MODEL_FILE);
			assertModelNotExists(UML_MODEL_FILE);
		});
	}

	@Test
	public void testDeleteRepositoryConcept_UML() throws Exception {
		getUserInteraction().addNextSingleSelection(DefaultLiterals.USER_DISAMBIGUATE_REPOSITORY_SYSTEM__REPOSITORY);
		getUserInteraction().addNextTextInput(PCM_MODEL_FILE);
		createUmlRootPackage(PACKAGE_NAME);

		viewFactory.validateUmlAndPcmPackagesView(view -> {
			assertNotNull(getDefaultPcmRepository(view));
			assertNotNull(getDefaultUmlModel(view));
		});

		viewFactory.changeUmlView(view -> {
			EcoreUtil.delete(getDefaultUmlModel(view).getNestedPackages().stream()
					.filter(nestedPackage -> Objects.equals(nestedPackage.getName(), PACKAGE_NAME))
					.findFirst().orElse(null));
		});

		viewFactory.validateUmlAndPcmPackagesView(view -> {
			assertModelNotExists(PCM_MODEL_FILE);
			assertModelNotExists(UML_MODEL_FILE);
		});
	}
}
