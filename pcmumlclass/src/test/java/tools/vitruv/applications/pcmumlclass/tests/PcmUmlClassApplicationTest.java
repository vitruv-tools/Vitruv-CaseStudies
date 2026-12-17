package tools.vitruv.applications.pcmumlclass.tests;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static tools.vitruv.applications.pcmumlclass.tests.PcmQueryUtil.claimPcmRepository;
import static tools.vitruv.applications.testutility.uml.UmlQueryUtil.claimPackage;
import static tools.vitruv.applications.testutility.uml.UmlQueryUtil.claimUmlModel;
import static tools.vitruv.change.testutils.matchers.ModelMatchers.isNoResource;
import static tools.vitruv.change.testutils.matchers.ModelMatchers.isResource;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Stream;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.uml2.uml.Model;
import org.eclipse.uml2.uml.Package;
import org.eclipse.uml2.uml.UMLFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.palladiosimulator.pcm.repository.Repository;
import org.palladiosimulator.pcm.repository.RepositoryFactory;
import org.palladiosimulator.pcm.system.System;
import org.palladiosimulator.pcm.system.SystemFactory;
import tools.vitruv.applications.pcmumlclass.CombinedPcmToUmlClassReactionsChangePropagationSpecification;
import tools.vitruv.applications.pcmumlclass.CombinedUmlClassToPcmReactionsChangePropagationSpecification;
import tools.vitruv.applications.pcmumlclass.DefaultLiterals;
import tools.vitruv.applications.pcmumlclass.tests.helper.PcmModelEqualityHelper;
import tools.vitruv.applications.testutility.uml.UmlQueryUtil;
import tools.vitruv.change.propagation.ChangePropagationSpecification;
import tools.vitruv.change.testutils.RegisterMetamodelsInStandalone;
import tools.vitruv.change.testutils.printing.DefaultModelPrinter;
import tools.vitruv.change.testutils.printing.DefaultPrintIdProvider;
import tools.vitruv.change.testutils.printing.DefaultPrintTarget;
import tools.vitruv.framework.testutils.integration.ViewBasedVitruvApplicationTest;
import tools.vitruv.framework.views.View;

@ExtendWith(RegisterMetamodelsInStandalone.class)
public abstract class PcmUmlClassApplicationTest extends ViewBasedVitruvApplicationTest {

	protected static final String UML_MODEL_FILE_EXTENSION = "uml";
	protected static final String UML_MODEL_NAME = "model";
	protected static final String UML_MODEL_FOLDER_NAME = "model";

	protected static final String PCM_REPOSITORY_FILE_EXTENSION = "repository";
	protected static final String PCM_SYSTEM_FILE_EXTENSION = "system";
	protected static final String PCM_MODEL_FOLDER_NAME = "pcm";

	protected static final String PACKAGE_NAME = "rootpackage";
	protected static final String PACKAGE_NAME_FIRST_UPPER = "Rootpackage";
	protected static final String CONTRACTS_PACKAGE = "contracts";
	protected static final String DATATYPES_PACKAGE = "datatypes";

	public static final String PCM_MODEL_FILE = "model/Repository.repository";
	public static final String PCM_MODEL_SYSTEM_FILE = "model/System.system";
	public static final String UML_MODEL_FILE = DefaultLiterals.MODEL_DIRECTORY + "/"
			+ DefaultLiterals.UML_MODEL_FILE_NAME + DefaultLiterals.UML_EXTENSION;

	protected PcmUmlClassViewFactory viewFactory;

	@Override
	protected Iterable<ChangePropagationSpecification> getChangePropagationSpecifications() {
		return List.of(new CombinedPcmToUmlClassReactionsChangePropagationSpecification(),
				new CombinedUmlClassToPcmReactionsChangePropagationSpecification());
	}

	@BeforeEach
	public void setup() throws Exception {
		viewFactory = new PcmUmlClassViewFactory(getVirtualModel());
		createUmlModel(model -> model.setName(UML_MODEL_NAME));
	}

	protected void createAndRegisterRoot(View view, EObject rootObject, URI persistenceUri) {
		view.registerRoot(rootObject, persistenceUri);
	}

	protected Path getPcmProjectModelPath(String modelName, String modelFileExtension) {
		return Path.of(PCM_MODEL_FOLDER_NAME).resolve(modelName + "." + modelFileExtension);
	}

	protected Path getUmlProjectModelPath(String modelName) {
		return Path.of(UML_MODEL_FOLDER_NAME).resolve(modelName + "." + UML_MODEL_FILE_EXTENSION);
	}

	public void initUMLModel() throws Exception {
		getUserInteraction().addNextSingleSelection(DefaultLiterals.USER_DISAMBIGUATE_REPOSITORY_SYSTEM__REPOSITORY);
		getUserInteraction().addNextTextInput(PcmUmlClassApplicationTestHelper.PCM_MODEL_FILE);
		createUmlRootPackage(PACKAGE_NAME);
	}

	public void initPCMRepository() throws Exception {
		getUserInteraction().addNextTextInput(PcmUmlClassApplicationTestHelper.UML_MODEL_FILE);
		createRepository(PACKAGE_NAME_FIRST_UPPER);
	}

