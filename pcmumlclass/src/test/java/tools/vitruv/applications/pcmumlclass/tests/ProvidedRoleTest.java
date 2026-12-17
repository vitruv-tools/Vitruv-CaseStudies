package tools.vitruv.applications.pcmumlclass.tests;

import org.eclipse.uml2.uml.Interface;
import org.eclipse.uml2.uml.Package;
import org.junit.jupiter.api.Test;
import org.palladiosimulator.pcm.repository.CompositeComponent;
import org.palladiosimulator.pcm.repository.OperationInterface;
import org.palladiosimulator.pcm.repository.OperationProvidedRole;
import org.palladiosimulator.pcm.repository.Repository;
import org.palladiosimulator.pcm.repository.RepositoryFactory;
import tools.vitruv.applications.pcmumlclass.tests.helper.FluentPCMCompositeComponentBuilder;
import tools.vitruv.applications.pcmumlclass.tests.helper.FluentPCMOperationInterfaceBuilder;
import tools.vitruv.applications.pcmumlclass.tests.helper.FluentPCMRepositoryBuilder;
import tools.vitruv.applications.pcmumlclass.tests.helper.FluentUMLClassBuilder;
import tools.vitruv.applications.pcmumlclass.tests.helper.FluentUMLInterfaceBuilder;
import tools.vitruv.applications.pcmumlclass.tests.helper.FluentUMLPackageBuilder;
import tools.vitruv.applications.testutility.uml.UmlQueryUtil;

/**
 * This test class tests the reactions and routines that are supposed to synchronize a pcm::OperationProvidedRole
 * in an pcm::InterfaceProvidingRequiringEntity (IPRE) with an uml::InterfaceRealization in the uml::Class (implementation) corresponding to the IPRE.
 * <br><br>
 * Related files: PcmProvidedRole.reactions, UmlProvidedRoleGeneralization.reactions
 */
public class ProvidedRoleTest extends PcmUmlClassApplicationTest {

	private static final String PROVIDED_ROLE_NAME = "testProvidedRole";

	private void createRepositoryComponentInterface() throws Exception {
		initPCMRepository();

		viewFactory.changePcmView(view -> {
			PcmUmlClassApplicationTestHelper.createComponent(getDefaultPcmRepository(view));
			PcmUmlClassApplicationTestHelper.createOperationInterface(getDefaultPcmRepository(view));
		});
	}

	@Test
	public void testProvidedRoleConcept_PCM() throws Exception {
		createRepositoryComponentInterface();

		viewFactory.changePcmView(view -> {
			OperationProvidedRole pcmProvided = RepositoryFactory.eINSTANCE.createOperationProvidedRole();
			pcmProvided.setEntityName(PROVIDED_ROLE_NAME);
			pcmProvided.setProvidedInterface__OperationProvidedRole(
					PcmUmlClassApplicationTestHelper.getPcmOperationInterface(getDefaultPcmRepository(view)));
			PcmUmlClassApplicationTestHelper.getPcmComponent(getDefaultPcmRepository(view))
					.getProvidedRoles_InterfaceProvidingEntity().add(pcmProvided);
		});

		viewFactory.validateUmlView(view -> {
			Interface expectedInterface = new FluentUMLInterfaceBuilder(PcmUmlClassApplicationTestHelper.INTERFACE_NAME)
					.build();
			Package expectedContractsPackage = new FluentUMLPackageBuilder(CONTRACTS_PACKAGE)
					.addPackagedElement(expectedInterface).build();

			org.eclipse.uml2.uml.Class expectedComponentClass = new FluentUMLClassBuilder(
					PcmUmlClassApplicationTestHelper.COMPONENT_NAME_USC + PcmUmlClassApplicationTestHelper.IMPL_SUFFIX,
					true).addDefaultConstructor().addInterfaceRealization(PROVIDED_ROLE_NAME, expectedInterface).build();
			Package expectedComponentsPackage = new FluentUMLPackageBuilder(
					PcmUmlClassApplicationTestHelper.COMPONENT_NAME_LSC).addPackagedElement(expectedComponentClass)
					.build();

			assertEqualityAndContainmentOfUmlPackage(getDefaultUmlModel(view),
					String.join(".", PACKAGE_NAME, CONTRACTS_PACKAGE), expectedContractsPackage);
			assertEqualityAndContainmentOfUmlPackage(getDefaultUmlModel(view),
					String.join(".", PACKAGE_NAME, PcmUmlClassApplicationTestHelper.COMPONENT_NAME_LSC),
					expectedComponentsPackage);
		});
	}

	@Test
	public void testProvidedRoleConcept_UML() throws Exception {
		createRepositoryComponentInterface();

		viewFactory.changeUmlView(view -> {
			org.eclipse.uml2.uml.Class testComponent = PcmUmlClassApplicationTestHelper.claimClass(
					getDefaultUmlModel(view),
					PcmUmlClassApplicationTestHelper.COMPONENT_NAME_USC + PcmUmlClassApplicationTestHelper.IMPL_SUFFIX);
			Interface testInterface = UmlQueryUtil.claimInterface(getUmlContractsPackage(view),
					PcmUmlClassApplicationTestHelper.INTERFACE_NAME);
			testComponent.createInterfaceRealization(PROVIDED_ROLE_NAME, testInterface);
		});

		viewFactory.validatePcmView(view -> {
			OperationInterface pcmInterface = new FluentPCMOperationInterfaceBuilder(
					PcmUmlClassApplicationTestHelper.INTERFACE_NAME).build();
			CompositeComponent pcmComponent = new FluentPCMCompositeComponentBuilder(
					PcmUmlClassApplicationTestHelper.COMPONENT_NAME_USC).addProvidedRole(PROVIDED_ROLE_NAME, pcmInterface)
					.build();
			Repository expectedRepository = new FluentPCMRepositoryBuilder(PACKAGE_NAME_FIRST_UPPER)
					.addComponent(pcmComponent).addInterface(pcmInterface).build();

			assertEqualityOfPcmRepository(getDefaultPcmRepository(view), expectedRepository);
		});
	}

}
