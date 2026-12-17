package tools.vitruv.applications.pcmumlclass.tests;

import org.eclipse.uml2.uml.Package;
import org.junit.jupiter.api.Test;
import org.palladiosimulator.pcm.repository.CompositeDataType;
import org.palladiosimulator.pcm.repository.Repository;
import org.palladiosimulator.pcm.repository.RepositoryFactory;
import tools.vitruv.applications.pcmumlclass.tests.helper.FluentPCMCompositeDataTypeBuilder;
import tools.vitruv.applications.pcmumlclass.tests.helper.FluentPCMRepositoryBuilder;
import tools.vitruv.applications.pcmumlclass.tests.helper.FluentUMLClassBuilder;
import tools.vitruv.applications.pcmumlclass.tests.helper.FluentUMLPackageBuilder;

/**
 * This test class tests the reactions and routines that are supposed to synchronize a pcm::CompositeDataType in a pcm::Repository
 * with its corresponding uml::Class (implementation) in an uml::Package (the datatypes package corresponding to the repository).
 * <br><br>
 * Related files:
 * 		PcmCompositeDataType.reactions,
 * 		UmlCompositeDataTypeClass.reactions,
 * 		UmlCompositeDataTypeGeneralization.reactions
 */
public class CompositeDataTypeConceptTest extends PcmUmlClassApplicationTest {

	private static final String TEST_COMPOSITE_DATATYPE = "TestCompositeType";
	private static final String TEST_COMPOSITE_DATATYPE_PARENT = "TestCompositeTypeParent";

	@Test
	public void testCreateCompositeDataTypeConcept_UML() throws Exception {
		initPCMRepository();

		viewFactory.changeUmlView(view -> {
			getUmlDatatypesPackage(view).createOwnedClass(TEST_COMPOSITE_DATATYPE, false);
		});

		viewFactory.validatePcmView(view -> {
			CompositeDataType compositeDataType = new FluentPCMCompositeDataTypeBuilder(TEST_COMPOSITE_DATATYPE).build();
			Repository expectedPcmRepository = new FluentPCMRepositoryBuilder(PACKAGE_NAME_FIRST_UPPER)
					.addDataType(compositeDataType).build();

			assertEqualityOfPcmRepository(getDefaultPcmRepository(view), expectedPcmRepository);
		});
	}

	@Test
	public void testCreateCompositeDataTypeConcept_PCM() throws Exception {
		initPCMRepository();

		viewFactory.changePcmView(view -> {
			CompositeDataType pcmCompositeType = RepositoryFactory.eINSTANCE.createCompositeDataType();
			pcmCompositeType.setEntityName(TEST_COMPOSITE_DATATYPE);
			getDefaultPcmRepository(view).getDataTypes__Repository().add(pcmCompositeType);
		});

		viewFactory.validateUmlView(view -> {
			org.eclipse.uml2.uml.Class umlTestCompositeType = new FluentUMLClassBuilder(TEST_COMPOSITE_DATATYPE, false)
					.build();
			Package expectedDataTypesPackage = new FluentUMLPackageBuilder(DATATYPES_PACKAGE)
					.addPackagedElement(umlTestCompositeType).build();
			assertEqualityAndContainmentOfUmlPackage(getDefaultUmlModel(view),
					String.join(".", PACKAGE_NAME, DATATYPES_PACKAGE), expectedDataTypesPackage);
		});
	}

	@Test
	public void testCreateCompositeDataType_withParent_UML() throws Exception {
		initPCMRepository();

		viewFactory.changeUmlView(view -> {
			org.eclipse.uml2.uml.Class umlCompositeTypeClass = getUmlDatatypesPackage(view)
					.createOwnedClass(TEST_COMPOSITE_DATATYPE, false);
			org.eclipse.uml2.uml.Class umlCompositeTypeParentClass = getUmlDatatypesPackage(view)
					.createOwnedClass(TEST_COMPOSITE_DATATYPE_PARENT, false);
			umlCompositeTypeClass.createGeneralization(umlCompositeTypeParentClass);
		});

		viewFactory.validatePcmView(view -> {
			CompositeDataType parentCompositeDataType = new FluentPCMCompositeDataTypeBuilder(
					TEST_COMPOSITE_DATATYPE_PARENT).build();
			CompositeDataType compositeDataType = new FluentPCMCompositeDataTypeBuilder(TEST_COMPOSITE_DATATYPE)
					.addParentType(parentCompositeDataType).build();
			Repository expectedPcmRepository = new FluentPCMRepositoryBuilder(PACKAGE_NAME_FIRST_UPPER)
					.addDataType(compositeDataType).addDataType(parentCompositeDataType).build();

			assertEqualityOfPcmRepository(getDefaultPcmRepository(view), expectedPcmRepository);
		});
	}

	@Test
	public void testCreateCompositeDataType_withParent_PCM() throws Exception {
		initPCMRepository();

		viewFactory.changePcmView(view -> {
			CompositeDataType pcmCompositeType = RepositoryFactory.eINSTANCE.createCompositeDataType();
			pcmCompositeType.setEntityName(TEST_COMPOSITE_DATATYPE);
			getDefaultPcmRepository(view).getDataTypes__Repository().add(pcmCompositeType);

			CompositeDataType pcmCompositeTypeParent = RepositoryFactory.eINSTANCE.createCompositeDataType();
			pcmCompositeTypeParent.setEntityName(TEST_COMPOSITE_DATATYPE_PARENT);
			getDefaultPcmRepository(view).getDataTypes__Repository().add(pcmCompositeTypeParent);

			pcmCompositeType.getParentType_CompositeDataType().add(pcmCompositeTypeParent);
		});

		viewFactory.validateUmlView(view -> {
			org.eclipse.uml2.uml.Class umlTestCompositeTypeParent = new FluentUMLClassBuilder(
					TEST_COMPOSITE_DATATYPE_PARENT, false).build();
			org.eclipse.uml2.uml.Class umlTestCompositeType = new FluentUMLClassBuilder(TEST_COMPOSITE_DATATYPE, false)
					.addGeneralization(umlTestCompositeTypeParent).build();
			Package expectedDataTypesPackage = new FluentUMLPackageBuilder(DATATYPES_PACKAGE)
					.addPackagedElement(umlTestCompositeType).addPackagedElement(umlTestCompositeTypeParent).build();
			assertEqualityAndContainmentOfUmlPackage(getDefaultUmlModel(view),
					String.join(".", PACKAGE_NAME, DATATYPES_PACKAGE), expectedDataTypesPackage);
		});
	}
}
