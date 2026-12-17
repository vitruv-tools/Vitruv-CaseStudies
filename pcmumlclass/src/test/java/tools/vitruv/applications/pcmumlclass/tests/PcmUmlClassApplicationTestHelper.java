package tools.vitruv.applications.pcmumlclass.tests;

import static edu.kit.ipd.sdq.commons.util.java.lang.IterableUtil.claimOne;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import org.eclipse.uml2.uml.Model;
import org.palladiosimulator.pcm.core.entity.NamedElement;
import org.palladiosimulator.pcm.repository.CollectionDataType;
import org.palladiosimulator.pcm.repository.CompositeComponent;
import org.palladiosimulator.pcm.repository.CompositeDataType;
import org.palladiosimulator.pcm.repository.DataType;
import org.palladiosimulator.pcm.repository.OperationInterface;
import org.palladiosimulator.pcm.repository.OperationSignature;
import org.palladiosimulator.pcm.repository.PrimitiveDataType;
import org.palladiosimulator.pcm.repository.PrimitiveTypeEnum;
import org.palladiosimulator.pcm.repository.Repository;
import org.palladiosimulator.pcm.repository.RepositoryFactory;
import tools.vitruv.applications.pcmumlclass.DefaultLiterals;

public final class PcmUmlClassApplicationTestHelper {
	public static final String REPOSITORY_NAME = "TestRepository";

	public static final String IMPL_SUFFIX = "Impl";

	public static final String COMPONENT_NAME_USC = "TestComponent";
	public static final String COMPONENT_NAME_LSC = "testComponent";
	public static final String COMPONENT_NAME_2_USC = "TestComponent_2";
	public static final String COMPONENT_NAME_2_LSC = "testComponent_2";

	public static final String COMPOSITE_DATATYPE_NAME = "TestCompositeType";
	public static final String COMPOSITE_DATATYPE_NAME_2 = "TestCompositeType_2";
	public static final String COLLECTION_DATATYPE_NAME = "TestCollectionType";

	public static final String INTERFACE_NAME = "TestInterface";
	public static final String SIGNATURE_NAME = "testSignature";

	public static final String PCM_MODEL_FILE = "model/Repository.repository";
	public static final String UML_MODEL_FILE = DefaultLiterals.MODEL_DIRECTORY + "/"
			+ DefaultLiterals.UML_MODEL_FILE_NAME + DefaultLiterals.UML_EXTENSION;

	private PcmUmlClassApplicationTestHelper() {
	}

	// --- PCM model creators ---
	public static CompositeComponent createComponent(Repository pcmRepository) {
		return createComponent(pcmRepository, COMPONENT_NAME_USC);
	}

	public static CompositeComponent createComponent_2(Repository pcmRepository) {
		return createComponent(pcmRepository, COMPONENT_NAME_2_USC);
	}

	public static CompositeDataType createCompositeDataType(Repository pcmRepository) {
		return createCompositeDataType(pcmRepository, COMPOSITE_DATATYPE_NAME);
	}

	public static CompositeDataType createCompositeDataType_2(Repository pcmRepository) {
		return createCompositeDataType(pcmRepository, COMPOSITE_DATATYPE_NAME_2);
	}

	public static CollectionDataType createCollectionDataType(Repository pcmRepository, DataType innerType) {
		CollectionDataType pcmCollectionType = RepositoryFactory.eINSTANCE.createCollectionDataType();
		pcmCollectionType.setEntityName(COLLECTION_DATATYPE_NAME);
		pcmCollectionType.setInnerType_CollectionDataType(innerType);
		pcmRepository.getDataTypes__Repository().add(pcmCollectionType);
		return pcmCollectionType;
	}

	public static OperationInterface createOperationInterface(Repository pcmRepository) {
		OperationInterface pcmInterface = RepositoryFactory.eINSTANCE.createOperationInterface();
		pcmInterface.setEntityName(INTERFACE_NAME);
		pcmRepository.getInterfaces__Repository().add(pcmInterface);
		return pcmInterface;
	}

	public static OperationSignature createOperationSignature(OperationInterface pcmInterface) {
		OperationSignature pcmSignature = RepositoryFactory.eINSTANCE.createOperationSignature();
		pcmSignature.setEntityName(SIGNATURE_NAME);
		pcmInterface.getSignatures__OperationInterface().add(pcmSignature);
		return pcmSignature;
	}

