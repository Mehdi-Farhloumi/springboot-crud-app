package com.miniproject.crudapp.controller;

import com.miniproject.crudapp.dto.ItemRequest;
import com.miniproject.crudapp.models.Item;
import com.miniproject.crudapp.service.AuthService;
import com.miniproject.crudapp.service.ItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;



@RestController
@RequestMapping("/api")
public class ItemController {
    private ItemService itemService;
    private AuthService authService;
    private ItemRequest itemRequest;
    @Autowired
    public ItemController(ItemService itemService,AuthService authService) {
        this.itemService = itemService;
        this.authService=authService;
    }

    @GetMapping("/items")
    public ResponseEntity<List<Item>> getItems(){
        return itemService.findAllItem();
    }
    @GetMapping("/items/{itemId}")
    public ResponseEntity<Item> getItem(@PathVariable int itemId){
        return itemService.findItemById(itemId);
    }
    @PostMapping("/items")
    public ResponseEntity<Item> addItem(@RequestBody ItemRequest itemRequest){
        return itemService.createItem(itemRequest);

    }
    @PutMapping("/items/{itemId}")
    public ResponseEntity<Item> updateItem(@PathVariable int itemId, @RequestBody ItemRequest itemRequest){
        return itemService.updateItem(itemId,itemRequest);
    }
    @DeleteMapping("/items/{itemId}")
    public ResponseEntity<String> deleteItem(@PathVariable int itemId){
        return itemService.deleteItemById(itemId);
    }
}
