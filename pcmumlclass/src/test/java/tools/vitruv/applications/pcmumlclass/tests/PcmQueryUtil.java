package tools.vitruv.applications.pcmumlclass.tests;

import static edu.kit.ipd.sdq.commons.util.java.lang.IterableUtil.claimOne;

import java.util.Collection;
import org.palladiosimulator.pcm.repository.Repository;
import org.palladiosimulator.pcm.system.System;
import tools.vitruv.framework.views.View;

public final class PcmQueryUtil {

	private PcmQueryUtil() {
	}

	public static Collection<System> getPcmSystem(View view) {
		return view.getRootObjects(System.class);
	}

	public static Collection<Repository> getPcmRepository(View view) {
		return view.getRootObjects(Repository.class);
	}

	public static Repository claimPcmRepository(View view, String packageName) {
		return claimOne(getPcmRepository(view).stream()
				.filter(repository -> repository.getEntityName().equals(packageName)).toList());
	}

	public static System claimPcmSystem(View view) {
		return claimOne(getPcmSystem(view));
	}
}
