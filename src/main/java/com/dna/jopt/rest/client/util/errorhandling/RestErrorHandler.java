package com.dna.jopt.rest.client.util.errorhandling;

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

import java.util.List;
import java.util.function.Function;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.reactivestreams.Publisher;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import com.dna.jopt.rest.client.model.ElementConnection;
import com.dna.jopt.rest.client.model.ErrorResponse;
import com.dna.jopt.rest.client.model.Position;
import com.dna.jopt.rest.client.model.RestOptimization;
import com.dna.jopt.rest.client.model.Solution;
import com.dna.jopt.rest.client.model.Status;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Centralized error-handling functions for reactive REST calls.
 *
 * <p>Each static method returns a {@link java.util.function.Function} suitable for use with
 * {@link reactor.core.publisher.Mono#onErrorResume} or
 * {@link reactor.core.publisher.Flux#onErrorResume}. When a
 * {@link org.springframework.web.reactive.function.client.WebClientResponseException} is caught,
 * the response body is deserialized into the expected model type so that server-side error
 * details (e.g. validation messages) are preserved instead of being lost.</p>
 *
 * <p>Since TourOptimizer 2.1.0 every 4xx and 5xx body is an
 * {@link com.dna.jopt.rest.client.model.ErrorResponse}. Its fields are reported first; the
 * model types below are the fallback for other bodies.</p>
 *
 * <p>Supported model types:</p>
 * <ul>
 *   <li>{@link com.dna.jopt.rest.client.model.RestOptimization} &ndash; TourOptimizer / RoutePlanner results</li>
 *   <li>{@link com.dna.jopt.rest.client.model.Solution} &ndash; solution-only results</li>
 *   <li>{@link com.dna.jopt.rest.client.model.Position} lists &ndash; geocoder results</li>
 *   <li>{@link com.dna.jopt.rest.client.model.ElementConnection} lists &ndash; route planner connections</li>
 *   <li>{@link com.dna.jopt.rest.client.model.Status} &ndash; health-check responses</li>
 * </ul>
 */
public class RestErrorHandler {

    private static final Logger logger = LogManager.getLogger(RestErrorHandler.class);

    private RestErrorHandler() {
	// Nothing to do
    }

    /*
     * GeoCoder
     * 
     */

    public static Function<Throwable, Publisher<Position>> positionListErrorResumer(ObjectMapper mapper) {

	return t -> {

	    logger.warn("Error while processing. " + t.getMessage());
	    System.out.println("Error while processing. " + t.getMessage());

	    if (t instanceof WebClientResponseException) {

		WebClientResponseException we = (WebClientResponseException) t;

		String responseBody = we.getResponseBodyAsString();

		if (reportErrorResponse(mapper, responseBody)) {
		    return Mono.empty();
		}

		try {
		    List<Position> poss = mapper.readValue(responseBody, new TypeReference<List<Position>>() {
		    });

		    return Flux.fromIterable(poss);

		} catch (JsonProcessingException e1) {
		    logger.warn("Non-Skippable error while processing. " + e1.getMessage());
		}

	    }

	    return Mono.empty();
	};

    }

    public static Function<Throwable, Mono<Status>> healthErrorResumer(ObjectMapper mapper) {

	return t -> {

	    logger.warn("Error while processing. " + t.getMessage());
	    System.out.println("Error while processing. " + t.getMessage());

	    if (t instanceof WebClientResponseException) {

		WebClientResponseException we = (WebClientResponseException) t;

		String responseBody = we.getResponseBodyAsString();

		if (reportErrorResponse(mapper, responseBody)) {
		    return Mono.empty();
		}

		try {
		    Status health = mapper.readValue(responseBody, new TypeReference<Status>() {
		    });

		    return Mono.just(health);

		} catch (JsonProcessingException e1) {
		    logger.warn("Non-Skippable error while processing. " + e1.getMessage());
		}

	    }

	    return Mono.empty();
	};

    }

    /*
     * RoutePlanner
     * 
     */

    public static Function<Throwable, Publisher<ElementConnection>> connectionListErrorResumer(ObjectMapper mapper) {

	return t -> {

	    logger.warn("Error while processing. " + t.getMessage());
	    System.out.println("Error while processing. " + t.getMessage());

	    if (t instanceof WebClientResponseException) {

		WebClientResponseException we = (WebClientResponseException) t;

		String responseBody = we.getResponseBodyAsString();

		if (reportErrorResponse(mapper, responseBody)) {
		    return Mono.empty();
		}

		try {
		    List<ElementConnection> cons = mapper.readValue(responseBody,
			    new TypeReference<List<ElementConnection>>() {
			    });

		    return Flux.fromIterable(cons);

		} catch (JsonProcessingException e1) {
		    logger.warn("Non-Skippable error while processing. " + e1.getMessage());
		}

	    }

	    return Mono.empty();
	};

    }

    /*
     * 
     * TourOptimizer, RoutePlanner
     * 
     */
    public static Function<Throwable, Mono<RestOptimization>> restOptimizationErrorResumer(ObjectMapper mapper) {

	return t -> {

	    logger.warn("Error while processing. " + t.getMessage());
	    System.out.println("Error while processing. " + t.getMessage());

	    if (t instanceof WebClientResponseException) {

		WebClientResponseException we = (WebClientResponseException) t;

		String responseBody = we.getResponseBodyAsString();

		if (reportErrorResponse(mapper, responseBody)) {
		    return Mono.empty();
		}

		try {
		    RestOptimization opti = mapper.readValue(responseBody, new TypeReference<RestOptimization>() {
		    });

		    return Mono.just(opti);

		} catch (JsonProcessingException e1) {
		    logger.warn("Non-Skippable error while processing. " + e1.getMessage());
		}

	    }

	    return Mono.empty();
	};

    }

    public static Function<Throwable, Mono<Solution>> solutionErrorResumer(ObjectMapper mapper) {

	return t -> {

	    logger.warn("Error while processing. " + t.getMessage());
	    System.out.println("Error while processing. " + t.getMessage());

	    if (t instanceof WebClientResponseException) {

		WebClientResponseException we = (WebClientResponseException) t;

		String responseBody = we.getResponseBodyAsString();

		if (reportErrorResponse(mapper, responseBody)) {
		    return Mono.empty();
		}

		try {
		    Solution solution = mapper.readValue(responseBody, new TypeReference<Solution>() {
		    });

		    return Mono.just(solution);

		} catch (JsonProcessingException e1) {
		    logger.warn("Non-Skippable error while processing. " + e1.getMessage());
		}

	    }

	    return Mono.empty();
	};

    }

    /**
     * Reads the error body of TourOptimizer 2.1.0 and higher, an
     * {@link com.dna.jopt.rest.client.model.ErrorResponse}, and reports its fields.
     *
     * @param mapper       the mapper of the API client
     * @param responseBody the body of the error response
     * @return true if the body was an ErrorResponse
     */
    private static boolean reportErrorResponse(ObjectMapper mapper, String responseBody) {

	try {
	    ErrorResponse error = mapper.readValue(responseBody, ErrorResponse.class);

	    if (error == null || error.getStatus() == null || error.getMessage() == null) {
		return false;
	    }

	    String report = "Server error " + error.getStatus() + " " + error.getError() + ": " + error.getMessage()
		    + " (reasonCode: " + error.getReasonCode() + ", path: " + error.getPath() + ", requestId: "
		    + error.getRequestId() + ", timestamp: " + error.getTimestamp() + ")";

	    logger.warn(report);
	    System.out.println(report);

	    return true;

	} catch (JsonProcessingException e) {
	    return false;
	}
    }

}
