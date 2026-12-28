package com.akashdebnath.api.client;

import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;

/** Fails any call slower than the budget, naming the request so the report says exactly what was slow. */
public final class ResponseTimeFilter implements Filter {

    private final long budgetMs;

    public ResponseTimeFilter(long budgetMs) {
        this.budgetMs = budgetMs;
    }

    @Override
    public Response filter(FilterableRequestSpecification request, FilterableResponseSpecification response,
                           FilterContext context) {
        Response result = context.next(request, response);
        long took = result.getTime();
        if (took > budgetMs) {
            throw new AssertionError("%s %s took %d ms, over the %d ms budget"
                    .formatted(request.getMethod(), request.getURI(), took, budgetMs));
        }
        return result;
    }
}
