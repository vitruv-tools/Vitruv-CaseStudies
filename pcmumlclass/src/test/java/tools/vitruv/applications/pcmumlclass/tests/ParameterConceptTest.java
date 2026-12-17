package tools.vitruv.applications.pcmumlclass.tests;

import edu.kit.ipd.sdq.commons.util.java.Pair;
import edu.kit.ipd.sdq.commons.util.java.Quadruple;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;
import org.eclipse.uml2.uml.LiteralUnlimitedNatural;
import org.eclipse.uml2.uml.Model;
import org.eclipse.uml2.uml.Operation;
import org.eclipse.uml2.uml.Package;
import org.eclipse.uml2.uml.Parameter;
import org.eclipse.uml2.uml.ParameterDirectionKind;
import org.eclipse.uml2.uml.PrimitiveType;
import org.eclipse.uml2.uml.Type;
import org.junit.jupiter.api.Test;
import org.palladiosimulator.pcm.core.entity.NamedElement;
import org.palladiosimulator.pcm.repository.CollectionDataType;
import org.palladiosimulator.pcm.repository.CompositeDataType;
import org.palladiosimulator.pcm.repository.DataType;
import org.palladiosimulator.pcm.repository.Interface;
import org.palladiosimulator.pcm.repository.OperationInterface;
import org.palladiosimulator.pcm.repository.OperationSignature;
import org.palladiosimulator.pcm.repository.PrimitiveDataType;
import org.palladiosimulator.pcm.repository.PrimitiveTypeEnum;
import org.palladiosimulator.pcm.repository.Repository;
import org.palladiosimulator.pcm.repository.RepositoryFactory;
import tools.vitruv.applications.pcmumlclass.tests.helper.FluentPCMCollectionDataTypeBuilder;
import tools.vitruv.applications.pcmumlclass.tests.helper.FluentPCMCompositeDataTypeBuilder;
import tools.vitruv.applications.pcmumlclass.tests.helper.FluentPCMOperationInterfaceBuilder;
import tools.vitruv.applications.pcmumlclass.tests.helper.FluentPCMRepositoryBuilder;
import tools.vitruv.applications.pcmumlclass.tests.helper.FluentUMLClassBuilder;
import tools.vitruv.applications.pcmumlclass.tests.helper.FluentUMLInterfaceBuilder;
import tools.vitruv.applications.pcmumlclass.tests.helper.FluentUMLPackageBuilder;
import tools.vitruv.applications.testutility.uml.UmlQueryUtil;

/**
 * This test class tests the reactions and routines that are supposed to synchronize a pcm::Parameter
 * in an pcm::OperationSignature (regular Parameter) with an uml::Parameter in an uml::Operation corresponding to the signature.
 * <br><br>
 * Related files: PcmParameter.reactions, UmlRegularParameter.reactions, UmlReturnAndRegularParameterType.reactions
 */
public class ParameterConceptTest extends PcmUmlClassApplicationTest {

	private static final String TEST_PARAMETER_NAME = "testParameter";

	private void createRepositoryWithSignature() throws Exception {
		initPCMRepository();

		viewFactory.changePcmView(view -> {
			PcmUmlClassApplicationTestHelper.createCompositeDataType(getDefaultPcmRepository(view));
			CompositeDataType pcmCompositeType_2 = PcmUmlClassApplicationTestHelper
					.createCompositeDataType_2(getDefaultPcmRepository(view));
			PcmUmlClassApplicationTestHelper.createCollectionDataType(getDefaultPcmRepository(view), pcmCompositeType_2);
			OperationInterface pcmInterface = PcmUmlClassApplicationTestHelper
					.createOperationInterface(getDefaultPcmRepository(view));
			PcmUmlClassApplicationTestHelper.createOperationSignature(pcmInterface);
		});
	}

	private void testCreateParameterConcept_UML(Predicate<? super Type> umlTypeSelector, int lower,
			int upper, List<DataType> expectedDataTypes, Interface expectedInterface) throws Exception {
		createRepositoryWithSignature();

		viewFactory.changeUmlView(view -> {
			Type umlType = view.getRootObjects(Model.class).stream()
					.flatMap(model -> allContents(model))
					.filter(element -> element instanceof Type)
					.map(element -> (Type) element)
					.filter(umlTypeSelector)
					.findFirst().orElse(null);

			org.eclipse.uml2.uml.Interface umlInterface = UmlQueryUtil.claimInterface(getUmlContractsPackage(view),
					PcmUmlClassApplicationTestHelper.INTERFACE_NAME);
			Operation umlOperation = UmlQueryUtil.claimOperation(umlInterface,
					PcmUmlClassApplicationTestHelper.SIGNATURE_NAME);

			Parameter umlParameter = umlOperation.createOwnedParameter(TEST_PARAMETER_NAME, null);
			umlParameter.setDirection(ParameterDirectionKind.INOUT_LITERAL);
			umlParameter.setType(umlType);
			umlParameter.setLower(lower);
			umlParameter.setUpper(upper);
		});

		viewFactory.validatePcmView(view -> {
			FluentPCMRepositoryBuilder pcmRepositoryBuilder = new FluentPCMRepositoryBuilder(PACKAGE_NAME_FIRST_UPPER)
					.addInterface(expectedInterface);
			expectedDataTypes.forEach(dataType -> pcmRepositoryBuilder.addDataType(dataType));

			assertEqualityOfPcmRepository(getDefaultPcmRepository(view), pcmRepositoryBuilder.build());
		});
	}

