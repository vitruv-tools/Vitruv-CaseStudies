package tools.vitruv.applications.pcmumlclass.tests;

import org.eclipse.uml2.uml.Package;
import org.junit.jupiter.api.Test;
import org.palladiosimulator.pcm.core.composition.AssemblyContext;
import org.palladiosimulator.pcm.core.composition.CompositionFactory;
import org.palladiosimulator.pcm.repository.CompositeComponent;
import org.palladiosimulator.pcm.repository.Repository;
import tools.vitruv.applications.pcmumlclass.tests.helper.FluentPCMCompositeComponentBuilder;
import tools.vitruv.applications.pcmumlclass.tests.helper.FluentPCMRepositoryBuilder;
import tools.vitruv.applications.pcmumlclass.tests.helper.FluentUMLClassBuilder;
import tools.vitruv.applications.pcmumlclass.tests.helper.FluentUMLPackageBuilder;

/**
 * This test class tests the reactions and routines that are supposed to synchronize a pcm::AssemblyContext
 * in a pcm::ComposedProvidingRequiringEntity (CPRE) with a uml::Property in an uml::Class (the implementation class to the CPRE).
 * <br><br>
 * Related files: PcmAssemblyContext.reactions, UmlAssemblyContextProperty.reactions
 */
public class AssemblyContextConceptTest extends PcmUmlClassApplicationTest {
	private static final String PROPERTY_NAME = "testAssemblyContextField";

	private void createRepositoryWithTwoComponents() throws Exception {
		initPCMRepository();

		viewFactory.changePcmView(view -> {
			PcmUmlClassApplicationTestHelper.createComponent(getDefaultPcmRepository(view));
			PcmUmlClassApplicationTestHelper.createComponent_2(getDefaultPcmRepository(view));
		});
	}

	@Test
	public void testCreateAssemblyContextConcept_PCM() throws Exception {
		createRepositoryWithTwoComponents();

		viewFactory.changePcmView(view -> {
			CompositeComponent pcmComponent1 = PcmUmlClassApplicationTestHelper.getPcmComponent(
					getDefaultPcmRepository(view));
			CompositeComponent pcmComponent2 = PcmUmlClassApplicationTestHelper.getPcmComponent_2(
					getDefaultPcmRepository(view));

			AssemblyContext pcmAssemblyContext = CompositionFactory.eINSTANCE.createAssemblyContext();
			pcmAssemblyContext.setEntityName(PROPERTY_NAME);
			// TODO setting the same component as container and encapsulated doesn't seem to trigger change event
			pcmAssemblyContext.setEncapsulatedComponent__AssemblyContext(pcmComponent2);
			pcmComponent1.getAssemblyContexts__ComposedStructure().add(pcmAssemblyContext);
		});

		viewFactory.validateUmlView(view -> {
			org.eclipse.uml2.uml.Class component2Class = new FluentUMLClassBuilder(
					PcmUmlClassApplicationTestHelper.COMPONENT_NAME_2_USC + PcmUmlClassApplicationTestHelper.IMPL_SUFFIX,
					true).addDefaultConstructor().build();
			org.eclipse.uml2.uml.Class component1Class = new FluentUMLClassBuilder(
					PcmUmlClassApplicationTestHelper.COMPONENT_NAME_USC + PcmUmlClassApplicationTestHelper.IMPL_SUFFIX,
					true).addDefaultConstructor().addAttribute(PROPERTY_NAME, component2Class).build();
			Package component1Package = new FluentUMLPackageBuilder(PcmUmlClassApplicationTestHelper.COMPONENT_NAME_LSC)
					.addPackagedElement(component1Class).build();
			assertEqualityAndContainmentOfUmlPackage(getDefaultUmlModel(view),
					String.join(".", PACKAGE_NAME, PcmUmlClassApplicationTestHelper.COMPONENT_NAME_LSC),
					component1Package);
		});
	}

	@Test
	public void testCreateAssemblyContextConcept_UML() throws Exception {
		createRepositoryWithTwoComponents();

		viewFactory.changeUmlView(view -> {
			org.eclipse.uml2.uml.Class umlComponent1Class = PcmUmlClassApplicationTestHelper.claimClass(
					getDefaultUmlModel(view),
					PcmUmlClassApplicationTestHelper.COMPONENT_NAME_USC + PcmUmlClassApplicationTestHelper.IMPL_SUFFIX);
			org.eclipse.uml2.uml.Class umlComponent2Class = PcmUmlClassApplicationTestHelper.claimClass(
					getDefaultUmlModel(view),
					PcmUmlClassApplicationTestHelper.COMPONENT_NAME_2_USC + PcmUmlClassApplicationTestHelper.IMPL_SUFFIX);

			umlComponent1Class.createOwnedAttribute(PROPERTY_NAME, umlComponent2Class);
		});

		viewFactory.validatePcmView(view -> {
			CompositeComponent pcmComponent2 = new FluentPCMCompositeComponentBuilder(
					PcmUmlClassApplicationTestHelper.COMPONENT_NAME_2_USC).build();
			CompositeComponent pcmComponent1 = new FluentPCMCompositeComponentBuilder(
					PcmUmlClassApplicationTestHelper.COMPONENT_NAME_USC).addAssemblyContext(PROPERTY_NAME, pcmComponent2)
					.build();
			Repository expectedRepository = new FluentPCMRepositoryBuilder(PACKAGE_NAME_FIRST_UPPER)
					.addComponent(pcmComponent1).addComponent(pcmComponent2).build();

			assertEqualityOfPcmRepository(getDefaultPcmRepository(view), expectedRepository);
		});
	}
}
