package com.miniproject.crudapp.service;

import com.miniproject.crudapp.dto.ItemRequest;
import com.miniproject.crudapp.models.Item;
import com.miniproject.crudapp.models.User;
import com.miniproject.crudapp.repository.ItemRepository;
import com.miniproject.crudapp.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ItemService {
    private ItemRepository itemRepository;
    private ItemRequest itemRequest;
    private UserRepository userRepository;

    @Autowired
    public ItemService(ItemRepository itemRepository,UserRepository userRepository) {
        this.itemRepository = itemRepository;
        this.userRepository=userRepository;
    }

    public ResponseEntity<Item> createItem(ItemRequest itemRequest){
        var user = userRepository.findById(itemRequest.getUserId());
        if (user.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        Item item = new Item(
                itemRequest.getName(),
                itemRequest.getDescription(),
                itemRequest.getQuantity(),
                itemRequest.getPrice(),
                user.get()
        );
        user.get().addItem(item);
        itemRepository.save(item);

        return ResponseEntity.status(HttpStatus.CREATED).body(item);
    }


    public ResponseEntity<Item> findItemById(int id){
        return itemRepository.findById(id)
                .map(item -> ResponseEntity.ok(item))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    public ResponseEntity<List<Item>> findAllItem(){
        List<Item> items = itemRepository.findAll();
        if (items.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
        }
        return ResponseEntity.ok(items);
    }

    public ResponseEntity<Item> updateItem(int id, ItemRequest itemRequest){
        var itemOptional = itemRepository.findById(id);
        if (itemOptional.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        Item item = itemOptional.get();
        item.setName(itemRequest.getName());
        item.setDescription(itemRequest.getDescription());
        item.setQuantity(itemRequest.getQuantity());
        item.setPrice(itemRequest.getPrice());

        if (itemRequest.getUserId() > 0) {
            var user = userRepository.findById(itemRequest.getUserId());
            if (user.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }
            item.setUser(user.get());
        }

        itemRepository.save(item);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(item);
    }

    public ResponseEntity<String> deleteItemById(int id){
        var item = itemRepository.findById(id);
        if (item.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Item not found with id: " + id);
        }

        itemRepository.deleteById(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT)
                .body("Item deleted successfully with id: " + id);
    }
    



}
