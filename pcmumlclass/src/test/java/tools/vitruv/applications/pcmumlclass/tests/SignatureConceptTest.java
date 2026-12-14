package tools.vitruv.applications.pcmumlclass.tests;

import edu.kit.ipd.sdq.commons.util.java.Triple;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import org.eclipse.uml2.uml.Interface;
import org.eclipse.uml2.uml.LiteralUnlimitedNatural;
import org.eclipse.uml2.uml.Model;
import org.eclipse.uml2.uml.Operation;
import org.eclipse.uml2.uml.Package;
import org.eclipse.uml2.uml.Parameter;
import org.eclipse.uml2.uml.ParameterDirectionKind;
import org.eclipse.uml2.uml.PrimitiveType;
import org.eclipse.uml2.uml.Type;
import org.junit.jupiter.api.Test;
import org.palladiosimulator.pcm.repository.CollectionDataType;
import org.palladiosimulator.pcm.repository.CompositeDataType;
import org.palladiosimulator.pcm.repository.DataType;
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
import tools.vitruv.applications.pcmumlclass.tests.helper.FluentUMLInterfaceBuilder;
import tools.vitruv.applications.pcmumlclass.tests.helper.FluentUMLPackageBuilder;
import tools.vitruv.applications.testutility.uml.UmlQueryUtil;

/**
 * This test class tests the reactions and routines that are supposed to synchronize a pcm::OperationSignature with its
 * corresponding uml::Operation and the return type of the signature with an uml::Parameter (return parameter) in the uml::Operation.
 * <br><br>
 * Related files: PcmSignature.reactions, UmlSignatureOperation.reactions, UmlReturnAndRegularParameterType.reactions
 */
public class SignatureConceptTest extends PcmUmlClassApplicationTest {

	private static final String TEST_SIGNATURE_NAME = "testSignature";

	private void createRepositoryWithInterface() throws Exception {
		initPCMRepository();

		viewFactory.changePcmView(view -> {
			PcmUmlClassApplicationTestHelper.createOperationInterface(getDefaultPcmRepository(view));
			PcmUmlClassApplicationTestHelper.createCompositeDataType(getDefaultPcmRepository(view));
			CompositeDataType pcmCompositeType_2 = PcmUmlClassApplicationTestHelper
					.createCompositeDataType_2(getDefaultPcmRepository(view));
			PcmUmlClassApplicationTestHelper.createCollectionDataType(getDefaultPcmRepository(view), pcmCompositeType_2);
		});
	}

	private void _testCreateSignatureConceptUML() throws Exception {
		viewFactory.changeUmlView(view -> {
			Interface umlInterface = UmlQueryUtil.claimInterface(getUmlContractsPackage(view),
					PcmUmlClassApplicationTestHelper.INTERFACE_NAME);
			umlInterface.createOwnedOperation(TEST_SIGNATURE_NAME, null, null);
		});

		viewFactory.validatePcmView(view -> {
			OperationInterface pcmInterface = new FluentPCMOperationInterfaceBuilder(
					PcmUmlClassApplicationTestHelper.INTERFACE_NAME).addSignature(TEST_SIGNATURE_NAME, List.of()).build();
			CompositeDataType pcmCompositeDataType1 = new FluentPCMCompositeDataTypeBuilder(
					PcmUmlClassApplicationTestHelper.COMPOSITE_DATATYPE_NAME).build();
			CompositeDataType pcmCompositeDataType2 = new FluentPCMCompositeDataTypeBuilder(
					PcmUmlClassApplicationTestHelper.COMPOSITE_DATATYPE_NAME_2).build();
			CollectionDataType pcmCollectionDataType = new FluentPCMCollectionDataTypeBuilder(
					PcmUmlClassApplicationTestHelper.COLLECTION_DATATYPE_NAME, pcmCompositeDataType2).build();
			Repository expectedPcmRepository = new FluentPCMRepositoryBuilder(PACKAGE_NAME_FIRST_UPPER)
					.addInterface(pcmInterface).addDataType(pcmCompositeDataType1).addDataType(pcmCompositeDataType2)
					.addDataType(pcmCollectionDataType).build();

			assertEqualityOfPcmRepository(getDefaultPcmRepository(view), expectedPcmRepository);
		});
	}

