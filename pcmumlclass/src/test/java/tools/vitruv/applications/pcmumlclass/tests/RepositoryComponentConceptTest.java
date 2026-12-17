package tools.vitruv.applications.pcmumlclass.tests;

import static edu.kit.ipd.sdq.commons.util.java.lang.IterableUtil.claimOne;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static tools.vitruv.applications.pcmumlclass.tests.PcmQueryUtil.claimPcmRepository;
import static tools.vitruv.applications.pcmumlclass.tests.PcmUmlClassApplicationTestHelper.toFirstUpper;
import static tools.vitruv.applications.pcmumlclass.tests.PcmUmlElementEqualityValidation.assertElementsEqual;
import static tools.vitruv.applications.testutility.uml.UmlQueryUtil.claimPackage;

import org.eclipse.uml2.uml.Package;
import org.junit.jupiter.api.Test;
import org.palladiosimulator.pcm.repository.CompositeComponent;
import org.palladiosimulator.pcm.repository.Repository;
import org.palladiosimulator.pcm.repository.RepositoryFactory;
import tools.vitruv.applications.pcmumlclass.DefaultLiterals;

/**
 * This test class tests the reactions and routines that are supposed to synchronize synchronize a pcm::RepositoryComponent with
 * its corresponding uml::Package, uml::Class (implementation), and uml::Operation (constructor).
 * <br><br>
 * Related files:
 * 		PcmRepositoryComponent.reactions,
 * 		UmlRepositoryComponentPackage.reactions,
 * 		UmlIPREClassReactions.reactions,
 * 		UmlIPREConstructorOperation.reactions
 */
public class RepositoryComponentConceptTest extends PcmUmlClassApplicationTest {

	private static final String COMPONENT_NAME = "testComponent";
	private static final String NEW_COMPONENT_NAME = "newTestComponent";

	@Test
	public void testCreateRepositoryComponentConcept_PCM() throws Exception {
		initPCMRepository();

		viewFactory.changePcmView(view -> {
			CompositeComponent pcmComponent = RepositoryFactory.eINSTANCE.createCompositeComponent();
			pcmComponent.setEntityName(COMPONENT_NAME);
			getDefaultPcmRepository(view).getComponents__Repository().add(pcmComponent);
		});

		viewFactory.validateUmlAndPcmPackagesView(view -> {
			Package umlPackage = claimPackage(getDefaultUmlModel(view), PACKAGE_NAME);
			Repository pcmPackage = claimPcmRepository(view, PACKAGE_NAME_FIRST_UPPER);

			assertNotNull(claimPackage(umlPackage, COMPONENT_NAME));
			assertNotNull(pcmPackage.eContents());

			assertElementsEqual(umlPackage, pcmPackage);
		});
	}

	@Test
	public void testCreateRepositoryComponentConcept_UML() throws Exception {
		initUMLModel();

		viewFactory.changeUmlView(view -> {
			getUserInteraction().addNextSingleSelection(
					DefaultLiterals.USER_DISAMBIGUATE_REPOSITORYCOMPONENT_TYPE__COMPOSITE_COMPONENT);
			getUmlRootPackage(view).createNestedPackage(COMPONENT_NAME);
		});

		viewFactory.validateUmlAndPcmPackagesView(view -> {
			Package umlPackage = claimPackage(getDefaultUmlModel(view), PACKAGE_NAME);
			Repository pcmPackage = claimPcmRepository(view, PACKAGE_NAME_FIRST_UPPER);

			assertNotNull(claimPackage(umlPackage, COMPONENT_NAME));
			assertNotNull(pcmPackage.eContents());

			assertElementsEqual(umlPackage, pcmPackage);
		});
	}

	@Test
	public void testRenameRepositoryComponentConcept_PCM() throws Exception {
		initPCMRepository();

		viewFactory.changePcmView(view -> {
			CompositeComponent pcmComponent = RepositoryFactory.eINSTANCE.createCompositeComponent();
			pcmComponent.setEntityName(COMPONENT_NAME);
			getDefaultPcmRepository(view).getComponents__Repository().add(pcmComponent);
		});

		// Ensure preconditions for rename are fulfilled:
		viewFactory.validateUmlAndPcmPackagesView(view -> {
			assertNotNull(claimPackage(getUmlRootPackage(view), COMPONENT_NAME));
			assertEquals(toFirstUpper(COMPONENT_NAME),
					((CompositeComponent) claimOne(getDefaultPcmRepository(view).getComponents__Repository()))
							.getEntityName());
		});

		viewFactory.changePcmView(view -> {
			((CompositeComponent) claimOne(getDefaultPcmRepository(view).getComponents__Repository()))
					.setEntityName(toFirstUpper(NEW_COMPONENT_NAME));
		});

		viewFactory.validateUmlAndPcmPackagesView(view -> {
			Package umlPackage = claimPackage(getDefaultUmlModel(view), PACKAGE_NAME);
			Repository pcmPackage = claimPcmRepository(view, PACKAGE_NAME_FIRST_UPPER);

			assertNotNull(claimPackage(umlPackage, NEW_COMPONENT_NAME));
			assertNotNull(pcmPackage.eContents());

			assertElementsEqual(umlPackage, pcmPackage);
		});
	}

