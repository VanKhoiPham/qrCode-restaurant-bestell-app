package com.example.menu.rest;

import com.example.menu.model.MenuItem;
import com.example.menu.service.MenuService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

import java.util.List;
import io.smallrye.common.annotation.Blocking;

@Path("/api/menu")
@Produces(MediaType.APPLICATION_JSON)
@Blocking
public class MenuResource {

    @Inject MenuService menuService;

    @GET
    public List<MenuItemResponse> getActiveMenu() {
        List<MenuItem> list = menuService.listActive();
        return list.stream().map(MenuItemResponse::from).toList();
    }
}