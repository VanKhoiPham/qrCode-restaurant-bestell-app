package com.example.manager.rest;

import com.example.manager.dto.RevenueSummaryResponse;
import com.example.manager.dto.TopSellingItemResponse;
import com.example.manager.service.RevenueReportService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

import java.time.LocalDate;
import java.util.List;
import io.smallrye.common.annotation.Blocking;

@Path("/api/manager/reports")
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed("MANAGER")
@Blocking
public class ReportResource {

    @Inject
    RevenueReportService revenueReportService;

    @GET
    @Path("/revenue")
    public RevenueSummaryResponse getRevenueSummary(
            @QueryParam("period") @DefaultValue("today") String period,
            @QueryParam("startDate") LocalDate startDate,
            @QueryParam("endDate") LocalDate endDate) {
        return revenueReportService.getRevenueSummary(period, startDate, endDate);
    }

    @GET
    @Path("/top-items")
    public List<TopSellingItemResponse> getTopSellingItems(
            @QueryParam("period") @DefaultValue("today") String period,
            @QueryParam("startDate") LocalDate startDate,
            @QueryParam("endDate") LocalDate endDate,
            @QueryParam("limit") @DefaultValue("10") Integer limit) {
        return revenueReportService.getTopSellingItems(period, startDate, endDate, limit);
    }
}