	@Test
	public void testRenameRepositoryComponentConcept_UML() throws Exception {
		initUMLModel();

		viewFactory.changeUmlView(view -> {
			getUserInteraction().addNextSingleSelection(
					DefaultLiterals.USER_DISAMBIGUATE_REPOSITORYCOMPONENT_TYPE__COMPOSITE_COMPONENT);
			getUmlRootPackage(view).createNestedPackage(COMPONENT_NAME);
		});

		// Ensure preconditions for rename are fulfilled:
		viewFactory.validateUmlAndPcmPackagesView(view -> {
			assertNotNull(claimPackage(getUmlRootPackage(view), COMPONENT_NAME));
			assertEquals(toFirstUpper(COMPONENT_NAME),
					((CompositeComponent) claimOne(getDefaultPcmRepository(view).getComponents__Repository()))
							.getEntityName());
		});

		viewFactory.changeUmlView(view -> {
			claimPackage(getUmlRootPackage(view), COMPONENT_NAME).setName(NEW_COMPONENT_NAME);
		});

		viewFactory.validateUmlAndPcmPackagesView(view -> {
			Package umlPackage = claimPackage(getDefaultUmlModel(view), PACKAGE_NAME);
			Repository pcmPackage = claimPcmRepository(view, PACKAGE_NAME_FIRST_UPPER);

			assertNotNull(claimPackage(umlPackage, NEW_COMPONENT_NAME));
			assertNotNull(pcmPackage.eContents());

			assertElementsEqual(umlPackage, pcmPackage);
		});
	}

	@Test
	public void testDeleteRepositoryComponentConcept_PCM() throws Exception {
		initPCMRepository();

		viewFactory.changePcmView(view -> {
			CompositeComponent pcmComponent = RepositoryFactory.eINSTANCE.createCompositeComponent();
			pcmComponent.setEntityName(COMPONENT_NAME);
			getDefaultPcmRepository(view).getComponents__Repository().add(pcmComponent);
		});

		// Ensure preconditions for delete are fulfilled:
		viewFactory.validateUmlAndPcmPackagesView(view -> {
			assertNotNull(claimPackage(getUmlRootPackage(view), COMPONENT_NAME));
			assertEquals(toFirstUpper(COMPONENT_NAME),
					((CompositeComponent) claimOne(getDefaultPcmRepository(view).getComponents__Repository()))
							.getEntityName());
		});

		viewFactory.changePcmView(view -> {
			getDefaultPcmRepository(view).getComponents__Repository().remove(0);
		});

		viewFactory.validateUmlAndPcmPackagesView(view -> {
			Package umlPackage = claimPackage(getDefaultUmlModel(view), PACKAGE_NAME);
			Repository pcmPackage = claimPcmRepository(view, PACKAGE_NAME_FIRST_UPPER);

			assertTrue(umlPackage.getNestedPackages().stream()
					.noneMatch(nestedPackage -> nestedPackage.getName().equals(COMPONENT_NAME)));
			assertTrue(pcmPackage.eContents().isEmpty());

			assertElementsEqual(umlPackage, pcmPackage);
		});
	}

	@Test
	public void testDeleteRepositoryComponentConcept_UML() throws Exception {
		initUMLModel();

		viewFactory.changeUmlView(view -> {
			getUserInteraction().addNextSingleSelection(
					DefaultLiterals.USER_DISAMBIGUATE_REPOSITORYCOMPONENT_TYPE__COMPOSITE_COMPONENT);
			getUmlRootPackage(view).createNestedPackage(COMPONENT_NAME);
		});

		// Ensure preconditions for delete are fulfilled:
		viewFactory.validateUmlAndPcmPackagesView(view -> {
			assertNotNull(claimPackage(getUmlRootPackage(view), COMPONENT_NAME));
			assertEquals(toFirstUpper(COMPONENT_NAME),
					((CompositeComponent) claimOne(getDefaultPcmRepository(view).getComponents__Repository()))
							.getEntityName());
		});

		viewFactory.changeUmlView(view -> {
			claimPackage(getUmlRootPackage(view), COMPONENT_NAME).destroy();
		});

		viewFactory.validateUmlAndPcmPackagesView(view -> {
			Package umlPackage = claimPackage(getDefaultUmlModel(view), PACKAGE_NAME);
			Repository pcmPackage = claimPcmRepository(view, PACKAGE_NAME_FIRST_UPPER);

			assertTrue(umlPackage.getNestedPackages().stream()
					.noneMatch(nestedPackage -> nestedPackage.getName().equals(COMPONENT_NAME)));
			assertTrue(pcmPackage.eContents().isEmpty());

			assertElementsEqual(umlPackage, pcmPackage);
		});
	}
}
