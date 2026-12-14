package tools.vitruv.applications.pcmumlclass.tests;

import static edu.kit.ipd.sdq.commons.util.java.lang.IterableUtil.claimOne;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static tools.vitruv.applications.pcmumlclass.tests.PcmQueryUtil.claimPcmRepository;
import static tools.vitruv.applications.pcmumlclass.tests.PcmUmlElementEqualityValidation.assertElementsEqual;
import static tools.vitruv.applications.testutility.uml.UmlQueryUtil.claimInterface;
import static tools.vitruv.applications.testutility.uml.UmlQueryUtil.claimPackage;

import org.eclipse.uml2.uml.Package;
import org.junit.jupiter.api.Test;
import org.palladiosimulator.pcm.repository.OperationInterface;
import org.palladiosimulator.pcm.repository.Repository;
import org.palladiosimulator.pcm.repository.RepositoryFactory;

/**
 *  This test class tests the reactions and routines are supposed to synchronize a pcm::OperationInterface
 * with its corresponding uml::Interface (in the contracts uml::Package corresponding to a pcm::Repository).
 * <br><br>
 * Related files: PcmInterface.reactions, UmlInterface.reactions, UmlInterfaceGeneralization.reactions
 */
public class InterfaceConceptTest extends PcmUmlClassApplicationTest {

	private static final String TEST_INTERFACE_NAME = "TestInterface";
	private static final String NEW_TEST_INTERFACE_NAME = "NewTestInterface";

	@Test
	public void testCreateInterfaceConcept_UML() throws Exception {
		initUMLModel();

		viewFactory.changeUmlView(view -> {
			getUmlContractsPackage(view).createOwnedInterface(TEST_INTERFACE_NAME);
		});

		viewFactory.validateUmlAndPcmPackagesView(view -> {
			Package umlPackage = claimPackage(getDefaultUmlModel(view), PACKAGE_NAME);
			Repository pcmPackage = claimPcmRepository(view, PACKAGE_NAME_FIRST_UPPER);

			assertNotNull(getUmlContractsPackage(view).getOwnedElements());
			assertNotNull(pcmPackage.eContents());

			assertElementsEqual(umlPackage, pcmPackage);
		});
	}

	@Test
	public void testCreateInterfaceConcept_PCM() throws Exception {
		initPCMRepository();

		viewFactory.changePcmView(view -> {
			OperationInterface mPcmInterface = RepositoryFactory.eINSTANCE.createOperationInterface();
			mPcmInterface.setEntityName(TEST_INTERFACE_NAME);
			getDefaultPcmRepository(view).getInterfaces__Repository().add(mPcmInterface);
		});

		viewFactory.validateUmlAndPcmPackagesView(view -> {
			Package umlPackage = claimPackage(getDefaultUmlModel(view), PACKAGE_NAME);
			Repository pcmPackage = claimPcmRepository(view, PACKAGE_NAME_FIRST_UPPER);

			assertNotNull(getUmlContractsPackage(view).getOwnedElements());
			assertNotNull(pcmPackage.eContents());

			assertElementsEqual(umlPackage, pcmPackage);
		});
	}

	@Test
	public void testRenameInterfaceConcept_UML() throws Exception {
		initUMLModel();

		viewFactory.changeUmlView(view -> getUmlContractsPackage(view).createOwnedInterface(TEST_INTERFACE_NAME));

		// Ensure preconditions for rename are fulfilled:
		viewFactory.validateUmlAndPcmPackagesView(view -> {
			assertNotNull(claimInterface(getUmlContractsPackage(view), TEST_INTERFACE_NAME));
			assertEquals(TEST_INTERFACE_NAME,
					((OperationInterface) claimOne(getDefaultPcmRepository(view).getInterfaces__Repository()))
							.getEntityName());
		});

		viewFactory.changeUmlView(view -> {
			claimInterface(getUmlContractsPackage(view), TEST_INTERFACE_NAME).setName(NEW_TEST_INTERFACE_NAME);
		});

		// Check consistency is restored
		viewFactory.validateUmlAndPcmPackagesView(view -> {
			Package umlPackage = claimPackage(getDefaultUmlModel(view), PACKAGE_NAME);
			Repository pcmPackage = claimPcmRepository(view, PACKAGE_NAME_FIRST_UPPER);

			assertNotNull(getUmlContractsPackage(view).getOwnedElements());
			assertNotNull(claimInterface(getUmlContractsPackage(view), NEW_TEST_INTERFACE_NAME));
			assertNotNull(pcmPackage.eContents());

			assertElementsEqual(umlPackage, pcmPackage);
		});
	}

