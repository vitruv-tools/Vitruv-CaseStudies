package tools.vitruv.applications.pcmumlclass.tests;

import java.util.Set;
import java.util.function.Consumer;
import org.eclipse.uml2.uml.Model;
import org.palladiosimulator.pcm.repository.Repository;
import org.palladiosimulator.pcm.repository.RepositoryComponent;
import org.palladiosimulator.pcm.system.System;
import tools.vitruv.framework.testutils.integration.TestViewFactory;
import tools.vitruv.framework.views.CommittableView;
import tools.vitruv.framework.views.View;
import tools.vitruv.framework.views.ViewProvider;

public class PcmUmlClassViewFactory extends TestViewFactory {

	public PcmUmlClassViewFactory(ViewProvider viewProvider) {
		super(viewProvider);
	}

	private View createUmlView() {
		return createViewOfElements("UML", Set.of(Model.class));
	}

	private View createPcmView() {
		return createViewOfElements("PCM packages and components", Set.of(Repository.class, RepositoryComponent.class));
	}

	private View createUmlAndPcmClassesView() {
		return createViewOfElements("UML and PCM components", Set.of(RepositoryComponent.class, Model.class));
	}

	private View createUmlAndPcmPackagesView() {
		return createViewOfElements("UML and PCM packages", Set.of(Repository.class, Model.class));
	}

	private View createUmlAndPcmSystemView() {
		return createViewOfElements("UML and PCM packages", Set.of(System.class, Model.class));
	}

	/**
	 * Changes the UML view containing all UML models as root elements
	 * according to the given modification function.
	 * Records the performed changes, commits the recorded changes, and closes the view afterwards.
	 */
	public void changeUmlView(Consumer<CommittableView> modelModification) throws Exception {
		changeViewRecordingChanges(createUmlView(), modelModification);
	}

	/**
	 * Changes the PCM view containing all PCM packages and classes as root elements
	 * according to the given modification function.
	 * Records the performed changes, commits the recorded changes, and closes the view afterwards.
	 */
	public void changePcmView(Consumer<CommittableView> modelModification) throws Exception {
		changeViewRecordingChanges(createPcmView(), modelModification);
	}

	/**
	 * Validates the UML view containing all UML models by applying the validation function
	 * and closes the view afterwards.
	 */
	public void validateUmlView(Consumer<View> viewValidation) throws Exception {
		validateView(createUmlView(), viewValidation);
	}

	/**
	 * Validates the PCM view containing all packages and classes by applying the validation function
	 * and closes the view afterwards.
	 */
	public void validatePcmView(Consumer<View> viewValidation) throws Exception {
		validateView(createPcmView(), viewValidation);
	}

	/**
	 * Validates the PCM and UML view containing all UML models and PCM classes by applying the
	 * validation function and closes the view afterwards.
	 */
	public void validateUmlAndPcmClassesView(Consumer<View> viewValidation) throws Exception {
		validateView(createUmlAndPcmClassesView(), viewValidation);
	}

	/**
	 * Validates the PCM and UML view containing all UML models and PCM packages by applying the
	 * validation function and closes the view afterwards.
	 */
	public void validateUmlAndPcmPackagesView(Consumer<View> viewValidation) throws Exception {
		validateView(createUmlAndPcmPackagesView(), viewValidation);
	}

	/**
	 * Validates the PCM and UML view containing all UML models and the PCM system by applying the
	 * validation function and closes the view afterwards.
	 */
	public void validateUmlAndPcmSystemView(Consumer<View> viewValidation) throws Exception {
		validateView(createUmlAndPcmSystemView(), viewValidation);
	}
}
