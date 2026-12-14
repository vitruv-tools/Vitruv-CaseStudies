package tools.vitruv.applications.pcmumlclass.tests;

import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import org.eclipse.uml2.uml.LiteralUnlimitedNatural;
import org.eclipse.uml2.uml.Model;
import org.eclipse.uml2.uml.Package;
import org.eclipse.uml2.uml.PrimitiveType;
import org.eclipse.uml2.uml.Property;
import org.eclipse.uml2.uml.Type;
import org.junit.jupiter.api.Test;
import org.palladiosimulator.pcm.repository.CollectionDataType;
import org.palladiosimulator.pcm.repository.CompositeDataType;
import org.palladiosimulator.pcm.repository.DataType;
import org.palladiosimulator.pcm.repository.InnerDeclaration;
import org.palladiosimulator.pcm.repository.PrimitiveDataType;
import org.palladiosimulator.pcm.repository.PrimitiveTypeEnum;
import org.palladiosimulator.pcm.repository.Repository;
import org.palladiosimulator.pcm.repository.RepositoryFactory;
import tools.vitruv.applications.pcmumlclass.tests.helper.FluentPCMCollectionDataTypeBuilder;
import tools.vitruv.applications.pcmumlclass.tests.helper.FluentPCMCompositeDataTypeBuilder;
import tools.vitruv.applications.pcmumlclass.tests.helper.FluentPCMRepositoryBuilder;
import tools.vitruv.applications.pcmumlclass.tests.helper.FluentUMLClassBuilder;
import tools.vitruv.applications.pcmumlclass.tests.helper.FluentUMLPackageBuilder;

/**
 * This test class tests the reactions and routines that are supposed to synchronize a pcm::InnerDeclaration with
 * its corresponding uml::Property and test the propagation of type and multiplicity changes.
 * <br><br>
 * Related files: PcmInnerDeclaration.reactions, UmlInnerDeclarationProperty.reactions
 */
public class AttributeConceptTest extends PcmUmlClassApplicationTest {

	private static final String TEST_ATTRIBUTE = "testAttribute";

	private void createAndInitializeRepository() throws Exception {
		initPCMRepository();

		viewFactory.changePcmView(view -> {
			PcmUmlClassApplicationTestHelper.createCompositeDataType(getDefaultPcmRepository(view));
			CompositeDataType compositeDataType2 = PcmUmlClassApplicationTestHelper
					.createCompositeDataType_2(getDefaultPcmRepository(view));
			PcmUmlClassApplicationTestHelper.createCollectionDataType(getDefaultPcmRepository(view), compositeDataType2);
		});
	}

	private void createPcmAttributeAtCompositeType1(Predicate<? super DataType> innerTypeSelector) throws Exception {
		viewFactory.changePcmView(view -> {
			DataType pcmType = view.getRootObjects(Repository.class).stream()
					.flatMap(repository -> repository.getDataTypes__Repository().stream()).filter(innerTypeSelector)
					.findFirst().orElse(null);
			CompositeDataType pcmCompositeType = PcmUmlClassApplicationTestHelper
					.getPcmCompositeDataType(getDefaultPcmRepository(view));

			InnerDeclaration pcmAttribute = RepositoryFactory.eINSTANCE.createInnerDeclaration();
			pcmAttribute.setEntityName(TEST_ATTRIBUTE);
			pcmAttribute.setDatatype_InnerDeclaration(pcmType);
			pcmCompositeType.getInnerDeclaration_CompositeDataType().add(pcmAttribute);
		});
	}

	@Test
	public void testCreateAttributeConcept_PCM_primitiveType() throws Exception {
		createAndInitializeRepository();

		createPcmAttributeAtCompositeType1(dataType -> dataType instanceof PrimitiveDataType
				&& ((PrimitiveDataType) dataType).getType() == PrimitiveTypeEnum.STRING);

		viewFactory.validateUmlView(view -> {
			Model primitiveTypesModel = view.getRootObjects(Model.class).stream()
					.filter(model -> Objects.equals(model.getName(), "PrimitiveTypes")).findFirst().orElse(null);
			PrimitiveType umlStringType = primitiveTypesModel.getPackagedElements().stream()
					.filter(element -> element instanceof PrimitiveType).map(element -> (PrimitiveType) element)
					.filter(primitiveType -> Objects.equals(primitiveType.getName(), "String")).findFirst()
					.orElse(null);

			org.eclipse.uml2.uml.Class umlTestCompositeType2 = new FluentUMLClassBuilder(
					PcmUmlClassApplicationTestHelper.COMPOSITE_DATATYPE_NAME_2, false).build();
			org.eclipse.uml2.uml.Class umlTestCompositeType1 = new FluentUMLClassBuilder(
					PcmUmlClassApplicationTestHelper.COMPOSITE_DATATYPE_NAME, false)
					.addAttribute(TEST_ATTRIBUTE, umlStringType, 1, 1).build();

			Package expectedDataTypesPackage = new FluentUMLPackageBuilder(DATATYPES_PACKAGE)
					.addPackagedElement(umlTestCompositeType1).addPackagedElement(umlTestCompositeType2).build();
			assertEqualityAndContainmentOfUmlPackage(getDefaultUmlModel(view),
					String.join(".", PACKAGE_NAME, DATATYPES_PACKAGE), expectedDataTypesPackage);
		});
	}