	private void _testReturnTypePropagation_UML(Predicate<Type> umlInterfaceReturnTypeSelector, int lower, int upper,
			Predicate<DataType> pcmInterfaceReturnTypeSelector) throws Exception {
		viewFactory.changeUmlView(view -> {
			Type umlInterfaceReturnType = view.getRootObjects(Model.class).stream()
					.flatMap(model -> allContents(model)).filter(element -> element instanceof Type)
					.map(element -> (Type) element).filter(umlInterfaceReturnTypeSelector).findFirst().orElse(null);

			Interface umlInterface = UmlQueryUtil.claimInterface(getUmlContractsPackage(view),
					PcmUmlClassApplicationTestHelper.INTERFACE_NAME);
			Operation umlOperation = umlInterface.getOwnedOperations().stream().findFirst().orElse(null);
			Parameter umlReturnParameter = umlOperation.getOwnedParameters().stream()
					.filter(param -> param.getDirection() == ParameterDirectionKind.RETURN_LITERAL).findFirst()
					.orElse(null);

			umlReturnParameter.setType(umlInterfaceReturnType);
			umlReturnParameter.setLower(lower);
			umlReturnParameter.setUpper(upper);
		});

		viewFactory.validatePcmView(view -> {
			List<DataType> pcmPrimitiveDataTypes = view.getRootObjects().stream()
					.flatMap(rootObject -> allContents(rootObject))
					.filter(element -> element instanceof PrimitiveDataType).map(element -> (DataType) element).toList();
			CompositeDataType pcmCompositeDataType1 = new FluentPCMCompositeDataTypeBuilder(
					PcmUmlClassApplicationTestHelper.COMPOSITE_DATATYPE_NAME).build();
			CompositeDataType pcmCompositeDataType2 = new FluentPCMCompositeDataTypeBuilder(
					PcmUmlClassApplicationTestHelper.COMPOSITE_DATATYPE_NAME_2).build();
			CollectionDataType pcmCollectionDataType = new FluentPCMCollectionDataTypeBuilder(
					PcmUmlClassApplicationTestHelper.COLLECTION_DATATYPE_NAME, pcmCompositeDataType2).build();
			List<DataType> allPcmTypes = new ArrayList<>(pcmPrimitiveDataTypes);
			allPcmTypes.add(pcmCompositeDataType1);
			allPcmTypes.add(pcmCompositeDataType2);
			allPcmTypes.add(pcmCollectionDataType);
			DataType interfaceReturnType = allPcmTypes.stream().filter(pcmInterfaceReturnTypeSelector).findFirst()
					.orElse(null);
			OperationInterface pcmInterface = new FluentPCMOperationInterfaceBuilder(
					PcmUmlClassApplicationTestHelper.INTERFACE_NAME)
					.addSignatureWithReturnType(TEST_SIGNATURE_NAME, interfaceReturnType, List.of()).build();
			Repository expectedPcmRepository = new FluentPCMRepositoryBuilder(PACKAGE_NAME_FIRST_UPPER)
					.addInterface(pcmInterface).addDataType(pcmCompositeDataType1).addDataType(pcmCompositeDataType2)
					.addDataType(pcmCollectionDataType).build();

			assertEqualityOfPcmRepository(getDefaultPcmRepository(view), expectedPcmRepository);
		});
	}

	@Test
	public void testCreateSignatureConcept_UML_primitiveReturnType() throws Exception {
		createRepositoryWithInterface();

		_testCreateSignatureConceptUML();
		_testReturnTypePropagation_UML(
				type -> type instanceof PrimitiveType && Objects.equals(((PrimitiveType) type).getName(), "Integer"),
				1,
				1,
				dataType -> dataType instanceof PrimitiveDataType
						&& ((PrimitiveDataType) dataType).getType() == PrimitiveTypeEnum.INT);
	}

	@Test
	public void testCreateSignatureConcept_UML_compositeReturnType() throws Exception {
		createRepositoryWithInterface();

		_testCreateSignatureConceptUML();
		_testReturnTypePropagation_UML(
				type -> Objects.equals(type.getName(), PcmUmlClassApplicationTestHelper.COMPOSITE_DATATYPE_NAME),
				1,
				1,
				dataType -> dataType instanceof CompositeDataType
						&& Objects.equals(((CompositeDataType) dataType).getEntityName(),
								PcmUmlClassApplicationTestHelper.COMPOSITE_DATATYPE_NAME));
	}

