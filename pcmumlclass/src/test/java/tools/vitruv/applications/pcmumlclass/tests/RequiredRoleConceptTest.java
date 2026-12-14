package tools.vitruv.applications.pcmumlclass.tests;

import edu.kit.ipd.sdq.commons.util.java.Pair;
import java.util.List;
import java.util.Objects;
import org.eclipse.uml2.uml.Interface;
import org.eclipse.uml2.uml.Operation;
import org.eclipse.uml2.uml.Package;
import org.eclipse.uml2.uml.Type;
import org.junit.jupiter.api.Test;
import org.palladiosimulator.pcm.repository.CompositeComponent;
import org.palladiosimulator.pcm.repository.OperationInterface;
import org.palladiosimulator.pcm.repository.OperationRequiredRole;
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
 * This test class tests the reactions and routines that are supposed to synchronize a pcm::OperationRequiredRole
 * of a pcm::InterfaceProvidingRequiringEntity (IPRE) with its corresponding uml::Parameter (constructor parameter
 * of the IPRE implementation class) and uml::Property (field in the IPRE implementation class used to store the
 * Component passed to the constructor).
 * <br><br>
 * Related files: PcmRequiredRole.reactions, UmlRequiredRoleParameter.reactions, UmlRequiredRoleProperty.reactions
 */
public class RequiredRoleConceptTest extends PcmUmlClassApplicationTest {
	private static final String REQUIRED_ROLE_NAME = "testRequiredRole";

	private void createRepository_Component_Interface() throws Exception {
		initPCMRepository();

		viewFactory.changePcmView(view -> {
			PcmUmlClassApplicationTestHelper.createComponent(getDefaultPcmRepository(view));
			PcmUmlClassApplicationTestHelper.createOperationInterface(getDefaultPcmRepository(view));
		});
	}

	@Test
	public void testRequiredRoleConcept_PCM() throws Exception {
		createRepository_Component_Interface();

		viewFactory.changePcmView(view -> {
			OperationRequiredRole pcmRequiredRole = RepositoryFactory.eINSTANCE.createOperationRequiredRole();
			pcmRequiredRole.setRequiredInterface__OperationRequiredRole(
					PcmUmlClassApplicationTestHelper.getPcmOperationInterface(getDefaultPcmRepository(view)));
			PcmUmlClassApplicationTestHelper.getPcmComponent(getDefaultPcmRepository(view))
					.getRequiredRoles_InterfaceRequiringEntity().add(pcmRequiredRole);
		});

		viewFactory.validateUmlView(view -> {
			Interface expectedInterface = new FluentUMLInterfaceBuilder(PcmUmlClassApplicationTestHelper.INTERFACE_NAME)
					.build();
			Package expectedContractsPackage = new FluentUMLPackageBuilder(CONTRACTS_PACKAGE)
					.addPackagedElement(expectedInterface).build();

			org.eclipse.uml2.uml.Class expectedComponentClass = new FluentUMLClassBuilder(
					PcmUmlClassApplicationTestHelper.COMPONENT_NAME_USC + PcmUmlClassApplicationTestHelper.IMPL_SUFFIX,
					true).addParameterizedConstructor(List.of(new Pair<String, Type>("aName", expectedInterface)))
					.addAttribute("aName", expectedInterface).build();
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
	public void testRequiredRoleConcept_UML_RequiredConstructorParameter() throws Exception {
		createRepository_Component_Interface();

		viewFactory.changeUmlView(view -> {
			Interface umlInterface = UmlQueryUtil.claimInterface(getUmlContractsPackage(view),
					PcmUmlClassApplicationTestHelper.INTERFACE_NAME);
			Operation umlConstructor = PcmUmlClassApplicationTestHelper.claimClass(getDefaultUmlModel(view),
					PcmUmlClassApplicationTestHelper.COMPONENT_NAME_USC + PcmUmlClassApplicationTestHelper.IMPL_SUFFIX)
					.getOwnedOperations().stream()
					.filter(operation -> Objects.equals(operation.getName(),
							PcmUmlClassApplicationTestHelper.COMPONENT_NAME_USC
									+ PcmUmlClassApplicationTestHelper.IMPL_SUFFIX))
					.findFirst().orElse(null);

			umlConstructor.createOwnedParameter(REQUIRED_ROLE_NAME, umlInterface);
		});

		viewFactory.validatePcmView(view -> {
			OperationInterface pcmInterface = new FluentPCMOperationInterfaceBuilder(
					PcmUmlClassApplicationTestHelper.INTERFACE_NAME).build();
			CompositeComponent pcmComponent = new FluentPCMCompositeComponentBuilder(
					PcmUmlClassApplicationTestHelper.COMPONENT_NAME_USC).addRequiredRole(REQUIRED_ROLE_NAME, pcmInterface)
					.build();
			Repository expectedPcmRepository = new FluentPCMRepositoryBuilder(PACKAGE_NAME_FIRST_UPPER)
					.addComponent(pcmComponent).addInterface(pcmInterface).build();

			assertEqualityOfPcmRepository(getDefaultPcmRepository(view), expectedPcmRepository);
		});
	}

	@Test
	public void testRequiredRoleConcept_UML_RequiredInstanceField() throws Exception {
		createRepository_Component_Interface();

		viewFactory.changeUmlView(view -> {
			Interface umlInterface = UmlQueryUtil.claimInterface(getUmlContractsPackage(view),
					PcmUmlClassApplicationTestHelper.INTERFACE_NAME);
			org.eclipse.uml2.uml.Class umlComponentImpl = PcmUmlClassApplicationTestHelper.claimClass(
					getDefaultUmlModel(view),
					PcmUmlClassApplicationTestHelper.COMPONENT_NAME_USC + PcmUmlClassApplicationTestHelper.IMPL_SUFFIX);

			umlComponentImpl.createOwnedAttribute(REQUIRED_ROLE_NAME, umlInterface);
		});

		viewFactory.validatePcmView(view -> {
			OperationInterface pcmInterface = new FluentPCMOperationInterfaceBuilder(
					PcmUmlClassApplicationTestHelper.INTERFACE_NAME).build();
			CompositeComponent pcmComponent = new FluentPCMCompositeComponentBuilder(
					PcmUmlClassApplicationTestHelper.COMPONENT_NAME_USC).addRequiredRole(REQUIRED_ROLE_NAME, pcmInterface)
					.build();
			Repository expectedPcmRepository = new FluentPCMRepositoryBuilder(PACKAGE_NAME_FIRST_UPPER)
					.addComponent(pcmComponent).addInterface(pcmInterface).build();

			assertEqualityOfPcmRepository(getDefaultPcmRepository(view), expectedPcmRepository);
		});
	}
}
