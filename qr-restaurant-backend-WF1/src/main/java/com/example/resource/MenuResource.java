package com.example.resource;

import com.example.dto.response.MenuItemResponse;
import com.example.entity.MenuItem;
import com.example.service.MenuService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

@Path("/api/menu")
@Produces(MediaType.APPLICATION_JSON)
public class MenuResource {

    @Inject MenuService menuService;

    @GET
    public List<MenuItemResponse> getActiveMenu() {
        List<MenuItem> list = menuService.listActive();
        return list.stream().map(MenuItemResponse::from).toList();
    }
}