	// --- UML creators ---
	protected void createUmlModel(Consumer<Model> modelInitialization) throws Exception {
		viewFactory.changeUmlView(view -> {
			Model umlModel = UMLFactory.eINSTANCE.createModel();
			modelInitialization.accept(umlModel);
			createAndRegisterRoot(view, umlModel, getUri(getUmlProjectModelPath(UML_MODEL_NAME)));
		});
	}

	protected void createUmlRootPackage(String packageName) throws Exception {
		viewFactory.changeUmlView(view -> {
			Package umlPackage = UMLFactory.eINSTANCE.createPackage();
			umlPackage.setName(packageName);
			getDefaultUmlModel(view).getPackagedElements().add(umlPackage);
		});
	}

	// --- PCM creators ---
	protected void createRepository(String repositoryName) throws Exception {
		viewFactory.changePcmView(view -> {
			Repository repository = RepositoryFactory.eINSTANCE.createRepository();
			repository.setEntityName(repositoryName);
			view.registerRoot(repository,
					getUri(getPcmProjectModelPath(repository.getEntityName(), PCM_REPOSITORY_FILE_EXTENSION)));
		});
	}

	protected void createSystem(String systemName) throws Exception {
		viewFactory.changePcmView(view -> {
			System system = SystemFactory.eINSTANCE.createSystem();
			system.setEntityName(systemName);
			view.registerRoot(system, getUri(getPcmProjectModelPath(system.getEntityName(), PCM_SYSTEM_FILE_EXTENSION)));
		});
	}

	// --- UML model queries ---
	protected Model getDefaultUmlModel(View view) {
		return claimUmlModel(view, UML_MODEL_NAME);
	}

	protected Package getUmlRootPackage(View view) {
		return claimPackage(getDefaultUmlModel(view), PACKAGE_NAME);
	}

	protected Package getUmlContractsPackage(View view) {
		return findNestedPackage(findNestedPackage(getDefaultUmlModel(view), PACKAGE_NAME), CONTRACTS_PACKAGE);
	}

	protected Package getUmlDatatypesPackage(View view) {
		return findNestedPackage(findNestedPackage(getDefaultUmlModel(view), PACKAGE_NAME), DATATYPES_PACKAGE);
	}

	private static Package findNestedPackage(Package parentPackage, String packageName) {
		return parentPackage.getNestedPackages().stream()
				.filter(nestedPackage -> nestedPackage.getName().equals(packageName)).findFirst().orElse(null);
	}

	// --- PCM model queries
	protected Repository getDefaultPcmRepository(View view) {
		return claimPcmRepository(view, PACKAGE_NAME_FIRST_UPPER);
	}

	// --- generic model queries ---
	/**
	 * Returns all direct and indirect contents of the given object, in the order of {@link EObject#eAllContents()}.
	 */
	protected static Stream<EObject> allContents(EObject root) {
		List<EObject> contents = new ArrayList<>();
		root.eAllContents().forEachRemaining(contents::add);
		return contents.stream();
	}

	// --- assertions ---
	protected void assertEqualityAndContainmentOfUmlModel(Model actualModel, Model expectedModel) {
		assertTrue(new EcoreUtil.EqualityHelper().equals(actualModel, expectedModel),
				modelComparisonErrorMessage(expectedModel, actualModel));
	}

	protected void assertEqualityAndContainmentOfUmlPackage(Model model, String packageName,
			Package expectedPackage) {
		Package currentPackage = model;
		for (String fragment : packageName.split("\\.")) {
			currentPackage = UmlQueryUtil.claimPackageableElement(currentPackage, Package.class, fragment);
		}
		Package matchedPackage = currentPackage;

		assertTrue(new EcoreUtil.EqualityHelper().equals(matchedPackage, expectedPackage),
				modelComparisonErrorMessage(expectedPackage, matchedPackage));
	}

	protected void assertEqualityOfPcmRepository(Repository repository, Repository expectedRepository) {
		PcmModelEqualityHelper equalityHelper = new PcmModelEqualityHelper();
		assertTrue(equalityHelper.equals(repository, expectedRepository),
				modelComparisonErrorMessage(expectedRepository, repository));
	}

	protected void assertEqualityOfPcmSystem(System system, System expectedSystem) {
		PcmModelEqualityHelper equalityHelper = new PcmModelEqualityHelper();
		assertTrue(equalityHelper.equals(system, expectedSystem), modelComparisonErrorMessage(expectedSystem, system));
	}

	protected String modelComparisonErrorMessage(EObject expected, EObject actual) {
		DefaultPrintTarget printTarget = new DefaultPrintTarget();
		DefaultPrintIdProvider printIdProvider = new DefaultPrintIdProvider();
		DefaultModelPrinter modelPrinter = new DefaultModelPrinter();

		printTarget.print("Expected actual model to equal expected model.");
		printTarget.newLine();
		printTarget.print("Actual:");
		printTarget.newLine();
		modelPrinter.printObject(printTarget, printIdProvider, actual);

		printTarget.newLine();
		printTarget.print("Expected:");
		printTarget.newLine();
		modelPrinter.printObject(printTarget, printIdProvider, expected);

		return printTarget.toString();
	}

	protected void assertModelExists(String modelPath) {
		URI modelUri = getUri(Path.of(modelPath));
		assertThat(modelUri, isResource());
	}

	protected void assertModelNotExists(String modelPath) {
		URI modelUri = getUri(Path.of(modelPath));
		assertThat(modelUri, isNoResource());
	}
}