	@Test
	public void testCreateSignatureConcept_UML_collectionReturnType() throws Exception {
		createRepositoryWithInterface();

		_testCreateSignatureConceptUML();
		// note: a uml type with multiplicities 0 to unlimited is mapped to a collection type with the corresponding pcm type as inner type
		_testReturnTypePropagation_UML(
				type -> Objects.equals(type.getName(), PcmUmlClassApplicationTestHelper.COMPOSITE_DATATYPE_NAME_2), 0,
				LiteralUnlimitedNatural.UNLIMITED,
				dataType -> dataType instanceof CollectionDataType
						&& Objects.equals(((CollectionDataType) dataType).getEntityName(),
								PcmUmlClassApplicationTestHelper.COLLECTION_DATATYPE_NAME));
	}

	private void _testCreateSignatureConcept_PCM_withReturnType(Predicate<DataType> pcmTypeSelector, int lower,
			int upper, Predicate<Type> umlTypeSelector) throws Exception {
		viewFactory.changePcmView(view -> {
			DataType pcmType = view.getRootObjects(Repository.class).stream()
					.flatMap(repository -> repository.getDataTypes__Repository().stream()).filter(pcmTypeSelector)
					.findFirst().orElse(null);

			OperationInterface pcmInterface = PcmUmlClassApplicationTestHelper
					.getPcmOperationInterface(getDefaultPcmRepository(view));
			OperationSignature pcmSignature = RepositoryFactory.eINSTANCE.createOperationSignature();
			pcmSignature.setEntityName(TEST_SIGNATURE_NAME);
			pcmSignature.setReturnType__OperationSignature(pcmType);
			pcmInterface.getSignatures__OperationInterface().add(pcmSignature);
		});

		viewFactory.validateUmlView(view -> {
			Type umlReturnType = view.getRootObjects(Model.class).stream()
					.flatMap(model -> allContents(model)).filter(element -> element instanceof Type)
					.map(element -> (Type) element).filter(umlTypeSelector).findFirst().orElse(null);
			Interface expectedInterface = new FluentUMLInterfaceBuilder(PcmUmlClassApplicationTestHelper.INTERFACE_NAME)
					.addOperation(TEST_SIGNATURE_NAME, new Triple<>(umlReturnType, lower, upper), List.of()).build();
			Package expectedContractsPackage = new FluentUMLPackageBuilder(CONTRACTS_PACKAGE)
					.addPackagedElement(expectedInterface).build();
			assertEqualityAndContainmentOfUmlPackage(getDefaultUmlModel(view),
					String.join(".", PACKAGE_NAME, CONTRACTS_PACKAGE), expectedContractsPackage);
		});
	}

	@Test
	public void testCreateSignatureConcept_PCM_primitiveReturnType() throws Exception {
		createRepositoryWithInterface();
		_testCreateSignatureConcept_PCM_withReturnType(
				dataType -> dataType instanceof PrimitiveDataType
						&& ((PrimitiveDataType) dataType).getType() == PrimitiveTypeEnum.INT,
				1, 1, type -> Objects.equals(type.getName(), "Integer"));
	}

	@Test
	public void testCreateSignatureConcept_PCM_compositeReturnType() throws Exception {
		createRepositoryWithInterface();

		_testCreateSignatureConcept_PCM_withReturnType(
				dataType -> dataType instanceof CompositeDataType
						&& Objects.equals(((CompositeDataType) dataType).getEntityName(),
								PcmUmlClassApplicationTestHelper.COMPOSITE_DATATYPE_NAME),
				1, 1, type -> Objects.equals(type.getName(), PcmUmlClassApplicationTestHelper.COMPOSITE_DATATYPE_NAME));
	}

	@Test
	public void testCreateSignatureConcept_PCM_collectionReturnType() throws Exception {
		createRepositoryWithInterface();
		// note: a pcm collectionType is mapped to it's inner type with multiplicities from 0 to UNLIMITED
		_testCreateSignatureConcept_PCM_withReturnType(
				dataType -> dataType instanceof CollectionDataType
						&& Objects.equals(((CollectionDataType) dataType).getEntityName(),
								PcmUmlClassApplicationTestHelper.COLLECTION_DATATYPE_NAME),
				0,
				LiteralUnlimitedNatural.UNLIMITED,
				type -> Objects.equals(type.getName(), PcmUmlClassApplicationTestHelper.COMPOSITE_DATATYPE_NAME_2));
	}
}
