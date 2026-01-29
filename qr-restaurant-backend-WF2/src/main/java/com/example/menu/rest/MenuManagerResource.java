package com.example.menu.rest;

import com.example.menu.model.MenuItem;
import com.example.menu.service.MenuService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;
import io.smallrye.common.annotation.Blocking;

@Path("/api/manager/menu")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed("MANAGER")
@Blocking
public class MenuManagerResource {

    @Inject
    MenuService menuService;

    @GET
    public List<MenuItemManagerResponse> getAllMenuItems(
            @QueryParam("category") String category,
            @QueryParam("active") Boolean active) {
        return menuService.listAll(category, active)
                .stream()
                .map(MenuItemManagerResponse::from)
                .toList();
    }

    @GET
    @Path("/{id}")
    public MenuItemManagerResponse getMenuItem(@PathParam("id") Long id) {
        MenuItem item = menuService.findById(id);
        return MenuItemManagerResponse.from(item);
    }

    @POST
    @Transactional
    public Response createMenuItem(@Valid CreateMenuItemRequest request) {
        MenuItem created = menuService.create(request);
        return Response.status(Response.Status.CREATED)
                .entity(MenuItemManagerResponse.from(created))
                .build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public MenuItemManagerResponse updateMenuItem(
            @PathParam("id") Long id,
            @Valid UpdateMenuItemRequest request) {
        MenuItem updated = menuService.update(id, request);
        return MenuItemManagerResponse.from(updated);
    }

    @PATCH
    @Path("/{id}/status")
    @Transactional
    public MenuItemManagerResponse toggleStatus(
            @PathParam("id") Long id,
            @Valid ToggleStatusRequest request) {
        MenuItem updated = menuService.toggleStatus(id, request.active);
        return MenuItemManagerResponse.from(updated);
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public Response deleteMenuItem(@PathParam("id") Long id) {
        menuService.softDelete(id);
        return Response.noContent().build();
    }
}