	@Test
	public void testCreateParameterConcept_UML_primitiveType() throws Exception {
		CompositeDataType pcmCompositeDataType2 = new FluentPCMCompositeDataTypeBuilder(
				PcmUmlClassApplicationTestHelper.COMPOSITE_DATATYPE_NAME_2).build();
		CompositeDataType pcmCompositeDataType1 = new FluentPCMCompositeDataTypeBuilder(
				PcmUmlClassApplicationTestHelper.COMPOSITE_DATATYPE_NAME).build();
		CollectionDataType pcmCollectionDataType = new FluentPCMCollectionDataTypeBuilder(
				PcmUmlClassApplicationTestHelper.COLLECTION_DATATYPE_NAME, pcmCompositeDataType2).build();
		PrimitiveDataType pcmIntDataType = PcmUmlClassApplicationTestHelper.createPrimitiveDataType(PrimitiveTypeEnum.INT);
		OperationInterface pcmInterface = new FluentPCMOperationInterfaceBuilder(
				PcmUmlClassApplicationTestHelper.INTERFACE_NAME)
				.addSignature(PcmUmlClassApplicationTestHelper.SIGNATURE_NAME,
						List.of(new Pair<>(TEST_PARAMETER_NAME, pcmIntDataType)))
				.build();
		testCreateParameterConcept_UML(type -> Objects.equals(type.getName(), "Integer"), 1, 1,
				List.of(pcmCompositeDataType1, pcmCompositeDataType2, pcmCollectionDataType), pcmInterface);
	}

	@Test
	public void testCreateParameterConcept_UML_compositeType() throws Exception {
		CompositeDataType pcmCompositeDataType2 = new FluentPCMCompositeDataTypeBuilder(
				PcmUmlClassApplicationTestHelper.COMPOSITE_DATATYPE_NAME_2).build();
		CompositeDataType pcmCompositeDataType1 = new FluentPCMCompositeDataTypeBuilder(
				PcmUmlClassApplicationTestHelper.COMPOSITE_DATATYPE_NAME).build();
		CollectionDataType pcmCollectionDataType = new FluentPCMCollectionDataTypeBuilder(
				PcmUmlClassApplicationTestHelper.COLLECTION_DATATYPE_NAME, pcmCompositeDataType2).build();
		OperationInterface pcmInterface = new FluentPCMOperationInterfaceBuilder(
				PcmUmlClassApplicationTestHelper.INTERFACE_NAME)
				.addSignature(PcmUmlClassApplicationTestHelper.SIGNATURE_NAME,
						List.of(new Pair<>(TEST_PARAMETER_NAME, pcmCompositeDataType1)))
				.build();

		testCreateParameterConcept_UML(
				type -> Objects.equals(type.getName(), PcmUmlClassApplicationTestHelper.COMPOSITE_DATATYPE_NAME), 1, 1,
				List.of(pcmCompositeDataType1, pcmCompositeDataType2, pcmCollectionDataType), pcmInterface);
	}

	@Test
	public void testCreateParameterConcept_UML_collectionType() throws Exception {
		CompositeDataType pcmCompositeDataType2 = new FluentPCMCompositeDataTypeBuilder(
				PcmUmlClassApplicationTestHelper.COMPOSITE_DATATYPE_NAME_2).build();
		CompositeDataType pcmCompositeDataType1 = new FluentPCMCompositeDataTypeBuilder(
				PcmUmlClassApplicationTestHelper.COMPOSITE_DATATYPE_NAME).build();
		CollectionDataType pcmCollectionDataType = new FluentPCMCollectionDataTypeBuilder(
				PcmUmlClassApplicationTestHelper.COLLECTION_DATATYPE_NAME, pcmCompositeDataType2).build();
		OperationInterface pcmInterface = new FluentPCMOperationInterfaceBuilder(
				PcmUmlClassApplicationTestHelper.INTERFACE_NAME)
				.addSignature(PcmUmlClassApplicationTestHelper.SIGNATURE_NAME,
						List.of(new Pair<>(TEST_PARAMETER_NAME, pcmCollectionDataType)))
				.build();

		testCreateParameterConcept_UML(
				type -> Objects.equals(type.getName(), PcmUmlClassApplicationTestHelper.COMPOSITE_DATATYPE_NAME_2), 0,
				LiteralUnlimitedNatural.UNLIMITED, List.of(pcmCompositeDataType1, pcmCompositeDataType2, pcmCollectionDataType),
				pcmInterface);
	}

