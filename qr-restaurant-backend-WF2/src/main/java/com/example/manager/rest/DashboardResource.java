package com.example.manager.rest;

import com.example.manager.service.DashboardService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import io.smallrye.common.annotation.Blocking;

@Path("/api/manager/dashboard")
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed("MANAGER")
@Blocking
public class DashboardResource {

    @Inject
    DashboardService dashboardService;

    @GET
    @Path("/summary")
    public DashboardSummaryResponse getSummary(
            @QueryParam("period") @DefaultValue("today") String period) {
        return dashboardService.getSummary(period);
    }
}