	@Test
	public void testCreateAttributeConcept_PCM_compositeType() throws Exception {
		createAndInitializeRepository();

		// TODO innerDeclaration with same type as outer CompositeDataType doesn't trigger change event
		createPcmAttributeAtCompositeType1(dataType -> dataType instanceof CompositeDataType
				&& Objects.equals(((CompositeDataType) dataType).getEntityName(),
						PcmUmlClassApplicationTestHelper.COMPOSITE_DATATYPE_NAME_2));

		viewFactory.validateUmlView(view -> {
			org.eclipse.uml2.uml.Class umlTestCompositeType2 = new FluentUMLClassBuilder(
					PcmUmlClassApplicationTestHelper.COMPOSITE_DATATYPE_NAME_2, false).build();
			org.eclipse.uml2.uml.Class umlTestCompositeType1 = new FluentUMLClassBuilder(
					PcmUmlClassApplicationTestHelper.COMPOSITE_DATATYPE_NAME, false)
					.addAttribute(TEST_ATTRIBUTE, umlTestCompositeType2, 1, 1).build();

			Package expectedDataTypesPackage = new FluentUMLPackageBuilder(DATATYPES_PACKAGE)
					.addPackagedElement(umlTestCompositeType1).addPackagedElement(umlTestCompositeType2).build();
			assertEqualityAndContainmentOfUmlPackage(getDefaultUmlModel(view),
					String.join(".", PACKAGE_NAME, DATATYPES_PACKAGE), expectedDataTypesPackage);
		});
	}

	@Test
	public void testCreateAttributeConcept_PCM_collectionType() throws Exception {
		createAndInitializeRepository();

		createPcmAttributeAtCompositeType1(dataType -> dataType instanceof CollectionDataType
				&& Objects.equals(((CollectionDataType) dataType).getEntityName(),
						PcmUmlClassApplicationTestHelper.COLLECTION_DATATYPE_NAME));

		viewFactory.validateUmlView(view -> {
			org.eclipse.uml2.uml.Class umlTestCompositeType2 = new FluentUMLClassBuilder(
					PcmUmlClassApplicationTestHelper.COMPOSITE_DATATYPE_NAME_2, false).build();
			org.eclipse.uml2.uml.Class umlTestCompositeType1 = new FluentUMLClassBuilder(
					PcmUmlClassApplicationTestHelper.COMPOSITE_DATATYPE_NAME, false)
					.addAttribute(TEST_ATTRIBUTE, umlTestCompositeType2, 0, -1).build();

			Package expectedDataTypesPackage = new FluentUMLPackageBuilder(DATATYPES_PACKAGE)
					.addPackagedElement(umlTestCompositeType1).addPackagedElement(umlTestCompositeType2).build();
			assertEqualityAndContainmentOfUmlPackage(getDefaultUmlModel(view),
					String.join(".", PACKAGE_NAME, DATATYPES_PACKAGE), expectedDataTypesPackage);
		});
	}

