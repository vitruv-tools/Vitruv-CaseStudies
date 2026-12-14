package tools.vitruv.applications.pcmumlclass.tests;

import static edu.kit.ipd.sdq.commons.util.java.lang.IterableUtil.claimOne;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static tools.vitruv.applications.pcmumlclass.tests.PcmUmlClassApplicationTestHelper.toFirstLower;
import static tools.vitruv.applications.pcmumlclass.tests.PcmUmlClassApplicationTestHelper.toFirstUpper;
import static tools.vitruv.applications.util.temporary.uml.UmlClassifierAndPackageUtil.getUmlParentNamespaceAsStringList;

import java.util.List;
import java.util.Objects;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.uml2.uml.Package;
import org.eclipse.uml2.uml.PackageableElement;
import org.palladiosimulator.pcm.repository.Repository;
import org.palladiosimulator.pcm.repository.RepositoryComponent;
import org.palladiosimulator.pcm.system.System;
import tools.vitruv.applications.pcmumlclass.DefaultLiterals;

public final class PcmUmlElementEqualityValidation {

	private PcmUmlElementEqualityValidation() {
	}

	public static void assertElementsEqual(Package uPackage, System sysPackage) {
		assertEquals(toFirstUpper(uPackage.getName()), sysPackage.getEntityName(), "Package names must be equal");
		assertTrue(getUmlParentNamespaceAsStringList(uPackage).isEmpty(), "There should be no UML parent package");
		assertNull(sysPackage.eContainer(), "There should be no PCM parent package");
	}

	public static void assertElementsEqual(Package uPackage, Repository repoPackage) {
		assertEquals(toFirstUpper(uPackage.getName()), repoPackage.getEntityName(), "Package names must be equal");

		if (getUmlParentNamespaceAsStringList(uPackage).isEmpty()) {
			assertNull(repoPackage.eContainer(), "Container namespaces must be null");
		} else {
			assertEquals(getUmlParentNamespaceAsStringList(uPackage), repoPackage.eContainer().toString(),
					"Container namespaces names must be equal");
		}

		// repo package is not supposed to contain the following packages, relation is implicit in pcm
		assertTrue(containsElementNamed(uPackage, DefaultLiterals.CONTRACTS_PACKAGE_NAME),
				"uml model is incomplete, contracts missing");
		assertTrue(containsElementNamed(uPackage, DefaultLiterals.DATATYPES_PACKAGE_NAME),
				"uml model is incomplete, data types missing");

		PackageableElement contractsPackage = findElementNamed(uPackage, DefaultLiterals.CONTRACTS_PACKAGE_NAME);
		if (!contractsPackage.getOwnedElements().isEmpty() || !repoPackage.getInterfaces__Repository().isEmpty()) {
			assertInterfacesEqual(contractsPackage.eContents(), repoPackage.getInterfaces__Repository());
		}

		if (!repoPackage.getComponents__Repository().isEmpty() || hasImplementationPackages(uPackage)) {
			assertComponentsEqual(uPackage.getNestedPackages().stream()
					.filter(nestedPackage -> nestedPackage.allOwnedElements().stream()
							.anyMatch(element -> element.toString().contains(DefaultLiterals.IMPLEMENTATION_SUFFIX)))
					.toList(), repoPackage.getComponents__Repository());
		}
	}

	private static boolean hasImplementationPackages(Package uPackage) {
		return uPackage.getNestedPackages().stream().anyMatch(nestedPackage -> nestedPackage.getOwnedMembers().stream()
				.anyMatch(member -> member.getName().contains(DefaultLiterals.IMPLEMENTATION_SUFFIX)));
	}

	private static void assertInterfacesEqual(List<EObject> umlContractElements,
			List<org.palladiosimulator.pcm.repository.Interface> pcmInterfaces) {
		assertEquals(umlContractElements.size(), pcmInterfaces.size());
		List<org.eclipse.uml2.uml.Interface> umlContracts = umlContractElements.stream()
				.map(org.eclipse.uml2.uml.Interface.class::cast).toList();

		for (org.eclipse.uml2.uml.Interface umlInterface : umlContracts) {
			assertTrue(pcmInterfaces.stream().anyMatch(
					pcmInterface -> pcmInterface.getEntityName().equals(umlInterface.getName())),
					"UML contracts incomplete");
		}
		for (org.palladiosimulator.pcm.repository.Interface pcmInterface : pcmInterfaces) {
			assertTrue(umlContracts.stream().anyMatch(
					umlInterface -> umlInterface.getName().equals(pcmInterface.getEntityName())),
					"PCM interfaces incomplete");
		}
	}

	public static void assertComponentsEqual(List<Package> umlComponents, List<RepositoryComponent> pcmComponents) {
		assertEquals(umlComponents.size(), pcmComponents.size());

		for (RepositoryComponent pcmComponent : pcmComponents) {
			assertTrue(umlComponents.stream()
					.anyMatch(umlComponent -> umlComponent.getName().equals(toFirstLower(pcmComponent.getEntityName()))));

			// contains a class with implementation
			Package umlComponent = claimOne(umlComponents.stream()
					.filter(component -> component.getName().equals(toFirstLower(pcmComponent.getEntityName())))
					.toList());
			assertTrue(umlComponent.getMembers().stream()
					.anyMatch(member -> member.getName().startsWith(pcmComponent.getEntityName())));
		}

		for (Package umlComponent : umlComponents) {
			assertTrue(pcmComponents.stream().anyMatch(
					pcmComponent -> pcmComponent.getEntityName().equals(toFirstUpper(umlComponent.getName()))));
		}
	}

	private static boolean containsElementNamed(Package uPackage, String name) {
		return uPackage.getPackagedElements().stream().anyMatch(element -> Objects.equals(element.getName(), name));
	}

	private static PackageableElement findElementNamed(Package uPackage, String name) {
		return uPackage.getPackagedElements().stream().filter(element -> Objects.equals(element.getName(), name))
				.findFirst().orElse(null);
	}
}