	public static PrimitiveDataType createPrimitiveDataType(PrimitiveTypeEnum primitiveType) {
		PrimitiveDataType dataType = RepositoryFactory.eINSTANCE.createPrimitiveDataType();
		dataType.setType(primitiveType);
		return dataType;
	}

	// --- PCM model queries ---
	public static CompositeComponent getPcmComponent(Repository pcmRepository) {
		return getPcmComponent(pcmRepository, COMPONENT_NAME_USC);
	}

	public static CompositeComponent getPcmComponent_2(Repository pcmRepository) {
		return getPcmComponent(pcmRepository, COMPONENT_NAME_2_USC);
	}

	public static CompositeDataType getPcmCompositeDataType(Repository pcmRepository) {
		return getPcmCompositeDataType(pcmRepository, COMPOSITE_DATATYPE_NAME);
	}

	public static CompositeDataType getPcmCompositeDataType_2(Repository pcmRepository) {
		return getPcmCompositeDataType(pcmRepository, COMPOSITE_DATATYPE_NAME_2);
	}

	public static CollectionDataType getPcmCollectionDataType(Repository pcmRepository) {
		return findFirstNamed(pcmRepository.getDataTypes__Repository(), CollectionDataType.class,
				COLLECTION_DATATYPE_NAME);
	}

	public static OperationInterface getPcmOperationInterface(Repository pcmRepository) {
		return findFirstNamed(pcmRepository.getInterfaces__Repository(), OperationInterface.class, INTERFACE_NAME);
	}

	public static OperationSignature getPcmOperationSignature(OperationInterface pcmInterface) {
		return findFirstNamed(pcmInterface.getSignatures__OperationInterface(), OperationSignature.class,
				SIGNATURE_NAME);
	}

	// --- generic PCM creators ---
	private static CompositeComponent createComponent(Repository pcmRepository, String componentName) {
		CompositeComponent pcmComponent = RepositoryFactory.eINSTANCE.createCompositeComponent();
		pcmComponent.setEntityName(componentName);
		pcmRepository.getComponents__Repository().add(pcmComponent);
		return pcmComponent;
	}

	private static CompositeDataType createCompositeDataType(Repository pcmRepository, String name) {
		CompositeDataType pcmCompositeDataType = RepositoryFactory.eINSTANCE.createCompositeDataType();
		pcmCompositeDataType.setEntityName(name);
		pcmRepository.getDataTypes__Repository().add(pcmCompositeDataType);
		return pcmCompositeDataType;
	}

	// --- generic PCM queries ---
	private static CompositeComponent getPcmComponent(Repository pcmRepository, String componentName) {
		return findFirstNamed(pcmRepository.getComponents__Repository(), CompositeComponent.class, componentName);
	}

	private static CompositeDataType getPcmCompositeDataType(Repository pcmRepository, String dataTypeName) {
		return findFirstNamed(pcmRepository.getDataTypes__Repository(), CompositeDataType.class, dataTypeName);
	}

	private static <T extends NamedElement> T findFirstNamed(Collection<?> elements, Class<T> type,
			String entityName) {
		return elements.stream().filter(type::isInstance).map(type::cast)
				.filter(element -> Objects.equals(element.getEntityName(), entityName)).findFirst().orElse(null);
	}

	// --- string helpers, same results as the StringExtensions used by the reactions ---
	public static String toFirstUpper(String string) {
		if (string == null || string.isEmpty() || Character.isUpperCase(string.charAt(0))) {
			return string;
		}
		return string.substring(0, 1).toUpperCase() + string.substring(1);
	}

	public static String toFirstLower(String string) {
		if (string == null || string.isEmpty() || Character.isLowerCase(string.charAt(0))) {
			return string;
		}
		return string.substring(0, 1).toLowerCase() + string.substring(1);
	}

	// --- UML queries ---
	public static org.eclipse.uml2.uml.Class claimClass(Model model, String className) {
		List<org.eclipse.uml2.uml.Class> classes = new ArrayList<>();
		model.eAllContents().forEachRemaining(element -> {
			if (element instanceof org.eclipse.uml2.uml.Class umlClass
					&& Objects.equals(umlClass.getName(), className)) {
				classes.add(umlClass);
			}
		});
		return claimOne(classes);
	}
}
