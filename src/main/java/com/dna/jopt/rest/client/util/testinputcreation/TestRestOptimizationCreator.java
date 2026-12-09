package com.dna.jopt.rest.client.util.testinputcreation;

/*-
 * #%L
 * JOpt Java REST Client Examples
 * %%
 * Copyright (C) 2017 - 2022 DNA Evolutions GmbH
 * %%
 * This file is subject to the terms and conditions defined in file 'LICENSE.md',
 * which is part of this repository.
 * 
 * If not, see <https://www.dna-evolutions.com/agb-conditions-and-terms/>.
 * #L%
 */

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

import com.dna.jopt.rest.client.model.JSONConfig;
import com.dna.jopt.rest.client.model.Node;
import com.dna.jopt.rest.client.model.OptimizationKeySetting;
import com.dna.jopt.rest.client.model.OptimizationOptions;
import com.dna.jopt.rest.client.model.Resource;
import com.dna.jopt.rest.client.model.RestOptimization;

/**
 * Factory for assembling a ready-to-submit {@link com.dna.jopt.rest.client.model.RestOptimization}
 * from lists of {@link com.dna.jopt.rest.client.model.Node}s and
 * {@link com.dna.jopt.rest.client.model.Resource}s.
 *
 * <p>The {@link #defaultTouroptimizerTestInput} methods wire up default optimization options
 * (SA pre-optimization iterations, generation count), a 30-minute timeout, and embed a license
 * key via {@link com.dna.jopt.rest.client.model.OptimizationKeySetting}. The built-in
 * {@link #publicLicenseJSON()} method reads the signed public evaluation license (20 elements,
 * valid until 2028-12-31) from the class path.</p>
 *
 * @see TestElementsCreator
 * @see TestPositionsInput
 */
public class TestRestOptimizationCreator {

    private TestRestOptimizationCreator() {
	// Nothing to do
    }

    private static final String PUBLIC_LICENSE_RESOURCE = "/jopt-public-evaluation-2028.json";

    /**
     * Reads the signed public evaluation license from the class path resource
     * {@code /jopt-public-evaluation-2028.json} (file {@code src/main/resources/jopt-public-evaluation-2028.json}).
     * The license allows up to 20 elements and is valid until 2028-12-31.
     *
     * @return the license as JSON
     * @throws IllegalStateException if the license file is not on the class path
     * @throws UncheckedIOException  if the license file cannot be read
     */
    public static String publicLicenseJSON() {
	try (InputStream in = TestRestOptimizationCreator.class.getResourceAsStream(PUBLIC_LICENSE_RESOURCE)) {
	    if (in == null) {
		throw new IllegalStateException("The public evaluation license " + PUBLIC_LICENSE_RESOURCE
			+ " was not found on the class path. Expected it in src/main/resources.");
	    }
	    return new String(in.readAllBytes(), StandardCharsets.UTF_8);
	} catch (IOException e) {
	    throw new UncheckedIOException("Could not read the public evaluation license " + PUBLIC_LICENSE_RESOURCE, e);
	}
    }

    /*
     *
     * Rest Optimization
     *
     */

    public static RestOptimization defaultTouroptimizerTestInput(List<Node> nodes, List<Resource> ress) {
	return defaultTouroptimizerTestInput(nodes, ress, Optional.empty(), Optional.empty());
    }

    public static RestOptimization defaultTouroptimizerTestInput(List<Node> nodes, List<Resource> ress,
	    Optional<String> jsonLicenseOpt, Optional<OptimizationOptions> optimizationOptionsOpt) {

	RestOptimization myOpti = new RestOptimization();

	myOpti.setIdent("StandardTouroptimizerTestInput");

	// Nodes
	nodes.forEach(myOpti::addNodesItem);

	// Resources
	ress.forEach(myOpti::addResourcesItem);

	// Options
	OptimizationOptions optimizationOptions;

	if (optimizationOptionsOpt.isPresent()) {
	    optimizationOptions = optimizationOptionsOpt.get();
	} else {
	    optimizationOptions = new OptimizationOptions();

	    optimizationOptions.putPropertiesItem("JOpt.Algorithm.PreOptimization.SA.NumIterations", "100000");
	    optimizationOptions.putPropertiesItem("JOptExitCondition.JOptGenerationCount", "10000");
	}

	myOpti.setOptimizationOptions(optimizationOptions);

	//
	JSONConfig extension = new JSONConfig();
	// TourOptimizer refuses a synchronous run that asks for more than its synchronous run time limit
	extension.setTimeOut("PT30M");
	OptimizationKeySetting keySetting = new OptimizationKeySetting();

	String jsonLicense = jsonLicenseOpt.orElseGet(TestRestOptimizationCreator::publicLicenseJSON);

	keySetting.jsonLicense(jsonLicense);
	extension.setKeySetting(keySetting);
	myOpti.setExtension(extension);

	return myOpti;
    }
}