	@Test
	public void testRenameInterfaceConcept_PCM() throws Exception {
		initPCMRepository();

		viewFactory.changePcmView(view -> {
			OperationInterface pcmInterface = RepositoryFactory.eINSTANCE.createOperationInterface();
			pcmInterface.setEntityName(TEST_INTERFACE_NAME);
			getDefaultPcmRepository(view).getInterfaces__Repository().add(pcmInterface);
		});

		// Ensure preconditions for rename are fulfilled:
		viewFactory.validateUmlAndPcmPackagesView(view -> {
			assertNotNull(claimInterface(getUmlContractsPackage(view), TEST_INTERFACE_NAME));
			assertEquals(TEST_INTERFACE_NAME,
					((OperationInterface) claimOne(getDefaultPcmRepository(view).getInterfaces__Repository()))
							.getEntityName());
		});

		viewFactory.changePcmView(view -> {
			((OperationInterface) claimOne(getDefaultPcmRepository(view).getInterfaces__Repository()))
					.setEntityName(NEW_TEST_INTERFACE_NAME);
		});

		// Check consistency is restored
		viewFactory.validateUmlAndPcmPackagesView(view -> {
			Package umlPackage = claimPackage(getDefaultUmlModel(view), PACKAGE_NAME);
			Repository pcmPackage = claimPcmRepository(view, PACKAGE_NAME_FIRST_UPPER);

			assertNotNull(getUmlContractsPackage(view).getOwnedElements());
			assertNotNull(pcmPackage.eContents());
			assertEquals(NEW_TEST_INTERFACE_NAME,
					((OperationInterface) getDefaultPcmRepository(view).getInterfaces__Repository().get(0))
							.getEntityName());

			assertElementsEqual(umlPackage, pcmPackage);
		});
	}

	@Test
	public void testDeleteInterfaceConcept_UML() throws Exception {
		initUMLModel();

		viewFactory.changeUmlView(view -> getUmlContractsPackage(view).createOwnedInterface(TEST_INTERFACE_NAME));

		// Ensure preconditions for deletion are fulfilled:
		viewFactory.validateUmlAndPcmPackagesView(view -> {
			assertNotNull(claimInterface(getUmlContractsPackage(view), TEST_INTERFACE_NAME));
			assertEquals(TEST_INTERFACE_NAME,
					((OperationInterface) claimOne(getDefaultPcmRepository(view).getInterfaces__Repository()))
							.getEntityName());
		});

		viewFactory.changeUmlView(view -> {
			claimInterface(getUmlContractsPackage(view), TEST_INTERFACE_NAME).destroy();
		});

		// Check consistency is restored
		viewFactory.validateUmlAndPcmPackagesView(view -> {
			Package umlPackage = claimPackage(getDefaultUmlModel(view), PACKAGE_NAME);
			Repository pcmPackage = claimPcmRepository(view, PACKAGE_NAME_FIRST_UPPER);

			assertTrue(getUmlContractsPackage(view).getOwnedElements().isEmpty());
			assertTrue(pcmPackage.eContents().isEmpty());

			assertElementsEqual(umlPackage, pcmPackage);
		});
	}

	@Test
	public void testDeleteInterfaceConcept_PCM() throws Exception {
		initPCMRepository();

		viewFactory.changePcmView(view -> {
			OperationInterface pcmInterface = RepositoryFactory.eINSTANCE.createOperationInterface();
			pcmInterface.setEntityName(TEST_INTERFACE_NAME);
			getDefaultPcmRepository(view).getInterfaces__Repository().add(pcmInterface);
		});

		// Ensure preconditions for deletion are fulfilled:
		viewFactory.validateUmlAndPcmPackagesView(view -> {
			assertNotNull(claimInterface(getUmlContractsPackage(view), TEST_INTERFACE_NAME));
			assertEquals(TEST_INTERFACE_NAME,
					((OperationInterface) claimOne(getDefaultPcmRepository(view).getInterfaces__Repository()))
							.getEntityName());
		});

		viewFactory.changePcmView(view -> {
			getDefaultPcmRepository(view).getInterfaces__Repository().remove(0);
		});

		// Check consistency is restored
		viewFactory.validateUmlAndPcmPackagesView(view -> {
			Package umlPackage = claimPackage(getDefaultUmlModel(view), PACKAGE_NAME);
			Repository pcmPackage = claimPcmRepository(view, PACKAGE_NAME_FIRST_UPPER);

			assertTrue(getUmlContractsPackage(view).getOwnedElements().isEmpty());
			assertTrue(pcmPackage.eContents().isEmpty());

			assertElementsEqual(umlPackage, pcmPackage);
		});
	}
}
