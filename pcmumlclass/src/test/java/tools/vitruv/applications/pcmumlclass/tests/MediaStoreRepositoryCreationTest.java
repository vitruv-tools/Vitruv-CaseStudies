package tools.vitruv.applications.pcmumlclass.tests;

import static edu.kit.ipd.sdq.commons.util.org.eclipse.emf.ecore.resource.ResourceSetUtil.withGlobalFactories;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.nio.file.Path;
import java.util.List;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.resource.impl.ResourceSetImpl;
import org.eclipse.uml2.uml.Model;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.palladiosimulator.pcm.repository.Repository;
import tools.vitruv.applications.pcmumlclass.DefaultLiterals;

/**
 * Model creation tests, to test the set of transformations as a whole.
 * The tests mainly try to validate if the transformations terminate. To see if the results are correct manual verification of the output is necessary.
 */
public class MediaStoreRepositoryCreationTest extends PcmUmlClassApplicationTest {
	// all SEFFs removed because the TUID-generator failed for ResourceDemandParameters
	private static final String PCM_MEDIA_STORE_REPOSITORY_PATH = "src/test/resources/model/ms_noSEFF.repository";
	private static final String UML_MEDIA_STORE_REPOSITORY_PATH = "src/test/resources/model/ms_repository_noSEFF_unedited.uml";

	private static final String UML_GENERATED_MEDIA_STORE_MODEL_PATH = "model-gen/ms_repository.uml";
	private static final String PCM_GENERATED_MEDIA_STORE_MODEL_PATH = "model-gen/ms_repository.repository";

	@BeforeEach
	@Override
	public void setup() {
		viewFactory = new PcmUmlClassViewFactory(getVirtualModel());
	}

	@Test
	public void testMediaStoreRepositoryCreation_PCM2UML() throws Exception {
		Repository pcmMsRepository = loadPcmMsRepository();
		simulateRepositoryInsertion_PCM(pcmMsRepository, PCM_GENERATED_MEDIA_STORE_MODEL_PATH,
				UML_GENERATED_MEDIA_STORE_MODEL_PATH);

		assertModelExists(PCM_GENERATED_MEDIA_STORE_MODEL_PATH);
		assertModelExists(UML_GENERATED_MEDIA_STORE_MODEL_PATH);
	}

	@Test
	@Disabled
	// Previous implementations simulateRepositoryInsertion_UML relied on stepwise simulation of the insertion of the model.
	// As stepwise simulation isn't the target state and heavily depends on details of the reactions it has been removed.
	// This test case is disabled as the current implementation can't handle a complete insertion at once.
	public void testMediaStoreRepositoryCreation_UML2PCM() throws Exception {
		Model umlMsModel = loadUmlMsModel();

		simulateRepositoryInsertion_UML(umlMsModel, UML_GENERATED_MEDIA_STORE_MODEL_PATH,
				PCM_GENERATED_MEDIA_STORE_MODEL_PATH);

		assertModelExists(PCM_GENERATED_MEDIA_STORE_MODEL_PATH);
		assertModelExists(UML_GENERATED_MEDIA_STORE_MODEL_PATH);
	}

	// --- helper ---

	private static Resource loadResource(URI uri) {
		ResourceSet resourceSet = withGlobalFactories(new ResourceSetImpl());
		return resourceSet.getResource(uri, true);
	}

	private static <T extends EObject> T from(Class<T> clazz, Resource resource) {
		return clazz.cast(resource.getContents().get(0));
	}

	private static Repository loadPcmMsRepository() {
		URI uri = URI.createURI(PCM_MEDIA_STORE_REPOSITORY_PATH);
		Resource pcmMsRepositoryResource = loadResource(uri);
		assertNotNull(pcmMsRepositoryResource);
		Repository pcmMsRepository = from(Repository.class, pcmMsRepositoryResource);
		assertNotNull(pcmMsRepository);
		return pcmMsRepository;
	}

	private static Model loadUmlMsModel() {
		URI uri = URI.createURI(UML_MEDIA_STORE_REPOSITORY_PATH);
		Resource umlMsRepositoryResource = loadResource(uri);
		assertNotNull(umlMsRepositoryResource);
		List<EObject> umlMsRepositoryContents = umlMsRepositoryResource.getContents();
		Model umlMsModel = (Model) (umlMsRepositoryContents.isEmpty() ? null : umlMsRepositoryContents.get(0));
		return umlMsModel;
	}

	protected void simulateRepositoryInsertion_PCM(Repository originalRepository, String pcmOutputPath,
			String umlOutputPath) throws Exception {

		viewFactory.changePcmView(view -> {
			getUserInteraction().addNextTextInput(umlOutputPath); // answers where to save the corresponding .uml model
			view.registerRoot(originalRepository, getUri(Path.of(pcmOutputPath)));
		});
	}

	protected void simulateRepositoryInsertion_UML(Model originalRepositoryModel, String umlOutputPath,
			String pcmOutputPath) throws Exception {
		viewFactory.changeUmlView(view -> {
			getUserInteraction().addNextSingleSelection(DefaultLiterals.USER_DISAMBIGUATE_REPOSITORY_SYSTEM__REPOSITORY);
			getUserInteraction().addNextTextInput(pcmOutputPath);
			for (int i = 0; i < 20; i++) {
				getUserInteraction().addNextSingleSelection(
						DefaultLiterals.USER_DISAMBIGUATE_REPOSITORYCOMPONENT_TYPE__BASIC_COMPONENT);
			}
			createAndRegisterRoot(view, originalRepositoryModel, getUri(Path.of(umlOutputPath)));
		});
	}
}