	private void testCreateParameterConcept_PCM(Function<List<DataType>, DataType> pcmTypeSelector,
			String expectedParameterTypeName, int expectedParameterLowerValue, int expectedParameterUpperValue)
			throws Exception {
		createRepositoryWithSignature();

		viewFactory.changePcmView(view -> {
			DataType pcmType = pcmTypeSelector.apply(view.getRootObjects(Repository.class).stream()
					.flatMap(repository -> repository.getDataTypes__Repository().stream()).toList());
			OperationInterface pcmInterface = PcmUmlClassApplicationTestHelper
					.getPcmOperationInterface(getDefaultPcmRepository(view));
			OperationSignature pcmSignature = PcmUmlClassApplicationTestHelper.getPcmOperationSignature(pcmInterface);

			org.palladiosimulator.pcm.repository.Parameter pcmParameter = RepositoryFactory.eINSTANCE.createParameter();
			pcmParameter.setParameterName(TEST_PARAMETER_NAME);
			pcmParameter.setDataType__Parameter(pcmType);
			pcmSignature.getParameters__OperationSignature().add(pcmParameter);
		});

		viewFactory.validateUmlView(view -> {
			List<Type> allUmlPrimitiveTypes = view.getRootObjects().stream()
					.flatMap(rootObject -> allContents(rootObject))
					.filter(element -> element instanceof PrimitiveType)
					.map(element -> (Type) element)
					.toList();
			org.eclipse.uml2.uml.Class umlTestCompositeType2 = new FluentUMLClassBuilder(
					PcmUmlClassApplicationTestHelper.COMPOSITE_DATATYPE_NAME_2, false).build();
			org.eclipse.uml2.uml.Class umlTestCompositeType1 = new FluentUMLClassBuilder(
					PcmUmlClassApplicationTestHelper.COMPOSITE_DATATYPE_NAME, false).build();
			Package expectedDataTypesPackage = new FluentUMLPackageBuilder(DATATYPES_PACKAGE)
					.addPackagedElement(umlTestCompositeType1).addPackagedElement(umlTestCompositeType2).build();

			List<Type> allPossibleParameterTypes = new ArrayList<>(allUmlPrimitiveTypes);
			allPossibleParameterTypes.add(umlTestCompositeType1);
			allPossibleParameterTypes.add(umlTestCompositeType2);
			Type expectedParameterType = allPossibleParameterTypes.stream()
					.filter(type -> Objects.equals(type.getName(), expectedParameterTypeName))
					.findFirst().orElse(null);
			org.eclipse.uml2.uml.Interface umlInterface = new FluentUMLInterfaceBuilder(
					PcmUmlClassApplicationTestHelper.INTERFACE_NAME)
					.addOperation(PcmUmlClassApplicationTestHelper.SIGNATURE_NAME,
							List.of(new Quadruple<>(TEST_PARAMETER_NAME, expectedParameterType,
									expectedParameterLowerValue, expectedParameterUpperValue)))
					.build();
			Package expectedContractsPackage = new FluentUMLPackageBuilder(CONTRACTS_PACKAGE)
					.addPackagedElement(umlInterface).build();

			assertEqualityAndContainmentOfUmlPackage(getDefaultUmlModel(view),
					String.join(".", PACKAGE_NAME, DATATYPES_PACKAGE), expectedDataTypesPackage);
			assertEqualityAndContainmentOfUmlPackage(getDefaultUmlModel(view),
					String.join(".", PACKAGE_NAME, CONTRACTS_PACKAGE), expectedContractsPackage);
		});
	}

	@Test
	public void testCreateParameterConcept_PCM_primitiveType() throws Exception {
		testCreateParameterConcept_PCM(dataTypes -> dataTypes.stream()
				.filter(dataType -> dataType instanceof PrimitiveDataType)
				.filter(dataType -> ((PrimitiveDataType) dataType).getType() == PrimitiveTypeEnum.INT)
				.findFirst().orElse(null), "Integer", 1, 1);
	}

	@Test
	public void testCreateParameterConcept_PCM_compositeType() throws Exception {
		testCreateParameterConcept_PCM(dataTypes -> dataTypes.stream()
				.filter(dataType -> Objects.equals(((NamedElement) dataType).getEntityName(),
						PcmUmlClassApplicationTestHelper.COMPOSITE_DATATYPE_NAME))
				.findFirst().orElse(null), PcmUmlClassApplicationTestHelper.COMPOSITE_DATATYPE_NAME, 1, 1);
	}

	@Test
	public void testCreateParameterConcept_PCM_collectionType() throws Exception {
		testCreateParameterConcept_PCM(dataTypes -> dataTypes.stream()
				.filter(dataType -> Objects.equals(((NamedElement) dataType).getEntityName(),
						PcmUmlClassApplicationTestHelper.COLLECTION_DATATYPE_NAME))
				.findFirst().orElse(null), PcmUmlClassApplicationTestHelper.COMPOSITE_DATATYPE_NAME_2, 0, -1);
	}
}