	private void testCreateAttributeConcept_UML(Predicate<? super Type> umlTypeSelector, int lower, int upper,
			List<DataType> expectedPcmDataTypes) throws Exception {
		createAndInitializeRepository();

		viewFactory.changeUmlView(view -> {
			Type umlType = view.getRootObjects(Model.class).stream().flatMap(model -> allContents(model))
					.filter(element -> element instanceof Type).map(element -> (Type) element).filter(umlTypeSelector)
					.findFirst().orElse(null);

			org.eclipse.uml2.uml.Class umlCompositeTypeClass = (org.eclipse.uml2.uml.Class) getUmlDatatypesPackage(view)
					.getPackagedElements().stream()
					.filter(element -> Objects.equals(element.getName(),
							PcmUmlClassApplicationTestHelper.COMPOSITE_DATATYPE_NAME))
					.findFirst().orElse(null);

			Property umlAttribute = umlCompositeTypeClass.createOwnedAttribute(TEST_ATTRIBUTE, null);
			// CollectionType propagation only works if the typeSet is propagated first or last,
			// otherwise it will overwrite one of the multiplicity changes on the back-propagation (pcm -> uml).
			// The failure is explicitly produced here to show case the problem as long as it exists.
			umlAttribute.setLower(lower);
			umlAttribute.setType(umlType);
			umlAttribute.setUpper(upper);
		});

		viewFactory.validatePcmView(view -> {
			FluentPCMRepositoryBuilder pcmRepositoryBuilder = new FluentPCMRepositoryBuilder(PACKAGE_NAME_FIRST_UPPER);
			expectedPcmDataTypes.forEach(dataType -> pcmRepositoryBuilder.addDataType(dataType));
			Repository expectedPcmRepository = pcmRepositoryBuilder.build();

			assertEqualityOfPcmRepository(getDefaultPcmRepository(view), expectedPcmRepository);
		});
	}

	@Test
	public void testCreateAttributeConcept_UML_primitiveType() throws Exception {
		PrimitiveDataType pcmIntPrimitiveType = PcmUmlClassApplicationTestHelper
				.createPrimitiveDataType(PrimitiveTypeEnum.INT);

		CompositeDataType pcmCompositeDataType2 = new FluentPCMCompositeDataTypeBuilder(
				PcmUmlClassApplicationTestHelper.COMPOSITE_DATATYPE_NAME_2).build();
		CompositeDataType pcmCompositeDataType1 = new FluentPCMCompositeDataTypeBuilder(
				PcmUmlClassApplicationTestHelper.COMPOSITE_DATATYPE_NAME)
				.addInnerDeclaration(TEST_ATTRIBUTE, pcmIntPrimitiveType).build();
		CollectionDataType pcmCollectionDataType = new FluentPCMCollectionDataTypeBuilder(
				PcmUmlClassApplicationTestHelper.COLLECTION_DATATYPE_NAME, pcmCompositeDataType2).build();

		testCreateAttributeConcept_UML(type -> Objects.equals(type.getName(), "Integer"), 1, 1,
				List.of(pcmCompositeDataType1, pcmCompositeDataType2, pcmCollectionDataType));
	}

	@Test
	public void testCreateAttributeConcept_UML_compositeType() throws Exception {
		CompositeDataType pcmCompositeDataType2 = new FluentPCMCompositeDataTypeBuilder(
				PcmUmlClassApplicationTestHelper.COMPOSITE_DATATYPE_NAME_2).build();
		CompositeDataType pcmCompositeDataType1 = new FluentPCMCompositeDataTypeBuilder(
				PcmUmlClassApplicationTestHelper.COMPOSITE_DATATYPE_NAME)
				.addInnerDeclaration(TEST_ATTRIBUTE, pcmCompositeDataType2).build();
		CollectionDataType pcmCollectionDataType = new FluentPCMCollectionDataTypeBuilder(
				PcmUmlClassApplicationTestHelper.COLLECTION_DATATYPE_NAME, pcmCompositeDataType2).build();

		testCreateAttributeConcept_UML(
				type -> Objects.equals(type.getName(), PcmUmlClassApplicationTestHelper.COMPOSITE_DATATYPE_NAME_2), 1, 1,
				List.of(pcmCompositeDataType1, pcmCompositeDataType2, pcmCollectionDataType));
	}

	@Test
	public void testCreateAttributeConcept_UML_collectionType() throws Exception {
		CompositeDataType pcmCompositeDataType2 = new FluentPCMCompositeDataTypeBuilder(
				PcmUmlClassApplicationTestHelper.COMPOSITE_DATATYPE_NAME_2).build();
		CollectionDataType pcmCollectionDataType = new FluentPCMCollectionDataTypeBuilder(
				PcmUmlClassApplicationTestHelper.COLLECTION_DATATYPE_NAME, pcmCompositeDataType2).build();
		CompositeDataType pcmCompositeDataType1 = new FluentPCMCompositeDataTypeBuilder(
				PcmUmlClassApplicationTestHelper.COMPOSITE_DATATYPE_NAME)
				.addInnerDeclaration(TEST_ATTRIBUTE, pcmCollectionDataType).build();

		testCreateAttributeConcept_UML(
				type -> Objects.equals(type.getName(), PcmUmlClassApplicationTestHelper.COMPOSITE_DATATYPE_NAME_2), 0,
				LiteralUnlimitedNatural.UNLIMITED,
				List.of(pcmCompositeDataType1, pcmCompositeDataType2, pcmCollectionDataType));
	}
}
